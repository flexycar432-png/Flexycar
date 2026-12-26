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
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.layout.onSizeChanged
import com.example.data.launch.LaunchBridge
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.PlayVerseEmblem
import com.example.ui.components.StatusPill
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

/**
 * Full-screen Windows 11-inspired interactive DEMO Cloud PC workspace:
 * - Bloom Blue procedural wallpaper (plus 4 switchable gaming wallpapers)
 * - Right-click (physical mouse) & long-press context menu: Refresh, New Folder, New Text File, Settings
 * - Working persistent Desktop files/folders + Recycle Bin (Restore / Delete Forever / Empty Bin)
 * - Centered Windows 11-style taskbar with Start, Search, This PC, Chrome, Edge, MS Store, Notepad, RDP, Settings
 * - Single blue-green gaming mouse cursor (suppresses Android's default white pointer via TYPE_NULL)
 * - Real Microsoft RDP launcher for connecting an actual Windows 10/11 PC or Cloud VM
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
    val primary = MaterialTheme.colorScheme.primary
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

    var activeWindow by remember { mutableStateOf<DesktopWindow?>(null) }
    var startMenuOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showHostDialog by remember { mutableStateOf(false) }
    var wallpaperIndex by remember { mutableIntStateOf(CloudPcStorage.loadWallpaperIndex(pcPrefs)) }
    var clock by remember { mutableStateOf(formatPcTime()) }
    var dateStr by remember { mutableStateOf(formatPcDate()) }
    var desktopRefreshing by remember { mutableStateOf(false) }
    var rootSize by remember { mutableStateOf(IntSize(1920, 1080)) }

    // Persistent user desktop items & Recycle Bin
    var userItems by remember { mutableStateOf(CloudPcStorage.loadUserItems(pcPrefs)) }
    var activeNoteId by remember { mutableStateOf(userItems.firstOrNull { it.type == UserItemType.TEXT_FILE && !it.inRecycleBin }?.id) }

    // Context menus & creation dialogs
    var contextMenuPos by remember { mutableStateOf<Offset?>(null) }
    var selectedItemForMenu by remember { mutableStateOf<DesktopUserItem?>(null) }
    var createDialogType by remember { mutableStateOf<UserItemType?>(null) }
    var createNameDraft by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<DesktopUserItem?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    // Saved real Windows 10/11 RDP connection info
    var rdpHost by remember { mutableStateOf(CloudPcStorage.loadRdpHost(pcPrefs)) }
    var rdpPort by remember { mutableStateOf(CloudPcStorage.loadRdpPort(pcPrefs)) }
    var rdpUser by remember { mutableStateOf(CloudPcStorage.loadRdpUser(pcPrefs)) }
    var rdpStatusMsg by remember { mutableStateOf<String?>(null) }
    var rdpTesting by remember { mutableStateOf(false) }
    var rdpOnline by remember { mutableStateOf(false) }

    // Single blue-green gaming cursor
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
            delay(220)
            desktopRefreshing = false
        }
    }

    fun moveToRecycleBin(item: DesktopUserItem) {
        persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = true) else it })
        selectedItemForMenu = null
    }

    fun restoreFromBin(item: DesktopUserItem) {
        persistItems(userItems.map { if (it.id == item.id) it.copy(inRecycleBin = false) else it })
    }

    fun deleteForever(item: DesktopUserItem) {
        persistItems(userItems.filterNot { it.id == item.id })
    }

    fun emptyRecycleBin() {
        persistItems(userItems.filterNot { it.inRecycleBin })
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

    fun openWindow(win: DesktopWindow) {
        activeWindow = win
        startMenuOpen = false
        searchOpen = false
        contextMenuPos = null
        selectedItemForMenu = null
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
            containerColor = Color(0xFF10171C),
            title = {
                Text(
                    if (type == UserItemType.FOLDER) "Create New Folder" else "Create New Text File",
                    color = Color.White
                )
            },
            text = {
                OutlinedTextField(
                    value = createNameDraft,
                    onValueChange = { createNameDraft = it },
                    label = { Text(if (type == UserItemType.FOLDER) "Folder name" else "File name (.txt)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val raw = createNameDraft.trim().ifEmpty {
                        if (type == UserItemType.FOLDER) "New Folder" else "New File.txt"
                    }
                    val finalName = if (type == UserItemType.TEXT_FILE && !raw.endsWith(".txt", true)) "$raw.txt" else raw
                    val created = DesktopUserItem(
                        name = finalName,
                        type = type,
                        content = if (type == UserItemType.TEXT_FILE) "" else "Folder"
                    )
                    persistItems(userItems + created)
                    createDialogType = null
                    createNameDraft = ""
                    if (type == UserItemType.TEXT_FILE) {
                        activeNoteId = created.id
                        activeWindow = DesktopWindow.NOTEPAD
                    }
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { createDialogType = null }) { Text("Cancel") }
            }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = Color(0xFF10171C),
            title = { Text("Rename", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("New name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = renameDraft.trim()
                    if (trimmed.isNotEmpty()) {
                        persistItems(userItems.map { if (it.id == target.id) it.copy(name = trimmed) else it })
                    }
                    renameTarget = null
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    val recycleCount = remember(userItems) { userItems.count { it.inRecycleBin } }
    val desktopUserItems = remember(userItems) { userItems.filter { !it.inRecycleBin } }
    val currentWallpaper = pcWallpaperOptions[wallpaperIndex]
    val isLightBloom = currentWallpaper.drawableRes == null
    val iconTextColor = Color.White
    val iconBadgeBg = if (isLightBloom) Color(0xFF0A2444).copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.62f)

    val systemIcons = remember(primary, recycleCount) {
        listOf(
            DesktopSystemIcon("pc_this_pc", "This PC", SteamCyan, DesktopWindow.THIS_PC) { openWindow(DesktopWindow.THIS_PC) },
            DesktopSystemIcon("pc_recycle_bin", "Recycle Bin", Color(0xFF90CAF9), DesktopWindow.RECYCLE_BIN, recycleCount) { openWindow(DesktopWindow.RECYCLE_BIN) },
            DesktopSystemIcon("pc_chrome", "Chrome", DemoAmber, DesktopWindow.CHROME) { openWindow(DesktopWindow.CHROME) },
            DesktopSystemIcon("pc_edge", "Edge", SteamCyan, DesktopWindow.EDGE) { openWindow(DesktopWindow.EDGE) },
            DesktopSystemIcon("pc_ms_store", "MS Store", Color(0xFF4FC3F7), DesktopWindow.STORE) { openWindow(DesktopWindow.STORE) },
            DesktopSystemIcon("pc_notepad", "Notepad", Color(0xFF90CAF9), DesktopWindow.NOTEPAD) { openWindow(DesktopWindow.NOTEPAD) },
            DesktopSystemIcon("pc_calc", "Calculator", primary, DesktopWindow.CALCULATOR) { openWindow(DesktopWindow.CALCULATOR) },
            DesktopSystemIcon("pc_explorer", "My Games", DemoAmber, DesktopWindow.MY_GAMES) { openWindow(DesktopWindow.MY_GAMES) },
            DesktopSystemIcon("pc_steam", "Steam", SteamCyan, null) { LaunchBridge.openSteamLogin(context) },
            DesktopSystemIcon("pc_rdp", "Win RDP", SteamCyan, DesktopWindow.RDP) { openWindow(DesktopWindow.RDP) },
            DesktopSystemIcon("pc_task", "Task Mgr", OnlineGreen, DesktopWindow.TASK_MANAGER) { openWindow(DesktopWindow.TASK_MANAGER); onRunSpeedTest() },
            DesktopSystemIcon("pc_settings", "Settings", Color(0xFFB0BEC5), DesktopWindow.SETTINGS) { openWindow(DesktopWindow.SETTINGS) }
        )
    }

    val iconVectorFor: (String) -> ImageVector = { id ->
        when (id) {
            "pc_this_pc" -> Icons.Rounded.Computer
            "pc_recycle_bin" -> Icons.Outlined.Delete
            "pc_chrome" -> Icons.Rounded.Public
            "pc_edge" -> Icons.Rounded.Language
            "pc_ms_store" -> Icons.Rounded.Store
            "pc_notepad" -> Icons.Outlined.Description
            "pc_calc" -> Icons.Outlined.Calculate
            "pc_explorer" -> Icons.Rounded.SportsEsports
            "pc_steam" -> Icons.Rounded.DesktopWindows
            "pc_rdp" -> Icons.Rounded.DesktopWindows
            "pc_task" -> Icons.Outlined.Speed
            else -> Icons.Outlined.Settings
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it }
            .background(Color(0xFF0A1B33))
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

                        // Real physical mouse right-click opens Windows context menu at the pointer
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
        // Wallpaper layer (Windows 11-style Bloom Blue OR selected gaming wallpaper)
        if (currentWallpaper.drawableRes == null) {
            WindowsBloomWallpaper(modifier = Modifier.fillMaxSize())
        } else {
            PlayVerseArtworkImage(
                drawableRes = currentWallpaper.drawableRes,
                contentDescription = "Cloud PC wallpaper: ${currentWallpaper.label}",
                modifier = Modifier.fillMaxSize().alpha(0.72f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color.Black.copy(alpha = 0.52f), Color(0xFF051109).copy(alpha = 0.28f), Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
        ) {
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
                StatusPill(
                    text = when {
                        rdpOnline -> "RDP ONLINE"
                        isLiveHost -> "LIVE HOST • ${(hostStatus as HostStatusState.Online).latencyMs}ms"
                        else -> "DEMO CLOUD PC"
                    },
                    dotColor = if (rdpOnline || isLiveHost) OnlineGreen else DemoAmber,
                    containerColor = if (rdpOnline || isLiveHost) Color(0xFF0D2818).copy(alpha = 0.90f) else DemoAmberBg.copy(alpha = 0.92f),
                    textColor = if (rdpOnline || isLiveHost) OnlineGreen else DemoAmber,
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                // Left Desktop Icons Grid (System apps + user-created files/folders)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .width(234.dp)
                        .fillMaxHeight()
                        .alpha(if (desktopRefreshing) 0.3f else 1f)
                        .align(Alignment.TopStart),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items(systemIcons, key = { it.id }) { item ->
                        DesktopShortcutTile(
                            label = item.label,
                            icon = iconVectorFor(item.id),
                            accent = item.accent,
                            bg = iconBadgeBg,
                            labelColor = iconTextColor,
                            badgeCount = item.badgeCount,
                            testTag = item.id,
                            onClick = item.onOpen,
                            onLongClick = {
                                contextMenuPos = cursorPos
                                selectedItemForMenu = null
                            }
                        )
                    }
                    items(desktopUserItems, key = { "u_${it.id}" }) { userItem ->
                        DesktopShortcutTile(
                            label = userItem.name,
                            icon = if (userItem.type == UserItemType.FOLDER) Icons.Outlined.Folder else Icons.Outlined.Description,
                            accent = if (userItem.type == UserItemType.FOLDER) DemoAmber else Color(0xFFE1F5FE),
                            bg = iconBadgeBg,
                            labelColor = iconTextColor,
                            badgeCount = 0,
                            testTag = "user_item_${userItem.id}",
                            onClick = { openUserItem(userItem) },
                            onLongClick = {
                                contextMenuPos = null
                                selectedItemForMenu = userItem
                            }
                        )
                    }
                }

                // Active App Window
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeWindow != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 240.dp, end = 6.dp, top = 26.dp, bottom = 4.dp)
                ) {
                    activeWindow?.let { win ->
                        val activeNote = userItems.firstOrNull { it.id == activeNoteId && !it.inRecycleBin }
                            ?: userItems.firstOrNull { it.type == UserItemType.TEXT_FILE && !it.inRecycleBin }
                        DesktopWindowFrame(
                            title = if (win == DesktopWindow.NOTEPAD && activeNote != null) "Notepad — ${activeNote.name}" else win.title,
                            accent = if (win == DesktopWindow.RDP || win == DesktopWindow.THIS_PC) SteamCyan else primary,
                            onClose = { activeWindow = null }
                        ) {
                            when (win) {
                                DesktopWindow.THIS_PC -> ThisPcApp(
                                    context = context,
                                    userItems = userItems,
                                    gamesCount = allGames.size,
                                    onOpenItem = { openUserItem(it) },
                                    onOpenGames = { activeWindow = DesktopWindow.MY_GAMES },
                                    onOpenRecycleBin = { activeWindow = DesktopWindow.RECYCLE_BIN },
                                    onDeleteItem = { moveToRecycleBin(it) }
                                )
                                DesktopWindow.RECYCLE_BIN -> RecycleBinApp(
                                    trashedItems = userItems.filter { it.inRecycleBin },
                                    onRestore = { restoreFromBin(it) },
                                    onDeleteForever = { deleteForever(it) },
                                    onEmptyAll = { emptyRecycleBin() }
                                )
                                DesktopWindow.STORE -> MicrosoftStoreApp(context = context)
                                DesktopWindow.CHROME -> BrowserHubApp(
                                    context = context,
                                    preferChrome = true,
                                    onOpenSteam = { LaunchBridge.openSteamLogin(context) }
                                )
                                DesktopWindow.EDGE -> BrowserHubApp(
                                    context = context,
                                    preferChrome = false,
                                    onOpenSteam = { LaunchBridge.openSteamLogin(context) }
                                )
                                DesktopWindow.NOTEPAD -> NotepadApp(
                                    fileName = activeNote?.name ?: "notes.txt",
                                    text = activeNote?.content.orEmpty(),
                                    onTextChange = { newText ->
                                        if (activeNote != null) {
                                            persistItems(userItems.map { if (it.id == activeNote.id) it.copy(content = newText) else it })
                                        } else {
                                            val created = DesktopUserItem(name = "notes.txt", type = UserItemType.TEXT_FILE, content = newText)
                                            activeNoteId = created.id
                                            persistItems(userItems + created)
                                        }
                                    }
                                )
                                DesktopWindow.CALCULATOR -> CalculatorApp(accent = primary)
                                DesktopWindow.MY_GAMES -> GamesExplorerApp(games = allGames, onOpenGame = onOpenGameDetails)
                                DesktopWindow.RDP -> RdpConnectionApp(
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
                                    onOpenUrl = { url -> openExternalUrl(context, url) }
                                )
                                DesktopWindow.TASK_MANAGER -> TaskManagerApp(
                                    networkTestState = networkTestState,
                                    connectedDevices = connectedDevices,
                                    onRunTest = onRunSpeedTest,
                                    onConnectHost = { showHostDialog = true },
                                    onLaunchMoonlight = onLaunchMoonlight
                                )
                                DesktopWindow.SETTINGS -> SettingsPersonalizationApp(
                                    wallpaperIndex = wallpaperIndex,
                                    cursorEnabled = cursorEnabled,
                                    onSelectWallpaper = { idx ->
                                        wallpaperIndex = idx
                                        CloudPcStorage.saveWallpaperIndex(pcPrefs, idx)
                                    },
                                    onToggleCursor = { cursorEnabled = it },
                                    onOpenRdp = { activeWindow = DesktopWindow.RDP }
                                )
                            }
                        }
                    }
                }

                // Windows 11-style Centered Start Menu
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(0.75f).padding(bottom = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0E1722).copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PlayVerseEmblem(size = 22.dp)
                                    Text("Play Verse Cloud PC • Pinned", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                                IconButton(onClick = onExit) {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = ErrorCrimson)
                                }
                            }
                            systemIcons.chunked(4).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    rowItems.forEach { item ->
                                        Surface(
                                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { item.onOpen() },
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.White.copy(alpha = 0.06f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(iconVectorFor(item.id), contentDescription = item.label, tint = item.accent, modifier = Modifier.size(18.dp))
                                                Text(item.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { startMenuOpen = false; onLaunchSteamLink() }, modifier = Modifier.weight(1f)) {
                                    Text("Steam Link", style = MaterialTheme.typography.labelSmall, color = SteamCyan)
                                }
                                OutlinedButton(onClick = { startMenuOpen = false; onLaunchMoonlight() }, modifier = Modifier.weight(1f)) {
                                    Text("Moonlight", style = MaterialTheme.typography.labelSmall, color = primary)
                                }
                            }
                        }
                    }
                }

                // Windows 11-style Search Popup
                androidx.compose.animation.AnimatedVisibility(
                    visible = searchOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        modifier = Modifier.width(340.dp).padding(bottom = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0E1722).copy(alpha = 0.97f),
                        border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search apps, files, games...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            val filteredApps = systemIcons.filter { it.label.contains(searchQuery, true) }.take(4)
                            val filteredFiles = desktopUserItems.filter { it.name.contains(searchQuery, true) }.take(3)
                            val filteredGames = allGames.filter { it.title.contains(searchQuery, true) }.take(3)
                            LazyColumn(modifier = Modifier.height(140.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(filteredApps) { item ->
                                    SearchResultRow(item.label, "App", item.accent) { item.onOpen() }
                                }
                                items(filteredFiles) { f ->
                                    SearchResultRow(f.name, if (f.type == UserItemType.FOLDER) "Folder" else "File", DemoAmber) { openUserItem(f) }
                                }
                                items(filteredGames) { g ->
                                    SearchResultRow(g.title, "Game", primary) { searchOpen = false; onOpenGameDetails(g) }
                                }
                            }
                        }
                    }
                }

                // Selected Desktop File / Folder Options Menu
                selectedItemForMenu?.let { item ->
                    Surface(
                        modifier = Modifier.align(Alignment.Center).width(220.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF101923).copy(alpha = 0.98f),
                        border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.name, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                            ContextMenuItem("Open", Icons.Outlined.Description, SteamCyan) { openUserItem(item) }
                            ContextMenuItem("Rename", Icons.Rounded.Edit, Color.White) {
                                renameDraft = item.name
                                renameTarget = item
                                selectedItemForMenu = null
                            }
                            ContextMenuItem("Move to Recycle Bin", Icons.Rounded.DeleteOutline, ErrorCrimson) {
                                moveToRecycleBin(item)
                            }
                        }
                    }
                }
            }

            // Centered Windows 11-style Taskbar
            Surface(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                color = if (isLightBloom) Color(0xFF0E1B2B).copy(alpha = 0.88f) else Color(0xFF090E13).copy(alpha = 0.94f),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.16f))
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    // Centered App Icons Row (Windows 11 style!)
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TaskbarIcon(Icons.Rounded.GridView, "Start", startMenuOpen, SteamCyan, "pc_start_btn") {
                            startMenuOpen = !startMenuOpen; searchOpen = false; contextMenuPos = null
                        }
                        TaskbarIcon(Icons.Rounded.Search, "Search", searchOpen, Color.White, "pc_search_btn") {
                            searchOpen = !searchOpen; startMenuOpen = false; contextMenuPos = null
                        }
                        TaskbarIcon(Icons.Rounded.Computer, "This PC", activeWindow == DesktopWindow.THIS_PC, SteamCyan) { openWindow(DesktopWindow.THIS_PC) }
                        TaskbarIcon(Icons.Rounded.Public, "Chrome", activeWindow == DesktopWindow.CHROME, DemoAmber) { openWindow(DesktopWindow.CHROME) }
                        TaskbarIcon(Icons.Rounded.Store, "MS Store", activeWindow == DesktopWindow.STORE, Color(0xFF4FC3F7)) { openWindow(DesktopWindow.STORE) }
                        TaskbarIcon(Icons.Outlined.Description, "Notepad", activeWindow == DesktopWindow.NOTEPAD, Color(0xFF90CAF9)) { openWindow(DesktopWindow.NOTEPAD) }
                        TaskbarIcon(Icons.Rounded.DesktopWindows, "Win RDP", activeWindow == DesktopWindow.RDP, primary) { openWindow(DesktopWindow.RDP) }
                        TaskbarIcon(Icons.Outlined.Settings, "Settings", activeWindow == DesktopWindow.SETTINGS, Color(0xFFCFD8DC)) { openWindow(DesktopWindow.SETTINGS) }
                    }

                    // Right System Tray
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = { cursorEnabled = !cursorEnabled }, modifier = Modifier.testTag("pc_cursor_toggle")) {
                            Icon(Icons.Rounded.Mouse, contentDescription = "Toggle custom mouse cursor", tint = if (cursorEnabled) primary else Color.Gray, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                if (activeWindow == null) activeWindow = DesktopWindow.NOTEPAD
                                keyboardController?.show()
                            },
                            modifier = Modifier.testTag("pc_keyboard_toggle")
                        ) {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Show keyboard", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(clock, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color.White)
                            Text(dateStr, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.LightGray)
                        }
                        IconButton(onClick = onExit, modifier = Modifier.testTag("pc_exit_btn")) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Real Right-Click / Long-Press Windows Context Menu
        contextMenuPos?.let { rawPos ->
            val maxX = (rootSize.width - 560).coerceAtLeast(16)
            val maxY = (rootSize.height - 640).coerceAtLeast(16)
            val x = rawPos.x.roundToInt().coerceIn(8, maxX)
            val y = rawPos.y.roundToInt().coerceIn(8, maxY)
            Surface(
                modifier = Modifier
                    .offset { IntOffset(x, y) }
                    .width(216.dp)
                    .testTag("pc_context_menu"),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF101923).copy(alpha = 0.97f),
                border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.45f)),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ContextMenuItem("Refresh", Icons.Outlined.Refresh, primary, "pc_refresh_action") { triggerRefresh() }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 2.dp))
                    ContextMenuItem("New Folder", Icons.Outlined.CreateNewFolder, DemoAmber, "pc_new_folder_action") {
                        createNameDraft = "New Folder"
                        createDialogType = UserItemType.FOLDER
                        contextMenuPos = null
                    }
                    ContextMenuItem("New Text File", Icons.Outlined.NoteAdd, SteamCyan, "pc_new_file_action") {
                        createNameDraft = "New Text Document.txt"
                        createDialogType = UserItemType.TEXT_FILE
                        contextMenuPos = null
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 2.dp))
                    ContextMenuItem("This PC", Icons.Rounded.Computer, SteamCyan) { openWindow(DesktopWindow.THIS_PC) }
                    ContextMenuItem("Recycle Bin ($recycleCount)", Icons.Outlined.Delete, Color(0xFF90CAF9)) { openWindow(DesktopWindow.RECYCLE_BIN) }
                    ContextMenuItem("Change Wallpaper", Icons.Outlined.Wallpaper, DemoAmber) {
                        val next = (wallpaperIndex + 1) % pcWallpaperOptions.size
                        wallpaperIndex = next
                        CloudPcStorage.saveWallpaperIndex(pcPrefs, next)
                        contextMenuPos = null
                    }
                    ContextMenuItem("Display Settings", Icons.Outlined.Settings, Color.White) { openWindow(DesktopWindow.SETTINGS) }
                }
            }
        }

        // Single Blue-Green Gaming Cursor Overlay (tip anchored at (0,0))
        if (cursorEnabled) {
            VirtualMouseCursor(offset = cursorPos, accentGreen = primary, accentCyan = SteamCyan)
        }
    }
}

@Composable
private fun WindowsBloomWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFCAE1F8), Color(0xFFB3D2F2), Color(0xFF9CC2EB)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        // Outer translucent blue bloom petal
        val p1 = Path().apply {
            moveTo(w * 0.48f, h * 0.12f)
            cubicTo(w * 0.72f, h * 0.06f, w * 0.88f, h * 0.40f, w * 0.66f, h * 0.78f)
            cubicTo(w * 0.50f, h * 0.96f, w * 0.24f, h * 0.90f, w * 0.22f, h * 0.62f)
            cubicTo(w * 0.20f, h * 0.36f, w * 0.32f, h * 0.18f, w * 0.48f, h * 0.12f)
            close()
        }
        drawPath(p1, brush = Brush.radialGradient(listOf(Color(0xFF0078D4), Color(0xFF004E9E), Color(0xFF0A2F6C)), center = Offset(w * 0.52f, h * 0.48f), radius = h * 0.58f))

        // Mid glowing cyan-blue ribbon
        val p2 = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            cubicTo(w * 0.76f, h * 0.22f, w * 0.80f, h * 0.58f, w * 0.54f, h * 0.76f)
            cubicTo(w * 0.36f, h * 0.86f, w * 0.26f, h * 0.60f, w * 0.38f, h * 0.42f)
            close()
        }
        drawPath(p2, brush = Brush.linearGradient(listOf(Color(0xFF56C2FF), Color(0xFF0B6BD3), Color(0xFF003B8E)), start = Offset(w * 0.35f, h * 0.25f), end = Offset(w * 0.72f, h * 0.75f)))

        // Inner bright azure highlight fold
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
    icon: ImageVector,
    accent: Color,
    bg: Color,
    labelColor: Color,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-3).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(ErrorCrimson),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badgeCount.coerceAtMost(9).toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color.Black.copy(alpha = 0.42f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                color = labelColor,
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
    tint: Color,
    tag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Color.White)
    }
}

@Composable
private fun SearchResultRow(title: String, tag: String, accent: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodySmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(tag, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = accent)
    }
}

@Composable
private fun VirtualMouseCursor(offset: Offset, accentGreen: Color, accentCyan: Color) {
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
        drawPath(
            pointer,
            brush = Brush.linearGradient(listOf(Color.White, accentCyan, accentGreen), start = Offset.Zero, end = Offset(w * 0.6f, h * 0.85f))
        )
        drawPath(
            pointer,
            brush = Brush.linearGradient(listOf(accentCyan, accentGreen), start = Offset.Zero, end = Offset(w * 0.6f, h * 0.85f)),
            style = Stroke(width = 3.2f, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun TaskbarIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    tint: Color,
    tag: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (active) 12.dp else 0.dp)
                .height(2.dp)
                .clip(CircleShape)
                .background(tint)
        )
    }
}

@Composable
private fun DesktopWindowFrame(
    title: String,
    accent: Color,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0E161E).copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF13202D))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close window", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                content()
            }
        }
    }
}

private tailrec fun Context.findPcActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPcActivity()
    else -> null
}
