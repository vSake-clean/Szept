package pl.szept.core

import android.content.Context
import android.content.Intent
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ProxySelector
import java.net.Socket
import java.net.SocketAddress
import java.net.URI

/**
 * Wspólne ustawienia sieci dla wszystkich połączeń HTTP i WebSocket (przekaźniki, serwery plików, GIF-y…).
 *
 * Tor (od 3.5): gdy włączony, każde połączenie do internetu idzie przez Orbot (SOCKS 127.0.0.1:9050),
 * a nazwy serwerów rozwiązuje Tor — przekaźniki i serwery plików nie widzą adresu IP telefonu.
 * Gdy Orbot nie działa, połączenia się nie udają (nic nie idzie „obok” Tora).
 * Sieć lokalna (Wi-Fi bez internetu, własny przekaźnik w domu) zawsze idzie bezpośrednio.
 */
object Net {
    const val ORBOT = "org.torproject.android"
    const val TOR_PORT = 9050

    @Volatile var tor = false
        private set

    /** Jeden zbiór połączeń dla wszystkich klientów — po zmianie trybu wszystkie stare połączenia zamykamy naraz. */
    val pool = ConnectionPool()

    private val torProxy = Proxy(Proxy.Type.SOCKS, InetSocketAddress("127.0.0.1", TOR_PORT))

    val selector: ProxySelector = object : ProxySelector() {
        override fun select(uri: URI?): List<Proxy> =
            if (tor && uri?.host?.let { isLocalHost(it) } == false) listOf(torProxy) else listOf(Proxy.NO_PROXY)
        override fun connectFailed(uri: URI?, sa: SocketAddress?, ioe: IOException?) {}
    }

    /** Początek każdego klienta HTTP w aplikacji. */
    fun builder(): OkHttpClient.Builder = OkHttpClient.Builder().proxySelector(selector).connectionPool(pool)

    fun setTor(on: Boolean) {
        if (tor == on) return
        tor = on
        pool.evictAll()
    }

    /** Adresy w sieci lokalnej — do nich nigdy przez Tor. */
    fun isLocalHost(h0: String): Boolean {
        val h = h0.lowercase().trim('[', ']')
        if (h == "localhost" || h.endsWith(".local") || h.endsWith(".lan") || h.endsWith(".home.arpa")) return true
        if (h == "::1" || h.startsWith("fe80:") || h.startsWith("fc") && ':' in h || h.startsWith("fd") && ':' in h) return true
        val p = h.split('.').mapNotNull { it.toIntOrNull() }
        if (p.size != 4 || h.count { it == '.' } != 3) return false
        return p[0] == 127 || p[0] == 10 || (p[0] == 192 && p[1] == 168) || (p[0] == 172 && p[1] in 16..31) ||
            (p[0] == 169 && p[1] == 254) || (p[0] == 100 && p[1] in 64..127)
    }

    /** Czy Orbot nasłuchuje (Tor gotowy do połączeń). */
    fun torReachable(): Boolean = try {
        Socket().use { it.connect(InetSocketAddress("127.0.0.1", TOR_PORT), 1500); true }
    } catch (e: Exception) { false }

    fun orbotInstalled(ctx: Context): Boolean = try {
        ctx.packageManager.getPackageInfo(ORBOT, 0); true
    } catch (e: Exception) { false }

    /** Prosi Orbot o uruchomienie Tora w tle (Orbot sam pokaże powiadomienie). */
    fun startOrbot(ctx: Context) {
        try {
            ctx.sendBroadcast(Intent("org.torproject.android.intent.action.START").setPackage(ORBOT)
                .putExtra("org.torproject.android.intent.extra.PACKAGE_NAME", ctx.packageName))
        } catch (_: Exception) {}
    }
}
