package pl.szept.ui

import pl.szept.tr
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
import pl.szept.App
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ripple
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import pl.szept.ui.style.Anim
import pl.szept.ui.style.LocalAnim
import pl.szept.ui.style.LocalStyle
import pl.szept.ui.style.BubbleTheme
import pl.szept.ui.style.cascade
import pl.szept.ui.style.cascadeIn
import pl.szept.ui.style.onBar
import pl.szept.ui.style.pop
import pl.szept.ui.style.pressScale
import pl.szept.ui.style.rememberCascade
import pl.szept.ui.style.shimmer
import pl.szept.ui.style.styleBarColors
import pl.szept.ui.style.styleCard
import pl.szept.ui.style.styleTopBar
import pl.szept.ui.style.titleFx
import pl.szept.core.Links
import pl.szept.data.Chat
import pl.szept.data.Contact
import pl.szept.nostr.Relay
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material.icons.filled.ChevronRight
import pl.szept.ui.style.Chrome
import pl.szept.ui.style.FabStyle
import pl.szept.ui.style.ListStyle
import pl.szept.ui.style.rememberBackdrop
import pl.szept.ui.style.backdropSource
import pl.szept.ui.style.LocalBackdrop
import pl.szept.ui.style.readable
import pl.szept.ui.style.groupedCard
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import pl.szept.ui.style.styled

// ======================= wspólne elementy =======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackBar(title: String, nav: Nav, actions: (@Composable () -> Unit)? = null) {
    pl.szept.ui.style.StyleBackBar(title, { nav.back() }, actions != null) { actions?.invoke() }
}

@Composable
fun Banner(text: String, action: String, onClick: () -> Unit) {
    val st = LocalStyle.current
    if (st.spec.chrome == Chrome.GLASS) {
        // szklana karta (przez szkło prześwituje tło stylu)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                .styled(pl.szept.ui.style.Role.CARD, RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = st.pal.onBase)
            TextButton(onClick = onClick) { Text(action, fontWeight = FontWeight.Bold, color = st.pal.primary) }
        }
        return
    }
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        BubbleTheme(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onClick) { Text(action, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun ActionRow(icon: ImageVector, text: String, sub: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().cascadeIn(text).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(text, style = MaterialTheme.typography.titleMedium)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun qrBitmap(text: String, px: Int = 640): ImageBitmap {
    val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, px, px, mapOf(EncodeHintType.MARGIN to 1, EncodeHintType.CHARACTER_SET to "UTF-8"))
    val pixels = IntArray(px * px) { if (m[it % px, it / px]) android.graphics.Color.BLACK else android.graphics.Color.WHITE }
    return Bitmap.createBitmap(pixels, px, px, Bitmap.Config.ARGB_8888).asImageBitmap()
}

@Composable
fun QrImage(text: String, size: Dp) {
    val bmp = remember(text) { qrBitmap(text) }
    Image(bmp, tr("Kod QR"), Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(10.dp))
}

@Composable
fun rememberQrScanner(onResult: (String) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ScanContract()) { r -> r.contents?.let(onResult) }
    return {
        launcher.launch(
            ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE).setPrompt(tr("Zeskanuj kod Szept"))
                .setBeepEnabled(false).setOrientationLocked(false),
        )
    }
}

// ======================= powitanie =======================

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var restore by remember { mutableStateOf(false) }
    var key by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var backupUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val ctx = LocalContext.current
    val pickBackup = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri -> backupUri = uri }
    backupUri?.let { u ->
        RestoreBackupDialog(u, onDismiss = { backupUri = null }) {
            backupUri = null
            UiPrefs.reload(ctx)
            onDone()
        }
    }
    Scaffold { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(32.dp))
            Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text("💬", fontSize = 44.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(tr("Szept"), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            // konto usunięte przez administratora — informacja przy zakładaniu nowego
            val notice = remember { ctx.getSharedPreferences("szept_notice", android.content.Context.MODE_PRIVATE).getString("deleted", null) }
            if (notice != null) Card(Modifier.fillMaxWidth().padding(top = 12.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(notice, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Text(tr("Prywatny komunikator bez serwera"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr("• Bez numeru telefonu, bez e-maila, bez rejestracji"))
                    Text(tr("• Szyfrowanie end-to-end — nikt poza odbiorcą nie przeczyta wiadomości"))
                    Text(tr("• Wiadomości czekają do 21 dni, nawet gdy telefon odbiorcy jest wyłączony"))
                    Text(tr("• Grupy, zdjęcia, głosówki, wideo, wiadomości znikające"))
                }
            }
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(name, { name = it.take(40) }, Modifier.fillMaxWidth(), label = { Text(tr("Twoje imię / pseudonim")) }, singleLine = true)
            if (restore) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(key, { key = it.trim() }, Modifier.fillMaxWidth(), label = { Text(tr("Klucz prywatny (64 znaki)")) }, singleLine = true)
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isBlank()) { error = tr("Wpisz imię"); return@Button }
                    if (restore) {
                        if (!App.core.restoreIdentity(key, name)) { error = tr("Nieprawidłowy klucz"); return@Button }
                    } else App.core.createIdentity(name)
                    onDone()
                },
                Modifier.fillMaxWidth().height(52.dp),
            ) { Text(if (restore) tr("Przywróć konto") else tr("Zaczynamy")) }
            TextButton(onClick = { restore = !restore; error = null }) {
                Text(if (restore) tr("Utwórz nowe konto") else tr("Mam już konto (przywróć z klucza)"))
            }
            TextButton(onClick = { pickBackup.launch(arrayOf("*/*")) }) { Text(tr("Przywróć z kopii zapasowej (plik .szept)")) }
            Spacer(Modifier.height(12.dp))
            Text(tr("Wersja {0}", pl.szept.BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ======================= lista czatów =======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: Nav) {
    val ctx = LocalContext.current
    val act = ctx as? MainActivity
    val chats by rememberDb { App.core.db.chats() }
    val update by rememberDb { App.core.db.latestUpdate() }
    val revealed by App.core.hiddenRevealed.collectAsState()
    var chatMenu by remember { mutableStateOf<Chat?>(null) }
    var foldersFor by remember { mutableStateOf<Chat?>(null) }
    var manageFolders by remember { mutableStateOf(false) }
    var newFolder by remember { mutableStateOf(false) }
    var editFolder by remember { mutableStateOf<pl.szept.core.ChatFolders.Folder?>(null) }
    // folder/filtr nad listą (pamiętany do zamknięcia aplikacji)
    var folderKey by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(pl.szept.core.ChatFolders.ALL) }
    val folders by App.core.chatFolders.folders.collectAsState()
    val folderBar by App.core.chatFolders.barOn.collectAsState()
    // folder usunięty albo pasek wyłączony — wracamy do „Wszystkie” (sprawdzane po zmianie folderów, nie w trakcie rysowania)
    LaunchedEffect(folders, folderBar) {
        val key = folderKey
        if (!folderBar || (key.startsWith("f") && App.core.chatFolders.folders.value.none { it.id == key })) folderKey = pl.szept.core.ChatFolders.ALL
    }
    val states by App.core.relayStates.collectAsState()
    val connected = states.values.count { it == Relay.State.CONNECTED }
    var menu by remember { mutableStateOf(false) }
    var battery by remember { mutableStateOf(true) }
    var notif by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        battery = MainActivity.ignoresBattery(ctx)
        notif = MainActivity.hasNotificationPermission(ctx)
        onPauseOrDispose { }
    }
    val anim = LocalAnim.current
    val cascade = rememberCascade()
    val st = LocalStyle.current
    val glassUi = st.spec.chrome == Chrome.GLASS
    val listTitle = hasListTitle()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val collapsed by remember(listTitle) {
        derivedStateOf { !listTitle || listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > with(density) { 44.dp.toPx() } }
    }
    val statusLine: @Composable (onBarColors: Boolean) -> Unit = { onBarColors ->
        val (txt, col) = when {
            connected == 0 -> tr("Łączenie…") to MaterialTheme.colorScheme.error
            connected < 3 -> tr("● Połączono z {0}/{1} przekaźnikami", connected, states.size) to Fire
            else -> tr("● Online · {0}/{1} przekaźników", connected, states.size) to OkGreen
        }
        Text(
            txt, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false,
            color = if (onBarColors) onBar(col) else readable(col, st.pal.base, 3.5f),
        )
    }
    val compact = compactHomeActions()
    val actions = buildList {
        // w szkle szukanie jest w pływającym pasku na dole
        if (!glassUi) add(HomeAction(Icons.Default.Search, tr("Szukaj")) { nav.go(Screen.Search) })
        if (!compact) {
            add(HomeAction(Icons.Default.QrCode, tr("Mój kod")) { nav.go(Screen.MyCode) })
            add(HomeAction(Icons.Default.PersonAdd, tr("Dodaj kontakt")) { nav.go(Screen.AddContact()) })
        }
    }
    val onCompose: (() -> Unit)? = if (st.spec.fab == FabStyle.NONE && !glassUi) ({ nav.go(Screen.NewChat) }) else null
    val topBar: @Composable () -> Unit = {
        HomeTopBar(
            status = { statusLine(true) }, collapsed = collapsed, actions = actions, onMenu = { menu = true }, onCompose = onCompose,
            menu = {
                StyleMenu(menu, { menu = false }) {
                    if (compact) {
                        DropdownMenuItem({ Text(tr("Mój kod")) }, { menu = false; nav.go(Screen.MyCode) }, leadingIcon = { Icon(Icons.Default.QrCode, null) })
                        DropdownMenuItem({ Text(tr("Dodaj kontakt")) }, { menu = false; nav.go(Screen.AddContact()) }, leadingIcon = { Icon(Icons.Default.PersonAdd, null) })
                    }
                    DropdownMenuItem({ Text(tr("Mój profil")) }, { menu = false; nav.go(Screen.MyProfile) }, leadingIcon = { Icon(Icons.Default.AccountCircle, null) })
                    DropdownMenuItem({ Text(tr("Osoby")) }, { menu = false; nav.go(Screen.People) }, leadingIcon = { Icon(Icons.Default.People, null) })
                    DropdownMenuItem({ Text(tr("Nowa grupa")) }, { menu = false; nav.go(Screen.NewGroup) }, leadingIcon = { Icon(Icons.Default.GroupAdd, null) })
                    DropdownMenuItem({ Text(tr("Wiadomość do wielu")) }, { menu = false; nav.go(Screen.Broadcast) }, leadingIcon = { Icon(Icons.Default.Campaign, null) })
                    DropdownMenuItem({ Text(tr("Archiwum")) }, { menu = false; nav.go(Screen.Archive) }, leadingIcon = { Icon(Icons.Default.Archive, null) })
                    DropdownMenuItem({ Text(tr("Foldery rozmów")) }, { menu = false; manageFolders = true }, leadingIcon = { Icon(Icons.Default.Folder, null) })
                    DropdownMenuItem({ Text("Gry") }, { menu = false; nav.go(Screen.Games) }, leadingIcon = { Icon(Icons.Default.SportsEsports, null) })
                    DropdownMenuItem({ Text(tr("Styl i animacje")) }, { menu = false; nav.go(Screen.Styles) }, leadingIcon = { Icon(Icons.Default.Palette, null) })
                    DropdownMenuItem({ Text(tr("Dołącz do grupy (link)")) }, { menu = false; nav.go(Screen.AddContact()) }, leadingIcon = { Icon(Icons.Default.Link, null) })
                    DropdownMenuItem({ Text(tr("Wyślij aplikację znajomym")) }, { menu = false; shareApp(ctx) }, leadingIcon = { Icon(Icons.Default.Share, null) })
                    DropdownMenuItem({ Text(tr("Ustawienia")) }, { menu = false; nav.go(Screen.Settings) }, leadingIcon = { Icon(Icons.Default.Settings, null) })
                }
            },
        )
    }
    val list: @Composable (Modifier, PaddingValues) -> Unit = { mod, inner ->
        LazyColumn(mod, state = listState, contentPadding = inner) {
            if (listTitle) item(key = "tytul") { ListTitleBlock({ statusLine(false) }, { nav.go(Screen.Search) }) }
            if (!battery) item {
                Banner(tr("Zezwól na działanie w tle bez ograniczeń baterii — inaczej wiadomości mogą docierać z opóźnieniem."), tr("Zezwól")) {
                    MainActivity.askBattery(ctx)
                }
            }
            if (!notif) item { Banner(tr("Włącz powiadomienia, aby wiedzieć o nowych wiadomościach."), tr("Włącz")) { act?.askNotifications() } }
            update?.let { u ->
                if (u.path != null && versionNewer(u.body, pl.szept.BuildConfig.VERSION_NAME)) item {
                    Banner(tr("Dostępna nowa wersja Szept {0}.", u.body), tr("Zainstaluj")) { installApk(ctx, u.path) }
                }
            }
            item { StoriesRow(nav) }
            val all = chats
            if (all != null) {
                val visible = all.filter { !it.archived && (!it.hidden || revealed) }
                val archived = all.filter { it.archived && (!it.hidden || revealed) }
                if (revealed) item {
                    Banner(tr("Widzisz ukryte czaty 🔒. Znikną z listy po wyjściu z aplikacji."), tr("Schowaj")) { App.core.hiddenRevealed.value = false }
                }
                // pasek folderów: Wszystkie, Nieprzeczytane, Prywatne, Grupy i własne foldery
                if (folderBar && visible.isNotEmpty()) item(key = "foldery") {
                    FolderBar(visible, folderKey, onSelect = { folderKey = it }, onCreate = { newFolder = true }, onEdit = { editFolder = it })
                }
                val shown = pl.szept.core.ChatFolders.filter(visible, folderKey, folders)
                if (archived.isNotEmpty() && folderKey == pl.szept.core.ChatFolders.ALL) item { ArchiveEntry(archived) { nav.go(Screen.Archive) } }
                if (visible.isEmpty() && archived.isEmpty()) item { EmptyHome(nav) }
                if (shown.isEmpty() && visible.isNotEmpty()) item(key = "pusty_folder") {
                    val custom = folders.firstOrNull { it.id == folderKey }
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (folderKey == pl.szept.core.ChatFolders.UNREAD) tr("Wszystko przeczytane ✓") else tr("Pusto w tym folderze"),
                            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (custom != null) TextButton(onClick = { manageFolders = true }) { Text(tr("Dodaj rozmowy")) }
                    }
                }
                itemsIndexed(shown, key = { _, it -> it.id }) { i, c ->
                    val pos = when {
                        shown.size == 1 -> 0
                        i == 0 -> 1
                        i == shown.size - 1 -> 3
                        else -> 2
                    }
                    ChatRow(
                        c, onLong = { chatMenu = c },
                        modifier = (if (anim[Anim.APPEAR]) Modifier.animateItem() else Modifier).cascade(cascade, c.id),
                        pos = pos,
                    ) { nav.go(Screen.Chat(c.id)) }
                }
            } else items(6) { LoadingRow() }
        }
    }
    if (glassUi) {
        // szklane przyciski nad listą — lista przewija się pod nimi
        val backdrop = rememberBackdrop()
        var topH by remember { mutableStateOf(0.dp) }
        var bottomH by remember { mutableStateOf(0.dp) }
        Box(Modifier.fillMaxSize()) {
            list(Modifier.fillMaxSize().backdropSource(backdrop), PaddingValues(top = topH, bottom = bottomH + 8.dp))
            CompositionLocalProvider(LocalBackdrop provides backdrop) {
                Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().onSizeChanged { topH = with(density) { it.height.toDp() } }) { topBar() }
                // pływający szklany pasek: szukanie i nowa rozmowa
                GlassBottomBar(
                    onSearch = { nav.go(Screen.Search) }, onCompose = { nav.go(Screen.NewChat) },
                    modifier = Modifier.align(Alignment.BottomCenter).onSizeChanged { bottomH = with(density) { it.height.toDp() } },
                )
            }
        }
    } else Scaffold(topBar = topBar, floatingActionButton = { HomeFab { nav.go(Screen.NewChat) } }) { pad ->
        list(Modifier.padding(pad).fillMaxSize(), PaddingValues(bottom = if (st.spec.id == "classic") 0.dp else if (st.spec.fab == FabStyle.NONE) 8.dp else 88.dp))
    }
    chatMenu?.let { c -> ChatMenuDialog(c, nav, onFolders = { chatMenu = null; foldersFor = c }) { chatMenu = null } }
    foldersFor?.let { c -> ChatFoldersDialog(c) { foldersFor = null } }
    if (manageFolders) FoldersManageDialog { manageFolders = false }
    if (newFolder) FolderEditDialog(null, emptySet(), onDismiss = { newFolder = false }) { id -> if (id != null) folderKey = id }
    editFolder?.let { f -> FolderEditDialog(f, f.chats, onDismiss = { editFolder = null }) { id -> if (id == null && folderKey == f.id) folderKey = pl.szept.core.ChatFolders.ALL } }
}

@Composable
private fun ArchiveEntry(archived: List<Chat>, onClick: () -> Unit) {
    val unread = archived.sumOf { it.unread }
    Row(
        Modifier.fillMaxWidth().styleCard().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Archive, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Text(tr("Zarchiwizowane ({0})", archived.size), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        if (unread > 0) Badge(containerColor = MaterialTheme.colorScheme.outline) { Text(unread.toString()) }
    }
}

/** Menu po przytrzymaniu rozmowy na liście. */
@Composable
fun ChatMenuDialog(c: Chat, nav: Nav, onFolders: (() -> Unit)? = null, onDismiss: () -> Unit) {
    val core = App.core
    var confirmDelete by remember { mutableStateOf(false) }
    var needPin by remember { mutableStateOf(false) }
    if (confirmDelete) {
        StyleAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr("Usunąć rozmowę „{0}” z telefonu?", c.name)) },
            text = { Text(tr("Wiadomości znikną tylko u Ciebie.")) },
            confirmButton = { TextButton(onClick = { core.deleteChat(c.id); onDismiss() }) { Text(tr("Usuń")) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Anuluj")) } },
        )
        return
    }
    if (needPin) {
        StyleAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr("Najpierw ustaw PIN ukrytych czatów")) },
            text = { Text(tr("Ukryte czaty znikają z listy. Pokażesz je, wpisując ten PIN w wyszukiwarce (lupa na górze) albo w „Prywatność i blokada”.")) },
            confirmButton = { TextButton(onClick = { onDismiss(); nav.go(Screen.Security) }) { Text(tr("Ustaw PIN")) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Anuluj")) } },
        )
        return
    }
    StyleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(c.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                @Composable
                fun item(t: String, color: Color = MaterialTheme.colorScheme.onSurface, f: () -> Unit) {
                    Text(t, Modifier.fillMaxWidth().clickable { f() }.padding(vertical = 11.dp), color = color, style = MaterialTheme.typography.bodyLarge)
                }
                item(if (c.pinned > 0) tr("📌 Odepnij") else tr("📌 Przypnij na górze")) { core.setChatPinned(c.id, c.pinned == 0L); onDismiss() }
                item(if (c.archived) tr("Przywróć z archiwum") else tr("Archiwizuj")) { core.setArchived(c.id, !c.archived); onDismiss() }
                item(if (c.muted) tr("Włącz powiadomienia") else tr("Wycisz")) { core.setMuted(c.id, !c.muted); onDismiss() }
                if (onFolders != null) item(tr("📁 Foldery…")) { onFolders() }
                if (c.unread > 0) item(tr("Oznacz jako przeczytane")) { core.markChatRead(c.id); onDismiss() }
                item(if (c.hidden) tr("Pokazuj normalnie (odkryj)") else tr("🔒 Ukryj czat")) {
                    if (!c.hidden && !core.hasHiddenPin) needPin = true else { core.setHidden(c.id, !c.hidden); onDismiss() }
                }
                HorizontalDivider()
                item(tr("Usuń rozmowę"), MaterialTheme.colorScheme.error) { confirmDelete = true }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Zamknij")) } },
    )
}

@Composable
private fun EmptyHome(nav: Nav) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("👋", fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(tr("Nie masz jeszcze rozmów"), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            tr("Pokaż znajomemu swój kod QR albo wyślij mu link. Gdy go zeskanuje, możecie pisać. ") +
                tr("Możesz też utworzyć grupę i rozesłać link zaproszenia — każdy w grupie może potem pisać do każdego."),
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { nav.go(Screen.MyCode) }, Modifier.fillMaxWidth()) { Text(tr("Pokaż mój kod")) }
        OutlinedButton(onClick = { nav.go(Screen.AddContact()) }, Modifier.fillMaxWidth()) { Text(tr("Dodaj kontakt / dołącz do grupy")) }
        OutlinedButton(onClick = { nav.go(Screen.NewGroup) }, Modifier.fillMaxWidth()) { Text(tr("Utwórz grupę")) }
        Spacer(Modifier.height(16.dp))
        Text(
            tr("Znajomi nie mają jeszcze Szepta? Wyślij im aplikację (Quick Share, Bluetooth, komunikator, e-mail)."),
            textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val ctx = LocalContext.current
        TextButton(onClick = { shareApp(ctx) }) { Text(tr("Wyślij aplikację znajomym")) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRow(c: Chat, onLong: () -> Unit = {}, modifier: Modifier = Modifier, pos: Int = 0, onClick: () -> Unit) {
    // awatar: zdjęcie profilowe kontaktu albo ikona grupy
    val image = if (c.isGroup) App.core.db.group(c.id.removePrefix("g:"))?.icon?.ifBlank { null }
    else c.peer?.let { App.core.db.contact(it)?.avatar?.ifBlank { null } }
    val st = LocalStyle.current
    val cs = MaterialTheme.colorScheme
    val ls = st.spec.listStyle
    val chromeKind = st.spec.chrome
    val src = remember { MutableInteractionSource() }
    val press = LocalAnim.current[Anim.PRESS]
    // iOS: niebieska kropka przy nieprzeczytanych, szewron przy godzinie; Messenger: godzina obok podglądu i kropka
    val iosList = chromeKind == Chrome.GLASS || chromeKind == Chrome.IOS6
    val messengerList = chromeKind == Chrome.MESSENGER || chromeKind == Chrome.FACEBOOK
    val inCard = ls == ListStyle.GROUPED || ls == ListStyle.SEGMENTED
    val rowMod = when (ls) {
        ListStyle.CARDS -> Modifier.pressScale(src, press).styleCard()
        ListStyle.GROUPED -> Modifier.groupedCard(pos).then(if (pos == 1 || pos == 2) Modifier.innerDivider(st.pal.line.copy(alpha = 0.45f), 78.dp) else Modifier)
        ListStyle.SEGMENTED -> Modifier.pressScale(src, press).groupedCard(pos, segmented = true)
        else -> Modifier
    }
    val avatarSize = when {
        messengerList -> 56.dp
        iosList || chromeKind == Chrome.TELEGRAM -> 52.dp
        else -> 50.dp
    }
    Column(modifier) {
    Row(
        Modifier.fillMaxWidth()
            .then(rowMod)
            .combinedClickable(
                interactionSource = src,
                // szklane karty: ugięcie i podświetlenie stylu zamiast fali
                indication = if ((ls == ListStyle.CARDS || ls == ListStyle.SEGMENTED) && chromeKind != Chrome.GLASS) ripple() else LocalIndication.current,
                onClick = onClick, onLongClick = onLong,
            )
            .padding(start = if (iosList) 4.dp else if (ls == ListStyle.CARDS || inCard) 12.dp else 16.dp, end = if (ls == ListStyle.CARDS || inCard) 12.dp else 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iosList) Box(Modifier.width(18.dp), contentAlignment = Alignment.Center) {
            if (c.unread > 0) Box(Modifier.pop(c.unread).size(10.dp).clip(CircleShape).background(if (c.muted) cs.outline else st.pal.primary).semantics { contentDescription = tr("Nieprzeczytane: {0}", c.unread) })
        }
        Box {
            Avatar(c.name, c.peer ?: c.id, avatarSize, c.isGroup, image)
            if (!c.isGroup) rememberSeen(c.peer)?.let { (s, _) -> PresenceDot(s, Modifier.align(Alignment.BottomEnd)) }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(c.name, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontWeight = if (c.unread > 0 || iosList) FontWeight.SemiBold.takeIf { c.unread == 0 } ?: FontWeight.Bold else FontWeight.Normal)
                if (!c.isGroup && App.core.isVerified(c.peer)) VerifiedBadge()
                if (c.muted) Icon(Icons.Default.NotificationsOff, tr("Wyciszony"), Modifier.padding(start = 4.dp).size(16.dp), tint = cs.onSurfaceVariant)
                if (c.hidden) Icon(Icons.Default.Lock, tr("Ukryty"), Modifier.padding(start = 4.dp).size(16.dp), tint = cs.onSurfaceVariant)
                if (c.pinned > 0) Icon(Icons.Default.PushPin, tr("Przypięty"), Modifier.padding(start = 4.dp).size(16.dp), tint = cs.primary)
                Spacer(Modifier.weight(1f))
                if (!messengerList) Text(formatListTime(c.lastTs), style = MaterialTheme.typography.labelSmall,
                    color = if (c.unread > 0 && !iosList) unreadColor() else cs.onSurfaceVariant)
                if (iosList) Icon(Icons.Default.ChevronRight, null, Modifier.size(16.dp), tint = cs.onSurfaceVariant.copy(alpha = 0.6f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (c.draft.isNotBlank()) Text(
                    tr("Szkic: ") + c.draft.replace('\n', ' '), Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium, color = cs.error,
                ) else Text(
                    (if (c.xmode != 0) "🔥 " else "") + c.lastText.ifEmpty { if (c.isGroup) tr("Grupa") else tr("Nowa rozmowa") } +
                        (if (messengerList) " · " + formatListTime(c.lastTs) else ""),
                    Modifier.weight(1f), maxLines = if (iosList) 2 else 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (messengerList && c.unread > 0) cs.onSurface else cs.onSurfaceVariant,
                    fontWeight = if (messengerList && c.unread > 0) FontWeight.SemiBold else null,
                )
                when {
                    c.unread <= 0 || iosList -> {}
                    messengerList -> Box(Modifier.padding(start = 8.dp).pop(c.unread).size(12.dp).clip(CircleShape).background(st.pal.primary).semantics { contentDescription = tr("Nieprzeczytane: {0}", c.unread) })
                    else -> Badge(
                        Modifier.pop(c.unread),
                        containerColor = if (c.muted) cs.outline else unreadColor(),
                        contentColor = if (c.muted) androidx.compose.material3.contentColorFor(cs.outline) else unreadOnColor(),
                    ) { Text(c.unread.toString()) }
                }
            }
        }
    }
    if (st.spec.dividers || (ls == ListStyle.SEPARATORS && pos != 3 && pos != 0)) HorizontalDivider(
        Modifier.padding(start = if (iosList) 86.dp else 78.dp), thickness = 0.5.dp, color = if (ls == ListStyle.SEPARATORS) st.pal.line.copy(alpha = 0.6f) else cs.outlineVariant,
    )
    }
}

/** Kolor licznika nieprzeczytanych (WhatsApp — jasnozielony). */
@Composable
private fun unreadColor(): Color = when (LocalStyle.current.spec.chrome) {
    Chrome.WHATSAPP -> Color(0xFF25D366)
    else -> MaterialTheme.colorScheme.primary
}

@Composable
private fun unreadOnColor(): Color = when (LocalStyle.current.spec.chrome) {
    Chrome.WHATSAPP -> if (LocalStyle.current.dark) Color(0xFF111B21) else Color.White
    else -> MaterialTheme.colorScheme.onPrimary
}

/** Zaślepka rozmowy w trakcie wczytywania (z połyskiem). */
@Composable
private fun LoadingRow() {
    val c = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    Row(Modifier.fillMaxWidth().styleCard().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(50.dp).clip(CircleShape).shimmer(c))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(0.5f).height(14.dp).clip(RoundedCornerShape(7.dp)).shimmer(c))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.8f).height(12.dp).clip(RoundedCornerShape(6.dp)).shimmer(c))
        }
    }
}

// ======================= nowa rozmowa =======================

@Composable
fun NewChatScreen(nav: Nav) {
    val people by rememberDb { App.core.knownPeople().filter { !it.blocked } }
    var query by remember { mutableStateOf("") }
    Scaffold(topBar = { BackBar(tr("Nowa rozmowa"), nav) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize()) {
            item { ActionRow(Icons.Default.Group, tr("Nowa grupa")) { nav.replace(Screen.NewGroup) } }
            item { ActionRow(Icons.Default.PersonAdd, tr("Dodaj kontakt"), tr("Skanuj kod QR lub wklej link")) { nav.replace(Screen.AddContact()) } }
            item { ActionRow(Icons.Default.Link, tr("Dołącz do grupy"), tr("Wklej link zaproszenia")) { nav.replace(Screen.AddContact()) } }
            item {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text(tr("Szukaj osoby")) }, singleLine = true)
            }
            val list = people?.filter { query.isBlank() || it.name.contains(query, true) } ?: emptyList()
            if (people?.isEmpty() == true) item {
                Text(tr("Nie znasz jeszcze nikogo. Dodaj kontakt albo dołącz do grupy — członkowie grup pojawią się tutaj."),
                    Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(list, key = { it.pk }) { p -> PersonRow(p) { nav.replace(Screen.Chat(App.core.openDm(p.pk))) } }
        }
    }
}

@Composable
fun PersonRow(p: Contact, trailing: @Composable () -> Unit = {}, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().cascadeIn(p.pk).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(p.display, p.pk, 42.dp, image = p.avatar.ifBlank { null })
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.name, style = MaterialTheme.typography.titleMedium)
                if (p.verified || pl.szept.core.Admin.isAdmin(p.pk)) VerifiedBadge()
            }
            Text(if (p.isContact) tr("Kontakt") else tr("Z grupy"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

/** Tworzenie grupy (gid == null) albo dodawanie członków do istniejącej. */
@Composable
fun PickPeopleScreen(nav: Nav, gid: String?) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val group by rememberDb(gid) { gid?.let { App.core.db.group(it) } }
    val people by rememberDb { App.core.knownPeople().filter { !it.blocked } }
    val selected = remember { mutableStateListOf<String>() }
    var name by remember { mutableStateOf("") }
    Scaffold(
        topBar = { BackBar(if (gid == null) tr("Nowa grupa") else tr("Dodaj członków"), nav) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    scope.launch {
                        if (gid == null) {
                            val chat = App.core.createGroup(name.ifBlank { tr("Grupa") }, selected.toList())
                            nav.replace(Screen.Chat(chat))
                        } else {
                            if (App.core.addMembers(gid, selected.toList())) nav.back() else toast(ctx, tr("Tylko administrator może dodawać"))
                        }
                    }
                },
                icon = { Icon(Icons.Default.Check, null) },
                text = { Text(if (gid == null) tr("Utwórz") else tr("Dodaj ({0})", selected.size)) },
            )
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize().imePadding()) {
            if (gid == null) item {
                OutlinedTextField(name, { name = it.take(60) }, Modifier.fillMaxWidth().padding(16.dp), label = { Text(tr("Nazwa grupy")) }, singleLine = true)
                Text(
                    tr("Wybierz osoby teraz albo później udostępnij link zaproszenia (Informacje o grupie → Link). Grupa nie ma limitu osób."),
                    Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val list = people?.filter { p -> group?.isMember(p.pk) != true } ?: emptyList()
            if (people != null && list.isEmpty()) item {
                Text(tr("Brak osób do wybrania. Dodaj kontakty kodem QR albo rozešlij link zaproszenia."), Modifier.padding(16.dp))
            }
            items(list, key = { it.pk }) { p ->
                PersonRow(p, trailing = { Checkbox(p.pk in selected, { on -> if (on) selected.add(p.pk) else selected.remove(p.pk) }) }) {
                    if (p.pk in selected) selected.remove(p.pk) else selected.add(p.pk)
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ======================= dodawanie kontaktu / dołączanie =======================

@Composable
fun AddContactScreen(nav: Nav, prefill: String?) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf(prefill ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    fun submit(text: String) {
        when (val p = Links.parse(text)) {
            is Links.Parsed.ContactCode -> {
                if (p.pk == App.core.myPub) { error = tr("To Twój własny kod 🙂"); return }
                App.core.addContact(p.pk, p.name)?.let { nav.replace(Screen.Chat(it)) }
                toast(ctx, tr("Dodano kontakt {0}", p.name))
            }
            is Links.Parsed.GroupInvite -> scope.launch { nav.replace(Screen.Chat(App.core.joinGroup(p))) }
            is Links.Parsed.Relays -> {
                val cur = App.core.configuredRelays()
                val added = p.urls.filter { it !in cur }
                App.core.setRelays((cur + added).distinct())
                toast(ctx, if (added.isEmpty()) tr("Masz już te przekaźniki") else tr("Dodano przekaźniki: {0}", added.size))
                nav.back()
            }
            is Links.Parsed.Lan -> {
                App.core.setLanEnabled(true)
                if (!App.core.lan.joinNetwork(p.ssid, p.pass, p.host, p.port))
                    toast(ctx, tr("Połącz się ręcznie z siecią Wi-Fi „{0}” (hasło: {1}) — Szept sam znajdzie przekaźnik", p.ssid, p.pass))
                nav.replace(Screen.Lan)
            }
            null -> error = "Nie rozpoznano kodu. Wklej link zaczynający się od szept://"
        }
    }
    val scan = rememberQrScanner { code = it; submit(it) }
    val parsed = remember(code) { Links.parse(code) }
    Scaffold(topBar = { BackBar(tr("Dodaj kontakt / grupę"), nav) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Button(onClick = scan, Modifier.fillMaxWidth().height(56.dp)) {
                Icon(Icons.Default.QrCodeScanner, null); Spacer(Modifier.width(8.dp)); Text(tr("Skanuj kod QR"))
            }
            Spacer(Modifier.height(20.dp))
            Text(tr("…albo wklej kod / link otrzymany od znajomego:"), style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                code, { code = it; error = null }, Modifier.fillMaxWidth(), placeholder = { Text("szept://…") }, minLines = 2,
                trailingIcon = {
                    IconButton(onClick = {
                        val clip = ctx.getSystemService(android.content.ClipboardManager::class.java).primaryClip
                        val t = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString()
                        if (t.isNullOrBlank()) toast(ctx, tr("Schowek jest pusty")) else { code = t.trim(); error = null }
                    }) { Icon(Icons.Default.ContentPaste, tr("Wklej")) }
                },
            )
            when (parsed) {
                is Links.Parsed.ContactCode -> Text(tr("Kontakt: {0}", parsed.name.ifBlank { parsed.pk.take(12) }), Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.primary)
                is Links.Parsed.GroupInvite -> Text(tr("Zaproszenie do grupy „{0}”", parsed.name), Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.primary)
                is Links.Parsed.Relays -> Text(tr("Przekaźniki: ") + parsed.urls.joinToString { it.removePrefix("wss://") }, Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.primary)
                is Links.Parsed.Lan -> Text(tr("Sieć bez internetu: „{0}”", parsed.ssid), Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.primary)
                null -> {}
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp)) }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { submit(code) }, Modifier.fillMaxWidth(), enabled = code.isNotBlank()) {
                Text(
                    when (parsed) {
                        is Links.Parsed.GroupInvite -> tr("Dołącz do grupy")
                        is Links.Parsed.Relays -> tr("Dodaj przekaźniki")
                        is Links.Parsed.Lan -> tr("Dołącz do sieci")
                        else -> tr("Dodaj kontakt")
                    },
                )
            }
            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text(tr("Twój kod"), style = MaterialTheme.typography.titleMedium)
            Text(tr("Znajomy może zeskanować Twój kod lub otworzyć link — wtedy oboje będziecie mieli się w kontaktach."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { nav.replace(Screen.MyCode) }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCode, null); Spacer(Modifier.width(8.dp)); Text(tr("Pokaż mój kod QR"))
            }
        }
    }
}

@Composable
fun MyCodeScreen(nav: Nav) {
    val ctx = LocalContext.current
    val link = App.core.myCode()
    val scan = rememberQrScanner { code -> nav.replace(Screen.AddContact(code)) }
    Scaffold(topBar = { BackBar(tr("Mój kod"), nav) }) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Avatar(App.core.myName, App.core.myPub, 64.dp)
            Spacer(Modifier.height(8.dp))
            Text(App.core.myName, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            QrImage(link, 280.dp)
            Spacer(Modifier.height(16.dp))
            Text(tr("Pokaż ten kod znajomemu do zeskanowania (Szept → Dodaj kontakt → Skanuj) albo wyślij mu link dowolnym komunikatorem/SMS-em."),
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { shareText(ctx, tr("Dodaj mnie w Szept: {0}", link)) }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Share, null); Spacer(Modifier.width(8.dp)); Text(tr("Wyślij link"))
            }
            OutlinedButton(onClick = { copyText(ctx, link) }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ContentCopy, null); Spacer(Modifier.width(8.dp)); Text(tr("Kopiuj link"))
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text(tr("Masz kod znajomego?"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = scan, Modifier.fillMaxWidth().height(56.dp)) {
                Icon(Icons.Default.QrCodeScanner, null); Spacer(Modifier.width(8.dp)); Text(tr("Skanuj kod QR"))
            }
        }
    }
}
