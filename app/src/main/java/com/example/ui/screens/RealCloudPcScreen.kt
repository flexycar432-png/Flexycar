package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.cloudpc.CloudPcAppItem
import com.example.data.cloudpc.CloudPcLaunchKind
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.CloudPcSidebarItem
import com.example.data.cloudpc.CloudPcWallpaperPreset
import com.example.data.cloudpc.CloudPcWindowType
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.DesktopIconSize
import com.example.data.cloudpc.DesktopSortBy
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.WindowDisplayMode
import com.example.data.cloudpc.WindowsSettingsCategory
import com.example.data.cloudpc.WindowsVersion
import com.example.data.model.SteamConnectionState
import com.example.ui.CloudPcWorkspaceViewModel
import com.example.ui.RealCloudPcUiState
import com.example.ui.components.AppsLauncherWindowContent
import com.example.ui.components.CloudPcConfigDialog
import com.example.ui.components.CloudPcNotificationCenter
import com.example.ui.components.CloudPcSidebar
import com.example.ui.components.CloudPcWindowFrame
import com.example.ui.components.CodingDevWindowContent
import com.example.ui.components.CreateCloudPcSessionDialog
import com.example.ui.components.DesktopContextMenu
import com.example.ui.components.GamingHubWindowContent
import com.example.ui.components.MediaStudioWindowContent
import com.example.ui.components.PerformanceWindowContent
import com.example.ui.components.RealCloudBlue
import com.example.ui.components.RealCloudPurple
import com.example.ui.components.RemoteDesktopWindowContent
import com.example.ui.components.StorageWindowContent
import com.example.ui.components.ThisPcFileExplorerContent
import com.example.ui.components.TouchMouseTrackpadOverlay
import com.example.ui.components.VirtualKeyboardBar
import com.example.ui.components.WindowsSettingsWindowContent
import com.example.ui.components.CalculatorWindowContent
import com.example.ui.components.NotepadWindowContent
import com.example.ui.components.TaskManagerWindowContent
import com.example.ui.components.TerminalWindowContent
import com.example.ui.components.WinlatorRealStudioContent
import com.example.ui.components.WindowsStartMenu
import com.example.ui.components.WindowsTaskbar
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Analytics

/**
 * Full Windows 10/11-inspired CLOUD PC workspace inside Play Verse.
 * Connects strictly to genuine remote Windows computers via the user's configured backend
 * or direct remote protocols (RDP, Moonlight/Sunshine, NICE DCV, Parsec, Steam Link).
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun RealCloudPcScreen(
    config: RealCloudPcBackendConfig,
    uiState: RealCloudPcUiState,
    busyInstanceId: String?,
    ownerTag: String,
    steamState: SteamConnectionState,
    workspaceViewModel: CloudPcWorkspaceViewModel,
    onSelectWindowsVersion: (WindowsVersion) -> Unit,
    onSaveBackendConfig: (baseUrl: String, apiToken: String, preferredWindows: WindowsVersion) -> String?,
    onDisconnectBackend: () -> Unit,
    onRefresh: () -> Unit,
    onCreateSession: (CreateCloudPcRequest, (Boolean) -> Unit) -> Unit,
    onPowerAction: (RealCloudPcInstance, CloudPcPowerAction) -> Unit,
    onConnectInstance: (RealCloudPcInstance) -> Unit,
    onOpenSteamOnInstance: (RealCloudPcInstance) -> Unit,
    onInstallApp: (RealCloudPcInstance, String, String, (String) -> Unit) -> Unit = { _, _, _, _ -> },
    onLaunchMoonlight: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onOpenNvidiaPcHost: () -> Unit,
    onOpenExternalPortal: (String) -> Unit,
    onLaunchGtaVCloud: () -> Unit = {},
    onFullscreenChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val windows by workspaceViewModel.windows.collectAsStateWithLifecycle()
    val selectedSidebar by workspaceViewModel.selectedSidebarItem.collectAsStateWithLifecycle()
    val startMenuOpen by workspaceViewModel.startMenuOpen.collectAsStateWithLifecycle()
    val notificationCenterOpen by workspaceViewModel.notificationCenterOpen.collectAsStateWithLifecycle()
    val sidebarExpanded by workspaceViewModel.sidebarExpanded.collectAsStateWithLifecycle()
    val splitScreenActive by workspaceViewModel.splitScreenActive.collectAsStateWithLifecycle()
    val settings by workspaceViewModel.displaySettings.collectAsStateWithLifecycle()
    val stagedFiles by workspaceViewModel.stagedFiles.collectAsStateWithLifecycle()
    val notifications by workspaceViewModel.notifications.collectAsStateWithLifecycle()
    val inputDevices by workspaceViewModel.inputDevices.collectAsStateWithLifecycle()
    val backendLatencyMs by workspaceViewModel.backendLatencyMs.collectAsStateWithLifecycle()
    val speedMetrics by workspaceViewModel.speedTestMetrics.collectAsStateWithLifecycle()
    val speedStatus by workspaceViewModel.speedTestStatus.collectAsStateWithLifecycle()
    val isProbing by workspaceViewModel.isProbing.collectAsStateWithLifecycle()
    val cursorNorm by workspaceViewModel.virtualCursorNorm.collectAsStateWithLifecycle()

    val view = LocalView.current
    var showConfigDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var contextMenuExpanded by remember { mutableStateOf(false) }

    val instances = remember(uiState) {
        when (uiState) {
            is RealCloudPcUiState.Ready -> uiState.instances
            is RealCloudPcUiState.Error -> uiState.cachedInstances
            else -> emptyList()
        }
    }
    val primaryInstance = instances.firstOrNull()
    val hasConnectedBackend = uiState is RealCloudPcUiState.Ready

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            workspaceViewModel.addStagedFile(uri)
        }
    }

    LaunchedEffect(settings.fullscreenMode) {
        onFullscreenChanged(settings.fullscreenMode)
    }

    BackHandler(enabled = startMenuOpen || notificationCenterOpen || settings.fullscreenMode) {
        when {
            startMenuOpen || notificationCenterOpen -> workspaceViewModel.closeOverlays()
            settings.fullscreenMode -> workspaceViewModel.updateDisplaySettings { it.copy(fullscreenMode = false) }
        }
    }

    if (showConfigDialog) {
        CloudPcConfigDialog(
            initialBaseUrl = config.baseUrl,
            initialToken = config.apiToken,
            initialWindows = config.preferredWindows,
            onDismiss = { showConfigDialog = false },
            onSave = { url, token, win ->
                val err = onSaveBackendConfig(url, token, win)
                if (err == null) {
                    workspaceViewModel.pushNotification("Backend Configured", "Connecting to $url")
                }
                err
            },
            onDisconnect = {
                onDisconnectBackend()
                workspaceViewModel.pushNotification("Backend Disconnected", "Remote PC backend removed.", isWarning = true)
            }
        )
    }

    if (showCreateDialog) {
        CreateCloudPcSessionDialog(
            defaultWindows = config.preferredWindows,
            ownerTag = ownerTag,
            isCreating = busyInstanceId == "creating",
            isBackendConfigured = config.isConfigured,
            onOpenConfig = {
                showCreateDialog = false
                showConfigDialog = true
            },
            onDismiss = { showCreateDialog = false },
            onCreate = { req ->
                onCreateSession(req) { success ->
                    if (success) {
                        showCreateDialog = false
                        workspaceViewModel.pushNotification("PC Session Requested", "${req.windowsVersion.label} — ${req.name}")
                    }
                }
            }
        )
    }

    val handleSidebarPowerOrRefresh: (CloudPcSidebarItem) -> Unit = { item ->
        when (item) {
            CloudPcSidebarItem.NEW_CLOUD_PC -> {
                showCreateDialog = true
            }
            CloudPcSidebarItem.START_PC -> {
                if (primaryInstance != null) {
                    onPowerAction(primaryInstance, CloudPcPowerAction.START)
                    workspaceViewModel.pushNotification("Start Command Sent", primaryInstance.name)
                } else {
                    workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true)
                    showConfigDialog = !config.isConfigured
                }
            }
            CloudPcSidebarItem.SHUT_DOWN -> {
                if (primaryInstance != null) {
                    onPowerAction(primaryInstance, CloudPcPowerAction.STOP)
                    workspaceViewModel.pushNotification("Shut Down Sent", primaryInstance.name)
                } else {
                    workspaceViewModel.pushNotification("No PC Connected", "Configure a remote Windows PC first.", isWarning = true)
                }
            }
            CloudPcSidebarItem.RESTART -> {
                if (primaryInstance != null) {
                    onPowerAction(primaryInstance, CloudPcPowerAction.RESTART)
                    workspaceViewModel.pushNotification("Restart Sent", primaryInstance.name)
                } else {
                    workspaceViewModel.pushNotification("No PC Connected", "Configure a remote Windows PC first.", isWarning = true)
                }
            }
            CloudPcSidebarItem.RECONNECT -> {
                onRefresh()
                workspaceViewModel.refreshInputDevices()
                workspaceViewModel.pushNotification("Reconnecting", "Refreshing remote Windows PC status.")
            }
            else -> workspaceViewModel.selectSidebar(item)
        }
    }

    val handleLaunchApp: (CloudPcAppItem) -> Unit = { app ->
        workspaceViewModel.closeStartMenu()
        when (app.launchKind) {
            CloudPcLaunchKind.OPEN_INTERNAL_WINDOW -> {
                app.targetWindow?.let { workspaceViewModel.openOrFocusWindow(it) }
            }
            CloudPcLaunchKind.OPEN_WEB_URL -> {
                if (app.targetUrl.isNotBlank()) onOpenExternalPortal(app.targetUrl)
            }
            CloudPcLaunchKind.OPEN_STEAM_LINK -> {
                if (primaryInstance != null) onOpenSteamOnInstance(primaryInstance) else onLaunchSteamLink()
            }
            CloudPcLaunchKind.OPEN_MOONLIGHT -> {
                if (app.windowsCommand.isNotBlank()) {
                    workspaceViewModel.copyToClipboard(app.name, app.windowsCommand)
                }
                onLaunchMoonlight()
            }
            CloudPcLaunchKind.OPEN_REMOTE_WINDOWS -> {
                if (app.windowsCommand.isNotBlank()) {
                    workspaceViewModel.copyToClipboard("${app.name} command", app.windowsCommand)
                }
                if (primaryInstance != null) {
                    onConnectInstance(primaryInstance)
                } else {
                    workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true)
                    workspaceViewModel.pushNotification(
                        "${app.name} Needs Remote PC",
                        "Connect a real Windows 10/11 PC to execute ${app.name}.",
                        isWarning = true
                    )
                }
            }
        }
    }

    val steamSummary = when (steamState) {
        is SteamConnectionState.Connected -> "Steam linked (${steamState.ownedCount} games) — launch Steam inside your remote Windows PC to play."
        else -> "Sign in to your own Steam account inside the remote Windows desktop or link in Library."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF060814))
            .statusBarsPadding()
            .testTag("real_cloud_pc_root")
    ) {
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 680.dp
            val effectiveSidebarExpanded = if (isWide) sidebarExpanded else false

            Row(modifier = Modifier.fillMaxSize()) {
                // Permanent CLOUD PC Sidebar
                CloudPcSidebar(
                    selectedItem = selectedSidebar,
                    expanded = effectiveSidebarExpanded,
                    isConnected = hasConnectedBackend,
                    onSelect = handleSidebarPowerOrRefresh,
                    onToggleExpand = {
                        if (isWide) {
                            workspaceViewModel.toggleSidebar()
                        } else {
                            workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP)
                        }
                    }
                )

                // Windows 10/11-style Desktop Surface
                val activePreset = remember(settings.wallpaperPresetId) {
                    CloudPcWallpaperPreset.entries.firstOrNull { it.id == settings.wallpaperPresetId }
                        ?: CloudPcWallpaperPreset.WIN11_BLOOM
                }
                val accentColor = Color(settings.accentColorHex)

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .drawBehind {
                            if (settings.backgroundMode == "Solid color") {
                                drawRect(Color(settings.solidColorHex))
                            } else {
                                drawRect(
                                    Brush.linearGradient(
                                        colors = listOf(Color(activePreset.primaryHex), Color(activePreset.secondaryHex))
                                    )
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(activePreset.glowAHex), Color.Transparent),
                                        center = Offset(size.width * 0.28f, size.height * 0.35f),
                                        radius = size.maxDimension * 0.62f
                                    ),
                                    radius = size.maxDimension * 0.62f,
                                    center = Offset(size.width * 0.28f, size.height * 0.35f)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(activePreset.glowBHex), Color.Transparent),
                                        center = Offset(size.width * 0.78f, size.height * 0.62f),
                                        radius = size.maxDimension * 0.56f
                                    ),
                                    radius = size.maxDimension * 0.56f,
                                    center = Offset(size.width * 0.78f, size.height * 0.62f)
                                )
                            }
                        }
                        .combinedClickable(
                            onClick = { workspaceViewModel.closeOverlays() },
                            onLongClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                contextMenuExpanded = true
                            }
                        )
                        .testTag("cloud_pc_desktop_canvas")
                ) {
                    val canvasW = maxWidth
                    val canvasH = maxHeight

                    // Optional custom user-selected photo wallpaper (Android zero-permission Photo Picker)
                    if (settings.backgroundMode == "Picture" &&
                        activePreset == CloudPcWallpaperPreset.CUSTOM_PHOTO &&
                        !settings.customWallpaperUri.isNullOrBlank()
                    ) {
                        AsyncImage(
                            model = settings.customWallpaperUri,
                            contentDescription = "Desktop wallpaper",
                            contentScale = when (settings.wallpaperFit) {
                                "Fit" -> ContentScale.Fit
                                "Stretch" -> ContentScale.FillBounds
                                "Center" -> ContentScale.None
                                else -> ContentScale.Crop
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Desktop Context Menu (long-press / right-click, Screenshot 3)
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(24.dp)) {
                        DesktopContextMenu(
                            expanded = contextMenuExpanded,
                            currentIconSize = settings.iconSize,
                            showIcons = settings.showDesktopIcons,
                            onDismiss = { contextMenuExpanded = false },
                            onCycleIconSize = {
                                val next = when (settings.iconSize) {
                                    DesktopIconSize.LARGE -> DesktopIconSize.MEDIUM
                                    DesktopIconSize.MEDIUM -> DesktopIconSize.SMALL
                                    DesktopIconSize.SMALL -> DesktopIconSize.LARGE
                                }
                                workspaceViewModel.updateDisplaySettings { it.copy(iconSize = next) }
                            },
                            onToggleShowIcons = {
                                workspaceViewModel.updateDisplaySettings { it.copy(showDesktopIcons = !it.showDesktopIcons) }
                            },
                            onCycleSort = {
                                val vals = DesktopSortBy.entries
                                val next = vals[(vals.indexOf(settings.sortBy) + 1) % vals.size]
                                workspaceViewModel.updateDisplaySettings { it.copy(sortBy = next) }
                                workspaceViewModel.pushNotification("Desktop Sorted", "Sorted by ${next.label}")
                            },
                            onRefresh = onRefresh,
                            onPaste = {
                                val txt = workspaceViewModel.readClipboardText()
                                workspaceViewModel.pushNotification(
                                    "Clipboard",
                                    if (txt.isBlank()) "Clipboard is empty" else "Ready to paste: ${txt.take(40)}"
                                )
                            },
                            onNewFile = { filePicker.launch(arrayOf("*/*")) },
                            onOpenWindow = { workspaceViewModel.openOrFocusWindow(it) },
                            onOpenDisplaySettings = { workspaceViewModel.openSettingsCategory(WindowsSettingsCategory.DISPLAY, maximized = !isWide) },
                            onOpenPersonalize = { workspaceViewModel.openSettingsCategory(WindowsSettingsCategory.PERSONALIZATION, maximized = !isWide) },
                            onToggleSplitScreen = workspaceViewModel::toggleSplitScreen,
                            onConfigureBackend = { showConfigDialog = true }
                        )
                    }

                    // Desktop Icons Grid (with This PC, Recycle Bin & live Icon Size / Sort)
                    if (settings.showDesktopIcons) {
                        val iconEntries = remember(isWide) {
                            listOf(
                                Triple("Recycle Bin", Icons.Rounded.DeleteOutline, Color(0xFF94A3B8)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER, maximized = !isWide) },
                                Triple("This PC", Icons.Rounded.Computer, accentColor) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER, maximized = !isWide) },
                                Triple("Cloud PC", Icons.Rounded.Computer, RealCloudBlue) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = !isWide) },
                                Triple("New Cloud PC", Icons.Rounded.AddCircle, Color(0xFFC084FC)) to { showCreateDialog = true },
                                Triple("My Files", Icons.Rounded.Folder, Color(0xFFF59E0B)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER, maximized = !isWide) },
                                Triple("My Apps", Icons.Rounded.Apps, RealCloudPurple) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.APPS_LAUNCHER, maximized = !isWide) },
                                Triple("Winlator", Icons.Rounded.SportsEsports, Color(0xFF22C55E)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.WINLATOR, maximized = !isWide) },
                                Triple("Gaming", Icons.Rounded.SportsEsports, Color(0xFF38BDF8)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.GAMING_HUB, maximized = !isWide) },
                                Triple("VS Code", Icons.Rounded.Code, Color(0xFF10B981)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.CODING_DEV, maximized = !isWide) },
                                Triple("Media", Icons.Rounded.Movie, Color(0xFFEC4899)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.MEDIA_STUDIO, maximized = !isWide) },
                                Triple("Perf", Icons.Rounded.Memory, Color(0xFF06B6D4)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.PERFORMANCE, maximized = !isWide) },
                                Triple("Storage", Icons.Rounded.Storage, Color(0xFF4ADE80)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.STORAGE, maximized = !isWide) },
                                Triple("Calculator", Icons.Rounded.Calculate, Color(0xFF38BDF8)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.CALCULATOR, maximized = !isWide) },
                                Triple("Notepad", Icons.Rounded.EditNote, Color(0xFFFBBF24)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.NOTEPAD, maximized = !isWide) },
                                Triple("Terminal", Icons.Rounded.Terminal, Color(0xFF10B981)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.TERMINAL, maximized = !isWide) },
                                Triple("Task Mgr", Icons.Rounded.Analytics, Color(0xFF06B6D4)) to { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.TASK_MANAGER, maximized = !isWide) },
                                Triple("Settings", Icons.Rounded.Settings, Color(0xFFA855F7)) to { workspaceViewModel.openSettingsCategory(WindowsSettingsCategory.DISPLAY, maximized = !isWide) }
                            )
                        }
                        val sortedIcons = remember(iconEntries, settings.sortBy) {
                            when (settings.sortBy) {
                                DesktopSortBy.NAME -> iconEntries.sortedBy { it.first.first }
                                else -> iconEntries
                            }
                        }
                        FlowRow(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sortedIcons.forEach { (meta, action) ->
                                DesktopShortcutIcon(
                                    icon = meta.second,
                                    label = meta.first,
                                    accent = meta.third,
                                    iconSize = settings.iconSize,
                                    onClick = action
                                )
                            }
                        }
                    }

                    // Active Open Windows (sorted by z-order)
                    val visibleWindows = windows.filterNot { it.isMinimized }.sortedBy { it.zIndex }
                    val topWindowType = visibleWindows.lastOrNull()?.type
                    val scaleFactor = (settings.desktopScalePercent / 100f).coerceIn(0.75f, 1.25f)

                    visibleWindows.forEach { win ->
                        val winModifier = when {
                            !isWide && win.displayMode == WindowDisplayMode.SPLIT_LEFT ->
                                Modifier.fillMaxWidth().height(canvasH / 2).align(Alignment.TopCenter)
                            !isWide && win.displayMode == WindowDisplayMode.SPLIT_RIGHT ->
                                Modifier.fillMaxWidth().height(canvasH / 2).align(Alignment.BottomCenter)
                            isWide && win.displayMode == WindowDisplayMode.SPLIT_LEFT ->
                                Modifier.width(canvasW / 2).fillMaxHeight().align(Alignment.CenterStart)
                            isWide && win.displayMode == WindowDisplayMode.SPLIT_RIGHT ->
                                Modifier.width(canvasW / 2).fillMaxHeight().align(Alignment.CenterEnd)
                            win.displayMode == WindowDisplayMode.MAXIMIZED || !isWide ->
                                Modifier.fillMaxSize()
                            else -> {
                                val w = (win.widthDp * scaleFactor).dp.coerceAtMost(canvasW - 16.dp)
                                val h = (win.heightDp * scaleFactor).dp.coerceAtMost(canvasH - 16.dp)
                                val x = win.offsetXDp.dp.coerceIn(0.dp, (canvasW - w).coerceAtLeast(0.dp))
                                val y = win.offsetYDp.dp.coerceIn(0.dp, (canvasH - h).coerceAtLeast(0.dp))
                                Modifier.offset(x = x, y = y).width(w).height(h)
                            }
                        }

                        CloudPcWindowFrame(
                            window = win,
                            isFocused = win.type == topWindowType,
                            allowDragAndResize = isWide,
                            onFocus = { workspaceViewModel.focusWindow(win.type) },
                            onMinimize = { workspaceViewModel.minimizeWindow(win.type) },
                            onToggleMaximize = { workspaceViewModel.toggleMaximizeWindow(win.type) },
                            onSplitSnap = { workspaceViewModel.toggleSplitScreen() },
                            onClose = { workspaceViewModel.closeWindow(win.type) },
                            onMove = { dx, dy -> workspaceViewModel.moveWindow(win.type, dx, dy) },
                            onResize = { dw, dh -> workspaceViewModel.resizeWindow(win.type, dw, dh) },
                            modifier = winModifier
                        ) {
                            when (win.type) {
                                CloudPcWindowType.REMOTE_DESKTOP -> RemoteDesktopWindowContent(
                                    config = config,
                                    uiState = uiState,
                                    busyInstanceId = busyInstanceId,
                                    onSelectWindowsVersion = onSelectWindowsVersion,
                                    onOpenConfigDialog = { showConfigDialog = true },
                                    onOpenCreateDialog = { showCreateDialog = true },
                                    onRefresh = onRefresh,
                                    onPowerAction = onPowerAction,
                                    onConnectInstance = onConnectInstance,
                                    onOpenSteamOnInstance = onOpenSteamOnInstance,
                                    onOpenNvidiaPcHost = onOpenNvidiaPcHost,
                                    onLaunchMoonlight = onLaunchMoonlight,
                                    onLaunchSteamLink = onLaunchSteamLink,
                                    onOpenExternalPortal = onOpenExternalPortal
                                )
                                CloudPcWindowType.FILE_EXPLORER -> ThisPcFileExplorerContent(
                                    stagedFiles = stagedFiles,
                                    primaryInstance = primaryInstance,
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = accentColor,
                                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                                    onRemoveFile = workspaceViewModel::removeStagedFile,
                                    onCopyFileName = { name -> workspaceViewModel.copyToClipboard("File name", name) },
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true) },
                                    onOpenSettings = { workspaceViewModel.openSettingsCategory(WindowsSettingsCategory.DISPLAY, maximized = !isWide) },
                                    onOpenStorage = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.STORAGE, maximized = !isWide) },
                                    onOpenWinlator = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.WINLATOR, maximized = !isWide) }
                                )
                                CloudPcWindowType.APPS_LAUNCHER -> AppsLauncherWindowContent(
                                    hasConnectedPc = primaryInstance != null,
                                    agentOnline = primaryInstance?.agentOnline == true,
                                    installedApps = primaryInstance?.installedApps.orEmpty(),
                                    onLaunchApp = handleLaunchApp,
                                    onInstallApp = { app ->
                                        val pc = primaryInstance
                                        if (pc != null) {
                                            onInstallApp(pc, app.id, app.name) { msg ->
                                                workspaceViewModel.pushNotification(app.name, msg)
                                            }
                                        }
                                    },
                                    onCopyCommand = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.GAMING_HUB -> GamingHubWindowContent(
                                    steamSummary = steamSummary,
                                    inputDevices = inputDevices,
                                    onLaunchSteamLink = onLaunchSteamLink,
                                    onLaunchMoonlight = onLaunchMoonlight,
                                    onOpenNvidiaPcHost = onOpenNvidiaPcHost,
                                    onCopyCommand = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.CODING_DEV -> CodingDevWindowContent(
                                    hasConnectedPc = primaryInstance != null,
                                    onCopyCommand = workspaceViewModel::copyToClipboard,
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true) }
                                )
                                CloudPcWindowType.MEDIA_STUDIO -> MediaStudioWindowContent(
                                    hasConnectedPc = primaryInstance != null,
                                    onLaunchUrl = onOpenExternalPortal,
                                    onCopyCommand = workspaceViewModel::copyToClipboard,
                                    onPickFile = { filePicker.launch(arrayOf("video/*", "audio/*", "image/*")) }
                                )
                                CloudPcWindowType.PERFORMANCE -> PerformanceWindowContent(
                                    uiState = uiState,
                                    primaryInstance = primaryInstance,
                                    backendLatencyMs = backendLatencyMs,
                                    speedMetrics = speedMetrics,
                                    speedStatus = speedStatus,
                                    isProbing = isProbing,
                                    displaySettings = settings,
                                    onRunDiagnostics = { workspaceViewModel.runRealDiagnostics(config.baseUrl) }
                                )
                                CloudPcWindowType.STORAGE -> StorageWindowContent(
                                    primaryInstance = primaryInstance,
                                    stagedCount = stagedFiles.size,
                                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                                    onOpenFilesWindow = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER) },
                                    onOpenConfigDialog = { showConfigDialog = true }
                                )
                                CloudPcWindowType.CALCULATOR -> CalculatorWindowContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = accentColor
                                )
                                CloudPcWindowType.NOTEPAD -> NotepadWindowContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = accentColor,
                                    onCopy = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.TERMINAL -> TerminalWindowContent(
                                    ownerTag = ownerTag,
                                    primaryPcName = primaryInstance?.name,
                                    stagedFileNames = stagedFiles.map { it.displayName },
                                    accentColor = accentColor,
                                    onCopy = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.TASK_MANAGER -> TaskManagerWindowContent(
                                    openWindows = windows,
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = accentColor,
                                    onEndTask = workspaceViewModel::closeWindow
                                )
                                CloudPcWindowType.SETTINGS -> WindowsSettingsWindowContent(
                                    ownerTag = ownerTag,
                                    config = config,
                                    settings = settings,
                                    inputDevices = inputDevices,
                                    onSelectWindowsVersion = onSelectWindowsVersion,
                                    onUpdateSettings = workspaceViewModel::updateDisplaySettings,
                                    onOpenConfigDialog = { showConfigDialog = true },
                                    onRefreshInputDevices = workspaceViewModel::refreshInputDevices,
                                    onOpenGaming = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.GAMING_HUB, maximized = !isWide) },
                                    onOpenStorage = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.STORAGE, maximized = !isWide) }
                                )
                                CloudPcWindowType.WINLATOR -> WinlatorRealStudioContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = accentColor,
                                    onOpenExternalUrl = onOpenExternalPortal,
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true) },
                                    onCopyConfig = workspaceViewModel::copyToClipboard,
                                    onLaunchGtaVCloud = onLaunchGtaVCloud
                                )
                            }
                        }
                    }

                    // Virtual Touch Mouse Cursor dot when trackpad is active
                    if (settings.touchMouseEnabled) {
                        Box(
                            modifier = Modifier
                                .offset(x = canvasW * cursorNorm.first, y = canvasH * cursorNorm.second)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(RealCloudBlue)
                        )
                        TouchMouseTrackpadOverlay(
                            onMoveCursor = workspaceViewModel::moveVirtualCursor,
                            onActionFeedback = { msg -> workspaceViewModel.pushNotification("Touch Mouse", msg) },
                            onClose = { workspaceViewModel.updateDisplaySettings { it.copy(touchMouseEnabled = false) } },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                        )
                    }

                    // Start Menu overlay (Screenshot 4)
                    if (startMenuOpen) {
                        WindowsStartMenu(
                            ownerTag = ownerTag,
                            isBackendConnected = hasConnectedBackend,
                            accentColor = accentColor,
                            onLaunchApp = handleLaunchApp,
                            onPowerAction = handleSidebarPowerOrRefresh,
                            onOpenFiles = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER, maximized = !isWide) },
                            onOpenSettings = { workspaceViewModel.openSettingsCategory(WindowsSettingsCategory.DISPLAY, maximized = !isWide) },
                            onClose = workspaceViewModel::closeStartMenu,
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                        )
                    }

                    // Notification Center overlay
                    if (notificationCenterOpen) {
                        CloudPcNotificationCenter(
                            notifications = notifications,
                            settings = settings,
                            inputDevices = inputDevices,
                            onUpdateSettings = workspaceViewModel::updateDisplaySettings,
                            onClearNotifications = workspaceViewModel::clearNotifications,
                            onClose = workspaceViewModel::closeNotificationCenter,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        )
                    }

                    // Virtual Keyboard & PC Modifier Bar
                    if (settings.virtualKeyboardEnabled) {
                        VirtualKeyboardBar(
                            onCopyToClipboard = workspaceViewModel::copyToClipboard,
                            onReadClipboard = workspaceViewModel::readClipboardText,
                            onClose = { workspaceViewModel.updateDisplaySettings { it.copy(virtualKeyboardEnabled = false) } },
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                        )
                    }

                    // Night light warm eye-care overlay (Screenshot 1)
                    if (settings.nightLightEnabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x28FF8C00))
                        )
                    }
                }
            }
        }

        // Windows-style Taskbar
        WindowsTaskbar(
            windows = windows,
            startMenuOpen = startMenuOpen,
            splitScreenActive = splitScreenActive,
            touchMouseEnabled = settings.touchMouseEnabled,
            virtualKeyboardEnabled = settings.virtualKeyboardEnabled,
            notificationCount = notifications.size,
            onToggleStartMenu = workspaceViewModel::toggleStartMenu,
            onOpenSearch = {
                if (!startMenuOpen) workspaceViewModel.toggleStartMenu()
            },
            onToggleSplitScreen = workspaceViewModel::toggleSplitScreen,
            onClickWindowPill = workspaceViewModel::toggleMinimizeFromTaskbar,
            onToggleTouchMouse = {
                workspaceViewModel.updateDisplaySettings { it.copy(touchMouseEnabled = !it.touchMouseEnabled) }
            },
            onToggleVirtualKeyboard = {
                workspaceViewModel.updateDisplaySettings { it.copy(virtualKeyboardEnabled = !it.virtualKeyboardEnabled) }
            },
            onToggleNotificationCenter = workspaceViewModel::toggleNotificationCenter
        )
    }
}

@Composable
private fun DesktopShortcutIcon(
    icon: ImageVector,
    label: String,
    accent: Color,
    iconSize: DesktopIconSize = DesktopIconSize.MEDIUM,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.25f),
        modifier = Modifier
            .width(iconSize.tileDp.dp)
            .height(iconSize.tileDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("desktop_icon_${label.lowercase().replace(' ', '_')}")
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize.iconDp.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size((iconSize.iconDp * 0.58f).dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
