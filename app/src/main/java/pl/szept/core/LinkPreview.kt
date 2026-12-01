package pl.szept.core

import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Podgląd linków (od 3.5): tytuł, opis i miniaturę strony pobiera **nadawca** i dołącza do wiadomości.
 * Odbiorca niczego nie pobiera — strona nie dowie się, że ktoś dostał link, ani nie pozna jego adresu IP.
 * Przy włączonym Torze nadawca też łączy się przez Tor.
 */
object LinkPreview {
    data class Info(val url: String, val title: String, val desc: String, val site: String, val thumb: String?) {
        fun toJson(): JSONObject = JSONObject().put("u", url).put("t", title).put("d", desc).put("s", site).apply { if (thumb != null) put("i", thumb) }
        val host: String get() = try { java.net.URI(url).host?.removePrefix("www.") ?: url } catch (e: Exception) { url }

        companion object {
            /** Z wiadomości (od kogoś innego) — sprawdzone i przycięte. */
            fun fromJson(o: JSONObject?): Info? {
                if (o == null) return null
                val u = o.optString("u").take(2000)
                if (!(u.startsWith("https://") || u.startsWith("http://"))) return null
                val t = o.optString("t").take(200).trim()
                val d = o.optString("d").take(300).trim()
                if (t.isEmpty() && d.isEmpty()) return null
                val th = o.optString("i").takeIf { it.length in 1..MAX_THUMB_B64 }
                return Info(u, t, d, o.optString("s").take(80).trim(), th)
            }
        }
    }

    /** Miniatura w kopercie — mała, żeby wiadomość zmieściła się w limitach przekaźników. */
    const val MAX_THUMB_B64 = 24_000
    private const val MAX_HTML = 400_000
    private const val MAX_IMAGE = 3L * 1024 * 1024

    private val urlRx = Regex("""https?://[^\s<>"'`]+""", RegexOption.IGNORE_CASE)

    /** Pierwszy link w tekście (bez kropki czy nawiasu z końca zdania). */
    fun firstUrl(text: String): String? = urlRx.find(text)?.value?.trimEnd('.', ',', ')', '!', '?', ':', ';', ']', '}', '»', '”')
        ?.takeIf { it.length > 10 }

    private val cache = object : LinkedHashMap<String, Info?>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Info?>?) = size > 40
    }

    /** Pobiera podgląd strony (null, gdy się nie da albo strona nic o sobie nie mówi). */
    suspend fun fetch(base: OkHttpClient, url: String): Info? = withContext(Dispatchers.IO) {
        synchronized(cache) { if (cache.containsKey(url)) return@withContext cache[url] }
        val info = try { load(base, url) } catch (e: Exception) { null }
        synchronized(cache) { cache[url] = info }
        info
    }

    private fun load(base: OkHttpClient, url: String): Info? {
        val host = try { java.net.URI(url).host } catch (e: Exception) { null } ?: return null
        // nie zaglądamy do urządzeń w sieci domowej (router, drukarka…)
        if (Net.isLocalHost(host)) return null
        val http = base.newBuilder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(8, TimeUnit.SECONDS).callTimeout(15, TimeUnit.SECONDS)
            .pingInterval(0, TimeUnit.SECONDS).build()
        val req = Request.Builder().url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36")
            .header("Accept", "text/html,application/xhtml+xml").header("Accept-Language", "pl,en;q=0.8").build()
        val (html, finalUrl) = http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return null
            val ct = r.header("Content-Type").orEmpty().lowercase()
            if ("html" !in ct) return null
            val src = r.body?.source() ?: return null
            src.request(MAX_HTML.toLong())
            val buf = src.buffer
            val n = minOf(buf.size, MAX_HTML.toLong())
            val charset = Regex("charset=([\\w-]+)").find(ct)?.groupValues?.get(1)?.let { runCatching { charset(it) }.getOrNull() } ?: Charsets.UTF_8
            buf.readString(n, charset) to r.request.url.toString()
        }
        val p = parse(html, finalUrl) ?: return null
        val thumb = p.image?.let { img -> try { thumbOf(http, img) } catch (e: Exception) { null } }
        return Info(url, p.title, p.desc, p.site, thumb)
    }

    data class Parsed(val title: String, val desc: String, val site: String, val image: String?)

    private val metaRx = Regex("""<meta\s+[^>]*>""", RegexOption.IGNORE_CASE)
    private val attrRx = Regex("""([a-zA-Z:_-]+)\s*=\s*("([^"]*)"|'([^']*)'|([^\s"'>]+))""")
    private val titleRx = Regex("""<title[^>]*>([\s\S]*?)</title>""", RegexOption.IGNORE_CASE)

    /** Wyciąga z HTML tytuł, opis, nazwę strony i obrazek (Open Graph, Twitter, zwykłe znaczniki). */
    fun parse(html: String, baseUrl: String): Parsed? {
        val head = html.substringBefore("</head>", html)
        val meta = HashMap<String, String>()
        for (m in metaRx.findAll(head)) {
            val attrs = HashMap<String, String>()
            for (a in attrRx.findAll(m.value)) attrs[a.groupValues[1].lowercase()] = a.groupValues[3].ifEmpty { a.groupValues[4] }.ifEmpty { a.groupValues[5] }
            val key = (attrs["property"] ?: attrs["name"] ?: continue).lowercase()
            val content = attrs["content"] ?: continue
            meta.putIfAbsent(key, decode(content))
        }
        val title = (meta["og:title"] ?: meta["twitter:title"] ?: titleRx.find(head)?.groupValues?.get(1)?.let { decode(it) })
            ?.replace(Regex("\\s+"), " ")?.trim().orEmpty().take(200)
        val desc = (meta["og:description"] ?: meta["twitter:description"] ?: meta["description"]).orEmpty()
            .replace(Regex("\\s+"), " ").trim().take(300)
        if (title.isEmpty() && desc.isEmpty()) return null
        val site = (meta["og:site_name"] ?: "").trim().take(80)
        val image = (meta["og:image:secure_url"] ?: meta["og:image"] ?: meta["og:image:url"] ?: meta["twitter:image"] ?: meta["twitter:image:src"])
            ?.let { resolve(baseUrl, it) }
        return Parsed(title, desc, site, image)
    }

    private fun resolve(base: String, href: String): String? = try {
        val u = java.net.URI(base).resolve(href.trim()).toString()
        if (u.startsWith("https://") || u.startsWith("http://")) u else null
    } catch (e: Exception) { null }

    private val entRx = Regex("&(#x[0-9a-fA-F]+|#[0-9]+|amp|lt|gt|quot|apos|nbsp|#39);")

    fun decode(s: String): String = entRx.replace(s) { m ->
        when (val e = m.groupValues[1]) {
            "amp" -> "&"; "lt" -> "<"; "gt" -> ">"; "quot" -> "\""; "apos", "#39" -> "'"; "nbsp" -> " "
            else -> try {
                val cp = if (e.startsWith("#x")) e.substring(2).toInt(16) else e.substring(1).toInt()
                String(Character.toChars(cp))
            } catch (ex: Exception) { m.value }
        }
    }

    /** Miniatura obrazka strony: mały JPEG w base64 (do 280 px). */
    private fun thumbOf(http: OkHttpClient, url: String): String? {
        val host = try { java.net.URI(url).host } catch (e: Exception) { null } ?: return null
        if (Net.isLocalHost(host)) return null
        http.newCall(Request.Builder().url(url).header("Accept", "image/*").build()).execute().use { r ->
            if (!r.isSuccessful) return null
            if (!r.header("Content-Type").orEmpty().startsWith("image/")) return null
            val len = r.body?.contentLength() ?: -1
            if (len > MAX_IMAGE) return null
            val bytes = r.body?.source()?.let { s -> s.request(MAX_IMAGE + 1); if (s.buffer.size > MAX_IMAGE) return null; s.buffer.readByteArray() } ?: return null
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
            if (o.outWidth <= 0 || o.outHeight <= 0) return null
            var sample = 1
            while (o.outWidth / (sample * 2) >= 320 && o.outHeight / (sample * 2) >= 160) sample *= 2
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
            var q = 60
            var out = MediaUtil.thumbB64(bmp, 280, q)
            while (out.length > MAX_THUMB_B64 && q > 30) { q -= 15; out = MediaUtil.thumbB64(bmp, 200, q) }
            return out.takeIf { it.length <= MAX_THUMB_B64 }
        }
    }
}
