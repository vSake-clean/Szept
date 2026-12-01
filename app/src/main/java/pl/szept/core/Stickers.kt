package pl.szept.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import pl.szept.crypto.Crypto
import pl.szept.crypto.hex
import pl.szept.tr
import java.io.File
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Naklejki (od 3.5): własne paczki w telefonie, tworzone ze zdjęć i GIF-ów.
 * Zwykła naklejka to obrazek do 512 px (z przezroczystością, gdy ją ma), animowana — GIF do 2 MB.
 * Naklejka idzie jak zdjęcie z oznaczeniem „naklejka” — starsze wersje Szepta pokażą ją jako zwykłe zdjęcie.
 */
object Stickers {
    data class Pack(val id: String, val name: String, val stickers: List<File>)

    const val MAX_SIDE = 512
    const val MAX_GIF = 2L * 1024 * 1024
    const val MAX_PER_PACK = 120
    private const val DEFAULT_PACK = "moje"

    fun root(ctx: Context) = File(ctx.filesDir, "stickers").apply { mkdirs() }
    private fun packDir(ctx: Context, id: String) = File(root(ctx), id.filter { it.isLetterOrDigit() || it == '_' }.take(32).ifEmpty { DEFAULT_PACK })

    private val EXTS = setOf("webp", "png", "gif", "jpg")

    /** Paczki (najnowsza pierwsza; „Moje naklejki” zawsze jest), naklejki w kolejności ostatniego użycia. */
    fun packs(ctx: Context): List<Pack> {
        packDir(ctx, DEFAULT_PACK).let { d -> if (!File(d, "pack.json").exists()) { d.mkdirs(); writeMeta(d, tr("Moje naklejki")) } }
        return (root(ctx).listFiles { f -> f.isDirectory } ?: emptyArray()).map { d ->
            val meta = try { JSONObject(File(d, "pack.json").readText()) } catch (e: Exception) { JSONObject() }
            val files = (d.listFiles { f -> f.isFile && f.extension in EXTS } ?: emptyArray()).sortedByDescending { it.lastModified() }
            Triple(meta.optLong("created"), Pack(d.name, meta.optString("name").ifBlank { tr("Naklejki") }, files), d.name == DEFAULT_PACK)
        }.sortedWith(compareByDescending<Triple<Long, Pack, Boolean>> { it.third }.thenByDescending { it.first }).map { it.second }
    }

    private fun writeMeta(dir: File, name: String, created: Long = System.currentTimeMillis()) {
        File(dir, "pack.json").writeText(JSONObject().put("name", name.trim().take(40)).put("created", created).toString())
    }

    /** Nowa paczka. Zwraca jej id. */
    fun createPack(ctx: Context, name: String): String {
        val id = "p" + Crypto.randomBytes(6).hex()
        val d = packDir(ctx, id).apply { mkdirs() }
        writeMeta(d, name.ifBlank { tr("Naklejki") })
        return id
    }

    fun renamePack(ctx: Context, id: String, name: String) {
        val d = packDir(ctx, id)
        val created = try { JSONObject(File(d, "pack.json").readText()).optLong("created") } catch (e: Exception) { System.currentTimeMillis() }
        if (d.isDirectory) writeMeta(d, name, created)
    }

    fun deletePack(ctx: Context, id: String) {
        if (id == DEFAULT_PACK) packDir(ctx, id).listFiles()?.forEach { if (it.name != "pack.json") it.delete() }
        else packDir(ctx, id).deleteRecursively()
    }

    fun remove(ctx: Context, f: File) { if (f.parentFile?.parentFile == root(ctx)) f.delete() }

    fun touch(f: File) { f.setLastModified(System.currentTimeMillis()) }

    /** Czy taka naklejka (ten sam plik) jest już w którejś paczce. */
    fun has(ctx: Context, f: File): Boolean {
        val name = try { sha(f).take(24) } catch (e: Exception) { return false }
        return packs(ctx).any { p -> p.stickers.any { it.nameWithoutExtension == name } }
    }

    /** Dodaje obraz z telefonu do paczki. */
    suspend fun addFromUri(ctx: Context, packId: String, uri: Uri): File = withContext(Dispatchers.IO) {
        val tmp = File(ctx.cacheDir, "stk_in_${System.nanoTime()}")
        try {
            (ctx.contentResolver.openInputStream(uri) ?: throw Core.SendException(tr("Nie można odczytać pliku"))).use { i ->
                tmp.outputStream().use { o ->
                    val buf = ByteArray(64 * 1024); var total = 0L
                    while (true) { val n = i.read(buf); if (n < 0) break; total += n; if (total > 20L * 1024 * 1024) throw Core.SendException(tr("Plik jest za duży")); o.write(buf, 0, n) }
                }
            }
            add(ctx, packId, tmp)
        } finally { tmp.delete() }
    }

    /**
     * Dodaje plik (zdjęcie albo GIF) do paczki: GIF zostaje animowany (do 2 MB), zdjęcie jest zmniejszane do 512 px
     * i zapisywane jako PNG (z przezroczystością) albo WebP.
     */
    fun add(ctx: Context, packId: String, src: File): File {
        val d = packDir(ctx, packId)
        if (!d.isDirectory) throw Core.SendException(tr("Nie ma takiej paczki"))
        val count = d.listFiles { f -> f.extension in EXTS }?.size ?: 0
        if (count >= MAX_PER_PACK) throw Core.SendException(tr("Paczka jest pełna (max {0})", MAX_PER_PACK))
        if (Gifs.isGif(src)) {
            if (src.length() > MAX_GIF) throw Core.SendException(tr("Animowana naklejka może mieć najwyżej 2 MB"))
            val out = File(d, sha(src).take(24) + ".gif")
            if (!out.exists()) src.copyTo(out)
            touch(out)
            return out
        }
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(src.absolutePath, o)
        if (o.outWidth <= 0 || o.outHeight <= 0) throw Core.SendException(tr("To nie jest obrazek"))
        var sample = 1
        while (max(o.outWidth, o.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val raw = BitmapFactory.decodeFile(src.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: throw Core.SendException(tr("To nie jest obrazek"))
        val rotated = MediaUtil.rotateByExif(src, raw)
        val scale = MAX_SIDE.toFloat() / max(rotated.width, rotated.height)
        val bmp = if (scale < 1f) Bitmap.createScaledBitmap(rotated, max(1, (rotated.width * scale).roundToInt()), max(1, (rotated.height * scale).roundToInt()), true) else rotated
        val alpha = bmp.hasAlpha() && hasTransparentPixels(bmp)
        val tmp = File(d, "tmp_${System.nanoTime()}")
        tmp.outputStream().use { os ->
            when {
                alpha -> bmp.compress(Bitmap.CompressFormat.PNG, 100, os)
                Build.VERSION.SDK_INT >= 30 -> bmp.compress(Bitmap.CompressFormat.WEBP_LOSSY, 85, os)
                else -> @Suppress("DEPRECATION") bmp.compress(Bitmap.CompressFormat.WEBP, 85, os)
            }
        }
        val out = File(d, sha(tmp).take(24) + if (alpha) ".png" else ".webp")
        if (out.exists()) tmp.delete() else tmp.renameTo(out)
        touch(out)
        return out
    }

    private fun hasTransparentPixels(b: Bitmap): Boolean {
        val step = max(1, max(b.width, b.height) / 64)
        var y = 0
        while (y < b.height) {
            var x = 0
            while (x < b.width) { if ((b.getPixel(x, y) ushr 24) < 250) return true; x += step }
            y += step
        }
        return false
    }

    fun mimeOf(f: File) = when (f.extension.lowercase()) { "gif" -> "image/gif"; "png" -> "image/png"; "jpg" -> "image/jpeg"; else -> "image/webp" }

    /** Załącznik do wysłania (kopia — naklejka zostaje w paczce). */
    suspend fun attachment(ctx: Context, src: File): Core.Attachment = withContext(Dispatchers.IO) {
        val out = File(ctx.cacheDir, "stk_${System.nanoTime()}.${src.extension}")
        src.copyTo(out, overwrite = true)
        touch(src)
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(out.absolutePath, o)
        val first = BitmapFactory.decodeFile(out.absolutePath)
        // miniatura PNG — przezroczyste tło nie robi się czarne, zanim naklejka się pobierze
        val thumb = first?.let { b ->
            val s = 48f / max(b.width, b.height)
            val t = if (s < 1f) Bitmap.createScaledBitmap(b, max(1, (b.width * s).roundToInt()), max(1, (b.height * s).roundToInt()), true) else b
            java.io.ByteArrayOutputStream().also { t.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray().let { pl.szept.crypto.B64.enc(it) }
        }
        Core.Attachment(out, mimeOf(src), "naklejka." + src.extension, thumb, o.outWidth, o.outHeight, 0)
    }

    private fun sha(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { s -> val buf = ByteArray(64 * 1024); while (true) { val n = s.read(buf); if (n < 0) break; md.update(buf, 0, n) } }
        return md.digest().hex()
    }
}
