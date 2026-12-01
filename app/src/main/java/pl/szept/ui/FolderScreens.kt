package pl.szept.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import pl.szept.App
import pl.szept.core.ChatFolders
import pl.szept.data.Chat
import pl.szept.tr

/** Gotowe filtry na pasku (id → nazwa). Nazwy liczone przy wyświetlaniu — zmiana języka działa od razu. */
@Composable
private fun builtIns(): List<Pair<String, String>> = listOf(
    ChatFolders.ALL to tr("Wszystkie"),
    ChatFolders.UNREAD to tr("Nieprzeczytane"),
    ChatFolders.DIRECT to tr("Prywatne"),
    ChatFolders.GROUPS to tr("Grupy"),
)

/** Jedna „pigułka” na pasku: zaznaczona, z liczbą nieprzeczytanych, przytrzymanie = menu folderu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderPill(label: String, selected: Boolean, unread: Int, onClick: () -> Unit, onLong: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.clip(RoundedCornerShape(18.dp))
            .background(if (selected) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, if (selected) cs.primary.copy(alpha = 0.5f) else cs.outline.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLong)
            .semantics { this.selected = selected; role = Role.Tab }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) cs.onPrimaryContainer else cs.onSurface)
        if (unread > 0) {
            Spacer(Modifier.width(6.dp))
            Box(Modifier.clip(RoundedCornerShape(9.dp)).background(cs.primary).padding(horizontal = 6.dp, vertical = 1.dp)) {
                Text(if (unread > 99) "99+" else unread.toString(), style = MaterialTheme.typography.labelSmall, color = cs.onPrimary)
            }
        }
    }
}

/**
 * Pasek folderów nad listą rozmów. [chats] — rozmowy z listy (bez archiwum i ukrytych).
 * Przytrzymanie własnego folderu = [onEdit]; „+” = [onCreate] (okna otwiera ekran, nie pasek w liście).
 */
@Composable
fun FolderBar(chats: List<Chat>, selected: String, onSelect: (String) -> Unit, onCreate: () -> Unit, onEdit: (ChatFolders.Folder) -> Unit) {
    val core = App.core
    val folders by core.chatFolders.folders.collectAsState()
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        builtIns().forEach { (id, name) ->
            FolderPill(name, selected == id, if (id == ChatFolders.ALL) 0 else ChatFolders.unread(chats, id, folders), { onSelect(id) })
        }
        folders.forEach { f ->
            FolderPill(f.name, selected == f.id, ChatFolders.unread(chats, f.id, folders), { onSelect(f.id) }, { onEdit(f) })
        }
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(17.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .clickable { onCreate() },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Default.Add, tr("Nowy folder"), Modifier.size(20.dp)) }
    }
}

/**
 * Nowy folder albo zmiana istniejącego: nazwa i rozmowy (z wyszukiwaniem). [onDone] dostaje id folderu
 * (null, gdy usunięty).
 */
@Composable
fun FolderEditDialog(folder: ChatFolders.Folder?, preselected: Set<String>, onDismiss: () -> Unit, onDone: (String?) -> Unit = {}) {
    val core = App.core
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val chats by rememberDb { core.db.chats() }
    val revealed by core.hiddenRevealed.collectAsState()
    var name by remember { mutableStateOf(folder?.name ?: "") }
    var picked by remember { mutableStateOf(preselected) }
    var query by remember { mutableStateOf("") }
    var askDelete by remember { mutableStateOf(false) }
    val list = (chats ?: emptyList()).filter { !it.hidden || revealed || it.id in picked }
        .filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
    if (askDelete && folder != null) {
        StyleAlertDialog(
            onDismissRequest = { askDelete = false },
            title = { Text(tr("Usunąć folder „{0}”?", folder.name)) },
            text = { Text(tr("Rozmowy zostają — znika tylko folder.")) },
            confirmButton = { TextButton(onClick = { core.chatFolders.delete(folder.id); askDelete = false; onDismiss(); onDone(null) }) { Text(tr("Usuń")) } },
            dismissButton = { TextButton(onClick = { askDelete = false }) { Text(tr("Anuluj")) } },
        )
        return
    }
    fun save() {
        if (name.isBlank()) { toast(ctx, tr("Wpisz nazwę folderu")); return }
        val id = if (folder == null) core.chatFolders.create(name, picked) else { core.chatFolders.update(folder.id, name, picked); folder.id }
        if (id == null) toast(ctx, tr("Najwyżej {0} folderów", ChatFolders.MAX_FOLDERS))
        onDismiss(); onDone(id)
    }
    // zwykłe okno o stałej szerokości (lista rozmów i pola tekstowe w oknie typu „alert” mierzyły się w kółko)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth(0.92f), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(20.dp)) {
                Text(if (folder == null) tr("Nowy folder") else tr("Folder „{0}”", folder.name), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(name, { name = it.take(ChatFolders.MAX_NAME) }, Modifier.fillMaxWidth().padding(top = 12.dp), singleLine = true,
                    label = { Text(tr("Nazwa, np. Rodzina, Praca")) })
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true,
                    label = { Text(tr("Szukaj rozmowy")) })
                Text(tr("Wybrane: {0}", picked.size), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                LazyColumn(Modifier.fillMaxWidth().height(260.dp)) {
                    items(list, key = { it.id }) { c ->
                        val on = c.id in picked
                        Row(
                            Modifier.fillMaxWidth().clickable { picked = if (on) picked - c.id else picked + c.id }.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(on, { picked = if (it) picked + c.id else picked - c.id })
                            Text((if (c.isGroup) "👥 " else "") + c.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (folder != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { core.chatFolders.move(folder.id, -1) }) { Text(tr("◀ W lewo")) }
                    TextButton(onClick = { core.chatFolders.move(folder.id, 1) }) { Text(tr("W prawo ▶")) }
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (folder != null) TextButton(onClick = { askDelete = true }) { Text(tr("Usuń folder"), color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(tr("Anuluj")) }
                    TextButton(onClick = { save() }) { Text(tr("Zapisz")) }
                }
            }
        }
    }
}

/** Z menu rozmowy: w których folderach ma być ta rozmowa. */
@Composable
fun ChatFoldersDialog(c: Chat, onDismiss: () -> Unit) {
    val core = App.core
    val folders by core.chatFolders.folders.collectAsState()
    var picked by remember { mutableStateOf(core.chatFolders.foldersOf(c.id)) }
    var create by remember { mutableStateOf(false) }
    if (create) {
        FolderEditDialog(null, setOf(c.id), onDismiss = { create = false }) { id -> if (id != null) picked = picked + id }
        return
    }
    StyleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Foldery: {0}", c.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                if (folders.isEmpty()) Text(tr("Nie masz jeszcze folderów. Utwórz pierwszy — np. Rodzina albo Praca."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                folders.forEach { f ->
                    val on = f.id in picked
                    Row(Modifier.fillMaxWidth().clickable { picked = if (on) picked - f.id else picked + f.id }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(on, { picked = if (it) picked + f.id else picked - f.id })
                        Text(f.name)
                    }
                }
                TextButton(onClick = { create = true }) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(tr("Nowy folder…"))
                }
            }
        },
        confirmButton = { TextButton(onClick = { core.chatFolders.setChatFolders(c.id, picked); onDismiss() }) { Text(tr("Zapisz")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Anuluj")) } },
    )
}

/** Z menu głównego: pasek folderów (włącz/wyłącz) i lista folderów do zmiany. */
@Composable
fun FoldersManageDialog(onDismiss: () -> Unit) {
    val core = App.core
    val folders by core.chatFolders.folders.collectAsState()
    val barOn by core.chatFolders.barOn.collectAsState()
    var edit by remember { mutableStateOf<ChatFolders.Folder?>(null) }
    var create by remember { mutableStateOf(false) }
    edit?.let { f -> FolderEditDialog(f, f.chats, onDismiss = { edit = null }); return }
    if (create) { FolderEditDialog(null, emptySet(), onDismiss = { create = false }); return }
    StyleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Foldery rozmów")) },
        text = {
            Column {
                Row(Modifier.fillMaxWidth().clickable { core.chatFolders.setBarOn(!barOn) }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Pasek folderów nad listą"))
                        Text(tr("Wszystkie, Nieprzeczytane, Prywatne, Grupy i Twoje foldery."), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(barOn, { core.chatFolders.setBarOn(it) })
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                if (folders.isEmpty()) Text(tr("Nie masz jeszcze folderów. Utwórz pierwszy — np. Rodzina albo Praca."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                folders.forEach { f ->
                    Row(Modifier.fillMaxWidth().clickable { edit = f }, verticalAlignment = Alignment.CenterVertically) {
                        Text(f.name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text(plural(f.chats.size, tr("rozmowa"), tr("rozmowy"), tr("rozmów")), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        IconButton(onClick = { edit = f }) { Icon(Icons.Default.Edit, tr("Zmień")) }
                    }
                }
                TextButton(onClick = { create = true }) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(tr("Nowy folder…"))
                }
                Text(tr("Rozmowę dodasz do folderu także, przytrzymując ją na liście."), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Zamknij")) } },
    )
}
