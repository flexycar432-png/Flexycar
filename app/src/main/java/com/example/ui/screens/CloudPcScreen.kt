package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

/**
 * Authentic Windows 11-inspired Cloud PC desktop workspace (zero neon styling):
 * - Real multi-color PC icons (Chrome, Edge, YouTube, MS Store, This PC, Recycle Bin, Paint, Terminal, Settings)
 * - In-app embedded WebView for Chrome, Edge, YouTube & Microsoft 365 (stays INSIDE Cloud PC!)
 * - Working persistent Desktop files/folders, Recycle Bin, Right-click/long-press context menu
 * - A-to-Z Windows 11 Settings (System, Devices, Network, Personalization, Apps, Accounts, Time, Gaming, Update)
 * - Light/Dark Fluent Mica theme & working window Maximize / Restore / Close buttons
 * - Single custom cursor hiding Android's default white pointer when a mouse connects
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CloudPcScreen(
    allGames: List<GameEntity>,
    prefs: UserPreferences,
    hostStatus: HostStatusState,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onOpenGameDetails: (GameEntity) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onSaveCloudHost: (url: String, name: String, uuid: String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val isLiveHost = hostStatus is HostStatusState.Online && !prefs.demoModeEnabled

    val hiddenAndroidPointer = remember(context) {
        android.view.PointerIcon.getSystemIcon(context, android.view.PointerIcon.TYPE_NULL)
    }
    val hiddenComposePointer = remember(hiddenAndroidPointer) { PointerIcon(hiddenAndroidPointer) }
    val defaultPointerIcon = remember(context) {
        PointerIcon(android.view.PointerIcon.getSystemIcon(context, android.view.PointerIcon.TYPE_ARROW))
    }

    DisposableEffect(context) {
        val activity = context.findPcActivity()
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity?.requestedOrientation = prev }
    }

    val pcPrefs = remember(context) { CloudPcStorage.prefs(context) }

    var themeMode by remember { mutableStateOf(CloudPcStorage.loadThemeMode(pcPrefs)) }
    var cursorStyle by remember { mutableStateOf(CloudPcStorage.loadCursorStyle(pcPrefs)) }
    var showDesktopIcons by remember { mutableStateOf(CloudPcStorage.loadShowDesktopIcons(pcPrefs)) }
    var wallpaperIndex by remember { mutableIntStateOf(CloudPcStorage.loadWallpaperIndex(pcPrefs)) }
    val palette = remember(themeMode) { winPalette(themeMode == PcThemeMode.DARK) }

    var activeWindow by remember { mutableStateOf<DesktopWindow?>(null) }
    var windowMaximized by remember { mutableStateOf(false) }
    var browserTargetUrl by remember { mutableStateOf("https://www.google.com/") }
    var startMenuOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showHostDialog by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf(formatPcTime()) }
    var dateStr by remember { mutableStateOf(formatPcDate()) }
    var desktopRefreshing by remember { mutableStateOf(false) }
    var rootSize by remember { mutableStateOf(IntSize(1920, 1080)) }

    var userItems by remember { mutableStateOf(CloudPcStorage.loadUserItems(pcPrefs)) }
    var activeNoteId by remember { mutableStateOf(userItems.firstOrNull { it.type == UserItemType.TEXT_FILE && !it.inRecycleBin }?.id) }

    var contextMenuPos by remember { mutableStateOf<Offset?>(null) }
    var selectedItemForMenu by remember { mutableStateOf<DesktopUserItem?>(null) }
    var createDialogType by remember { mutableStateOf<UserItemType?>(null) }
    var createNameDraft by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<DesktopUserItem?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    var rdpHost by remember { mutableStateOf(CloudPcStorage.loadRdpHost(pcPrefs)) }
    var rdpPort by remember { mutableStateOf(CloudPcStorage.loadRdpPort(pcPrefs)) }
    var rdpUser by remember { mutableStateOf(CloudPcStorage.loadRdpUser(pcPrefs)) }
    var rdpStatusMsg by remember { mutableStateOf<String?>(null) }
    var rdpTesting by remember { mutableStateOf(false) }
    var rdpOnline by remember { mutableStateOf(false) }

    var cursorEnabled by remember { mutableStateOf(true) }
    var cursorPos by remember { mutableStateOf(Offset(420f, 220f)) }

    DisposableEffect(view, cursorEnabled, hiddenAndroidPointer) {
        val prevIcon = view.pointerIcon
        if (cursorEnabled) view.pointerIcon = hiddenAndroidPointer
        onDispose { view.pointerIcon = prevIcon }
    }

    LaunchedEffect(Unit) {
        while (true) {
            clock = formatPcTime()
            dateStr = formatPcDate()
            delay(15_000)
        }
    }

    fun persistItems(next: List<DesktopUserItem>) {
        userItems = next
        CloudPcStorage.saveUserItems(pcPrefs, next)
    }

    fun triggerRefresh() {
        contextMenuPos = null
        selectedItemForMenu = null
        desktopRefreshing = true
        scope.launch {
            delay(200)
            desktopRefreshing = false
        }
    }

    fun openInAppBrowser(url: String, window: DesktopWindow = DesktopWindow.CHROME) {
        browserTargetUrl = url
        activeWindow = window
        startMenuOpen = false
        searchOpen = false
        contextMenuPos = null
    }

    fun openWindow(win: DesktopWindow) {
        when (win) {
            DesktopWindow.CHROME -> browserTargetUrl = "https://www.google.com/"
            DesktopWindow.EDGE -> browserTargetUrl = "https://www.office.com/"
            DesktopWindow.YOUTUBE -> browserTargetUrl = "https://m.youtube.com/"
            else -> Unit
        }
        activeWindow = win
        startMenuOpen = false
        searchOpen = false
        contextMenuPos = null
        selectedItemForMenu = null
    }

    fun moveToRecycleBin(item: DesktopUserItem) {
        persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = true) else it })
        selectedItemForMenu = null
    }

    fun openUserItem(item: DesktopUserItem) {
        if (item.type == UserItemType.TEXT_FILE) {
            activeNoteId = item.id
            activeWindow = DesktopWindow.NOTEPAD
        } else {
            activeWindow = DesktopWindow.THIS_PC
        }
        startMenuOpen = false
        searchOpen = false
        contextMenuPos = null
    }

    fun probeRdpPort() {
        val h = rdpHost.trim()
        val p = rdpPort.toIntOrNull() ?: 3389
        if (h.isEmpty()) {
            rdpStatusMsg = "Enter a Windows PC IP / hostname first."
            rdpOnline = false
            return
        }
        rdpTesting = true
        rdpStatusMsg = "Testing TCP $h:$p ..."
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val t0 = System.nanoTime()
                    Socket().use { s -> s.connect(InetSocketAddress(h, p), 3500) }
                    ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)
                }
            }
            rdpTesting = false
            result.onSuccess { ms ->
                rdpOnline = true
                rdpStatusMsg = "RDP port $p reachable! (${ms}ms RTT)"
            }.onFailure { err ->
                rdpOnline = false
                rdpStatusMsg = "Offline / unreachable: ${err.localizedMessage ?: "connection timed out"}"
            }
        }
    }

    fun launchRealRdp() {
        val h = rdpHost.trim()
        val p = rdpPort.toIntOrNull() ?: 3389
        CloudPcStorage.saveRdp(pcPrefs, h, p.toString(), rdpUser)
        val res = LaunchBridge.launchRdpConnection(context, h, p, rdpUser)
        when (res) {
            is LaunchBridge.LaunchResult.Launched -> rdpStatusMsg = res.message
            is LaunchBridge.LaunchResult.MissingApp -> {
                rdpStatusMsg = "Opening Play Store for ${res.appName}..."
                LaunchBridge.openPlayStore(context, res.packageName)
            }
            is LaunchBridge.LaunchResult.Error -> rdpStatusMsg = res.message
        }
    }

    BackHandler {
        when {
            contextMenuPos != null -> contextMenuPos = null
            selectedItemForMenu != null -> selectedItemForMenu = null
            searchOpen -> searchOpen = false
            startMenuOpen -> startMenuOpen = false
            activeWindow != null -> activeWindow = null
            else -> onExit()
        }
    }

    if (showHostDialog) {
        CloudHostSetupDialog(
            initialUrl = prefs.cloudHostUrl,
            initialName = prefs.cloudHostName,
            initialUuid = prefs.cloudHostUuid,
            onDismiss = { showHostDialog = false },
            onSaveAndCheck = onSaveCloudHost
        )
    }

    createDialogType?.let { type ->
        AlertDialog(
            onDismissRequest = { createDialogType = null },
            containerColor = palette.card,
            title = { Text(if (type == UserItemType.FOLDER) "New Folder" else "New Text Document", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = createNameDraft,
                    onValueChange = { createNameDraft = it },
                    label = { Text("Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = createNameDraft.trim().ifEmpty { if (type == UserItemType.FOLDER) "New Folder" else "New File.txt" }
                        val finalName = if (type == UserItemType.TEXT_FILE && !raw.endsWith(".txt", true)) "$raw.txt" else raw
                        val created = DesktopUserItem(name = finalName, type = type, content = "")
                        persistItems(userItems + created)
                        createDialogType = null
                        createNameDraft = ""
                        if (type == UserItemType.TEXT_FILE) {
                            activeNoteId = created.id
                            activeWindow = DesktopWindow.NOTEPAD
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Create", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { createDialogType = null }) { Text("Cancel") } }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = palette.card,
            title = { Text("Rename", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("New name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = renameDraft.trim()
                        if (t.isNotEmpty()) persistItems(userItems.map { if (it.id == target.id) it.copy(name = t) else it })
                        renameTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }

    val recycleCount = remember(userItems) { userItems.count { it.inRecycleBin } }
    val desktopUserItems = remember(userItems) { userItems.filter { !it.inRecycleBin } }
    val currentWallpaper = pcWallpaperOptions[wallpaperIndex]

    val systemIcons = remember(recycleCount) {
        listOf(
            DesktopSystemIcon("pc_this_pc", "This PC", DesktopWindow.THIS_PC) { openWindow(DesktopWindow.THIS_PC) },
            DesktopSystemIcon("pc_recycle_bin", "Recycle Bin", DesktopWindow.RECYCLE_BIN, recycleCount) { openWindow(DesktopWindow.RECYCLE_BIN) },
            DesktopSystemIcon("pc_chrome", "Chrome", DesktopWindow.CHROME) { openWindow(DesktopWindow.CHROME) },
            DesktopSystemIcon("pc_edge", "Edge", DesktopWindow.EDGE) { openWindow(DesktopWindow.EDGE) },
            DesktopSystemIcon("pc_youtube", "YouTube", DesktopWindow.YOUTUBE) { openWindow(DesktopWindow.YOUTUBE) },
            DesktopSystemIcon("pc_ms_store", "Store", DesktopWindow.STORE) { openWindow(DesktopWindow.STORE) },
            DesktopSystemIcon("pc_explorer", "Games", DesktopWindow.MY_GAMES) { openWindow(DesktopWindow.MY_GAMES) },
            DesktopSystemIcon("pc_notepad", "Notepad", DesktopWindow.NOTEPAD) { openWindow(DesktopWindow.NOTEPAD) },
            DesktopSystemIcon("pc_paint", "Paint", DesktopWindow.PAINT) { openWindow(DesktopWindow.PAINT) },
            DesktopSystemIcon("pc_calc", "Calculator", DesktopWindow.CALCULATOR) { openWindow(DesktopWindow.CALCULATOR) },
            DesktopSystemIcon("pc_terminal", "Terminal", DesktopWindow.TERMINAL) { openWindow(DesktopWindow.TERMINAL) },
            DesktopSystemIcon("pc_steam", "Steam", null) { openInAppBrowser("https://store.steampowered.com/", DesktopWindow.CHROME) },
            DesktopSystemIcon("pc_rdp", "Win RDP", DesktopWindow.RDP) { openWindow(DesktopWindow.RDP) },
            DesktopSystemIcon("pc_task", "Task Mgr", DesktopWindow.TASK_MANAGER) { openWindow(DesktopWindow.TASK_MANAGER); onRunSpeedTest() },
            DesktopSystemIcon("pc_settings", "Settings", DesktopWindow.SETTINGS) { openWindow(DesktopWindow.SETTINGS) }
        )
    }

    val taskbarBg = if (palette.isDark) Color(0xFF1C2026).copy(alpha = 0.88f) else Color(0xFFF3F6FB).copy(alpha = 0.88f)
    val taskbarBorder = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.12f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it }
            .background(Color(0xFFB3D2F2))
            .pointerHoverIcon(
                icon = if (cursorEnabled) hiddenComposePointer else defaultPointerIcon,
                overrideDescendants = true
            )
            .pointerInput(cursorEnabled) {
                var wasSecondaryDown = false
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        val pos = Offset(
                            change.position.x.coerceIn(0f, size.width.toFloat()),
                            change.position.y.coerceIn(0f, size.height.toFloat())
                        )
                        if (cursorEnabled && (
                                (change.type == PointerType.Mouse &&
                                    (event.type == PointerEventType.Move || event.type == PointerEventType.Enter || event.type == PointerEventType.Press)) ||
                                    (change.type != PointerType.Mouse && (event.type == PointerEventType.Press || event.type == PointerEventType.Move))
                                )
                        ) {
                            cursorPos = pos
                        }
                        val secondaryDown = event.buttons.isSecondaryPressed
                        if (secondaryDown && !wasSecondaryDown) {
                            selectedItemForMenu = null
                            startMenuOpen = false
                            searchOpen = false
                            contextMenuPos = pos
                        }
                        wasSecondaryDown = secondaryDown
                    }
                }
            }
    ) {
        // Wallpaper Layer
        if (currentWallpaper.drawableRes == null) {
            WindowsBloomWallpaper(modifier = Modifier.fillMaxSize(), isDark = palette.isDark)
        } else {
            PlayVerseArtworkImage(
                drawableRes = currentWallpaper.drawableRes,
                contentDescription = currentWallpaper.label,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(modifier = Modifier.fillMaxSize().displayCutoutPadding()) {
            // Desktop Workspace Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .combinedClickable(
                        interactionSource = null,
                        indication = null,
                        onClick = {
                            contextMenuPos = null
                            selectedItemForMenu = null
                            startMenuOpen = false
                            searchOpen = false
                        },
                        onLongClick = {
                            startMenuOpen = false
                            searchOpen = false
                            selectedItemForMenu = null
                            contextMenuPos = cursorPos
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                // Subtle honest status badge (top-right, Windows Mica style)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (palette.isDark) Color(0xFF1F1F1F).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.80f),
                    border = BorderStroke(0.6.dp, taskbarBorder),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(6.dp).clip(CircleShape).background(if (rdpOnline || isLiveHost) WinSuccessGreen else WinWarnAmber)
                        )
                        Text(
                            text = when {
                                rdpOnline -> "RDP Connected"
                                isLiveHost -> "Live Host"
                                else -> "Demo PC Workspace"
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary
                        )
                    }
                }

                // Desktop Icons on the Left (authentic multi-color PC icons!)
                if (showDesktopIcons) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .width(234.dp)
                            .fillMaxHeight()
                            .alpha(if (desktopRefreshing) 0.35f else 1f)
                            .align(Alignment.TopStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(systemIcons, key = { it.id }) { item ->
                            DesktopShortcutTile(
                                label = item.label,
                                iconId = item.id,
                                hasTrash = recycleCount > 0,
                                badgeCount = item.badgeCount,
                                isDark = palette.isDark,
                                testTag = item.id,
                                onClick = item.onOpen,
                                onLongClick = { contextMenuPos = cursorPos; selectedItemForMenu = null }
                            )
                        }
                        items(desktopUserItems, key = { "u_${it.id}" }) { userItem ->
                            DesktopShortcutTile(
                                label = userItem.name,
                                iconId = if (userItem.type == UserItemType.FOLDER) "user_folder" else "user_file",
                                hasTrash = false,
                                badgeCount = 0,
                                isDark = palette.isDark,
                                testTag = "user_item_${userItem.id}",
                                onClick = { openUserItem(userItem) },
                                onLongClick = { contextMenuPos = null; selectedItemForMenu = userItem }
                            )
                        }
                    }
                }

                // Active Windows 11 App Window (supports Maximize / Restore!)
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeWindow != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .then(
                            if (windowMaximized || !showDesktopIcons) Modifier.fillMaxSize()
                            else Modifier.fillMaxSize().padding(start = 240.dp, end = 4.dp, top = 22.dp, bottom = 2.dp)
                        )
                ) {
                    activeWindow?.let { win ->
                        val activeNote = userItems.firstOrNull { it.id == activeNoteId && !it.inRecycleBin }
                            ?: userItems.firstOrNull { it.type == UserItemType.TEXT_FILE && !it.inRecycleBin }
                        val isBrowser = win == DesktopWindow.CHROME || win == DesktopWindow.EDGE || win == DesktopWindow.YOUTUBE
                        Win11WindowFrame(
                            title = if (win == DesktopWindow.NOTEPAD && activeNote != null) "${activeNote.name} — Notepad" else win.title,
                            iconId = when (win) {
                                DesktopWindow.THIS_PC -> "pc_this_pc"
                                DesktopWindow.RECYCLE_BIN -> "pc_recycle_bin"
                                DesktopWindow.STORE -> "pc_ms_store"
                                DesktopWindow.CHROME -> "pc_chrome"
                                DesktopWindow.EDGE -> "pc_edge"
                                DesktopWindow.YOUTUBE -> "pc_youtube"
                                DesktopWindow.NOTEPAD -> "pc_notepad"
                                DesktopWindow.CALCULATOR -> "pc_calc"
                                DesktopWindow.PAINT -> "pc_paint"
                                DesktopWindow.TERMINAL -> "pc_terminal"
                                DesktopWindow.MY_GAMES -> "pc_explorer"
                                DesktopWindow.RDP -> "pc_rdp"
                                DesktopWindow.TASK_MANAGER -> "pc_task"
                                DesktopWindow.SETTINGS -> "pc_settings"
                            },
                            palette = palette,
                            isMaximized = windowMaximized,
                            noPadding = isBrowser,
                            onMinimize = { activeWindow = null },
                            onToggleMaximize = { windowMaximized = !windowMaximized },
                            onClose = { activeWindow = null; windowMaximized = false }
                        ) {
                            when (win) {
                                DesktopWindow.THIS_PC -> ThisPcApp(
                                    context = context,
                                    palette = palette,
                                    userItems = userItems,
                                    gamesCount = allGames.size,
                                    onOpenItem = { openUserItem(it) },
                                    onOpenGames = { activeWindow = DesktopWindow.MY_GAMES },
                                    onOpenRecycleBin = { activeWindow = DesktopWindow.RECYCLE_BIN },
                                    onDeleteItem = { moveToRecycleBin(it) }
                                )
                                DesktopWindow.RECYCLE_BIN -> RecycleBinApp(
                                    palette = palette,
                                    trashedItems = userItems.filter { it.inRecycleBin },
                                    onRestore = { item -> persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = false) else it }) },
                                    onDeleteForever = { item -> persistItems(userItems.filterNot { it.id == item.id }) },
                                    onEmptyAll = { persistItems(userItems.filterNot { it.inRecycleBin }) }
                                )
                                DesktopWindow.STORE -> MicrosoftStoreApp(
                                    context = context,
                                    palette = palette,
                                    onOpenInBrowser = { url -> openInAppBrowser(url, DesktopWindow.CHROME) }
                                )
                                DesktopWindow.CHROME -> InAppWebBrowser(
                                    initialUrl = browserTargetUrl,
                                    isDark = palette.isDark,
                                    brandAccent = Color(0xFF4285F4)
                                )
                                DesktopWindow.EDGE -> InAppWebBrowser(
                                    initialUrl = browserTargetUrl,
                                    isDark = palette.isDark,
                                    brandAccent = Color(0xFF0078D4)
                                )
                                DesktopWindow.YOUTUBE -> InAppWebBrowser(
                                    initialUrl = "https://m.youtube.com/",
                                    isDark = palette.isDark,
                                    brandAccent = Color(0xFFFF0000)
                                )
                                DesktopWindow.NOTEPAD -> NotepadApp(
                                    palette = palette,
                                    fileName = activeNote?.name ?: "notes.txt",
                                    text = activeNote?.content.orEmpty(),
                                    onTextChange = { txt ->
                                        if (activeNote != null) {
                                            persistItems(userItems.map { if (it.id == activeNote.id) it.copy(content = txt) else it })
                                        } else {
                                            val created = DesktopUserItem(name = "notes.txt", type = UserItemType.TEXT_FILE, content = txt)
                                            activeNoteId = created.id
                                            persistItems(userItems + created)
                                        }
                                    }
                                )
                                DesktopWindow.CALCULATOR -> CalculatorApp(palette = palette)
                                DesktopWindow.PAINT -> PaintApp(palette = palette)
                                DesktopWindow.TERMINAL -> TerminalApp(
                                    userItems = userItems,
                                    onCreateItem = { name, type ->
                                        persistItems(userItems + DesktopUserItem(name = name, type = type))
                                    },
                                    onDeleteByName = { target ->
                                        val match = userItems.firstOrNull { it.name.equals(target, true) && !it.inRecycleBin }
                                        if (match != null) { moveToRecycleBin(match); true } else false
                                    }
                                )
                                DesktopWindow.MY_GAMES -> GamesExplorerApp(palette = palette, games = allGames, onOpenGame = onOpenGameDetails)
                                DesktopWindow.RDP -> RdpConnectionApp(
                                    palette = palette,
                                    host = rdpHost,
                                    port = rdpPort,
                                    username = rdpUser,
                                    statusMsg = rdpStatusMsg,
                                    testing = rdpTesting,
                                    online = rdpOnline,
                                    isRdpAppInstalled = LaunchBridge.isPackageInstalled(context, LaunchBridge.RDP_PACKAGE),
                                    onHostChange = { rdpHost = it },
                                    onPortChange = { rdpPort = it },
                                    onUserChange = { rdpUser = it },
                                    onTestPort = { probeRdpPort() },
                                    onLaunchRdp = { launchRealRdp() },
                                    onOpenSunshine = { showHostDialog = true },
                                    onOpenUrlInBrowser = { url -> openInAppBrowser(url, DesktopWindow.CHROME) }
                                )
                                DesktopWindow.TASK_MANAGER -> TaskManagerApp(
                                    context = context,
                                    palette = palette,
                                    networkTestState = networkTestState,
                                    connectedDevices = connectedDevices,
                                    onRunTest = onRunSpeedTest,
                                    onConnectHost = { showHostDialog = true },
                                    onLaunchMoonlight = onLaunchMoonlight
                                )
                                DesktopWindow.SETTINGS -> WindowsSettingsApp(
                                    context = context,
                                    palette = palette,
                                    themeMode = themeMode,
                                    wallpaperIndex = wallpaperIndex,
                                    cursorEnabled = cursorEnabled,
                                    cursorStyle = cursorStyle,
                                    showDesktopIcons = showDesktopIcons,
                                    connectedDevices = connectedDevices,
                                    rdpUser = rdpUser,
                                    rdpHost = rdpHost,
                                    onSelectTheme = { m -> themeMode = m; CloudPcStorage.saveThemeMode(pcPrefs, m) },
                                    onSelectWallpaper = { idx -> wallpaperIndex = idx; CloudPcStorage.saveWallpaperIndex(pcPrefs, idx) },
                                    onToggleCursor = { cursorEnabled = it },
                                    onSelectCursorStyle = { s -> cursorStyle = s; CloudPcStorage.saveCursorStyle(pcPrefs, s) },
                                    onToggleDesktopIcons = { show -> showDesktopIcons = show; CloudPcStorage.saveShowDesktopIcons(pcPrefs, show) },
                                    onRunSpeedTest = onRunSpeedTest,
                                    onOpenRdp = { activeWindow = DesktopWindow.RDP },
                                    onLaunchSteamLink = onLaunchSteamLink,
                                    onLaunchMoonlight = onLaunchMoonlight
                                )
                            }
                        }
                    }
                }

                // Centered Windows 11 Start Menu
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(0.78f).padding(bottom = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 14.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Pinned", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                TextButton(onClick = onExit) {
                                    Text("Exit Cloud PC", fontSize = 11.sp, color = WinDangerRed)
                                }
                            }
                            systemIcons.chunked(5).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    rowItems.forEach { item ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { item.onOpen() }
                                                .padding(vertical = 6.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            PcAppIcon(item.id, size = 26.dp, hasTrash = recycleCount > 0)
                                            Text(item.label, fontSize = 9.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Centered Search Popup
                androidx.compose.animation.AnimatedVisibility(
                    visible = searchOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        modifier = Modifier.width(340.dp).padding(bottom = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface.copy(alpha = 0.98f),
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 14.dp
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, placeholder = { Text("Search apps, files, games...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            LazyColumn(modifier = Modifier.height(132.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(systemIcons.filter { it.label.contains(searchQuery, true) }.take(5)) { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { item.onOpen() }.padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PcAppIcon(item.id, size = 20.dp)
                                        Text(item.label, fontSize = 12.sp, color = palette.textPrimary)
                                    }
                                }
                                items(allGames.filter { it.title.contains(searchQuery, true) }.take(4)) { g ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { searchOpen = false; onOpenGameDetails(g) }.padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PcAppIcon("pc_explorer", size = 20.dp)
                                        Text(g.title, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Desktop File / Folder Options Popup
                selectedItemForMenu?.let { item ->
                    Surface(
                        modifier = Modifier.align(Alignment.Center).width(220.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 12.dp
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(8.dp))
                            HorizontalDivider(color = palette.border)
                            ContextMenuItem("Open", Icons.Outlined.Description, palette.accent, palette.textPrimary) { openUserItem(item) }
                            ContextMenuItem("Rename", Icons.Rounded.Edit, palette.textPrimary, palette.textPrimary) {
                                renameDraft = item.name; renameTarget = item; selectedItemForMenu = null
                            }
                            ContextMenuItem("Move to Recycle Bin", Icons.Rounded.DeleteOutline, WinDangerRed, palette.textPrimary) {
                                moveToRecycleBin(item)
                            }
                        }
                    }
                }
            }

            // Authentic Windows 11 Centered Taskbar (Mica light / dark)
            Surface(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                color = taskbarBg,
                border = BorderStroke(0.6.dp, taskbarBorder)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    Row(
                        modifier = Modifier.align(Alignment.Center).horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TaskbarAppButton("pc_start", "Start", startMenuOpen, palette, "pc_start_btn") {
                            startMenuOpen = !startMenuOpen; searchOpen = false; contextMenuPos = null
                        }
                        IconButton(onClick = { searchOpen = !searchOpen; startMenuOpen = false; contextMenuPos = null }, modifier = Modifier.size(38.dp).testTag("pc_search_btn")) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                        }
                        TaskbarAppButton("pc_this_pc", "This PC", activeWindow == DesktopWindow.THIS_PC, palette) { openWindow(DesktopWindow.THIS_PC) }
                        TaskbarAppButton("pc_chrome", "Chrome", activeWindow == DesktopWindow.CHROME, palette) { openWindow(DesktopWindow.CHROME) }
                        TaskbarAppButton("pc_edge", "Edge", activeWindow == DesktopWindow.EDGE, palette) { openWindow(DesktopWindow.EDGE) }
                        TaskbarAppButton("pc_youtube", "YouTube", activeWindow == DesktopWindow.YOUTUBE, palette) { openWindow(DesktopWindow.YOUTUBE) }
                        TaskbarAppButton("pc_ms_store", "Store", activeWindow == DesktopWindow.STORE, palette) { openWindow(DesktopWindow.STORE) }
                        TaskbarAppButton("pc_notepad", "Notepad", activeWindow == DesktopWindow.NOTEPAD, palette) { openWindow(DesktopWindow.NOTEPAD) }
                        TaskbarAppButton("pc_settings", "Settings", activeWindow == DesktopWindow.SETTINGS, palette) { openWindow(DesktopWindow.SETTINGS) }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = { cursorEnabled = !cursorEnabled }, modifier = Modifier.size(34.dp).testTag("pc_cursor_toggle")) {
                            Icon(Icons.Rounded.Mouse, contentDescription = "Toggle custom cursor", tint = if (cursorEnabled) palette.accent else palette.textSecondary, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { if (activeWindow == null) activeWindow = DesktopWindow.NOTEPAD; keyboardController?.show() }, modifier = Modifier.size(34.dp).testTag("pc_keyboard_toggle")) {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Keyboard", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        }
                        Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(clock, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                            Text(dateStr, fontSize = 9.sp, color = palette.textSecondary)
                        }
                        IconButton(onClick = onExit, modifier = Modifier.size(34.dp).testTag("pc_exit_btn")) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = WinDangerRed, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // Authentic Windows 11 Right-Click / Long-Press Context Menu
        contextMenuPos?.let { rawPos ->
            val maxX = (rootSize.width - 560).coerceAtLeast(16)
            val maxY = (rootSize.height - 680).coerceAtLeast(16)
            Surface(
                modifier = Modifier
                    .offset { IntOffset(rawPos.x.roundToInt().coerceIn(8, maxX), rawPos.y.roundToInt().coerceIn(8, maxY)) }
                    .width(214.dp)
                    .testTag("pc_context_menu"),
                shape = RoundedCornerShape(10.dp),
                color = palette.card.copy(alpha = 0.97f),
                border = BorderStroke(1.dp, palette.border),
                shadowElevation = 14.dp
            ) {
                Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ContextMenuItem("Refresh", Icons.Outlined.Refresh, palette.accent, palette.textPrimary, "pc_refresh_action") { triggerRefresh() }
                    HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 2.dp))
                    ContextMenuItem("New Folder", Icons.Outlined.CreateNewFolder, Color(0xFFFFB300), palette.textPrimary, "pc_new_folder_action") {
                        createNameDraft = "New Folder"; createDialogType = UserItemType.FOLDER; contextMenuPos = null
                    }
                    ContextMenuItem("New Text File", Icons.Outlined.NoteAdd, palette.accent, palette.textPrimary, "pc_new_file_action") {
                        createNameDraft = "New Document.txt"; createDialogType = UserItemType.TEXT_FILE; contextMenuPos = null
                    }
                    HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 2.dp))
                    ContextMenuItem("Open Terminal", Icons.Outlined.Terminal, palette.textPrimary, palette.textPrimary) { openWindow(DesktopWindow.TERMINAL) }
                    ContextMenuItem("This PC", Icons.Rounded.Computer, palette.accent, palette.textPrimary) { openWindow(DesktopWindow.THIS_PC) }
                    ContextMenuItem("Recycle Bin ($recycleCount)", Icons.Outlined.Delete, palette.accent, palette.textPrimary) { openWindow(DesktopWindow.RECYCLE_BIN) }
                    ContextMenuItem("Next Wallpaper", Icons.Outlined.Wallpaper, Color(0xFF00897B), palette.textPrimary) {
                        val next = (wallpaperIndex + 1) % pcWallpaperOptions.size
                        wallpaperIndex = next
                        CloudPcStorage.saveWallpaperIndex(pcPrefs, next)
                        contextMenuPos = null
                    }
                    ContextMenuItem("Display Settings", Icons.Outlined.Settings, palette.textPrimary, palette.textPrimary) { openWindow(DesktopWindow.SETTINGS) }
                }
            }
        }

        // Single Custom Mouse Cursor Overlay (tip anchored at (0,0))
        if (cursorEnabled) {
            VirtualMouseCursor(offset = cursorPos, style = cursorStyle)
        }
    }
}

@Composable
private fun WindowsBloomWallpaper(modifier: Modifier = Modifier, isDark: Boolean) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) listOf(Color(0xFF030B1A), Color(0xFF051833), Color(0xFF020914))
                else listOf(Color(0xFFCAE1F8), Color(0xFFB3D2F2), Color(0xFF9EC5EE)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        val p1 = Path().apply {
            moveTo(w * 0.48f, h * 0.12f)
            cubicTo(w * 0.72f, h * 0.06f, w * 0.88f, h * 0.40f, w * 0.66f, h * 0.78f)
            cubicTo(w * 0.50f, h * 0.96f, w * 0.24f, h * 0.90f, w * 0.22f, h * 0.62f)
            cubicTo(w * 0.20f, h * 0.36f, w * 0.32f, h * 0.18f, w * 0.48f, h * 0.12f)
            close()
        }
        drawPath(p1, brush = Brush.radialGradient(listOf(Color(0xFF0078D4), Color(0xFF004E9E), Color(0xFF0A2F6C)), center = Offset(w * 0.52f, h * 0.48f), radius = h * 0.58f))
        val p2 = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            cubicTo(w * 0.76f, h * 0.22f, w * 0.80f, h * 0.58f, w * 0.54f, h * 0.76f)
            cubicTo(w * 0.36f, h * 0.86f, w * 0.26f, h * 0.60f, w * 0.38f, h * 0.42f)
            close()
        }
        drawPath(p2, brush = Brush.linearGradient(listOf(Color(0xFF56C2FF), Color(0xFF0B6BD3), Color(0xFF003B8E)), start = Offset(w * 0.35f, h * 0.25f), end = Offset(w * 0.72f, h * 0.75f)))
        val p3 = Path().apply {
            moveTo(w * 0.54f, h * 0.26f)
            cubicTo(w * 0.68f, h * 0.34f, w * 0.66f, h * 0.62f, w * 0.44f, h * 0.68f)
            cubicTo(w * 0.42f, h * 0.52f, w * 0.48f, h * 0.36f, w * 0.54f, h * 0.26f)
            close()
        }
        drawPath(p3, brush = Brush.linearGradient(listOf(Color(0xFFB3EAFF).copy(alpha = 0.85f), Color(0xFF1A9BFF).copy(alpha = 0.75f)), start = Offset(w * 0.54f, h * 0.28f), end = Offset(w * 0.46f, h * 0.68f)))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopShortcutTile(
    label: String,
    iconId: String,
    hasTrash: Boolean,
    badgeCount: Int,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box {
            PcAppIcon(iconId = iconId, size = 32.dp, hasTrash = hasTrash)
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-3).dp).size(15.dp).clip(CircleShape).background(WinDangerRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badgeCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(3.dp),
            color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.30f)
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun ContextMenuItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    textColor: Color,
    tag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(16.dp))
        Text(label, fontSize = 12.sp, color = textColor)
    }
}

@Composable
private fun TaskbarAppButton(
    iconId: String,
    label: String,
    active: Boolean,
    palette: WinPalette,
    tag: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) palette.accent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PcAppIcon(iconId = iconId, size = 22.dp)
        Spacer(modifier = Modifier.height(2.dp))
        Box(modifier = Modifier.width(if (active) 12.dp else 0.dp).height(2.dp).clip(CircleShape).background(palette.accent))
    }
}

@Composable
private fun Win11WindowFrame(
    title: String,
    iconId: String,
    palette: WinPalette,
    isMaximized: Boolean,
    noPadding: Boolean,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(if (isMaximized) 4.dp else 10.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Authentic Windows 11 Title Bar with Minimize / Maximize / Close
            Row(
                modifier = Modifier.fillMaxWidth().height(36.dp).background(palette.surfaceAlt).padding(start = 10.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    PcAppIcon(iconId = iconId, size = 16.dp)
                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMinimize, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Minimize", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                    }
                    IconButton(onClick = onToggleMaximize, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.CropSquare, contentDescription = "Maximize", tint = palette.textPrimary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = WinDangerRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize().then(if (noPadding) Modifier else Modifier.padding(10.dp))) {
                content()
            }
        }
    }
}

@Composable
private fun VirtualMouseCursor(offset: Offset, style: PcCursorStyle) {
    Canvas(
        modifier = Modifier
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .size(28.dp)
    ) {
        val w = size.width
        val h = size.height
        val pointer = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, h * 0.78f)
            lineTo(w * 0.24f, h * 0.59f)
            lineTo(w * 0.41f, h * 0.88f)
            lineTo(w * 0.53f, h * 0.81f)
            lineTo(w * 0.36f, h * 0.52f)
            lineTo(w * 0.64f, h * 0.52f)
            close()
        }
        if (style == PcCursorStyle.CLASSIC_WHITE) {
            drawPath(pointer, color = Color.White)
            drawPath(pointer, color = Color(0xFF1A1A1A), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
        } else {
            drawPath(
                pointer,
                brush = Brush.linearGradient(listOf(Color.White, SteamCyan, Color(0xFF00E676)), start = Offset.Zero, end = Offset(w * 0.6f, h * 0.85f))
            )
            drawPath(
                pointer,
                brush = Brush.linearGradient(listOf(SteamCyan, Color(0xFF00E676)), start = Offset.Zero, end = Offset(w * 0.6f, h * 0.85f)),
                style = Stroke(width = 3.0f, join = StrokeJoin.Round)
            )
        }
    }
}

private tailrec fun Context.findPcActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPcActivity()
    else -> null
}
