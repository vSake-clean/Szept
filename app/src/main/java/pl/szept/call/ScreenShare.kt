package pl.szept.call

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.util.Log
import org.webrtc.CapturerObserver
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SurfaceTextureHelper
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Udostępnianie ekranu w rozmowie (od 3.5): obraz ekranu wpada do tego samego źródła co kamera,
 * więc rozmówcy dostają go tym samym torem wideo — bez ponownego łączenia. Kamera w tym czasie śpi.
 */
class ScreenShare(private val ctx: Context, private val observer: CapturerObserver) {
    private var cap: ScreenCapturerAndroid? = null
    private var helper: SurfaceTextureHelper? = null

    /** [data] — zgoda użytkownika (wynik okna „Rozpocząć nagrywanie/przesyłanie?”). [onStopped] — system przerwał. */
    fun start(data: Intent, onStopped: () -> Unit): Boolean = try {
        val dm = ctx.resources.displayMetrics
        // do 1280 px na dłuższym boku, 15 kl./s — czytelny tekst, rozsądne zużycie internetu
        val scale = minOf(1f, 1280f / max(dm.widthPixels, dm.heightPixels))
        val w = ((dm.widthPixels * scale).roundToInt() / 2) * 2
        val h = ((dm.heightPixels * scale).roundToInt() / 2) * 2
        val c = ScreenCapturerAndroid(data, object : MediaProjection.Callback() { override fun onStop() { onStopped() } })
        val hp = SurfaceTextureHelper.create("szept-screen", WebRtcEngine.egl.eglBaseContext)
        c.initialize(hp, ctx, observer)
        c.startCapture(w, h, 15)
        cap = c; helper = hp
        true
    } catch (e: Exception) {
        Log.w("Szept", "udostępnianie ekranu", e)
        stop()
        false
    }

    fun stop() {
        runCatching { cap?.stopCapture() }
        runCatching { cap?.dispose() }
        runCatching { helper?.dispose() }
        cap = null; helper = null
    }
}
