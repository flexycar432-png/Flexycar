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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.ClearAll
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
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.zIndex
import com.example.data.launch.LaunchBridge
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.VirtualDesktopConnectedBadge
import com.example.ui.components.VirtualDesktopConnectorOverlay
import com.example.ui.components.VirtualDesktopTarget
import com.example.ui.components.WinlatorRealStudioContent
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

private data class WinInstance(
    val id: DesktopWindow,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val offsetX: Float = 246f,
    val offsetY: Float = 18f,
    val widthDp: Float = 430f,
    val heightDp: Float = 258f,
    val zOrder: Int = 1,
    val initialUrl: String = "https://www.google.com/"
)

private fun iconForWindow(win: DesktopWindow): String = when (win) {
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
    DesktopWindow.REGISTRY_EDITOR -> "pc_regedit"
    DesktopWindow.CONTROL_PANEL -> "pc_control_panel"
    DesktopWindow.EPIC_GAMES -> "pc_epic"
    DesktopWindow.UBISOFT_STORE -> "pc_ubisoft"
    DesktopWindow.XBOX_STORE -> "pc_xbox"
    DesktopWindow.BLUESTACKS -> "pc_bluestacks"
    DesktopWindow.MY_GAMES -> "pc_explorer"
    DesktopWindow.GAME_RUNNER -> "pc_gtav"
    DesktopWindow.EXE_RUNNER -> "pc_terminal"
    DesktopWindow.CODE_STUDIO -> "pc_notepad"
    DesktopWindow.EDIT_STUDIO -> "pc_paint"
    DesktopWindow.READER_STUDIO -> "pc_notepad"
    DesktopWindow.RDP -> "pc_rdp"
    DesktopWindow.TASK_MANAGER -> "pc_task"
    DesktopWindow.SETTINGS -> "pc_settings"
}

/**
 * Windows 11-inspired Cloud PC with TRUE multi-window floating manager:
 * - Multiple windows open at once, draggable title bars, resizable bottom-right grip
 * - Keep-alive Minimize (YouTube / Chrome / Notepad NEVER lose tabs or state when minimized!)
 * - Maximize / Restore / Close / Close All windows
 * - Real embedded WebView (Chrome, Edge, YouTube, MS Store links stay inside Cloud PC)
 * - Real CPU/RAM/Storage/Battery specs in Settings & Task Manager
 * - Authentic multi-color PC icons & zero neon styling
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
    modifier: Modifier = Modifier,
    gameHubMode: Boolean = false,
    onGamepadInput: (String) -> Unit = {},
    onLaunchOpenNow: () -> Unit = {},
    onOpenThreeACloud: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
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
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
    }

    val pcPrefs = remember(context) { CloudPcStorage.prefs(context) }

    var themeMode by remember { mutableStateOf(CloudPcStorage.loadThemeMode(pcPrefs)) }
    var pcName by remember { mutableStateOf(CloudPcStorage.loadPcName(pcPrefs)) }
    var cursorStyle by remember { mutableStateOf(CloudPcStorage.loadCursorStyle(pcPrefs)) }
    var cursorColorArgb by remember { mutableStateOf(CloudPcStorage.loadCursorColor(pcPrefs)) }
    var cursorSizeScale by remember { mutableStateOf(CloudPcStorage.loadCursorSize(pcPrefs)) }
    var touchIndicatorEnabled by remember { mutableStateOf(CloudPcStorage.loadTouchIndicator(pcPrefs)) }
    var focusAssistEnabled by remember { mutableStateOf(CloudPcStorage.loadFocusAssist(pcPrefs)) }
    var nightLightEnabled by remember { mutableStateOf(CloudPcStorage.loadNightLight(pcPrefs)) }
    var gameModeEnabled by remember { mutableStateOf(CloudPcStorage.loadGameMode(pcPrefs)) }
    var showDesktopIcons by remember { mutableStateOf(CloudPcStorage.loadShowDesktopIcons(pcPrefs)) }
    val gameHubWallpaperIdx = remember { pcWallpaperOptions.indexOfFirst { it.id == "gamehub_rooftop" }.coerceAtLeast(0) }
    var wallpaperIndex by remember {
        mutableIntStateOf(if (gameHubMode) gameHubWallpaperIdx else CloudPcStorage.loadWallpaperIndex(pcPrefs))
    }
    var showGamepadOverlay by remember { mutableStateOf(gameHubMode) }
    var isVirtualDesktopConnected by remember(gameHubMode) { mutableStateOf(false) }
    var pinnedStartIds by remember { mutableStateOf(CloudPcStorage.loadPinnedStart(pcPrefs)) }
    var pinnedTaskbarWindows by remember { mutableStateOf(CloudPcStorage.loadPinnedTaskbar(pcPrefs)) }
    var registryTree by remember { mutableStateOf(CloudPcStorage.loadRegistry(pcPrefs)) }
    var ffKeyBindings by remember { mutableStateOf(CloudPcStorage.loadKeyMap(pcPrefs)) }
    var lastPressedKey by remember { mutableStateOf<String?>(null) }
    var runDialogOpen by remember { mutableStateOf(false) }
    var runCmdDraft by remember { mutableStateOf("") }
    var shortcutToast by remember { mutableStateOf<String?>(null) }
    var settingsSectionRequest by remember { mutableStateOf(SettingsSection.SYSTEM) }
    var activeGameForPlayer by remember { mutableStateOf<GameEntity?>(allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) } ?: allGames.firstOrNull()) }
    var touchRingPos by remember { mutableStateOf<Offset?>(null) }
    val desktopFocusRequester = remember { FocusRequester() }
    val palette = remember(themeMode) { winPalette(themeMode == PcThemeMode.DARK) }

    LaunchedEffect(Unit) {
        runCatching { desktopFocusRequester.requestFocus() }
    }
    LaunchedEffect(shortcutToast) {
        if (shortcutToast != null) {
            delay(1800)
            shortcutToast = null
        }
    }
    LaunchedEffect(lastPressedKey) {
        if (lastPressedKey != null) {
            delay(320)
            lastPressedKey = null
        }
    }

    // Multi-window state list (minimized windows STAY composed & alive!)
    val openWindows = remember { mutableStateListOf<WinInstance>() }
    var topZ by remember { mutableIntStateOf(1) }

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

    fun bringToFront(id: DesktopWindow) {
        val idx = openWindows.indexOfFirst { it.id == id }
        if (idx >= 0) {
            topZ++
            openWindows[idx] = openWindows[idx].copy(isMinimized = false, zOrder = topZ)
        }
    }

    fun openWindow(win: DesktopWindow, customUrl: String? = null) {
        startMenuOpen = false
        searchOpen = false
        contextMenuPos = null
        selectedItemForMenu = null
        val defaultUrl = customUrl ?: when (win) {
            DesktopWindow.CHROME -> "https://www.google.com/"
            DesktopWindow.EDGE -> "https://www.office.com/"
            DesktopWindow.YOUTUBE -> "https://m.youtube.com/"
            else -> "https://www.google.com/"
        }
        val idx = openWindows.indexOfFirst { it.id == win }
        topZ++
        if (idx >= 0) {
            val cur = openWindows[idx]
            openWindows[idx] = cur.copy(
                isMinimized = false,
                zOrder = topZ,
                initialUrl = if (customUrl != null) customUrl else cur.initialUrl
            )
        } else {
            val cascade = (openWindows.size % 5) * 16f
            val compactW = when (win) {
                DesktopWindow.CALCULATOR -> 215f
                DesktopWindow.NOTEPAD, DesktopWindow.READER_STUDIO -> 310f
                DesktopWindow.GAME_RUNNER, DesktopWindow.SETTINGS, DesktopWindow.REGISTRY_EDITOR,
                DesktopWindow.CONTROL_PANEL, DesktopWindow.EPIC_GAMES, DesktopWindow.UBISOFT_STORE,
                DesktopWindow.XBOX_STORE, DesktopWindow.BLUESTACKS, DesktopWindow.CODE_STUDIO -> 410f
                DesktopWindow.YOUTUBE, DesktopWindow.CHROME, DesktopWindow.EDGE -> 375f
                else -> 360f
            }
            val compactH = when (win) {
                DesktopWindow.CALCULATOR -> 235f
                DesktopWindow.GAME_RUNNER, DesktopWindow.SETTINGS, DesktopWindow.REGISTRY_EDITOR,
                DesktopWindow.CONTROL_PANEL, DesktopWindow.EPIC_GAMES, DesktopWindow.UBISOFT_STORE,
                DesktopWindow.XBOX_STORE, DesktopWindow.BLUESTACKS, DesktopWindow.CODE_STUDIO -> 248f
                else -> 220f
            }
            openWindows.add(
                WinInstance(
                    id = win,
                    isMaximized = false,
                    offsetX = 110f + cascade,
                    offsetY = 16f + cascade,
                    widthDp = compactW,
                    heightDp = compactH,
                    zOrder = topZ,
                    initialUrl = defaultUrl
                )
            )
        }
    }

    fun toggleTaskbarWindow(win: DesktopWindow) {
        val existing = openWindows.firstOrNull { it.id == win }
        val highestVisibleZ = openWindows.filter { !it.isMinimized }.maxOfOrNull { it.zOrder } ?: -1
        if (existing == null) {
            openWindow(win)
        } else if (existing.isMinimized || existing.zOrder < highestVisibleZ) {
            bringToFront(win)
        } else {
            // Clicking the active frontmost taskbar icon minimizes it WITHOUT losing its tab/state!
            val idx = openWindows.indexOfFirst { it.id == win }
            if (idx >= 0) openWindows[idx] = existing.copy(isMinimized = true)
        }
    }

    fun minimizeWindow(win: DesktopWindow) {
        val idx = openWindows.indexOfFirst { it.id == win }
        if (idx >= 0) openWindows[idx] = openWindows[idx].copy(isMinimized = true)
    }

    fun toggleMaximize(win: DesktopWindow) {
        val idx = openWindows.indexOfFirst { it.id == win }
        if (idx >= 0) {
            topZ++
            val cur = openWindows[idx]
            openWindows[idx] = cur.copy(isMaximized = !cur.isMaximized, isMinimized = false, zOrder = topZ)
        }
    }

    fun cycleWindowSize(win: DesktopWindow, deskW: Float, deskH: Float) {
        val idx = openWindows.indexOfFirst { it.id == win }
        if (idx >= 0) {
            val cur = openWindows[idx]
            val maxW = deskW.coerceAtLeast(200f)
            val maxH = deskH.coerceAtLeast(160f)
            val next = when {
                cur.isMaximized || cur.widthDp > maxW * 0.72f -> cur.copy(
                    isMaximized = false,
                    widthDp = (maxW * 0.42f).coerceIn(180f, maxW),
                    heightDp = (maxH * 0.54f).coerceIn(140f, maxH)
                )
                cur.widthDp < maxW * 0.52f -> cur.copy(
                    isMaximized = false,
                    widthDp = (maxW * 0.62f).coerceIn(220f, maxW),
                    heightDp = (maxH * 0.72f).coerceIn(170f, maxH)
                )
                else -> cur.copy(
                    isMaximized = false,
                    widthDp = (maxW * 0.84f).coerceIn(260f, maxW),
                    heightDp = (maxH * 0.88f).coerceIn(200f, maxH)
                )
            }
            topZ++
            openWindows[idx] = next.copy(isMinimized = false, zOrder = topZ)
        }
    }

    fun closeWindow(win: DesktopWindow) {
        openWindows.removeAll { it.id == win }
    }

    fun closeAllWindows() {
        openWindows.clear()
        startMenuOpen = false
        contextMenuPos = null
    }

    fun triggerRefresh() {
        contextMenuPos = null
        selectedItemForMenu = null
        desktopRefreshing = true
        scope.launch { delay(200); desktopRefreshing = false }
    }

    fun moveToRecycleBin(item: DesktopUserItem) {
        persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = true) else it })
        selectedItemForMenu = null
    }

    fun openUserItem(item: DesktopUserItem) {
        if (item.type == UserItemType.TEXT_FILE) {
            activeNoteId = item.id
            openWindow(DesktopWindow.NOTEPAD)
        } else {
            openWindow(DesktopWindow.THIS_PC)
        }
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
        val topVisible = openWindows.filter { !it.isMinimized }.maxByOrNull { it.zOrder }
        when {
            contextMenuPos != null -> contextMenuPos = null
            selectedItemForMenu != null -> selectedItemForMenu = null
            searchOpen -> searchOpen = false
            startMenuOpen -> startMenuOpen = false
            topVisible != null -> minimizeWindow(topVisible.id)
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
            text = { OutlinedTextField(value = createNameDraft, onValueChange = { createNameDraft = it }, label = { Text("Name") }, singleLine = true) },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = createNameDraft.trim().ifEmpty { if (type == UserItemType.FOLDER) "New Folder" else "New File.txt" }
                        val finalName = if (type == UserItemType.TEXT_FILE && !raw.endsWith(".txt", true)) "$raw.txt" else raw
                        val created = DesktopUserItem(name = finalName, type = type, content = "")
                        persistItems(userItems + created)
                        createDialogType = null; createNameDraft = ""
                        if (type == UserItemType.TEXT_FILE) { activeNoteId = created.id; openWindow(DesktopWindow.NOTEPAD) }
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
            text = { OutlinedTextField(value = renameDraft, onValueChange = { renameDraft = it }, label = { Text("New name") }, singleLine = true) },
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
    val currentWallpaper = pcWallpaperOptions.getOrElse(wallpaperIndex) { pcWallpaperOptions.first() }

    BackHandler {
        when {
            contextMenuPos != null -> contextMenuPos = null
            selectedItemForMenu != null -> selectedItemForMenu = null
            searchOpen -> searchOpen = false
            startMenuOpen -> startMenuOpen = false
            openWindows.any { !it.isMinimized } -> {
                val topWin = openWindows.filter { !it.isMinimized }.maxByOrNull { it.zOrder }
                if (topWin != null) minimizeWindow(topWin.id)
            }
            else -> onExit()
        }
    }

    fun launchGameInPc(game: GameEntity?) {
        activeGameForPlayer = game ?: allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) } ?: allGames.firstOrNull()
        openWindow(DesktopWindow.GAME_RUNNER)
    }

    fun openSettingsAt(section: SettingsSection) {
        settingsSectionRequest = section
        openWindow(DesktopWindow.SETTINGS)
    }

    val registryPolicyVisibility = remember(registryTree) {
        registryTree.entries.firstOrNull { it.key.contains("Policies\\Explorer") }
            ?.value?.firstOrNull { it.name == "SettingsPageVisibility" }?.data ?: "show:all"
    }

    fun toggleShowDesktop() {
        val anyVisible = openWindows.any { !it.isMinimized }
        if (anyVisible) {
            for (i in openWindows.indices) openWindows[i] = openWindows[i].copy(isMinimized = true)
            shortcutToast = "Win+D — Show Desktop"
        } else {
            for (i in openWindows.indices) openWindows[i] = openWindows[i].copy(isMinimized = false)
            shortcutToast = "Win+D — Restore Windows"
        }
    }

    fun cycleNextWindow() {
        if (openWindows.isEmpty()) return
        val ordered = openWindows.sortedByDescending { it.zOrder }
        val next = ordered.getOrNull(1) ?: ordered.first()
        bringToFront(next.id)
        shortcutToast = "Alt+Tab → ${next.id.title}"
    }

    fun executeRunCommand(raw: String) {
        val cmd = raw.trim().lowercase()
        when {
            cmd == "cmd" || cmd == "wt" || cmd == "powershell" -> openWindow(DesktopWindow.TERMINAL)
            cmd == "regedit" -> openWindow(DesktopWindow.REGISTRY_EDITOR)
            cmd == "control" -> openWindow(DesktopWindow.CONTROL_PANEL)
            cmd == "calc" -> openWindow(DesktopWindow.CALCULATOR)
            cmd == "notepad" -> openWindow(DesktopWindow.NOTEPAD)
            cmd == "mspaint" || cmd == "paint" -> openWindow(DesktopWindow.PAINT)
            cmd == "taskmgr" -> openWindow(DesktopWindow.TASK_MANAGER)
            cmd == "explorer" -> openWindow(DesktopWindow.THIS_PC)
            cmd.startsWith("ms-settings") || cmd == "settings" -> openSettingsAt(SettingsSection.SYSTEM)
            cmd == "chrome" -> openWindow(DesktopWindow.CHROME)
            cmd == "edge" -> openWindow(DesktopWindow.EDGE)
            cmd == "youtube" -> openWindow(DesktopWindow.YOUTUBE)
            cmd == "epic" -> openWindow(DesktopWindow.EPIC_GAMES)
            cmd == "ubisoft" -> openWindow(DesktopWindow.UBISOFT_STORE)
            cmd == "xbox" -> openWindow(DesktopWindow.XBOX_STORE)
            cmd == "bluestacks" || cmd == "ff" -> openWindow(DesktopWindow.BLUESTACKS)
            cmd == "gtav" || cmd == "gta" -> launchGameInPc(allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) })
            cmd == "mstsc" || cmd == "rdp" -> openWindow(DesktopWindow.RDP)
            cmd.startsWith("http") -> openWindow(DesktopWindow.CHROME, raw.trim())
            else -> {
                shortcutToast = "Unknown command: '$cmd' (try cmd, regedit, control, epic, xbox, bluestacks, gtav)"
                return
            }
        }
        shortcutToast = "Run → $cmd"
        runDialogOpen = false
        runCmdDraft = ""
    }

    val systemIcons = remember(recycleCount, allGames) {
        val gtaGame = allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) } ?: allGames.firstOrNull()
        listOf(
            DesktopSystemIcon("pc_this_pc", "This PC", DesktopWindow.THIS_PC, category = "Productivity") { openWindow(DesktopWindow.THIS_PC) },
            DesktopSystemIcon("pc_control_panel", "Control Panel", DesktopWindow.CONTROL_PANEL, category = "Utilities & Tools") { openWindow(DesktopWindow.CONTROL_PANEL) },
            DesktopSystemIcon("pc_recycle_bin", "Recycle Bin", DesktopWindow.RECYCLE_BIN, recycleCount, category = "Utilities & Tools") { openWindow(DesktopWindow.RECYCLE_BIN) },
            DesktopSystemIcon("pc_gtav", "GTA V", DesktopWindow.GAME_RUNNER, category = "Games") { launchGameInPc(gtaGame) },
            DesktopSystemIcon("pc_epic", "Epic Games", DesktopWindow.EPIC_GAMES, category = "Games") { openWindow(DesktopWindow.EPIC_GAMES) },
            DesktopSystemIcon("pc_ubisoft", "Ubisoft", DesktopWindow.UBISOFT_STORE, category = "Games") { openWindow(DesktopWindow.UBISOFT_STORE) },
            DesktopSystemIcon("pc_xbox", "Xbox Store", DesktopWindow.XBOX_STORE, category = "Games") { openWindow(DesktopWindow.XBOX_STORE) },
            DesktopSystemIcon("pc_bluestacks", "BlueStacks", DesktopWindow.BLUESTACKS, category = "Games") { openWindow(DesktopWindow.BLUESTACKS) },
            DesktopSystemIcon("pc_explorer", "Games", DesktopWindow.MY_GAMES, category = "Games") { openWindow(DesktopWindow.MY_GAMES) },
            DesktopSystemIcon("pc_steam", "Steam", null, category = "Games") { openWindow(DesktopWindow.CHROME, "https://store.steampowered.com/") },
            DesktopSystemIcon("pc_chrome", "Chrome", DesktopWindow.CHROME, category = "Productivity") { openWindow(DesktopWindow.CHROME) },
            DesktopSystemIcon("pc_edge", "Edge", DesktopWindow.EDGE, category = "Productivity") { openWindow(DesktopWindow.EDGE) },
            DesktopSystemIcon("pc_youtube", "YouTube", DesktopWindow.YOUTUBE, category = "Games") { openWindow(DesktopWindow.YOUTUBE) },
            DesktopSystemIcon("pc_ms_store", "MS Store", DesktopWindow.STORE, category = "Productivity") { openWindow(DesktopWindow.STORE) },
            DesktopSystemIcon("pc_regedit", "Regedit", DesktopWindow.REGISTRY_EDITOR, category = "Utilities & Tools") { openWindow(DesktopWindow.REGISTRY_EDITOR) },
            DesktopSystemIcon("pc_exe_runner", ".EXE Run", DesktopWindow.EXE_RUNNER, iconId = "pc_terminal", category = "Utilities & Tools") { openWindow(DesktopWindow.EXE_RUNNER) },
            DesktopSystemIcon("pc_code_studio", "Code IDE", DesktopWindow.CODE_STUDIO, iconId = "pc_notepad", category = "Productivity") { openWindow(DesktopWindow.CODE_STUDIO) },
            DesktopSystemIcon("pc_edit_studio", "Edit Studio", DesktopWindow.EDIT_STUDIO, iconId = "pc_paint", category = "Creative") { openWindow(DesktopWindow.EDIT_STUDIO) },
            DesktopSystemIcon("pc_reader_studio", "Reader", DesktopWindow.READER_STUDIO, iconId = "pc_notepad", category = "Productivity") { openWindow(DesktopWindow.READER_STUDIO) },
            DesktopSystemIcon("pc_notepad", "Notepad", DesktopWindow.NOTEPAD, category = "Productivity") { openWindow(DesktopWindow.NOTEPAD) },
            DesktopSystemIcon("pc_paint", "Paint", DesktopWindow.PAINT, category = "Creative") { openWindow(DesktopWindow.PAINT) },
            DesktopSystemIcon("pc_calc", "Calculator", DesktopWindow.CALCULATOR, category = "Utilities & Tools") { openWindow(DesktopWindow.CALCULATOR) },
            DesktopSystemIcon("pc_terminal", "Terminal", DesktopWindow.TERMINAL, category = "Utilities & Tools") { openWindow(DesktopWindow.TERMINAL) },
            DesktopSystemIcon("pc_rdp", "Win RDP", DesktopWindow.RDP, category = "Utilities & Tools") { openWindow(DesktopWindow.RDP) },
            DesktopSystemIcon("pc_task", "Task Mgr", DesktopWindow.TASK_MANAGER, category = "Utilities & Tools") { openWindow(DesktopWindow.TASK_MANAGER); onRunSpeedTest() },
            DesktopSystemIcon("pc_settings", "Settings", DesktopWindow.SETTINGS, category = "Utilities & Tools") { openSettingsAt(SettingsSection.SYSTEM) }
        )
    }

    val taskbarBg = if (palette.isDark) Color(0xFF1C2026).copy(alpha = 0.88f) else Color(0xFFF3F6FB).copy(alpha = 0.90f)
    val taskbarBorder = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.12f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(desktopFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEv ->
                if (keyEv.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val k = keyEv.key
                val ctrl = keyEv.isCtrlPressed
                val alt = keyEv.isAltPressed
                val shift = keyEv.isShiftPressed
                val meta = keyEv.isMetaPressed

                // Broadcast physical key label to BlueStacks Free Fire keymap live highlights!
                val keyName = when (k) {
                    Key.Spacebar -> "Space"
                    Key.ShiftLeft, Key.ShiftRight -> "Shift"
                    Key.Tab -> "Tab"
                    Key.W -> "W"; Key.A -> "A"; Key.S -> "S"; Key.D -> "D"
                    Key.R -> "R"; Key.C -> "C"; Key.Z -> "Z"; Key.G -> "G"; Key.F -> "F"
                    Key.Q -> "Q"; Key.E -> "E"; Key.X -> "X"
                    Key.One -> "1"; Key.Two -> "2"; Key.Three -> "3"; Key.Four -> "4"
                    else -> null
                }
                if (keyName != null) lastPressedKey = keyName

                when {
                    (meta && k == Key.R) || (ctrl && alt && k == Key.R) -> { runDialogOpen = true; true }
                    meta && k == Key.E -> { openWindow(DesktopWindow.THIS_PC); shortcutToast = "Win+E → File Explorer"; true }
                    meta && k == Key.I -> { openSettingsAt(SettingsSection.SYSTEM); shortcutToast = "Win+I → Settings"; true }
                    meta && k == Key.D -> { toggleShowDesktop(); true }
                    alt && k == Key.Tab -> { cycleNextWindow(); true }
                    ctrl && shift && k == Key.Escape -> { openWindow(DesktopWindow.TASK_MANAGER); shortcutToast = "Ctrl+Shift+Esc → Task Manager"; true }
                    k == Key.F5 -> { triggerRefresh(); shortcutToast = "F5 → Desktop Refreshed"; true }
                    ctrl && k == Key.C -> { shortcutToast = "Ctrl+C — Copy"; false }
                    ctrl && k == Key.V -> { shortcutToast = "Ctrl+V — Paste"; false }
                    ctrl && k == Key.X -> { shortcutToast = "Ctrl+X — Cut"; false }
                    k == Key.Escape -> {
                        if (runDialogOpen) { runDialogOpen = false; true }
                        else if (startMenuOpen || searchOpen || contextMenuPos != null) { startMenuOpen = false; searchOpen = false; contextMenuPos = null; true }
                        else false
                    }
                    else -> false
                }
            }
            .onSizeChanged { rootSize = it }
            .background(Color(0xFFB3D2F2))
            .pointerHoverIcon(icon = if (cursorEnabled) hiddenComposePointer else defaultPointerIcon, overrideDescendants = true)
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
                        if (touchIndicatorEnabled) {
                            touchRingPos = if (event.type == PointerEventType.Release) null else pos
                        }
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
                            selectedItemForMenu = null; startMenuOpen = false; searchOpen = false
                            contextMenuPos = pos
                        }
                        wasSecondaryDown = secondaryDown
                    }
                }
            }
    ) {
        if (currentWallpaper.drawableRes == null) {
            WindowsBloomWallpaper(modifier = Modifier.fillMaxSize(), isDark = palette.isDark)
        } else {
            PlayVerseArtworkImage(drawableRes = currentWallpaper.drawableRes, contentDescription = currentWallpaper.label, modifier = Modifier.fillMaxSize())
        }

        Column(modifier = Modifier.fillMaxSize().displayCutoutPadding()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .combinedClickable(
                        interactionSource = null,
                        indication = null,
                        onClick = { contextMenuPos = null; selectedItemForMenu = null; startMenuOpen = false; searchOpen = false },
                        onLongClick = { startMenuOpen = false; searchOpen = false; selectedItemForMenu = null; contextMenuPos = cursorPos }
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                val deskWidthDp = maxWidth.value
                val deskHeightDp = maxHeight.value

                // Top-right Virtual Desktop connected status badge
                VirtualDesktopConnectedBadge(
                    text = if (rdpOnline) "RDP • Virtual Desktop is connected" else "Virtual Desktop is connected",
                    darkSurface = palette.isDark || gameHubMode,
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                // Left Desktop Icons Grid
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
                            DesktopShortcutTile(item.label, item.iconId, recycleCount > 0, item.badgeCount, palette.isDark, item.id, item.onOpen) {
                                contextMenuPos = cursorPos; selectedItemForMenu = null
                            }
                        }
                        items(desktopUserItems, key = { "u_${it.id}" }) { userItem ->
                            DesktopShortcutTile(
                                userItem.name,
                                if (userItem.type == UserItemType.FOLDER) "user_folder" else "user_file",
                                false, 0, palette.isDark, "user_item_${userItem.id}",
                                { openUserItem(userItem) }
                            ) { contextMenuPos = null; selectedItemForMenu = userItem }
                        }
                    }
                }

                // Multi-Window Floating Layer (all open windows stay alive in memory even when minimized!)
                openWindows.forEach { winState ->
                    key(winState.id) {
                        val activeNote = userItems.firstOrNull { it.id == activeNoteId && !it.inRecycleBin }
                            ?: userItems.firstOrNull { it.type == UserItemType.TEXT_FILE && !it.inRecycleBin }
                        val isBrowser = winState.id in setOf(
                            DesktopWindow.CHROME, DesktopWindow.EDGE, DesktopWindow.YOUTUBE,
                            DesktopWindow.GAME_RUNNER, DesktopWindow.EPIC_GAMES, DesktopWindow.UBISOFT_STORE,
                            DesktopWindow.XBOX_STORE, DesktopWindow.BLUESTACKS
                        )

                        val windowModifier = if (winState.isMinimized) {
                            Modifier.size(0.dp).alpha(0f)
                        } else if (winState.isMaximized) {
                            Modifier.fillMaxSize().zIndex(winState.zOrder.toFloat())
                        } else {
                            val clampedW = winState.widthDp.coerceIn(160f, deskWidthDp.coerceAtLeast(160f))
                            val clampedH = winState.heightDp.coerceIn(125f, deskHeightDp.coerceAtLeast(125f))
                            val clampedX = winState.offsetX.coerceIn(0f, (deskWidthDp - clampedW).coerceAtLeast(0f))
                            val clampedY = winState.offsetY.coerceIn(0f, (deskHeightDp - clampedH).coerceAtLeast(0f))
                            Modifier
                                .offset(x = clampedX.dp, y = clampedY.dp)
                                .size(width = clampedW.dp, height = clampedH.dp)
                                .zIndex(winState.zOrder.toFloat())
                        }

                        Box(
                            modifier = windowModifier.pointerInput(winState.id) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                                        if (ev.type == PointerEventType.Press && !winState.isMinimized) {
                                            bringToFront(winState.id)
                                        }
                                    }
                                }
                            }
                        ) {
                            DraggableResizableWindow(
                                title = if (winState.id == DesktopWindow.NOTEPAD && activeNote != null) "${activeNote.name} — Notepad" else winState.id.title,
                                iconId = iconForWindow(winState.id),
                                palette = palette,
                                isMaximized = winState.isMaximized,
                                noPadding = isBrowser,
                                onDrag = { dxPx, dyPx ->
                                    if (!winState.isMaximized) {
                                        val dx = with(density) { dxPx.toDp().value }
                                        val dy = with(density) { dyPx.toDp().value }
                                        val idx = openWindows.indexOfFirst { it.id == winState.id }
                                        if (idx >= 0) {
                                            val cur = openWindows[idx]
                                            openWindows[idx] = cur.copy(
                                                offsetX = (cur.offsetX + dx).coerceIn(0f, (deskWidthDp - cur.widthDp).coerceAtLeast(0f)),
                                                offsetY = (cur.offsetY + dy).coerceIn(0f, (deskHeightDp - cur.heightDp).coerceAtLeast(0f))
                                            )
                                        }
                                    }
                                },
                                onResize = { dwPx, dhPx ->
                                    if (!winState.isMaximized) {
                                        val dw = with(density) { dwPx.toDp().value }
                                        val dh = with(density) { dhPx.toDp().value }
                                        val idx = openWindows.indexOfFirst { it.id == winState.id }
                                        if (idx >= 0) {
                                            val cur = openWindows[idx]
                                            openWindows[idx] = cur.copy(
                                                widthDp = (cur.widthDp + dw).coerceIn(160f, deskWidthDp.coerceAtLeast(160f)),
                                                heightDp = (cur.heightDp + dh).coerceIn(125f, deskHeightDp.coerceAtLeast(125f))
                                            )
                                        }
                                    }
                                },
                                onCycleSize = { cycleWindowSize(winState.id, deskWidthDp, deskHeightDp) },
                                onMinimize = { minimizeWindow(winState.id) },
                                onToggleMaximize = { toggleMaximize(winState.id) },
                                onClose = { closeWindow(winState.id) }
                            ) {
                                when (winState.id) {
                                    DesktopWindow.THIS_PC -> ThisPcApp(
                                        context, palette, userItems, allGames.size,
                                        { openUserItem(it) },
                                        { openWindow(DesktopWindow.MY_GAMES) },
                                        { openWindow(DesktopWindow.RECYCLE_BIN) },
                                        { moveToRecycleBin(it) }
                                    )
                                    DesktopWindow.RECYCLE_BIN -> RecycleBinApp(
                                        palette, userItems.filter { it.inRecycleBin },
                                        { item -> persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = false) else it }) },
                                        { item -> persistItems(userItems.filterNot { it.id == item.id }) },
                                        { persistItems(userItems.filterNot { it.inRecycleBin }) }
                                    )
                                    DesktopWindow.STORE -> MicrosoftStoreApp(context, palette) { url ->
                                        openWindow(DesktopWindow.CHROME, url)
                                    }
                                    DesktopWindow.CHROME -> InAppWebBrowser(winState.initialUrl, palette.isDark, Color(0xFF4285F4))
                                    DesktopWindow.EDGE -> InAppWebBrowser(winState.initialUrl, palette.isDark, Color(0xFF0078D4))
                                    DesktopWindow.YOUTUBE -> InAppWebBrowser("https://m.youtube.com/", palette.isDark, Color(0xFFFF0000))
                                    DesktopWindow.NOTEPAD -> NotepadApp(palette, activeNote?.name ?: "notes.txt", activeNote?.content.orEmpty()) { txt ->
                                        if (activeNote != null) {
                                            persistItems(userItems.map { if (it.id == activeNote.id) it.copy(content = txt) else it })
                                        } else {
                                            val created = DesktopUserItem(name = "notes.txt", type = UserItemType.TEXT_FILE, content = txt)
                                            activeNoteId = created.id
                                            persistItems(userItems + created)
                                        }
                                    }
                                    DesktopWindow.CALCULATOR -> CalculatorApp(palette)
                                    DesktopWindow.PAINT -> PaintApp(palette)
                                    DesktopWindow.TERMINAL -> TerminalApp(
                                        userItems,
                                        { name, type -> persistItems(userItems + DesktopUserItem(name = name, type = type)) },
                                        { target ->
                                            val m = userItems.firstOrNull { it.name.equals(target, true) && !it.inRecycleBin }
                                            if (m != null) { moveToRecycleBin(m); true } else false
                                        }
                                    )
                                    DesktopWindow.REGISTRY_EDITOR -> RegistryEditorApp(
                                        palette = palette,
                                        registryTree = registryTree,
                                        onUpdateEntry = { path, entry, newData ->
                                            val updated = registryTree.toMutableMap()
                                            updated[path] = updated[path].orEmpty().map {
                                                if (it.name == entry.name) it.copy(data = newData) else it
                                            }
                                            registryTree = updated
                                            CloudPcStorage.saveRegistry(pcPrefs, updated)
                                            if (entry.name == "AppsUseLightTheme") {
                                                val nextTheme = if (newData == "0") PcThemeMode.DARK else PcThemeMode.LIGHT
                                                themeMode = nextTheme
                                                CloudPcStorage.saveThemeMode(pcPrefs, nextTheme)
                                            }
                                        },
                                        onAddEntry = { path, entry ->
                                            val updated = registryTree.toMutableMap()
                                            updated[path] = updated[path].orEmpty() + entry
                                            registryTree = updated
                                            CloudPcStorage.saveRegistry(pcPrefs, updated)
                                        },
                                        onResetDefaults = {
                                            registryTree = defaultRegistryTree
                                            CloudPcStorage.saveRegistry(pcPrefs, defaultRegistryTree)
                                        }
                                    )
                                    DesktopWindow.CONTROL_PANEL -> ControlPanelApp(
                                        palette = palette,
                                        onOpenSettingsSection = { openSettingsAt(it) },
                                        onOpenWindow = { openWindow(it) },
                                        onOpenRunDialog = { runDialogOpen = true },
                                        onShowDesktopToggle = { toggleShowDesktop() },
                                        onRefreshDesktop = { triggerRefresh() }
                                    )
                                    DesktopWindow.EPIC_GAMES -> RealStoreLauncherApp(
                                        context = context,
                                        palette = palette,
                                        brandTitle = "EPIC GAMES",
                                        brandColor = Color(0xFF1F2937),
                                        tabs = listOf(
                                            StoreTab("Store", "https://store.epicgames.com/"),
                                            StoreTab("Free Games", "https://store.epicgames.com/free-games"),
                                            StoreTab("Discover", "https://store.epicgames.com/browse")
                                        ),
                                        onOpenExternal = { url -> openWindow(DesktopWindow.CHROME, url) }
                                    )
                                    DesktopWindow.UBISOFT_STORE -> RealStoreLauncherApp(
                                        context = context,
                                        palette = palette,
                                        brandTitle = "UBISOFT",
                                        brandColor = Color(0xFF0070FF),
                                        tabs = listOf(
                                            StoreTab("Store", "https://store.ubisoft.com/"),
                                            StoreTab("Free", "https://www.ubisoft.com/en-us/games/free"),
                                            StoreTab("Ubisoft+", "https://store.ubisoft.com/ubisoftplus")
                                        ),
                                        onOpenExternal = { url -> openWindow(DesktopWindow.CHROME, url) }
                                    )
                                    DesktopWindow.XBOX_STORE -> RealStoreLauncherApp(
                                        context = context,
                                        palette = palette,
                                        brandTitle = "XBOX",
                                        brandColor = Color(0xFF107C10),
                                        tabs = listOf(
                                            StoreTab("Cloud Play", "https://www.xbox.com/play"),
                                            StoreTab("Xbox Store", "https://www.xbox.com/games/store"),
                                            StoreTab("Game Pass", "https://www.xbox.com/xbox-game-pass")
                                        ),
                                        onOpenExternal = { url -> openWindow(DesktopWindow.CHROME, url) }
                                    )
                                    DesktopWindow.BLUESTACKS -> BlueStacksApp(
                                        context = context,
                                        palette = palette,
                                        keyBindings = ffKeyBindings,
                                        lastPressedKey = lastPressedKey,
                                        onSaveKeyBindings = { next ->
                                            ffKeyBindings = next
                                            CloudPcStorage.saveKeyMap(pcPrefs, next)
                                        },
                                        onToggleMaximize = { toggleMaximize(DesktopWindow.BLUESTACKS) },
                                        onOpenStore = { url -> openWindow(DesktopWindow.CHROME, url) }
                                    )
                                    DesktopWindow.MY_GAMES -> GamesExplorerApp(palette, allGames) { game -> launchGameInPc(game) }
                                    DesktopWindow.GAME_RUNNER -> CloudPcGamePlayerApp(
                                        game = activeGameForPlayer,
                                        palette = palette,
                                        gameModeEnabled = gameModeEnabled,
                                        onToggleMaximize = { toggleMaximize(DesktopWindow.GAME_RUNNER) },
                                        onLaunchSteamLink = onLaunchSteamLink,
                                        onLaunchMoonlight = onLaunchMoonlight,
                                        onOpenRdp = { openWindow(DesktopWindow.RDP) },
                                        onLaunchOpenNow = onLaunchOpenNow,
                                        onOpenThreeACloud = onOpenThreeACloud,
                                        onOpenCloudUrl = { url -> openWindow(DesktopWindow.CHROME, url) }
                                    )
                                    DesktopWindow.EXE_RUNNER -> WinlatorRealStudioContent(
                                        isDarkMode = palette.isDark,
                                        accentColor = palette.accent,
                                        onOpenExternalUrl = { url -> openWindow(DesktopWindow.CHROME, url) },
                                        onOpenRemotePc = { openWindow(DesktopWindow.RDP) },
                                        onCopyConfig = { label, summary ->
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText(label, summary))
                                            shortcutToast = "$label copied"
                                        },
                                        onLaunchGtaVCloud = {
                                            launchGameInPc(
                                                allGames.firstOrNull {
                                                    it.id == "gta_v" || it.title.contains("Grand Theft Auto", true)
                                                }
                                            )
                                        }
                                    )
                                    DesktopWindow.CODE_STUDIO -> CodeStudioApp(palette)
                                    DesktopWindow.EDIT_STUDIO -> PhotoEditStudioApp(palette)
                                    DesktopWindow.READER_STUDIO -> ReaderStudioApp(palette)
                                    DesktopWindow.RDP -> RdpConnectionApp(
                                        palette, rdpHost, rdpPort, rdpUser, rdpStatusMsg, rdpTesting, rdpOnline,
                                        LaunchBridge.isPackageInstalled(context, LaunchBridge.RDP_PACKAGE),
                                        { rdpHost = it }, { rdpPort = it }, { rdpUser = it },
                                        { probeRdpPort() }, { launchRealRdp() }, { showHostDialog = true },
                                        { url -> openWindow(DesktopWindow.CHROME, url) },
                                        onLaunchOpenNow = onLaunchOpenNow,
                                        onOpenThreeACloud = onOpenThreeACloud,
                                        onLaunchSteamLink = onLaunchSteamLink,
                                        onLaunchMoonlight = onLaunchMoonlight
                                    )
                                    DesktopWindow.TASK_MANAGER -> TaskManagerApp(
                                        context, palette, networkTestState, connectedDevices,
                                        onRunSpeedTest, { showHostDialog = true }, onLaunchMoonlight
                                    )
                                    DesktopWindow.SETTINGS -> WindowsSettingsApp(
                                        context = context,
                                        palette = palette,
                                        pcName = pcName,
                                        initialSection = settingsSectionRequest,
                                        themeMode = themeMode,
                                        wallpaperIndex = wallpaperIndex,
                                        cursorEnabled = cursorEnabled,
                                        cursorStyle = cursorStyle,
                                        cursorColorArgb = cursorColorArgb,
                                        cursorSizeScale = cursorSizeScale,
                                        touchIndicatorEnabled = touchIndicatorEnabled,
                                        focusAssistEnabled = focusAssistEnabled,
                                        nightLightEnabled = nightLightEnabled,
                                        gameModeEnabled = gameModeEnabled,
                                        showDesktopIcons = showDesktopIcons,
                                        connectedDevices = connectedDevices,
                                        rdpUser = rdpUser,
                                        rdpHost = rdpHost,
                                        registryPolicyVisibility = registryPolicyVisibility,
                                        onRenamePc = { pcName = it.trim().ifBlank { "PlayVerse-PC" }; CloudPcStorage.savePcName(pcPrefs, pcName) },
                                        onSelectTheme = { m -> themeMode = m; CloudPcStorage.saveThemeMode(pcPrefs, m) },
                                        onSelectWallpaper = { idx -> wallpaperIndex = idx; CloudPcStorage.saveWallpaperIndex(pcPrefs, idx) },
                                        onToggleCursor = { cursorEnabled = it },
                                        onSelectCursorStyle = { s -> cursorStyle = s; CloudPcStorage.saveCursorStyle(pcPrefs, s) },
                                        onSelectCursorColor = { c -> cursorColorArgb = c; CloudPcStorage.saveCursorColor(pcPrefs, c) },
                                        onChangeCursorSize = { sc -> cursorSizeScale = sc; CloudPcStorage.saveCursorSize(pcPrefs, sc) },
                                        onToggleTouchIndicator = { en -> touchIndicatorEnabled = en; CloudPcStorage.saveTouchIndicator(pcPrefs, en) },
                                        onToggleFocusAssist = { en -> focusAssistEnabled = en; CloudPcStorage.saveFocusAssist(pcPrefs, en) },
                                        onToggleNightLight = { en -> nightLightEnabled = en; CloudPcStorage.saveNightLight(pcPrefs, en) },
                                        onToggleGameMode = { en -> gameModeEnabled = en; CloudPcStorage.saveGameMode(pcPrefs, en) },
                                        onToggleDesktopIcons = { show -> showDesktopIcons = show; CloudPcStorage.saveShowDesktopIcons(pcPrefs, show) },
                                        onRunSpeedTest = onRunSpeedTest,
                                        onOpenRdp = { openWindow(DesktopWindow.RDP) },
                                        onOpenRegedit = { openWindow(DesktopWindow.REGISTRY_EDITOR) },
                                        onOpenBrowser = { url -> openWindow(DesktopWindow.CHROME, url) },
                                        onPlayGtaDemo = { launchGameInPc(allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) }) },
                                        onLaunchSteamLink = onLaunchSteamLink,
                                        onLaunchMoonlight = onLaunchMoonlight
                                    )
                                }
                            }
                        }
                    }
                }

                // GameHub Translucent Frosted Xbox Virtual Gamepad Overlay (center stays click-through for apps & games!)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showGamepadOverlay,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize().zIndex(850f)
                ) {
                    GameHubGamepadOverlay(
                        opacity = prefs.touchControlOpacity,
                        onLeftStickMove = { nx, ny ->
                            val maxW = rootSize.width.toFloat().coerceAtLeast(1f)
                            val maxH = rootSize.height.toFloat().coerceAtLeast(1f)
                            cursorPos = Offset(
                                (cursorPos.x + nx * 10f).coerceIn(0f, maxW),
                                (cursorPos.y + ny * 10f).coerceIn(0f, maxH)
                            )
                            onGamepadInput("Left Stick (${"%.1f".format(nx)}, ${"%.1f".format(ny)})")
                        },
                        onRightStickMove = { nx, ny ->
                            val maxW = rootSize.width.toFloat().coerceAtLeast(1f)
                            val maxH = rootSize.height.toFloat().coerceAtLeast(1f)
                            cursorPos = Offset(
                                (cursorPos.x + nx * 18f).coerceIn(0f, maxW),
                                (cursorPos.y + ny * 18f).coerceIn(0f, maxH)
                            )
                            onGamepadInput("Mouse Stick (${"%.1f".format(nx)}, ${"%.1f".format(ny)})")
                        },
                        onDpadStep = { dx, dy ->
                            val maxW = rootSize.width.toFloat().coerceAtLeast(1f)
                            val maxH = rootSize.height.toFloat().coerceAtLeast(1f)
                            cursorPos = Offset(
                                (cursorPos.x + dx).coerceIn(0f, maxW),
                                (cursorPos.y + dy).coerceIn(0f, maxH)
                            )
                        },
                        onButtonAction = { btn ->
                            onGamepadInput("GameHub $btn")
                            when (btn) {
                                "A" -> {
                                    if (openWindows.isEmpty() && !startMenuOpen) {
                                        openWindow(DesktopWindow.MY_GAMES)
                                        shortcutToast = "A → Games Library"
                                    } else {
                                        shortcutToast = "A → Select"
                                    }
                                }
                                "B" -> {
                                    when {
                                        contextMenuPos != null -> contextMenuPos = null
                                        searchOpen -> searchOpen = false
                                        startMenuOpen -> startMenuOpen = false
                                        openWindows.any { !it.isMinimized } -> {
                                            openWindows.filter { !it.isMinimized }.maxByOrNull { it.zOrder }?.let { minimizeWindow(it.id) }
                                            shortcutToast = "B → Minimized Window"
                                        }
                                        else -> shortcutToast = "B → Back"
                                    }
                                }
                                "X" -> {
                                    searchOpen = !searchOpen
                                    startMenuOpen = false
                                    shortcutToast = "X → Search Apps & Games"
                                }
                                "Y" -> {
                                    openWindow(DesktopWindow.MY_GAMES)
                                    shortcutToast = "Y → Play Verse Games"
                                }
                                "LT" -> {
                                    openWindow(DesktopWindow.CHROME)
                                    shortcutToast = "LT → Browser"
                                }
                                "RT" -> {
                                    val featured = allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) } ?: allGames.firstOrNull()
                                    launchGameInPc(featured)
                                    shortcutToast = "RT → Play ${featured?.title ?: "Game"}"
                                }
                                "LB", "RB" -> cycleNextWindow()
                                "L3" -> {
                                    showDesktopIcons = !showDesktopIcons
                                    shortcutToast = if (showDesktopIcons) "L3 → Icons Shown" else "L3 → Clean Wallpaper"
                                }
                                "R3" -> {
                                    cursorEnabled = !cursorEnabled
                                    shortcutToast = if (cursorEnabled) "R3 → Cursor On" else "R3 → Cursor Off"
                                }
                            }
                        },
                        onToggleView = { toggleShowDesktop() },
                        onToggleMenu = {
                            startMenuOpen = !startMenuOpen
                            searchOpen = false
                            contextMenuPos = null
                        }
                    )
                }

                // Windows 11 24H2/25H2 Start Menu (always above open windows)
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter).zIndex(999f)
                ) {
                    Windows11StartMenu(
                        palette = palette,
                        userName = rdpUser.ifBlank { "Play Verse User" },
                        systemIcons = systemIcons,
                        pinnedStartIds = pinnedStartIds,
                        pinnedTaskbarWindows = pinnedTaskbarWindows,
                        recentFiles = desktopUserItems,
                        featuredGames = listOfNotNull(allGames.firstOrNull { it.title.contains("Grand Theft Auto", true) } ?: allGames.firstOrNull()),
                        openWindowCount = openWindows.size,
                        recycleCount = recycleCount,
                        onTogglePinStart = { id ->
                            val next = if (id in pinnedStartIds) pinnedStartIds - id else pinnedStartIds + id
                            pinnedStartIds = next
                            CloudPcStorage.savePinnedStart(pcPrefs, next)
                        },
                        onTogglePinTaskbar = { win ->
                            val next = if (win in pinnedTaskbarWindows) pinnedTaskbarWindows - win else pinnedTaskbarWindows + win
                            pinnedTaskbarWindows = next
                            CloudPcStorage.savePinnedTaskbar(pcPrefs, next)
                        },
                        onOpenAppSettings = { openSettingsAt(SettingsSection.APPS) },
                        onOpenFile = { openUserItem(it) },
                        onLaunchGame = { launchGameInPc(it) },
                        onOpenFolder = { openWindow(DesktopWindow.THIS_PC) },
                        onOpenSettings = { openSettingsAt(SettingsSection.SYSTEM) },
                        onCloseAllWindows = { closeAllWindows() },
                        onExitPc = onExit
                    )
                }

                // Search Popup
                androidx.compose.animation.AnimatedVisibility(
                    visible = searchOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter).zIndex(999f)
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
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { item.onOpen() }.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PcAppIcon(item.iconId, size = 20.dp)
                                        Text(item.label, fontSize = 12.sp, color = palette.textPrimary)
                                    }
                                }
                                items(allGames.filter { it.title.contains(searchQuery, true) }.take(4)) { g ->
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { searchOpen = false; onOpenGameDetails(g) }.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PcAppIcon("pc_explorer", size = 20.dp)
                                        Text(g.title, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Desktop Item Menu
                selectedItemForMenu?.let { item ->
                    Surface(
                        modifier = Modifier.align(Alignment.Center).width(220.dp).zIndex(1000f),
                        shape = RoundedCornerShape(10.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 12.dp
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(8.dp))
                            HorizontalDivider(color = palette.border)
                            ContextMenuItem("Open", Icons.Outlined.Description, palette.accent, palette.textPrimary) { openUserItem(item) }
                            ContextMenuItem("Rename", Icons.Rounded.Edit, palette.textPrimary, palette.textPrimary) { renameDraft = item.name; renameTarget = item; selectedItemForMenu = null }
                            ContextMenuItem("Move to Recycle Bin", Icons.Rounded.DeleteOutline, WinDangerRed, palette.textPrimary) { moveToRecycleBin(item) }
                        }
                    }
                }
            }

            // Centered Windows 11 Taskbar showing live open / minimized indicators!
            Surface(modifier = Modifier.fillMaxWidth().height(48.dp), color = taskbarBg, border = BorderStroke(0.6.dp, taskbarBorder)) {
                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    Row(
                        modifier = Modifier.align(Alignment.Center).horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TaskbarAppButton("pc_start", "Start", startMenuOpen, false, palette, "pc_start_btn") {
                            startMenuOpen = !startMenuOpen; searchOpen = false; contextMenuPos = null
                        }
                        IconButton(onClick = { searchOpen = !searchOpen; startMenuOpen = false; contextMenuPos = null }, modifier = Modifier.size(38.dp).testTag("pc_search_btn")) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                        }
                        pinnedTaskbarWindows.forEach { win ->
                            val state = openWindows.firstOrNull { it.id == win }
                            val isOpen = state != null
                            val isFocused = state != null && !state.isMinimized
                            TaskbarAppButton(iconForWindow(win), win.title, isFocused, isOpen, palette) { toggleTaskbarWindow(win) }
                        }
                        // Dynamically show any other open window on taskbar
                        openWindows.filter { it.id !in pinnedTaskbarWindows }.forEach { extra ->
                            TaskbarAppButton(iconForWindow(extra.id), extra.id.title, !extra.isMinimized, true, palette) {
                                toggleTaskbarWindow(extra.id)
                            }
                        }
                    }

                    Row(modifier = Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = { showGamepadOverlay = !showGamepadOverlay }, modifier = Modifier.size(34.dp).testTag("gamehub_gamepad_toggle")) {
                            Icon(
                                Icons.Rounded.SportsEsports,
                                contentDescription = "Toggle GameHub Virtual Gamepad",
                                tint = if (showGamepadOverlay) Color(0xFFA855F7) else palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { cursorEnabled = !cursorEnabled }, modifier = Modifier.size(34.dp).testTag("pc_cursor_toggle")) {
                            Icon(Icons.Rounded.Mouse, contentDescription = "Toggle custom cursor", tint = if (cursorEnabled) palette.accent else palette.textSecondary, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { if (openWindows.isEmpty()) openWindow(DesktopWindow.NOTEPAD); keyboardController?.show() }, modifier = Modifier.size(34.dp).testTag("pc_keyboard_toggle")) {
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

        // Right-Click / Long-Press Context Menu
        contextMenuPos?.let { rawPos ->
            val maxX = (rootSize.width - 560).coerceAtLeast(16)
            val maxY = (rootSize.height - 720).coerceAtLeast(16)
            Surface(
                modifier = Modifier
                    .offset { IntOffset(rawPos.x.roundToInt().coerceIn(8, maxX), rawPos.y.roundToInt().coerceIn(8, maxY)) }
                    .width(214.dp)
                    .zIndex(1200f)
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
                    ContextMenuItem("Run (Win+R)", Icons.Outlined.Terminal, palette.accent, palette.textPrimary) { contextMenuPos = null; runDialogOpen = true }
                    ContextMenuItem("Control Panel", Icons.Outlined.Settings, palette.accent, palette.textPrimary) { openWindow(DesktopWindow.CONTROL_PANEL) }
                    ContextMenuItem("Open Terminal", Icons.Outlined.Terminal, palette.textPrimary, palette.textPrimary) { openWindow(DesktopWindow.TERMINAL) }
                    ContextMenuItem("This PC", Icons.Rounded.Computer, palette.accent, palette.textPrimary) { openWindow(DesktopWindow.THIS_PC) }
                    ContextMenuItem("Recycle Bin ($recycleCount)", Icons.Outlined.Delete, palette.accent, palette.textPrimary) { openWindow(DesktopWindow.RECYCLE_BIN) }
                    if (openWindows.isNotEmpty()) {
                        ContextMenuItem("Close All Windows", Icons.Outlined.ClearAll, WinDangerRed, palette.textPrimary) { closeAllWindows() }
                    }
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

        // Keyboard Shortcut Toast
        shortcutToast?.let { toast ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF1A1F26).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp).zIndex(1400f)
            ) {
                Text(toast, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
            }
        }

        // Authentic Windows Run Dialog (Win+R)
        if (runDialogOpen) {
            AlertDialog(
                onDismissRequest = { runDialogOpen = false },
                containerColor = palette.card,
                title = { Text("Run", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Type the name of a program, folder, or command (cmd, regedit, control, calc, epic, ubisoft, xbox, bluestacks, gtav):", fontSize = 10.sp, color = palette.textSecondary)
                        OutlinedTextField(
                            value = runCmdDraft,
                            onValueChange = { runCmdDraft = it },
                            label = { Text("Open:") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("win_run_input")
                        )
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("control", "regedit", "cmd", "epic", "xbox", "bluestacks", "gtav").forEach { preset ->
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = palette.surfaceAlt,
                                    border = BorderStroke(0.6.dp, palette.border),
                                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).clickable { runCmdDraft = preset }
                                ) {
                                    Text(preset, fontSize = 9.sp, color = palette.accent, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { executeRunCommand(runCmdDraft) }, colors = ButtonDefaults.buttonColors(containerColor = palette.accent)) {
                        Text("OK", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { runDialogOpen = false }) { Text("Cancel") }
                }
            )
        }

        if (nightLightEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFF8C00).copy(alpha = 0.14f)))
        }
        if (touchIndicatorEnabled) {
            touchRingPos?.let { pos ->
                Canvas(modifier = Modifier.offset { IntOffset((pos.x - 24f).roundToInt(), (pos.y - 24f).roundToInt()) }.size(26.dp)) {
                    drawCircle(color = Color.White.copy(alpha = 0.35f))
                    drawCircle(color = Color(0xFF60CDFF).copy(alpha = 0.85f), style = Stroke(width = 3f))
                }
            }
        }
        if (cursorEnabled) {
            VirtualMouseCursor(offset = cursorPos, style = cursorStyle, customColor = Color(cursorColorArgb), sizeScale = cursorSizeScale)
        }
        VirtualDesktopConnectorOverlay(
            visible = !isVirtualDesktopConnected,
            target = if (gameHubMode) VirtualDesktopTarget.GAMEHUB_DESKTOP else VirtualDesktopTarget.CLOUD_PC,
            onConnected = { isVirtualDesktopConnected = true }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DraggableResizableWindow(
    title: String,
    iconId: String,
    palette: WinPalette,
    isMaximized: Boolean,
    noPadding: Boolean,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onCycleSize: () -> Unit,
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
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Draggable Windows 11 Title Bar (double-tap to maximize/restore!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(palette.surfaceAlt)
                        .combinedClickable(
                            interactionSource = null,
                            indication = null,
                            onClick = {},
                            onDoubleClick = onToggleMaximize
                        )
                        .pointerInput(isMaximized) {
                            if (!isMaximized) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount.x, dragAmount.y)
                                }
                            }
                        }
                        .padding(start = 10.dp, end = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.weight(1f)) {
                        PcAppIcon(iconId = iconId, size = 15.dp)
                        Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // One-tap S / M / L window resize cycle button
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = palette.accent.copy(alpha = 0.14f),
                            modifier = Modifier
                                .padding(end = 3.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onCycleSize)
                        ) {
                            Text(
                                text = "Size",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(onClick = onMinimize, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Minimize window", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = onToggleMaximize, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.CropSquare, contentDescription = "Maximize or restore window", tint = palette.textPrimary, modifier = Modifier.size(13.dp))
                        }
                        IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close window", tint = WinDangerRed, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxSize().then(if (noPadding) Modifier else Modifier.padding(10.dp))) {
                    content()
                }
            }

            if (!isMaximized) {
                // Right-edge resize drag strip
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(12.dp)
                        .fillMaxHeight()
                        .padding(vertical = 36.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onResize(dragAmount.x, 0f)
                            }
                        }
                )
                // Bottom-edge resize drag strip
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(12.dp)
                        .padding(horizontal = 32.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onResize(0f, dragAmount.y)
                            }
                        }
                )
                // Easy-to-grab Bottom-Right Corner Resize Grip Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onResize(dragAmount.x, dragAmount.y)
                            }
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Canvas(modifier = Modifier.size(16.dp).padding(2.dp)) {
                        val c = palette.accent.copy(alpha = 0.85f)
                        drawLine(c, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 2.6f)
                        drawLine(c, Offset(size.width, size.height * 0.45f), Offset(size.width * 0.45f, size.height), strokeWidth = 2.6f)
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowsBloomWallpaper(modifier: Modifier = Modifier, isDark: Boolean) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) listOf(Color(0xFF030B1A), Color(0xFF051833), Color(0xFF020914))
                else listOf(Color(0xFFCAE1F8), Color(0xFFB3D2F2), Color(0xFF9EC5EE)),
                start = Offset.Zero, end = Offset(w, h)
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
    label: String, iconId: String, hasTrash: Boolean, badgeCount: Int, isDark: Boolean, testTag: String,
    onClick: () -> Unit, onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(2.dp).testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box {
            PcAppIcon(iconId = iconId, size = 32.dp, hasTrash = hasTrash)
            if (badgeCount > 0) {
                Box(modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-3).dp).size(15.dp).clip(CircleShape).background(WinDangerRed), contentAlignment = Alignment.Center) {
                    Text(badgeCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(shape = RoundedCornerShape(3.dp), color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.30f)) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
        }
    }
}

@Composable
private fun ContextMenuItem(label: String, icon: ImageVector, iconTint: Color, textColor: Color, tag: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp).then(if (tag != null) Modifier.testTag(tag) else Modifier),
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
    focused: Boolean,
    isOpen: Boolean,
    palette: WinPalette,
    tag: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (focused) palette.accent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PcAppIcon(iconId = iconId, size = 21.dp)
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (focused) 14.dp else if (isOpen) 6.dp else 0.dp)
                .height(2.dp)
                .clip(CircleShape)
                .background(if (focused) palette.accent else palette.textSecondary)
        )
    }
}

@Composable
private fun VirtualMouseCursor(offset: Offset, style: PcCursorStyle, customColor: Color, sizeScale: Float) {
    val sz = (26f * sizeScale.coerceIn(0.75f, 2.0f)).dp
    Canvas(modifier = Modifier.offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }.size(sz)) {
        val w = size.width; val h = size.height
        val pointer = Path().apply {
            moveTo(0f, 0f); lineTo(0f, h * 0.78f); lineTo(w * 0.24f, h * 0.59f)
            lineTo(w * 0.41f, h * 0.88f); lineTo(w * 0.53f, h * 0.81f)
            lineTo(w * 0.36f, h * 0.52f); lineTo(w * 0.64f, h * 0.52f); close()
        }
        when (style) {
            PcCursorStyle.WHITE -> {
                drawPath(pointer, color = Color.White)
                drawPath(pointer, color = Color(0xFF1A1A1A), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
            }
            PcCursorStyle.BLACK -> {
                drawPath(pointer, color = Color(0xFF1A1A1A))
                drawPath(pointer, color = Color.White, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
            }
            PcCursorStyle.INVERTED -> {
                drawPath(pointer, color = Color(0xFFE5F2FF))
                drawPath(pointer, color = Color(0xFF005A9E), style = Stroke(width = 3.2f, join = StrokeJoin.Round))
            }
            PcCursorStyle.CUSTOM -> {
                drawPath(pointer, color = customColor)
                drawPath(pointer, color = Color(0xFF1A1A1A), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
            }
        }
    }
}

private tailrec fun Context.findPcActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPcActivity()
    else -> null
}
