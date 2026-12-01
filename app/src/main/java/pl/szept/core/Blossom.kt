package pl.szept.core

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import pl.szept.nostr.Clock
import pl.szept.nostr.Event
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * Serwery plików Nostr (Blossom, BUD-01/02/06): zaszyfrowany plik idzie jednym żądaniem HTTP
 * zamiast setek paczek na przekaźniki, a odbiorca pobiera go jednym żądaniem.
 *
 * Serwer widzi tylko zaszyfrowane bajty i ich sumę SHA-256 (adres pliku). Podpis wysyłki robi
 * jednorazowy klucz pliku — nie klucz konta, więc serwer nie wie, kto wysyła.
 * Gdy serwer pliku nie odda (usunął, nie działa), odbiorca bierze paczki z przekaźników jak dotąd.
 */
object Blossom {
    /** Sprawdzone serwery, które przyjmują zaszyfrowane pliki (application/octet-stream) bez konta. */
    val DEFAULTS = listOf("https://nostr.download", "https://blossom.data.haus", "https://files.sovbit.host")
    const val AUTH_KIND = 24242
    private val OCTET = "application/octet-stream".toMediaType()
    private val HEX64 = Regex("^[0-9a-f]{64}$")

    class Refused(val code: Int, msg: String) : IOException(msg)

    /** Tylko testy: serwer plików na http://127.0.0.1. */
    @Volatile internal var allowLocalForTests = false

    /** Adres serwera z ustawień albo z sieci: tylko https, bez ścieżki, bez adresów lokalnych. */
    fun normalize(url: String): String? {
        val t = url.trim().trimEnd('/')
        if (allowLocalForTests && t.startsWith("http://127.0.0.1:")) return t
        val u = try { java.net.URI(if ("://" in t) t else "https://$t") } catch (e: Exception) { return null }
        if (u.scheme != "https") return null
        val host = u.host?.lowercase() ?: return null
        if (host == "localhost" || host.endsWith(".local") || host.endsWith(".lan") || '.' !in host) return null
        // adres IP zamiast nazwy — z sieci nie przyjmujemy (mógłby wskazać router czy inne urządzenie w domu)
        if (host.all { it.isDigit() || it == '.' } || ':' in host) return null
        if (u.rawPath.orEmpty().trim('/').isNotEmpty() || u.rawQuery != null) return null
        return "https://$host" + if (u.port > 0 && u.port != 443) ":${u.port}" else ""
    }

    fun isSha(s: String?) = s != null && HEX64.matches(s)

    /** Nagłówek „Authorization: Nostr …” (BUD-01): podpisane zdarzenie 24242 ważne 10 minut. */
    fun auth(signer: ByteArray, verb: String, sha: String): String {
        val now = Clock.nowSec()
        val ev = Event.create(signer, AUTH_KIND, listOf(listOf("t", verb), listOf("x", sha), listOf("expiration", (now + 600).toString())), verb, now)
        return "Nostr " + java.util.Base64.getEncoder().encodeToString(ev.toJson().toByteArray())
    }

    /**
     * Wysyła [file] (już zaszyfrowany) na [server]. [progress] dostaje liczbę wysłanych bajtów.
     * Zwraca adres pliku. Odmowa serwera (4xx) = [Refused], kłopot z siecią = [IOException].
     */
    fun upload(http: OkHttpClient, server: String, file: File, sha: String, signer: ByteArray, progress: (Long) -> Unit = {}): String {
        val body = object : RequestBody() {
            override fun contentType() = OCTET
            override fun contentLength() = file.length()
            override fun writeTo(sink: BufferedSink) {
                file.source().use { src ->
                    var sent = 0L
                    val buf = okio.Buffer()
                    while (true) {
                        val n = src.read(buf, 64 * 1024)
                        if (n < 0) break
                        sink.write(buf, n)
                        sent += n
                        progress(sent)
                    }
                }
            }
        }
        val req = Request.Builder().url("$server/upload").put(body)
            .header("Authorization", auth(signer, "upload", sha))
            .header("X-SHA-256", sha)
            .build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) {
                val reason = r.header("X-Reason") ?: r.body?.string()?.take(200).orEmpty()
                if (r.code in 400..499) throw Refused(r.code, "${r.code} $reason")
                throw IOException("${r.code} $reason")
            }
            val txt = r.body?.string()?.take(10_000).orEmpty()
            val o = try { JSONObject(txt) } catch (e: Exception) { JSONObject() }
            val got = o.optString("sha256")
            if (got.isNotEmpty() && got != sha) throw Refused(r.code, "serwer zapisał inny plik")
            return o.optString("url").takeIf { it.startsWith("https://") } ?: "$server/$sha"
        }
    }

    /**
     * Pobiera plik [sha] z [server] do [out] (najwyżej [maxBytes]) i sprawdza jego sumę.
     * [progress] dostaje liczbę pobranych bajtów. Zwraca false, gdy serwer go nie ma albo suma się nie zgadza.
     */
    fun download(http: OkHttpClient, server: String, sha: String, out: File, maxBytes: Long, progress: (Long) -> Unit = {}): Boolean {
        val req = Request.Builder().url("$server/$sha").get().build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return false
            val body = r.body ?: return false
            if (body.contentLength() > maxBytes) return false
            val md = MessageDigest.getInstance("SHA-256")
            var got = 0L
            body.byteStream().use { ins ->
                out.outputStream().use { os ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = ins.read(buf)
                        if (n < 0) break
                        got += n
                        if (got > maxBytes) { out.delete(); return false }
                        md.update(buf, 0, n); os.write(buf, 0, n)
                        progress(got)
                    }
                }
            }
            val ok = md.digest().joinToString("") { "%02x".format(it) } == sha
            if (!ok) out.delete()
            return ok
        }
    }

    /** Usuwa plik z serwera (BUD-02), np. po „usuń u wszystkich”. Błędy są ignorowane. */
    fun delete(http: OkHttpClient, server: String, sha: String, signer: ByteArray) {
        try {
            val req = Request.Builder().url("$server/$sha").delete().header("Authorization", auth(signer, "delete", sha)).build()
            http.newCall(req).execute().close()
        } catch (_: Exception) {}
    }
}
