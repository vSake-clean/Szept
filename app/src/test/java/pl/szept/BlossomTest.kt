package pl.szept

import android.app.Application
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import pl.szept.core.Blossom
import pl.szept.core.Core
import pl.szept.data.Kind
import pl.szept.data.dmChatId
import pl.szept.lan.LocalRelay
import pl.szept.nostr.Event
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Serwery plików (Blossom, 3.5): plik idzie w całości na serwer, odbiorca pobiera go jednym żądaniem.
 * Gdy wszyscy odbiorcy mają 3.5+, paczki na przekaźniki nie idą; gdy serwer zawiedzie, odbiorca prosi o paczki.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class BlossomTest {
    private val ctx get() = RuntimeEnvironment.getApplication()

    /** Malutki serwer Blossom (na gniazdach): PUT /upload (z podpisem 24242), GET /<sha>, DELETE /<sha>. */
    class FakeBlossom {
        val blobs = ConcurrentHashMap<String, ByteArray>()
        val gets = AtomicInteger()
        @Volatile var failGets = false
        private val ss = java.net.ServerSocket(0, 50, java.net.InetAddress.getByName("127.0.0.1"))
        val url: String get() = "http://127.0.0.1:${ss.localPort}"

        init {
            Thread {
                while (!ss.isClosed) {
                    val sock = try { ss.accept() } catch (e: Exception) { break }
                    Thread { try { handle(sock) } catch (_: Exception) {} finally { sock.close() } }.start()
                }
            }.apply { isDaemon = true }.start()
        }

        private fun handle(sock: java.net.Socket) {
            val ins = java.io.BufferedInputStream(sock.getInputStream())
            fun line(): String {
                val sb = StringBuilder()
                while (true) { val c = ins.read(); if (c < 0 || c == '\n'.code) break; if (c != '\r'.code) sb.append(c.toChar()) }
                return sb.toString()
            }
            val (method, rawPath) = line().split(' ').let { it[0] to it[1] }
            val headers = HashMap<String, String>()
            while (true) { val l = line(); if (l.isEmpty()) break; headers[l.substringBefore(':').trim().lowercase()] = l.substringAfter(':').trim() }
            val len = headers["content-length"]?.toIntOrNull() ?: 0
            val data = ByteArray(len).also { var r = 0; while (r < len) { val n = ins.read(it, r, len - r); if (n < 0) break; r += n } }
            val out = sock.getOutputStream()
            fun reply(code: Int, body: ByteArray = ByteArray(0), extra: String = "") {
                out.write("HTTP/1.1 $code X\r\nContent-Length: ${body.size}\r\nConnection: close\r\n$extra\r\n".toByteArray()); out.write(body); out.flush()
            }
            val path = rawPath.trim('/')
            when {
                method == "PUT" && path == "upload" -> {
                    val sha = MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }
                    val auth = headers["authorization"]?.removePrefix("Nostr ")
                    val ev = try { Event.fromJson(String(java.util.Base64.getDecoder().decode(auth))) } catch (e: Exception) { null }
                    if (ev == null || !ev.verify() || ev.kind != Blossom.AUTH_KIND || ev.tag("x") != sha || ev.tag("t") != "upload" || headers["x-sha-256"] != sha) {
                        reply(401, extra = "X-Reason: bad auth\r\n"); return
                    }
                    blobs[sha] = data
                    reply(201, JSONObject().put("url", "$url/$sha").put("sha256", sha).put("size", data.size).toString().toByteArray())
                }
                method == "GET" -> {
                    gets.incrementAndGet()
                    val b = blobs[path]
                    if (b == null || failGets) reply(404) else reply(200, b)
                }
                method == "DELETE" -> { blobs.remove(path); reply(204) }
                else -> reply(405)
            }
        }

        fun stop() = ss.close()
    }

    private suspend fun waitFor(what: String, timeoutMs: Long = 60_000, cond: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (cond()) { println("✔ $what"); return }
            delay(200)
        }
        throw AssertionError("Timeout: $what")
    }

    private fun sha(f: File) = MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") { "%02x".format(it) }

    /** Ile różnych paczek pliku leży na przekaźnikach. */
    private fun chunksOnRelays(nets: List<LocalRelay>, media: String): Int {
        val got = HashSet<String>()
        nets.forEach { r ->
            val f = JSONObject().put("kinds", JSONArray().put(Core.CHUNK_KIND)).put("#x", JSONArray().put(media)).put("limit", 1000)
            r.query(f).forEach { j -> JSONObject(j).getJSONArray("tags").let { t -> for (i in 0 until t.length()) if (t.getJSONArray(i).getString(0) == "c") got.add(t.getJSONArray(i).getString(1)) } }
        }
        return got.size
    }

    @Test
    fun filesThroughBlossom() = runBlocking {
        Blossom.allowLocalForTests = true
        val s1 = FakeBlossom(); val s2 = FakeBlossom()
        val nets = List(3) { LocalRelay(ctx, "bl_${it}_${System.nanoTime()}.db") }
        val urls = nets.map { "ws://127.0.0.1:" + it.start(0) }
        fun core(name: String) = Core(ctx, name + System.nanoTime()).apply {
            createIdentity(name); setRelays(urls); appVisible = true; appVersionCode = 34
            setBlossomServers(listOf(s1.url, s2.url)); start()
        }
        val a = core("Nadawca")
        val b = core("Odbiorca")
        waitFor("połączeni") { a.connectedRelays().size == 3 && b.connectedRelays().size == 3 }
        a.addContact(b.myPub, "Odbiorca"); b.addContact(a.myPub, "Nadawca")
        val dm = dmChatId(b.myPub)

        // 1) odbiorca jeszcze „nieznany” (wersja) — plik idzie na serwer i na przekaźniki, odbiorca bierze go z serwera
        val f1 = File(ctx.cacheDir, "bl1.bin").apply { writeBytes(ByteArray(30 * 44_000 + 77).also { java.util.Random(1).nextBytes(it) }) }
        val sha1 = sha(f1)
        val m1 = a.send(dm, Kind.FILE, "plik", Core.Attachment(f1, "application/octet-stream", "bl1.bin", null, 0, 0, 0))
        waitFor("odbiorca pobrał plik", 90_000) { b.db.message(m1.id)?.path != null }
        assertEquals(sha1, sha(File(b.db.message(m1.id)!!.path!!)))
        val meta1 = b.db.message(m1.id)!!.media!!
        assertTrue("opis pliku bez serwerów", !meta1.blobs.isNullOrEmpty() && meta1.blobSha != null)
        assertTrue("serwer nie ma pliku", s1.blobs.containsKey(meta1.blobSha) || s2.blobs.containsKey(meta1.blobSha))
        assertTrue("odbiorca nie pobierał z serwera", s1.gets.get() + s2.gets.get() >= 1)
        assertEquals("zaszyfrowany plik ma zły rozmiar", meta1.blobSize, (s1.blobs[meta1.blobSha] ?: s2.blobs[meta1.blobSha])!!.size.toLong())

        // 2) odbiorca pisze — nadawca wie, że ma 3.5; następny plik idzie tylko na serwery (bez paczek)
        b.sendText(dmChatId(a.myPub), "mam 3.5")
        waitFor("nadawca zna wersję odbiorcy") { a.peerVersion(b.myPub) == 34 }
        val f2 = File(ctx.cacheDir, "bl2.bin").apply { writeBytes(ByteArray(20 * 44_000).also { java.util.Random(2).nextBytes(it) }) }
        val sha2 = sha(f2)
        val m2 = a.send(dm, Kind.FILE, "tylko serwer", Core.Attachment(f2, "application/octet-stream", "bl2.bin", null, 0, 0, 0))
        waitFor("odbiorca pobrał plik z serwera", 90_000) { b.db.message(m2.id)?.path != null }
        assertEquals(sha2, sha(File(b.db.message(m2.id)!!.path!!)))
        val meta2 = b.db.message(m2.id)!!.media!!
        assertEquals("plik powinien być na obu serwerach", 2, meta2.blobs!!.size)
        delay(3000)
        val onRelays = chunksOnRelays(nets, meta2.id)
        println("paczek na przekaźnikach przy pliku tylko-serwer: $onRelays z ${meta2.chunks}")
        assertTrue("paczki poszły na przekaźniki mimo serwerów", onRelays < meta2.chunks)

        // 3) serwery nie oddają pliku — odbiorca prosi o paczki i dostaje plik z przekaźników
        val f3 = File(ctx.cacheDir, "bl3.bin").apply { writeBytes(ByteArray(15 * 44_000).also { java.util.Random(3).nextBytes(it) }) }
        val sha3 = sha(f3)
        s1.failGets = true; s2.failGets = true
        val m3 = a.send(dm, Kind.FILE, "serwer padł", Core.Attachment(f3, "application/octet-stream", "bl3.bin", null, 0, 0, 0))
        // pobieranie co minutę — w teście popychamy je ręcznie
        val end = System.currentTimeMillis() + 150_000
        while (b.db.message(m3.id)?.path == null && System.currentTimeMillis() < end) {
            delay(2000); a.kickUploads(); b.kickDownloads()
        }
        assertTrue("odbiorca nie dostał pliku mimo prośby o paczki", b.db.message(m3.id)?.path != null)
        assertEquals(sha3, sha(File(b.db.message(m3.id)!!.path!!)))

        listOf(a, b).forEach { it.stop() }
        nets.forEach { it.close() }
        s1.stop(); s2.stop()
        Blossom.allowLocalForTests = false
        println("SERWERY PLIKÓW OK")
    }
}
