package pl.szept

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import pl.szept.core.Delta
import java.io.File
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random

/** Łatki aktualizacji (3.5): złożony plik jest bajt w bajt nowym plikiem, łatka jest mała, zła łatka nie przechodzi. */
class DeltaTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun file(name: String, bytes: ByteArray) = tmp.newFile(name).apply { writeBytes(bytes) }

    private fun roundTrip(old: ByteArray, new: ByteArray): Long {
        val o = file("old_${System.nanoTime()}", old)
        val n = file("new_${System.nanoTime()}", new)
        val p = File(tmp.root, "p_${System.nanoTime()}.szd")
        val size = Delta.diff(o, n, p)
        val out = File(tmp.root, "out_${System.nanoTime()}")
        val h = Delta.apply(o, p, out)
        assertArrayEquals(new, out.readBytes())
        assertEquals(Delta.sha256(n), h.newSha)
        assertEquals(Delta.sha256(o), h.oldSha)
        return size
    }

    @Test fun smallChangesGiveSmallPatch() {
        val r = Random(7)
        val old = r.nextBytes(2_000_000)
        val new = old.copyOfRange(0, 500_000) + r.nextBytes(3_000) +            // wstawka
            old.copyOfRange(500_000, 1_200_000) +
            old.copyOfRange(1_210_000, 1_800_000).also { it[1234] = 1; it[99_999] = 2 } + // wycięcie + zmienione bajty
            old.copyOfRange(1_800_000, 2_000_000) + r.nextBytes(777)              // dopisane na końcu
        val size = roundTrip(old, new)
        assertTrue("łatka za duża: $size", size < 40_000)
    }

    @Test fun unrelatedFilesStillWork() {
        val r = Random(1)
        val size = roundTrip(r.nextBytes(300_000), r.nextBytes(250_000))
        assertTrue(size in 250_000L..260_000L)
    }

    @Test fun edgeCases() {
        roundTrip(ByteArray(0), ByteArray(0))
        roundTrip(ByteArray(0), byteArrayOf(1, 2, 3))
        roundTrip(byteArrayOf(1, 2, 3), ByteArray(0))
        roundTrip(ByteArray(100), ByteArray(5000))                    // krótszy od bloku
        roundTrip(ByteArray(200_000), ByteArray(300_000) { if (it % 5000 == 0) 9 else 0 })   // same zera = długie łańcuchy
        val r = Random(3)
        val a = r.nextBytes(50_000)
        roundTrip(a, a)                                             // bez zmian
        assertTrue(roundTrip(a, a) < 200)
    }

    /** Plik aplikacji to ZIP: niezmienione wpisy (biblioteki, obrazki) mają wyjść z kopii, nie z łatki. */
    @Test fun zipWithOneChangedEntry() {
        val r = Random(11)
        val lib = r.nextBytes(3_000_000)      // „biblioteka .so” — zapisana bez kompresji, jak w APK
        val res = ByteArray(400_000) { (it % 97).toByte() }
        fun zip(dex: ByteArray): ByteArray {
            val f = tmp.newFile("z_${System.nanoTime()}.zip")
            ZipOutputStream(f.outputStream()).use { z ->
                fun stored(name: String, b: ByteArray) {
                    val e = ZipEntry(name).apply { method = ZipEntry.STORED; size = b.size.toLong(); compressedSize = b.size.toLong(); crc = CRC32().also { it.update(b) }.value }
                    z.putNextEntry(e); z.write(b); z.closeEntry()
                }
                z.putNextEntry(ZipEntry("classes.dex")); z.write(dex); z.closeEntry()
                stored("lib/arm64-v8a/libjingle.so", lib)
                z.putNextEntry(ZipEntry("res/raw.bin")); z.write(res); z.closeEntry()
            }
            return f.readBytes()
        }
        val oldZip = zip(r.nextBytes(600_000))
        val newZip = zip(r.nextBytes(650_000))
        val size = roundTrip(oldZip, newZip)
        // zmieniony „dex” (~650 KB) idzie w całości, a 3 MB biblioteki — jako kopia
        assertTrue("łatka $size", size < 800_000)
        assertTrue(newZip.size > 3_500_000)
    }

    @Test fun wrongOldFileOrBrokenPatchIsRejected() {
        val r = Random(5)
        val old = file("o", r.nextBytes(100_000))
        val new = file("n", old.readBytes().copyOf().also { it[50] = 7 } + r.nextBytes(10))
        val p = File(tmp.root, "p.szd")
        Delta.diff(old, new, p)
        // inny stary plik (np. ktoś ma inną wersję)
        val other = file("x", old.readBytes().copyOf().also { it[10] = (it[10] + 1).toByte() })
        try { Delta.apply(other, p, File(tmp.root, "o1")); fail() } catch (e: Delta.BadPatch) {}
        assertTrue(!File(tmp.root, "o1").exists())
        // uszkodzona łatka
        val bytes = p.readBytes()
        val broken = file("b.szd", bytes.copyOf().also { it[bytes.size / 2] = (it[bytes.size / 2] + 1).toByte() })
        try { Delta.apply(old, broken, File(tmp.root, "o2")); fail() } catch (e: Delta.BadPatch) {}
        // ucięta łatka
        val cut = file("c.szd", bytes.copyOf(bytes.size - 5))
        try { Delta.apply(old, cut, File(tmp.root, "o3")); fail() } catch (e: Delta.BadPatch) {}
        // nie łatka
        try { Delta.apply(old, old, File(tmp.root, "o4")); fail() } catch (e: Delta.BadPatch) {}
    }

    @Test fun keepsNewestReleases() {
        val dir = tmp.newFolder("rel")
        for (c in listOf(30, 33, 31, 32)) Delta.keep(dir, file("a$c", ByteArray(10) { c.toByte() }), c)
        assertEquals(listOf(33, 32, 31), Delta.releases(dir).map { it.first })
    }

    /** Pomiar na prawdziwych plikach: -Dszept.oldApk=… -Dszept.newApk=… */
    @Test fun realApks() {
        val o = System.getProperty("szept.oldApk")?.let(::File)?.takeIf { it.exists() } ?: return
        val n = System.getProperty("szept.newApk")?.let(::File)?.takeIf { it.exists() } ?: return
        val p = File(tmp.root, "real.szd")
        val t0 = System.currentTimeMillis()
        val size = Delta.diff(o, n, p)
        val t1 = System.currentTimeMillis()
        val out = File(tmp.root, "real.apk")
        Delta.apply(o, p, out)
        val t2 = System.currentTimeMillis()
        assertEquals(Delta.sha256(n), Delta.sha256(out))
        println("ŁATKA: ${o.length() / 1024} KB → ${n.length() / 1024} KB, łatka ${size / 1024} KB (${size * 100 / n.length()}%), robienie ${t1 - t0} ms, składanie ${t2 - t1} ms")
    }
}
