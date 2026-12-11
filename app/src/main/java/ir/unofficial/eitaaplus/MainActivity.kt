package ir.unofficial.eitaaplus

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class EitaaPage { Chats, Digest, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialSnapshot = NativeBridge.initCore(filesDir.absolutePath)

        setContent {
            var snapshot by remember { mutableStateOf(initialSnapshot) }

            LaunchedEffect(snapshot.privacy.screenShield) {
                if (snapshot.privacy.screenShield) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val palette = ThemeEngine.paletteFor(snapshot.prefs.themeSkin, snapshot.prefs.accentHex)
            val colorScheme = if (palette.isLight) {
                lightColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            } else {
                darkColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = scaledTypography(snapshot.prefs.fontScale),
                ) {
                    EitaaPlusRoot(snapshot = snapshot, palette = palette, onUpdate = { snapshot = it })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EitaaPlusRoot(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    var unlocked by remember { mutableStateOf(!snapshot.prefs.hasPin) }
    var activePage by remember { mutableStateOf(EitaaPage.Chats) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("all") }
    var showArchived by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var bossDecoy by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var chatContextTarget by remember { mutableStateOf<ChatDialog?>(null) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun triggerSyncDialogs(quiet: Boolean = false) {
        if (syncing || snapshot.auth.mode != "user") return
        syncing = true
        scope.launch {
            val updated = withContext(Dispatchers.IO) { NativeBridge.syncDialogs() }
            syncing = false
            onUpdate(updated)
            if (!quiet && !updated.auth.errorMessage.isNullOrBlank()) toast(updated.auth.errorMessage)
        }
    }

    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode) {
        if (snapshot.signedIn && snapshot.auth.mode == "user" && snapshot.dialogs.isEmpty()) triggerSyncDialogs()
    }

    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode, snapshot.prefs.autoSyncSecs) {
        val interval = snapshot.prefs.autoSyncSecs
        if (snapshot.signedIn && snapshot.auth.mode == "user" && interval > 0) {
            while (true) {
                delay(interval * 1000L)
                triggerSyncDialogs(quiet = true)
            }
        }
    }

    LaunchedEffect(activeChatId, snapshot.auth.mode) {
        val cid = activeChatId
        if (cid != null && snapshot.auth.mode == "user" && cid != "saved") {
            val updated = withContext(Dispatchers.IO) { NativeBridge.loadHistory(cid) }
            onUpdate(updated)
        }
    }

    BackHandler(enabled = drawerState.isOpen || activeChatId != null || bossDecoy || activePage != EitaaPage.Chats) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            bossDecoy -> bossDecoy = false
            activeChatId != null -> activeChatId = null
            activePage != EitaaPage.Chats -> activePage = EitaaPage.Chats
        }
    }

    if (bossDecoy) {
        BossDecoyOverlay { bossDecoy = false }
        return
    }
    if (!snapshot.signedIn) {
        SignInScreen(snapshot = snapshot, palette = palette, onUpdate = onUpdate)
        return
    }
    if (snapshot.prefs.hasPin && !unlocked) {
        AppLockScreen(palette = palette, brandLabel = "ایتا پلاس", onUnlockSuccess = { unlocked = true })
        return
    }

    val fast = snapshot.prefs.fastMotion
    val animDuration = if (fast) 150 else 250

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = activeChatId == null,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = palette.surface, drawerContentColor = palette.textPrimary) {
                // Eitaa Classic Drawer Header with quick Light/Dark toggle
                Column(
                    modifier = Modifier.fillMaxWidth().background(palette.accentSoft).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        BrandEmblem(iconStyle = snapshot.prefs.appIcon, palette = palette, size = 46.dp)
                        IconButton(onClick = {
                            val nextSkin = if (palette.isLight) "eitaa_warm_dark" else "eitaa_sand_light"
                            onUpdate(NativeBridge.setPrefExt("theme_skin", nextSkin))
                        }) {
                            Icon(if (palette.isLight) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, contentDescription = "تغییر تم", tint = palette.accent)
                        }
                    }
                    Text(snapshot.displayName.ifBlank { "کاربر ایتا پلاس" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(
                        if (snapshot.privacy.hidePhone) "شماره مخفی" else snapshot.phone.ifBlank { "حالت پیش‌نمایش آفلاین" },
                        fontSize = 12.sp,
                        color = palette.textMuted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null) },
                    label = { Text("همه گفتگوها") },
                    selected = activePage == EitaaPage.Chats,
                    onClick = { activePage = EitaaPage.Chats; scope.launch { drawerState.close() } },
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                    label = { Text("خبرخوان کانال‌ها") },
                    selected = activePage == EitaaPage.Digest,
                    onClick = { activePage = EitaaPage.Digest; scope.launch { drawerState.close() } },
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                    label = { Text("پیام‌های ذخیره‌شده") },
                    selected = false,
                    onClick = { showSavedSheet = true; scope.launch { drawerState.close() } },
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text("تنظیمات کامل") },
                    selected = activePage == EitaaPage.Settings,
                    onClick = { activePage = EitaaPage.Settings; scope.launch { drawerState.close() } },
                )
                if (snapshot.prefs.hasPin) {
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        label = { Text("قفل فوری برنامه") },
                        selected = false,
                        onClick = { scope.launch { drawerState.close() }; unlocked = false },
                    )
                }
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize().background(palette.bg)) {
            LivingCanvasBackground(wallpaper = snapshot.prefs.wallpaper, palette = palette)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 720.dp
                if (isWide) {
                    val currentChatId = activeChatId ?: snapshot.dialogs.firstOrNull()?.id
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.width(340.dp).fillMaxSize().border(0.5.dp, palette.border)) {
                            when (activePage) {
                                EitaaPage.Chats -> EitaaChatListScreen(
                                    snapshot, palette, searchQuery, selectedFolder, showArchived, currentChatId, syncing,
                                    { searchQuery = it }, { selectedFolder = it }, { showArchived = !showArchived },
                                    { scope.launch { drawerState.open() } }, { activeChatId = it }, { chatContextTarget = it },
                                    { d, act ->
                                        val f = when (act) { "archive" -> "archived"; "pin" -> "pinned"; "mute" -> "muted"; "unread" -> "marked_unread"; else -> act }
                                        onUpdate(NativeBridge.chatToggle(d.id, f))
                                    },
                                    { showSavedSheet = true }, { triggerSyncDialogs() }, { activePage = EitaaPage.Digest }, { activePage = EitaaPage.Settings },
                                )
                                EitaaPage.Digest -> EitaaDigestReaderScreen(snapshot, palette, true, { activePage = EitaaPage.Chats }, { activeChatId = it; activePage = EitaaPage.Chats }, onUpdate)
                                EitaaPage.Settings -> SettingsScreen(
                                    snapshot, palette, "ایتا پلاس", true, { activePage = EitaaPage.Chats },
                                    onUpdate, { triggerSyncDialogs() }, { unlocked = false }, { bossDecoy = true },
                                    { onUpdate(NativeBridge.authLogout()); activeChatId = null }, toast,
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            val dialog = snapshot.dialogs.find { it.id == currentChatId }
                            if (dialog != null) {
                                CleanConversationScreen(
                                    dialog, snapshot, palette, false, { activeChatId = null }, onUpdate,
                                    { txt, rep, silent, sched ->
                                        scope.launch { onUpdate(withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched) }) }
                                    },
                                    { v -> onUpdate(NativeBridge.startMeet(dialog.id, v)) },
                                    { activePage = EitaaPage.Settings }, toast,
                                )
                            }
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = activeChatId,
                        transitionSpec = {
                            if (targetState != null) {
                                (slideInHorizontally(tween(animDuration)) { -it / 4 } + fadeIn(tween(animDuration))) togetherWith
                                    (slideOutHorizontally(tween(animDuration)) { it / 6 } + fadeOut(tween(animDuration)))
                            } else {
                                (slideInHorizontally(tween(animDuration)) { it / 6 } + fadeIn(tween(animDuration))) togetherWith
                                    (slideOutHorizontally(tween(animDuration)) { -it / 4 } + fadeOut(tween(animDuration)))
                            }
                        },
                        label = "eitaa-nav",
                    ) { chatId ->
                        if (chatId != null) {
                            val dialog = snapshot.dialogs.find { it.id == chatId }
                            if (dialog != null) {
                                CleanConversationScreen(
                                    dialog, snapshot, palette, true, { activeChatId = null }, onUpdate,
                                    { txt, rep, silent, sched ->
                                        scope.launch { onUpdate(withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched) }) }
                                    },
                                    { v -> onUpdate(NativeBridge.startMeet(dialog.id, v)) },
                                    { activeChatId = null; activePage = EitaaPage.Settings }, toast,
                                )
                            }
                        } else {
                            Scaffold(
                                containerColor = Color.Transparent,
                                bottomBar = {
                                    if (snapshot.prefs.bottomNavEnabled) {
                                        NavigationBar(containerColor = palette.surface, tonalElevation = 0.dp) {
                                            val cols = NavigationBarItemDefaults.colors(
                                                selectedIconColor = palette.accent, selectedTextColor = palette.accent, indicatorColor = palette.accentSoft,
                                            )
                                            NavigationBarItem(selected = activePage == EitaaPage.Chats, onClick = { activePage = EitaaPage.Chats }, icon = { Icon(Icons.Rounded.ChatBubbleOutline, null) }, label = { Text("گفتگوها") }, colors = cols)
                                            NavigationBarItem(selected = activePage == EitaaPage.Digest, onClick = { activePage = EitaaPage.Digest }, icon = { Icon(Icons.Rounded.MenuBook, null) }, label = { Text("خبرخوان") }, colors = cols)
                                            NavigationBarItem(selected = activePage == EitaaPage.Settings, onClick = { activePage = EitaaPage.Settings }, icon = { Icon(Icons.Rounded.Settings, null) }, label = { Text("تنظیمات") }, colors = cols)
                                        }
                                    }
                                },
                            ) { inner ->
                                Box(modifier = Modifier.fillMaxSize().padding(bottom = inner.calculateBottomPadding())) {
                                    when (activePage) {
                                        EitaaPage.Chats -> EitaaChatListScreen(
                                            snapshot, palette, searchQuery, selectedFolder, showArchived, null, syncing,
                                            { searchQuery = it }, { selectedFolder = it }, { showArchived = !showArchived },
                                            { scope.launch { drawerState.open() } }, { activeChatId = it }, { chatContextTarget = it },
                                            { d, act ->
                                                val f = when (act) { "archive" -> "archived"; "pin" -> "pinned"; "mute" -> "muted"; "unread" -> "marked_unread"; else -> act }
                                                onUpdate(NativeBridge.chatToggle(d.id, f))
                                            },
                                            { showSavedSheet = true }, { triggerSyncDialogs() }, { activePage = EitaaPage.Digest }, { activePage = EitaaPage.Settings },
                                        )
                                        EitaaPage.Digest -> EitaaDigestReaderScreen(snapshot, palette, !snapshot.prefs.bottomNavEnabled, { activePage = EitaaPage.Chats }, { activeChatId = it }, onUpdate)
                                        EitaaPage.Settings -> SettingsScreen(
                                            snapshot, palette, "ایتا پلاس", !snapshot.prefs.bottomNavEnabled, { activePage = EitaaPage.Chats },
                                            onUpdate, { triggerSyncDialogs() }, { unlocked = false }, { bossDecoy = true },
                                            { onUpdate(NativeBridge.authLogout()); activeChatId = null }, toast,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingMeetBubbleOverlay(
                meet = snapshot.activeMeet, palette = palette, fastMotion = fast,
                onToggleMute = { onUpdate(NativeBridge.meetAction("mute")) },
                onToggleVideo = { onUpdate(NativeBridge.meetAction("video")) },
                onEndMeet = { onUpdate(NativeBridge.meetAction("end")); toast("تماس پایان یافت") },
                onToast = toast,
            )

            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 84.dp))
        }
    }

    if (chatContextTarget != null) {
        val dlg = chatContextTarget!!
        ModalBottomSheet(onDismissRequest = { chatContextTarget = null }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(dlg.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                listOf(
                    Triple(Icons.Rounded.PushPin, if (dlg.pinned) "حذف سنجاق" else "سنجاق", "pinned"),
                    Triple(Icons.Rounded.NotificationsOff, if (dlg.muted) "فعال‌سازی اعلان" else "بی‌صدا", "muted"),
                    Triple(Icons.Rounded.Star, if (dlg.favorite) "حذف علاقه‌مندی" else "علاقه‌مندی", "favorite"),
                    Triple(Icons.Rounded.MarkChatUnread, "علامت خوانده‌نشده", "marked_unread"),
                    Triple(Icons.Rounded.Archive, if (dlg.archived) "خروج از بایگانی" else "بایگانی", "archived"),
                ).forEach { (ic, lbl, field) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated)
                            .clickable { onUpdate(NativeBridge.chatToggle(dlg.id, field)); chatContextTarget = null }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(ic, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                        Text(lbl, fontSize = 13.5.sp, color = palette.textPrimary)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showSavedSheet) {
        SavedMessagesSheet(
            snapshot, palette, { showSavedSheet = false },
            { onUpdate(NativeBridge.saveNote(it)); toast("ذخیره شد ★") },
            { activeChatId = it; showSavedSheet = false },
            { cid, mid -> onUpdate(NativeBridge.toggleBookmark(cid, mid)) },
        )
    }
}

@Composable
private fun EitaaChatListScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    searchQuery: String,
    selectedFolder: String,
    showArchived: Boolean,
    selectedChatId: String?,
    syncing: Boolean,
    onSearchChange: (String) -> Unit,
    onFolderChange: (String) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenChat: (String) -> Unit,
    onLongPressChat: (ChatDialog) -> Unit,
    onSwipeChat: (ChatDialog, String) -> Unit,
    onOpenSaved: () -> Unit,
    onSyncDialogs: () -> Unit,
    onOpenDigest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val activeFolders = remember(snapshot.folders) { snapshot.folders.filter { it.enabled } }
    val archivedCount = remember(snapshot.dialogs) { snapshot.dialogs.count { it.archived } }
    val activeFolderObj = activeFolders.find { it.id == selectedFolder }

    val filtered = remember(snapshot.dialogs, searchQuery, selectedFolder, showArchived, activeFolderObj) {
        snapshot.dialogs.filter { d ->
            val archiveOk = if (showArchived) d.archived else !d.archived
            val folderOk = if (activeFolderObj == null || activeFolderObj.id == "all") true else {
                (!activeFolderObj.unreadOnly || d.unread > 0 || d.markedUnread) &&
                    (!activeFolderObj.favoritesOnly || d.favorite) &&
                    (activeFolderObj.categories.isEmpty() || d.category in activeFolderObj.categories)
            }
            val qOk = searchQuery.isBlank() || d.title.contains(searchQuery, true) || d.lastMessage.contains(searchQuery, true)
            archiveOk && folderOk && qOk
        }.sortedByDescending { it.pinned }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // Classic Telegram/Eitaa Header with Hamburger Drawer Menu
            Row(
                modifier = Modifier.fillMaxWidth().background(palette.surface).padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Rounded.Menu, contentDescription = "منو", tint = palette.textPrimary)
                    }
                    Column {
                        Text("ایتا پلاس", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        if (syncing) Text("در حال همگام‌سازی...", fontSize = 10.5.sp, color = palette.accent)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenDigest) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = "خبرخوان", tint = palette.accent)
                    }
                    if (snapshot.auth.mode == "user") {
                        IconButton(onClick = onSyncDialogs) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی", tint = palette.accent)
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Shield, contentDescription = "تنظیمات و امنیت", tint = palette.textPrimary)
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().background(palette.surface).padding(horizontal = 14.dp, vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) Text("جستجو در ایتا پلاس...", color = palette.textMuted, fontSize = 13.sp)
                        BasicTextField(
                            value = searchQuery, onValueChange = onSearchChange, singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                            cursorBrush = SolidColor(palette.accent), modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp).clickable { onSearchChange("") })
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(palette.surface).horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                activeFolders.forEach { fld ->
                    val active = selectedFolder == fld.id
                    Surface(
                        color = if (active) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { onFolderChange(fld.id) },
                    ) {
                        Text(fld.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)

            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 84.dp)) {
                if (archivedCount > 0 || showArchived) {
                    item(key = "archive-bar") {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleArchived).padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Archive, contentDescription = null, tint = palette.accent)
                            Text(if (showArchived) "بازگشت به گفتگوها" else "بایگانی ($archivedCount)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    }
                }
                itemsIndexed(filtered, key = { _, d -> d.id }) { idx, dialog ->
                    CleanDialogRow(
                        dialog, palette, snapshot.prefs, snapshot.privacy.streamerMode,
                        dialog.id == selectedChatId, idx < filtered.lastIndex,
                        { onOpenChat(dialog.id) }, { onLongPressChat(dialog) }, { act -> onSwipeChat(dialog, act) },
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onOpenSaved,
            containerColor = palette.accent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(16.dp),
        ) { Icon(Icons.Rounded.Edit, contentDescription = "یادداشت") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedMessagesSheet(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onRemoveBookmark: (String, String) -> Unit,
) {
    var noteDraft by remember { mutableStateOf("") }
    val savedItems = remember(snapshot.dialogs) {
        snapshot.dialogs.flatMap { d -> d.messages.filter { it.bookmarked }.map { m -> d to m } }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("پیام‌های ذخیره‌شده", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).padding(horizontal = 12.dp, vertical = 10.dp)) {
                    if (noteDraft.isEmpty()) Text("یادداشت جدید...", color = palette.textMuted, fontSize = 13.sp)
                    BasicTextField(value = noteDraft, onValueChange = { noteDraft = it }, textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily), cursorBrush = SolidColor(palette.accent), modifier = Modifier.fillMaxWidth())
                }
                Surface(color = palette.accent, shape = RoundedCornerShape(12.dp), modifier = Modifier.clickable {
                    if (noteDraft.isNotBlank()) { onSaveNote(noteDraft); noteDraft = "" }
                }) { Text("ذخیره ★", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) }
            }
            LazyColumn(modifier = Modifier.fillMaxWidth().height(250.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(savedItems, key = { _, p -> "${p.first.id}-${p.second.id}" }) { _, (dlg, msg) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).clickable { onOpenChat(dlg.id) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${dlg.title} • ${msg.time}", fontSize = 11.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
                            Text(msg.text, fontSize = 13.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onRemoveBookmark(dlg.id, msg.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun BossDecoyOverlay(onUnlock: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F172A)) {
        Column(modifier = Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(12.dp))
            Text("یادداشت‌های روزانه", color = Color(0xFFE2E8F0), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onUnlock, shape = RoundedCornerShape(12.dp)) { Text("بازگشت", color = Color(0xFF38BDF8)) }
        }
    }
}
