package pl.szept.core

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.InflaterInputStream

/**
 * Aktualizacje różnicowe (od 3.5): łatka zamienia stary plik aplikacji w nowy.
 *
 * Sposób jak w rsync: stary plik dzielimy na bloki, a nowy przeglądamy bajt po bajcie z sumą kroczącą.
 * Co jest w starym pliku (biblioteki WebRTC i SQLCipher, obrazki, niezmienione części) — łatka mówi
 * „skopiuj stąd”, a resztę niesie w sobie. Mało pamięci (oba pliki są mapowane, nie wczytywane) i szybko,
 * więc łatkę robi zwykły telefon administratora.
 *
 * Odbiorca sprawdza sumę SHA-256 starego pliku przed i nowego po złożeniu — zła łatka nigdy nie da
 * zainstalować czegoś innego niż wysłany plik (a i tak instalator Androida sprawdza podpis).
 */
object Delta {
    const val MIME = "application/x-szept-delta"
    private val MAGIC = byteArrayOf('S'.code.toByte(), 'Z'.code.toByte(), 'D'.code.toByte(), '1'.code.toByte())
    private const val BLOCK = 1024
    private const val OP_COPY = 1
    private const val OP_DATA = 2
    private const val OP_END = 0
    /** Ile kandydatów o tej samej sumie sprawdzamy (np. setki bloków samych zer w wyrównaniu bibliotek). */
    private const val MAX_CHAIN = 24

    class BadPatch(msg: String) : Exception(msg)

    data class Header(val oldSize: Long, val oldSha: String, val newSize: Long, val newSha: String)

    fun sha256(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { ins ->
            val buf = ByteArray(64 * 1024)
            while (true) { val n = ins.read(buf); if (n <= 0) break; md.update(buf, 0, n) }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun map(f: File): ByteBuffer = RandomAccessFile(f, "r").use { it.channel.map(FileChannel.MapMode.READ_ONLY, 0, it.length()) }

    /** Suma krocząca (jak w rsync): a = suma bajtów, b = suma ważona; obie mod 2^16. */
    private fun weakOf(buf: ByteBuffer, off: Int, len: Int): Long {
        var a = 0; var b = 0
        for (i in 0 until len) {
            val x = buf.get(off + i).toInt() and 0xff
            a += x; b += (len - i) * x
        }
        return ((a and 0xffff).toLong()) or ((b and 0xffff).toLong() shl 16)
    }

    private fun same(o: ByteBuffer, oo: Int, n: ByteBuffer, no: Int, len: Int): Boolean {
        for (i in 0 until len) if (o.get(oo + i) != n.get(no + i)) return false
        return true
    }

    /**
     * Robi łatkę [old] → [new] do pliku [out]. Zwraca jej rozmiar w bajtach.
     */
    fun diff(old: File, new: File, out: File): Long {
        val oldSha = sha256(old); val newSha = sha256(new)
        val o = map(old); val n = map(new)
        val oLen = o.capacity(); val nLen = n.capacity()

        // indeks bloków starego pliku: suma → łańcuch numerów bloków
        val blocks = oLen / BLOCK
        var cap = 1; while (cap < blocks * 2) cap = cap shl 1
        val mask = cap - 1
        val head = IntArray(cap) { -1 }
        val next = IntArray(maxOf(blocks, 1)) { -1 }
        val weak = IntArray(maxOf(blocks, 1))
        for (bi in 0 until blocks) {
            val w = weakOf(o, bi * BLOCK, BLOCK).toInt()
            val slot = (w * -0x61c88647) ushr 1 and mask   // mieszanie Fibonacciego
            // ten sam blok już jest (np. same zera) — nie dokładamy duplikatów do łańcucha
            val h = head[slot]
            if (h >= 0 && weak[h] == w && same(o, h * BLOCK, o, bi * BLOCK, BLOCK)) continue
            weak[bi] = w; next[bi] = h; head[slot] = bi
        }

        out.parentFile?.mkdirs()
        val def = Deflater(Deflater.BEST_COMPRESSION)
        try { BufferedOutputStream(out.outputStream(), 1 shl 16).use { raw ->
            raw.write(MAGIC)
            val d = DataOutputStream(BufferedOutputStream(DeflaterOutputStream(raw, def, 1 shl 16), 1 shl 16))
            d.writeLong(oLen.toLong()); d.write(hex(oldSha)); d.writeLong(nLen.toLong()); d.write(hex(newSha))

            var lit = 0          // początek niewysłanego jeszcze kawałka „nowych” bajtów
            fun flushLit(end: Int) {
                var p = lit
                while (p < end) {
                    val len = minOf(end - p, 1 shl 20)
                    d.writeByte(OP_DATA); writeVar(d, len.toLong())
                    val tmp = ByteArray(len)
                    n.position(p); n.get(tmp); d.write(tmp)
                    p += len
                }
                lit = end
            }

            var i = 0
            if (blocks > 0 && nLen >= BLOCK) {
                var a = 0; var b = 0
                fun init(at: Int) {
                    a = 0; b = 0
                    for (k in 0 until BLOCK) { val x = n.get(at + k).toInt() and 0xff; a += x; b += (BLOCK - k) * x }
                }
                init(0)
                while (i + BLOCK <= nLen) {
                    val w = ((a and 0xffff) or ((b and 0xffff) shl 16))
                    val slot = (w * -0x61c88647) ushr 1 and mask
                    var cand = head[slot]
                    var found = -1
                    var chain = 0
                    while (cand >= 0 && chain++ < MAX_CHAIN) {
                        if (weak[cand] == w && same(o, cand * BLOCK, n, i, BLOCK)) { found = cand; break }
                        cand = next[cand]
                    }
                    if (found >= 0) {
                        var oo = found * BLOCK
                        var ni = i
                        var len = BLOCK
                        // dociągamy dopasowanie wstecz (w głąb niewysłanego kawałka) i do przodu
                        while (ni > lit && oo > 0 && n.get(ni - 1) == o.get(oo - 1)) { ni--; oo--; len++ }
                        while (ni + len < nLen && oo + len < oLen && n.get(ni + len) == o.get(oo + len)) len++
                        flushLit(ni)
                        d.writeByte(OP_COPY); writeVar(d, oo.toLong()); writeVar(d, len.toLong())
                        i = ni + len
                        lit = i
                        if (i + BLOCK <= nLen) init(i)
                        continue
                    }
                    // przesuwamy okno o jeden bajt
                    if (i + BLOCK < nLen) {
                        val out0 = n.get(i).toInt() and 0xff
                        val in0 = n.get(i + BLOCK).toInt() and 0xff
                        a = a - out0 + in0
                        b = b - BLOCK * out0 + a
                    }
                    i++
                }
            }
            flushLit(nLen)
            d.writeByte(OP_END)
            d.close()
        } } finally { def.end() }
        return out.length()
    }

    /** Odczytuje nagłówek łatki (bez składania pliku). */
    fun header(patch: File): Header = open(patch).use { readHeader(it) }

    private fun open(patch: File): DataInputStream {
        val ins = BufferedInputStream(patch.inputStream(), 1 shl 16)
        val m = ByteArray(4)
        if (ins.read(m) != 4 || !m.contentEquals(MAGIC)) { ins.close(); throw BadPatch("to nie jest łatka Szepta") }
        return DataInputStream(BufferedInputStream(InflaterInputStream(ins), 1 shl 16))
    }

    private fun readHeader(d: DataInputStream): Header {
        val oldSize = d.readLong(); val oldSha = ByteArray(32).also { d.readFully(it) }
        val newSize = d.readLong(); val newSha = ByteArray(32).also { d.readFully(it) }
        if (oldSize < 0 || newSize < 0 || newSize > 512L * 1024 * 1024) throw BadPatch("zły nagłówek")
        return Header(oldSize, oldSha.hexStr(), newSize, newSha.hexStr())
    }

    /**
     * Składa nowy plik ze starego [old] i łatki [patch] do [out]. Sprawdza sumy obu plików —
     * przy jakiejkolwiek niezgodności rzuca [BadPatch] i kasuje niepełny wynik.
     */
    fun apply(old: File, patch: File, out: File, oldShaKnown: String? = null): Header {
        try {
            open(patch).use { d ->
                val h = readHeader(d)
                if (old.length() != h.oldSize) throw BadPatch("łatka do innej wersji (rozmiar)")
                if ((oldShaKnown ?: sha256(old)) != h.oldSha) throw BadPatch("łatka do innej wersji (suma)")
                val md = MessageDigest.getInstance("SHA-256")
                var written = 0L
                RandomAccessFile(old, "r").use { src ->
                    BufferedOutputStream(out.outputStream(), 1 shl 16).use { os ->
                        val buf = ByteArray(1 shl 16)
                        fun emit(b: ByteArray, len: Int) {
                            written += len
                            if (written > h.newSize) throw BadPatch("łatka za długa")
                            md.update(b, 0, len); os.write(b, 0, len)
                        }
                        loop@ while (true) {
                            when (d.readUnsignedByte()) {
                                OP_END -> break@loop
                                OP_COPY -> {
                                    val off = readVar(d); var len = readVar(d)
                                    if (off < 0 || len < 0 || off + len > h.oldSize) throw BadPatch("zły zakres kopii")
                                    src.seek(off)
                                    while (len > 0) {
                                        val k = minOf(len, buf.size.toLong()).toInt()
                                        src.readFully(buf, 0, k); emit(buf, k); len -= k
                                    }
                                }
                                OP_DATA -> {
                                    var len = readVar(d)
                                    if (len < 0 || written + len > h.newSize) throw BadPatch("za dużo danych")
                                    while (len > 0) {
                                        val k = minOf(len, buf.size.toLong()).toInt()
                                        d.readFully(buf, 0, k); emit(buf, k); len -= k
                                    }
                                }
                                else -> throw BadPatch("nieznany krok łatki")
                            }
                        }
                    }
                }
                if (written != h.newSize) throw BadPatch("łatka niepełna")
                if (md.digest().hexStr() != h.newSha) throw BadPatch("zła suma nowego pliku")
                return h
            }
        } catch (e: Exception) {
            out.delete()
            throw if (e is BadPatch) e else BadPatch(e.message ?: e.javaClass.simpleName)
        }
    }

    // ---------- kopie wydanych wersji (telefon administratora) ----------

    /** Zachowuje kopię pliku [apk] wersji [code] w [dir] (najwyżej [keep] najnowszych). */
    fun keep(dir: File, apk: File, code: Int, keep: Int = 3) {
        if (!apk.exists()) return
        dir.mkdirs()
        val dest = File(dir, "$code.apk")
        if (!(dest.exists() && dest.length() == apk.length())) {
            val tmp = File(dir, "$code.apk.tmp")
            apk.copyTo(tmp, overwrite = true)
            tmp.renameTo(dest)
        }
        releases(dir).drop(keep).forEach { it.second.delete() }
    }

    /** Zachowane wersje, od najnowszej: (kod wersji, plik). */
    fun releases(dir: File): List<Pair<Int, File>> =
        (dir.listFiles() ?: emptyArray()).mapNotNull { f -> f.name.removeSuffix(".apk").toIntOrNull()?.takeIf { f.name.endsWith(".apk") }?.let { it to f } }
            .sortedByDescending { it.first }

    // ---------- drobiazgi ----------

    private fun writeVar(o: DataOutputStream, v0: Long) {
        var v = v0
        while (v >= 0x80) { o.writeByte(((v and 0x7f) or 0x80).toInt()); v = v ushr 7 }
        o.writeByte(v.toInt())
    }

    private fun readVar(d: DataInputStream): Long {
        var v = 0L; var shift = 0
        while (true) {
            val b = d.readUnsignedByte()
            v = v or ((b and 0x7f).toLong() shl shift)
            if (b and 0x80 == 0) return v
            shift += 7
            if (shift > 56) throw BadPatch("zła liczba")
        }
    }

    private fun hex(s: String): ByteArray = ByteArray(32) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    private fun ByteArray.hexStr() = joinToString("") { "%02x".format(it) }
}
