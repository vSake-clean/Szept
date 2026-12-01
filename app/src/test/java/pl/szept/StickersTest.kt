package pl.szept

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.szept.core.Stickers
import java.io.File

/** Naklejki (3.5): paczki, zmniejszanie do 512 px, przezroczystość, GIF-y i załącznik do wysłania. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StickersTest {
    private val ctx get() = RuntimeEnvironment.getApplication()

    private fun png(w: Int, h: Int, transparent: Boolean): File {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        b.eraseColor(if (transparent) Color.TRANSPARENT else Color.rgb(200, 30, 30))
        for (x in w / 4 until w * 3 / 4) for (y in h / 4 until h * 3 / 4) b.setPixel(x, y, Color.BLUE)
        return File(ctx.cacheDir, "in_${System.nanoTime()}.png").apply { outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    }

    // najmniejszy poprawny GIF 1×1
    private val gif = byteArrayOf(0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 1, 0, 1, 0, 0x80.toByte(), 0, 0, 0, 0, 0, 0xff.toByte(), 0xff.toByte(), 0xff.toByte(),
        0x21, 0xf9.toByte(), 4, 1, 0, 0, 0, 0, 0x2c, 0, 0, 0, 0, 1, 0, 1, 0, 0, 2, 2, 0x44, 1, 0, 0x3b)

    @Test fun packsAndStickers() = runBlocking {
        Stickers.root(ctx).deleteRecursively()
        val packs0 = Stickers.packs(ctx)
        assertEquals(1, packs0.size)                               // „Moje naklejki” jest zawsze
        val mine = packs0[0].id

        val big = Stickers.add(ctx, mine, png(1600, 900, transparent = true))
        assertEquals("png", big.extension)                         // przezroczystość → PNG
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(big.absolutePath, o)
        assertTrue("za duża: ${o.outWidth}", o.outWidth <= Stickers.MAX_SIDE && o.outHeight <= Stickers.MAX_SIDE)

        val photo = Stickers.add(ctx, mine, png(300, 300, transparent = false))
        assertEquals("webp", photo.extension)                      // bez przezroczystości → WebP (mniejszy)
        // ten sam obrazek drugi raz — bez duplikatu
        Stickers.add(ctx, mine, png(300, 300, transparent = false))

        val g = File(ctx.cacheDir, "a.gif").apply { writeBytes(gif) }
        val anim = Stickers.add(ctx, mine, g)
        assertEquals("gif", anim.extension)
        assertEquals(3, Stickers.packs(ctx).first { it.id == mine }.stickers.size)
        assertTrue(Stickers.has(ctx, g))

        val id = Stickers.createPack(ctx, "Koty")
        Stickers.add(ctx, id, png(64, 64, transparent = true))
        Stickers.renamePack(ctx, id, "Koty 2")
        assertEquals("Koty 2", Stickers.packs(ctx).first { it.id == id }.name)

        val att = Stickers.attachment(ctx, big)
        assertEquals("image/png", att.mime)
        assertTrue(att.thumb != null && att.w > 0 && att.h > 0)
        assertTrue(big.exists())                                   // naklejka zostaje w paczce

        Stickers.remove(ctx, photo)
        assertEquals(2, Stickers.packs(ctx).first { it.id == mine }.stickers.size)
        Stickers.deletePack(ctx, id)
        assertEquals(1, Stickers.packs(ctx).size)
    }
}
