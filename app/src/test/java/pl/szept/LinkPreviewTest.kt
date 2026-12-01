package pl.szept

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.szept.core.Blossom
import pl.szept.core.LinkPreview
import pl.szept.core.Net
import pl.szept.data.Extra
import pl.szept.data.linkInfo
import java.net.Proxy
import java.net.URI

/** Podgląd linków, Tor (adresy lokalne zawsze bezpośrednio) i adresy serwerów plików (3.5). */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [34])
class LinkPreviewTest {
    @Test fun firstUrlFromText() {
        assertEquals("https://example.com/a?b=1", LinkPreview.firstUrl("zobacz https://example.com/a?b=1."))
        assertEquals("https://pl.wikipedia.org/wiki/Szept", LinkPreview.firstUrl("(https://pl.wikipedia.org/wiki/Szept)"))
        assertNull(LinkPreview.firstUrl("bez linku, tylko www"))
    }

    @Test fun parsesOpenGraphAndFallbacks() {
        val html = """
            <html><head>
            <meta charset="utf-8">
            <title>Zwykły tytuł</title>
            <meta content="Opis &amp; więcej &#8211; dużo" property="og:description">
            <meta property='og:title' content='Tytuł OG &quot;cytat&quot;'>
            <meta property="og:site_name" content="Przykład">
            <meta property="og:image" content="/img/obraz.jpg">
            </head><body><meta property="og:title" content="nie z body"></body></html>
        """.trimIndent()
        val p = LinkPreview.parse(html, "https://example.com/artykul/1")!!
        assertEquals("Tytuł OG \"cytat\"", p.title)
        assertEquals("Opis & więcej – dużo", p.desc)
        assertEquals("Przykład", p.site)
        assertEquals("https://example.com/img/obraz.jpg", p.image)

        val plain = LinkPreview.parse("<html><head><title>  Sam\n tytuł </title><meta name=\"description\" content=\"Krótko\"></head></html>", "https://x.pl")!!
        assertEquals("Sam tytuł", plain.title)
        assertEquals("Krótko", plain.desc)
        assertNull(plain.image)

        assertNull(LinkPreview.parse("<html><head></head><body>nic</body></html>", "https://x.pl"))
    }

    @Test fun previewFromNetworkIsChecked() {
        val ok = LinkPreview.Info("https://a.pl/x", "T", "D", "S", null)
        val ex = Extra(link = ok.toJson().toString())
        assertEquals(ok, Extra.from(JSONObject(ex.toJson()!!)).linkInfo)
        // zły adres (np. javascript:) albo pusty podgląd — odrzucone
        assertNull(LinkPreview.Info.fromJson(JSONObject().put("u", "javascript:alert(1)").put("t", "x")))
        assertNull(LinkPreview.Info.fromJson(JSONObject().put("u", "https://a.pl")))
        // za duża miniatura — bez miniatury
        val big = LinkPreview.Info.fromJson(JSONObject().put("u", "https://a.pl").put("t", "x").put("i", "A".repeat(LinkPreview.MAX_THUMB_B64 + 1)))!!
        assertNull(big.thumb)
        assertTrue(Extra.from(JSONObject().put("stk", 1)).sticker)
    }

    @Test fun torSkipsLocalNetwork() {
        for (h in listOf("localhost", "127.0.0.1", "192.168.1.10", "10.0.0.2", "172.20.1.1", "169.254.3.4", "drukarka.local", "::1", "fe80::1"))
            assertTrue(h, Net.isLocalHost(h))
        for (h in listOf("relay.damus.io", "8.8.8.8", "172.32.0.1", "nostr.download"))
            assertFalse(h, Net.isLocalHost(h))
        Net.setTor(true)
        try {
            assertEquals(Proxy.Type.SOCKS, Net.selector.select(URI("wss://relay.damus.io"))[0].type())
            assertEquals(Proxy.NO_PROXY, Net.selector.select(URI("ws://192.168.1.5:4869"))[0])
        } finally { Net.setTor(false) }
        assertEquals(Proxy.NO_PROXY, Net.selector.select(URI("wss://relay.damus.io"))[0])
    }

    @Test fun blossomAddresses() {
        assertEquals("https://nostr.download", Blossom.normalize("nostr.download/"))
        assertEquals("https://cdn.example.com:8443", Blossom.normalize("https://cdn.example.com:8443"))
        assertNull(Blossom.normalize("http://nostr.download"))        // bez szyfrowania
        assertNull(Blossom.normalize("https://192.168.1.1"))          // adres IP
        assertNull(Blossom.normalize("https://localhost"))
        assertNull(Blossom.normalize("https://a.pl/ścieżka"))
        assertTrue(Blossom.isSha("a".repeat(64)))
        assertFalse(Blossom.isSha("A".repeat(64)))
    }
}
