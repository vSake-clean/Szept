package pl.szept.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import pl.szept.core.Stickers
import pl.szept.data.Message
import pl.szept.tr
import java.io.File

/** Naklejka z pliku: GIF animowany, obrazek dopasowany (bez przycinania, z przezroczystością). */
@Composable
fun StickerImage(path: String, modifier: Modifier = Modifier) {
    if (path.endsWith(".gif", ignoreCase = true) || pl.szept.core.Gifs.isGif(File(path))) GifImage(path, modifier, crop = false)
    else rememberImage(path, Stickers.MAX_SIDE)?.let { BitmapImage(it, modifier, crop = false) }
}

/** Naklejka w rozmowie (bez dymka): pobrana — sama naklejka, w drodze — miniatura i kółko. */
@Composable
fun StickerContent(m: Message, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        val path = m.path
        if (path != null) StickerImage(path, Modifier.fillMaxSize())
        else {
            val thumb = remember(m.media?.thumb) { m.media?.thumb?.let { Images.thumb(it) } }
            if (thumb != null) BitmapImage(thumb, Modifier.fillMaxSize(), crop = false)
            CircularProgressIndicator(Modifier.size(32.dp))
        }
    }
}

/** Wybór naklejki: paczki w zakładkach, dodawanie z telefonu, nowe paczki. Dotknięcie wysyła. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StickerPickerDialog(onDismiss: () -> Unit, onSend: (File) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var ver by remember { mutableIntStateOf(0) }
    val packs = remember(ver) { Stickers.packs(ctx) }
    var tab by remember { mutableIntStateOf(0) }
    val pack = packs.getOrNull(tab.coerceAtMost(packs.lastIndex))
    var busy by remember { mutableStateOf(false) }
    var newPack by remember { mutableStateOf(false) }
    var editPack by remember { mutableStateOf(false) }
    val add = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val p = pack ?: return@rememberLauncherForActivityResult
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            var ok = 0
            var err: String? = null
            for (u in uris.take(30)) {
                try { Stickers.addFromUri(ctx, p.id, u); ok++ } catch (e: Exception) { err = sendError(e) }
            }
            busy = false; ver++
            toast(ctx, if (ok > 0) tr("Dodano naklejki: {0}", ok) else err ?: tr("Nie udało się"))
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth(0.96f).heightIn(max = 640.dp), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(tr("Naklejki"), Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.titleLarge)
                    if (pack != null) IconButton(onClick = { editPack = true }) { Icon(Icons.Default.Edit, tr("Zmień paczkę")) }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, tr("Zamknij")) }
                }
                ScrollableTabRow(tab.coerceAtMost(packs.size), edgePadding = 8.dp) {
                    packs.forEachIndexed { i, p -> Tab(tab == i, { tab = i }, text = { Text(p.name + " (" + p.stickers.size + ")") }) }
                    Tab(tab == packs.size, { newPack = true }, text = { Text(tr("+ Nowa paczka")) })
                }
                Text(
                    tr("Naklejki są zapisane tylko w tym telefonie. Dotknij, aby wysłać; przytrzymaj, aby usunąć. Naklejkę z rozmowy dodasz, przytrzymując ją."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
                LazyVerticalGrid(GridCells.Fixed(4), Modifier.fillMaxWidth().heightIn(min = 220.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Box(
                            Modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                                .combinedClickable(enabled = !busy, onClick = { add.launch("image/*") }),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (busy) CircularProgressIndicator(Modifier.size(28.dp))
                            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Add, null)
                                Text(tr("Dodaj"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    items(pack?.stickers ?: emptyList(), key = { it.absolutePath }) { f ->
                        var ask by remember { mutableStateOf(false) }
                        Box(
                            Modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.04f))
                                .combinedClickable(onClick = { onSend(f) }, onLongClick = { ask = true }).padding(4.dp),
                        ) { StickerImage(f.absolutePath, Modifier.fillMaxSize()) }
                        if (ask) StyleAlertDialog(
                            onDismissRequest = { ask = false },
                            title = { Text(tr("Usunąć tę naklejkę?")) },
                            confirmButton = { TextButton(onClick = { Stickers.remove(ctx, f); ask = false; ver++ }) { Text(tr("Usuń")) } },
                            dismissButton = { TextButton(onClick = { ask = false }) { Text(tr("Anuluj")) } },
                        )
                    }
                }
            }
        }
    }

    if (newPack) {
        var name by remember { mutableStateOf("") }
        StyleAlertDialog(
            onDismissRequest = { newPack = false },
            title = { Text(tr("Nowa paczka naklejek")) },
            text = { OutlinedTextField(name, { name = it.take(40) }, singleLine = true, label = { Text(tr("Nazwa")) }) },
            confirmButton = { TextButton(onClick = {
                val id = Stickers.createPack(ctx, name)
                newPack = false; ver++
                tab = Stickers.packs(ctx).indexOfFirst { it.id == id }.coerceAtLeast(0)
            }) { Text(tr("Utwórz")) } },
            dismissButton = { TextButton(onClick = { newPack = false }) { Text(tr("Anuluj")) } },
        )
    }
    if (editPack && pack != null) {
        var name by remember(pack.id) { mutableStateOf(pack.name) }
        StyleAlertDialog(
            onDismissRequest = { editPack = false },
            title = { Text(tr("Paczka „{0}”", pack.name)) },
            text = { OutlinedTextField(name, { name = it.take(40) }, singleLine = true, label = { Text(tr("Nazwa")) }) },
            confirmButton = { TextButton(onClick = { Stickers.renamePack(ctx, pack.id, name); editPack = false; ver++ }) { Text(tr("Zapisz")) } },
            dismissButton = { TextButton(onClick = { Stickers.deletePack(ctx, pack.id); editPack = false; tab = 0; ver++ }) { Text(tr("Usuń paczkę"), color = MaterialTheme.colorScheme.error) } },
        )
    }
}
