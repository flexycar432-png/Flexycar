package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.cloudpc.CloudPcAppCatalog
import com.example.data.cloudpc.CloudPcAppItem
import com.example.data.cloudpc.CloudPcLaunchKind
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.CloudPcPowerState
import com.example.data.cloudpc.CloudPcWindowType
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.WindowDisplayMode
import com.example.data.cloudpc.WindowsVersion
import com.example.data.model.SteamConnectionState
import com.example.ui.CloudPcWorkspaceViewModel
import com.example.ui.RealCloudPcUiState
import com.example.ui.components.AppsLauncherWindowContent
import com.example.ui.components.CalculatorWindowContent
import com.example.ui.components.CloudPcConfigDialog
import com.example.ui.components.CloudPcNotificationCenter
import com.example.ui.components.CloudPcWindowFrame
import com.example.ui.components.CodingDevWindowContent
import com.example.ui.components.DesktopContextMenu
import com.example.ui.components.FileExplorerWindowContent
import com.example.ui.components.GamingHubWindowContent
import com.example.ui.components.MediaStudioWindowContent
import com.example.ui.components.NewCloudPcSetupSpec
import com.example.ui.components.NewCloudPcSetupWizard
import com.example.ui.components.NotepadWindowContent
import com.example.ui.components.PerformanceWindowContent
import com.example.ui.components.RealCloudBlue
import com.example.ui.components.RealCloudPurple
import com.example.ui.components.RemoteDesktopWindowContent
import com.example.ui.components.SettingsWindowContent
import com.example.ui.components.StorageWindowContent
import com.example.ui.components.TaskManagerWindowContent
import com.example.ui.components.TerminalWindowContent
import com.example.ui.components.TouchMouseTrackpadOverlay
import com.example.ui.components.VirtualKeyboardBar
import com.example.ui.components.WinlatorRealStudioContent
import com.example.ui.components.WindowsStartMenu
import com.example.ui.components.WindowsTaskbar

private enum class LeftControlItem(val label: String, val icon: ImageVector) {
    MY_CLOUD_PC("My Cloud PC", Icons.Rounded.Computer),
    START_PC("Start PC", Icons.Rounded.PowerSettingsNew),
    SHUT_DOWN("Shut Down", Icons.Rounded.Stop),
    RESTART("Restart", Icons.Rounded.RestartAlt),
    RECONNECT("Reconnect", Icons.Rounded.Refresh),
    MY_FILES("My Files", Icons.Rounded.Folder),
    SETTINGS("Settings", Icons.Rounded.Settings),
    PERFORMANCE("Performance", Icons.Rounded.Memory),
    FULLSCREEN("Fullscreen", Icons.Rounded.Fullscreen)
}

/**
 * Independent NEW CLOUD PC experience inside Play Verse.
 * Starts with a Windows 11-inspired first-time setup flow, then transitions to the
 * full Windows 11-style desktop interface with a separate left control panel.
 * Displays exact text "DESKTOP CONNECTED" at the top ONLY when a real remote PC
 * connection is confirmed.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun NewCloudPcScreen(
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
    onInstallApp: (RealCloudPcInstance, String, String, (String) -> Unit) -> Unit,
    onLaunchMoonlight: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onOpenNvidiaPcHost: () -> Unit,
    onOpenExternalPortal: (String) -> Unit,
    onLaunchGtaVCloud: () -> Unit = {},
    onFullscreenChanged: (Boolean) -> Unit,
    onNavigateBack: () -> Unit
) {
    var setupCompleted by remember { mutableStateOf(false) }
    var lastSpec by remember { mutableStateOf<NewCloudPcSetupSpec?>(null) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var contextMenuExpanded by remember { mutableStateOf(false) }
    var selectedControl by remember { mutableStateOf(LeftControlItem.MY_CLOUD_PC) }

    val windows by workspaceViewModel.windows.collectAsStateWithLifecycle()
    val startMenuOpen by workspaceViewModel.startMenuOpen.collectAsStateWithLifecycle()
    val notificationCenterOpen by workspaceViewModel.notificationCenterOpen.collectAsStateWithLifecycle()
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
    val instances = remember(uiState) {
        when (uiState) {
            is RealCloudPcUiState.Ready -> uiState.instances
            is RealCloudPcUiState.Error -> uiState.cachedInstances
            else -> emptyList()
        }
    }
    val primaryInstance = instances.firstOrNull()
    val isRealDesktopConnected = uiState is RealCloudPcUiState.Ready &&
        instances.any { it.state == CloudPcPowerState.RUNNING }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) workspaceViewModel.addStagedFile(uri)
    }

    LaunchedEffect(settings.fullscreenMode) {
        onFullscreenChanged(settings.fullscreenMode)
    }

    BackHandler {
        when {
            startMenuOpen || notificationCenterOpen -> workspaceViewModel.closeOverlays()
            settings.fullscreenMode -> workspaceViewModel.updateDisplaySettings { it.copy(fullscreenMode = false) }
            else -> {
                onFullscreenChanged(false)
                onNavigateBack()
            }
        }
    }

    if (showConfigDialog) {
        CloudPcConfigDialog(
            initialBaseUrl = config.baseUrl,
            initialToken = config.apiToken,
            initialWindows = config.preferredWindows,
            onDismiss = { showConfigDialog = false },
            onSave = onSaveBackendConfig,
            onDisconnect = onDisconnectBackend
        )
    }

    if (!setupCompleted) {
        NewCloudPcSetupWizard(
            defaultWindows = config.preferredWindows,
            ownerTag = ownerTag,
            isBackendConfigured = config.isConfigured,
            onExit = onNavigateBack,
            onOpenBackendConfig = { showConfigDialog = true },
            onAttemptCreateRealPc = { spec, callback ->
                lastSpec = spec
                onCreateSession(spec.toCreateRequest(ownerTag)) { ok ->
                    if (ok) {
                        callback(true, null)
                    } else {
                        callback(false, "Backend could not create the Windows VM. Check your server URL, token, and licensed AMI settings.")
                    }
                }
            },
            onEnterDesktop = { spec, _ ->
                lastSpec = spec
                setupCompleted = true
                workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true)
            }
        )
        return
    }

    val handleLaunchApp: (CloudPcAppItem) -> Unit = { app ->
        workspaceViewModel.closeStartMenu()
        when (app.launchKind) {
            CloudPcLaunchKind.OPEN_INTERNAL_WINDOW -> app.targetWindow?.let { workspaceViewModel.openOrFocusWindow(it) }
            CloudPcLaunchKind.OPEN_WEB_URL -> if (app.targetUrl.isNotBlank()) onOpenExternalPortal(app.targetUrl)
            CloudPcLaunchKind.OPEN_STEAM_LINK -> if (primaryInstance != null) onOpenSteamOnInstance(primaryInstance) else onLaunchSteamLink()
            CloudPcLaunchKind.OPEN_MOONLIGHT -> {
                if (app.windowsCommand.isNotBlank()) workspaceViewModel.copyToClipboard(app.name, app.windowsCommand)
                onLaunchMoonlight()
            }
            CloudPcLaunchKind.OPEN_REMOTE_WINDOWS -> {
                if (app.windowsCommand.isNotBlank()) workspaceViewModel.copyToClipboard("${app.name} command", app.windowsCommand)
                if (primaryInstance != null) onConnectInstance(primaryInstance)
                else {
                    workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, maximized = true)
                    workspaceViewModel.pushNotification(
                        "${app.name} Requires Remote PC",
                        "Connect a real Windows 10/11 PC to execute ${app.name}.",
                        isWarning = true
                    )
                }
            }
        }
    }

    val handleLeftControl: (LeftControlItem) -> Unit = { item ->
        selectedControl = item
        when (item) {
            LeftControlItem.MY_CLOUD_PC -> workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP)
            LeftControlItem.START_PC -> {
                if (primaryInstance != null) onPowerAction(primaryInstance, CloudPcPowerAction.START)
                else showConfigDialog = true
            }
            LeftControlItem.SHUT_DOWN -> {
                if (primaryInstance != null) onPowerAction(primaryInstance, CloudPcPowerAction.STOP)
                else workspaceViewModel.pushNotification("No PC Connected", "Configure a remote Windows PC first.", isWarning = true)
            }
            LeftControlItem.RESTART -> {
                if (primaryInstance != null) onPowerAction(primaryInstance, CloudPcPowerAction.RESTART)
                else workspaceViewModel.pushNotification("No PC Connected", "Configure a remote Windows PC first.", isWarning = true)
            }
            LeftControlItem.RECONNECT -> {
                onRefresh()
                workspaceViewModel.refreshInputDevices()
            }
            LeftControlItem.MY_FILES -> workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER)
            LeftControlItem.SETTINGS -> workspaceViewModel.openOrFocusWindow(CloudPcWindowType.SETTINGS)
            LeftControlItem.PERFORMANCE -> workspaceViewModel.openOrFocusWindow(CloudPcWindowType.PERFORMANCE)
            LeftControlItem.FULLSCREEN -> workspaceViewModel.updateDisplaySettings { it.copy(fullscreenMode = !it.fullscreenMode) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060917))
            .statusBarsPadding()
            .testTag("new_cloud_pc_desktop_root")
    ) {
        // Exact top connection status bar
        Surface(
            color = if (isRealDesktopConnected) Color(0xFF0D2B1B) else Color(0xFF211A0A),
            border = BorderStroke(0.8.dp, if (isRealDesktopConnected) Color(0xFF22C55E) else Color(0xFFF59E0B).copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().testTag("new_cloud_pc_top_status")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onFullscreenChanged(false); onNavigateBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Play Verse", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isRealDesktopConnected) Color(0xFF4ADE80) else Color(0xFFFBBF24))
                    )
                    Text(
                        text = if (isRealDesktopConnected) "DESKTOP CONNECTED" else "NOT CONNECTED — SETUP PREVIEW",
                        color = if (isRealDesktopConnected) Color(0xFF86EFAC) else Color(0xFFFDE68A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
                IconButton(onClick = { setupCompleted = false }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Re-run setup", tint = Color(0xFFC4B5FD), modifier = Modifier.size(18.dp))
                }
            }
        }

        // Main Workspace Row: Left Control Panel + Full Windows 11 Desktop
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 680.dp
            Row(modifier = Modifier.fillMaxSize()) {
                // Separate Left Control Panel
                Surface(
                    color = Color(0xFF0A0C1D),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.width(if (isWide) 154.dp else 56.dp).fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LeftControlItem.entries.forEach { item ->
                            val isActive = selectedControl == item
                            val icon = if (item == LeftControlItem.FULLSCREEN && settings.fullscreenMode) Icons.Rounded.FullscreenExit else item.icon
                            val tint = when {
                                isActive -> Color(0xFF93C5FD)
                                item == LeftControlItem.START_PC -> Color(0xFF4ADE80)
                                item == LeftControlItem.SHUT_DOWN -> Color(0xFFFCA5A5)
                                item == LeftControlItem.RESTART -> Color(0xFFFCD34D)
                                else -> Color.White.copy(alpha = 0.72f)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActive) RealCloudBlue.copy(alpha = 0.24f) else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { handleLeftControl(item) }
                                    .testTag("new_pc_ctrl_${item.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = if (isWide) 10.dp else 0.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (isWide) Arrangement.spacedBy(8.dp) else Arrangement.Center
                                ) {
                                    Icon(icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(18.dp))
                                    if (isWide) {
                                        Text(
                                            text = item.label,
                                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Windows 11-style Bloom Desktop Area
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .drawBehind {
                            drawRect(Brush.linearGradient(listOf(Color(0xFF0A1436), Color(0xFF0C1028), Color(0xFF1A0F35))))
                            drawCircle(
                                Brush.radialGradient(listOf(Color(0x553B82F6), Color.Transparent), Offset(size.width * 0.5f, size.height * 0.45f), size.maxDimension * 0.55f),
                                size.maxDimension * 0.55f,
                                Offset(size.width * 0.5f, size.height * 0.45f)
                            )
                            drawCircle(
                                Brush.radialGradient(listOf(Color(0x448B5CF6), Color.Transparent), Offset(size.width * 0.6f, size.height * 0.55f), size.maxDimension * 0.42f),
                                size.maxDimension * 0.42f,
                                Offset(size.width * 0.6f, size.height * 0.55f)
                            )
                        }
                        .combinedClickable(
                            onClick = { workspaceViewModel.closeOverlays() },
                            onLongClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                contextMenuExpanded = true
                            }
                        )
                ) {
                    val canvasW = maxWidth
                    val canvasH = maxHeight

                    Box(modifier = Modifier.align(Alignment.TopStart).padding(20.dp)) {
                        DesktopContextMenu(
                            expanded = contextMenuExpanded,
                            onDismiss = { contextMenuExpanded = false },
                            onRefresh = onRefresh,
                            onOpenWindow = { workspaceViewModel.openOrFocusWindow(it) },
                            onToggleSplitScreen = workspaceViewModel::toggleSplitScreen,
                            onConfigureBackend = { showConfigDialog = true }
                        )
                    }

                    // Realistic Windows 11 Desktop Icons
                    FlowRow(
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WinDesktopIcon(Icons.Rounded.Folder, "File Explorer", Color(0xFFF59E0B)) { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER, !isWide) }
                        WinDesktopIcon(Icons.Rounded.Public, "Chrome", Color(0xFF4285F4)) { CloudPcAppCatalog.allApps.find { it.id == "chrome" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Videocam, "YouTube", Color(0xFFFF0033)) { CloudPcAppCatalog.allApps.find { it.id == "youtube" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Public, "Edge", Color(0xFF0EA5E9)) { CloudPcAppCatalog.allApps.find { it.id == "edge" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Code, "VS Code", Color(0xFF3B82F6)) { CloudPcAppCatalog.allApps.find { it.id == "vscode" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Computer, "Office", Color(0xFFEA580C)) { CloudPcAppCatalog.allApps.find { it.id == "office" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Movie, "Video Edit", Color(0xFFEC4899)) { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.MEDIA_STUDIO, !isWide) }
                        WinDesktopIcon(Icons.Rounded.SportsEsports, "Winlator", Color(0xFF22C55E)) { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.WINLATOR, !isWide) }
                        WinDesktopIcon(Icons.Rounded.SportsEsports, "Steam", Color(0xFF38BDF8)) { CloudPcAppCatalog.allApps.find { it.id == "steam" }?.let(handleLaunchApp) }
                        WinDesktopIcon(Icons.Rounded.Settings, "Settings", Color(0xFFA855F7)) { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.SETTINGS, !isWide) }
                    }

                    // Active Multi-Windows
                    val visibleWindows = windows.filterNot { it.isMinimized }.sortedBy { it.zIndex }
                    val topWindowType = visibleWindows.lastOrNull()?.type
                    val scaleFactor = (settings.desktopScalePercent / 100f).coerceIn(0.75f, 1.25f)

                    visibleWindows.forEach { win ->
                        val winMod = when {
                            !isWide && win.displayMode == WindowDisplayMode.SPLIT_LEFT -> Modifier.fillMaxWidth().height(canvasH / 2).align(Alignment.TopCenter)
                            !isWide && win.displayMode == WindowDisplayMode.SPLIT_RIGHT -> Modifier.fillMaxWidth().height(canvasH / 2).align(Alignment.BottomCenter)
                            isWide && win.displayMode == WindowDisplayMode.SPLIT_LEFT -> Modifier.width(canvasW / 2).fillMaxHeight().align(Alignment.CenterStart)
                            isWide && win.displayMode == WindowDisplayMode.SPLIT_RIGHT -> Modifier.width(canvasW / 2).fillMaxHeight().align(Alignment.CenterEnd)
                            win.displayMode == WindowDisplayMode.MAXIMIZED || !isWide -> Modifier.fillMaxSize()
                            else -> {
                                val w = (win.widthDp * scaleFactor).dp.coerceAtMost(canvasW - 12.dp)
                                val h = (win.heightDp * scaleFactor).dp.coerceAtMost(canvasH - 12.dp)
                                val x = win.offsetXDp.dp.coerceIn(0.dp, (canvasW - w).coerceAtLeast(0.dp))
                                val y = win.offsetYDp.dp.coerceIn(0.dp, (canvasH - h).coerceAtLeast(0.dp))
                                Modifier.offset(x, y).width(w).height(h)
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
                            modifier = winMod
                        ) {
                            when (win.type) {
                                CloudPcWindowType.REMOTE_DESKTOP -> RemoteDesktopWindowContent(
                                    config = config,
                                    uiState = uiState,
                                    busyInstanceId = busyInstanceId,
                                    onSelectWindowsVersion = onSelectWindowsVersion,
                                    onOpenConfigDialog = { showConfigDialog = true },
                                    onOpenCreateDialog = { setupCompleted = false },
                                    onRefresh = onRefresh,
                                    onPowerAction = onPowerAction,
                                    onConnectInstance = onConnectInstance,
                                    onOpenSteamOnInstance = onOpenSteamOnInstance,
                                    onOpenNvidiaPcHost = onOpenNvidiaPcHost,
                                    onLaunchMoonlight = onLaunchMoonlight,
                                    onLaunchSteamLink = onLaunchSteamLink,
                                    onOpenExternalPortal = onOpenExternalPortal
                                )
                                CloudPcWindowType.FILE_EXPLORER -> FileExplorerWindowContent(
                                    stagedFiles = stagedFiles,
                                    hasConnectedPc = primaryInstance != null,
                                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                                    onRemoveFile = workspaceViewModel::removeStagedFile,
                                    onCopyFileName = { name -> workspaceViewModel.copyToClipboard("File name", name) },
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, true) }
                                )
                                CloudPcWindowType.APPS_LAUNCHER -> AppsLauncherWindowContent(
                                    hasConnectedPc = primaryInstance != null,
                                    agentOnline = primaryInstance?.agentOnline == true,
                                    installedApps = primaryInstance?.installedApps.orEmpty(),
                                    onLaunchApp = handleLaunchApp,
                                    onInstallApp = { app ->
                                        primaryInstance?.let { pc ->
                                            onInstallApp(pc, app.id, app.name) { msg -> workspaceViewModel.pushNotification(app.name, msg) }
                                        }
                                    },
                                    onCopyCommand = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.GAMING_HUB -> GamingHubWindowContent(
                                    steamSummary = if (steamState is SteamConnectionState.Connected) "Steam linked (${steamState.ownedCount} games)" else "Sign into Steam inside remote Windows PC",
                                    inputDevices = inputDevices,
                                    onLaunchSteamLink = onLaunchSteamLink,
                                    onLaunchMoonlight = onLaunchMoonlight,
                                    onOpenNvidiaPcHost = onOpenNvidiaPcHost,
                                    onCopyCommand = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.CODING_DEV -> CodingDevWindowContent(
                                    hasConnectedPc = primaryInstance != null,
                                    onCopyCommand = workspaceViewModel::copyToClipboard,
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, true) }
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
                                CloudPcWindowType.SETTINGS -> SettingsWindowContent(
                                    config = config,
                                    settings = settings,
                                    inputDevices = inputDevices,
                                    onSelectWindowsVersion = onSelectWindowsVersion,
                                    onUpdateSettings = workspaceViewModel::updateDisplaySettings,
                                    onOpenConfigDialog = { showConfigDialog = true },
                                    onRefreshInputDevices = workspaceViewModel::refreshInputDevices
                                )
                                CloudPcWindowType.CALCULATOR -> CalculatorWindowContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = Color(settings.accentColorHex)
                                )
                                CloudPcWindowType.NOTEPAD -> NotepadWindowContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = Color(settings.accentColorHex),
                                    onCopy = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.TERMINAL -> TerminalWindowContent(
                                    ownerTag = lastSpec?.pcName ?: ownerTag,
                                    primaryPcName = primaryInstance?.name,
                                    stagedFileNames = stagedFiles.map { it.displayName },
                                    accentColor = Color(settings.accentColorHex),
                                    onCopy = workspaceViewModel::copyToClipboard
                                )
                                CloudPcWindowType.TASK_MANAGER -> TaskManagerWindowContent(
                                    openWindows = windows,
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = Color(settings.accentColorHex),
                                    onEndTask = workspaceViewModel::closeWindow
                                )
                                CloudPcWindowType.WINLATOR -> WinlatorRealStudioContent(
                                    isDarkMode = settings.isDarkMode,
                                    accentColor = Color(settings.accentColorHex),
                                    onOpenExternalUrl = onOpenExternalPortal,
                                    onOpenRemotePc = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP, true) },
                                    onCopyConfig = workspaceViewModel::copyToClipboard,
                                    onLaunchGtaVCloud = onLaunchGtaVCloud
                                )
                            }
                        }
                    }

                    if (settings.touchMouseEnabled) {
                        Box(
                            modifier = Modifier
                                .offset(canvasW * cursorNorm.first, canvasH * cursorNorm.second)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(RealCloudBlue)
                        )
                        TouchMouseTrackpadOverlay(
                            onMoveCursor = workspaceViewModel::moveVirtualCursor,
                            onActionFeedback = { workspaceViewModel.pushNotification("Touch Mouse", it) },
                            onClose = { workspaceViewModel.updateDisplaySettings { it.copy(touchMouseEnabled = false) } },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        )
                    }

                    if (startMenuOpen) {
                        WindowsStartMenu(
                            ownerTag = lastSpec?.pcName ?: ownerTag,
                            isBackendConnected = isRealDesktopConnected,
                            onLaunchApp = handleLaunchApp,
                            onPowerAction = {
                                handleLeftControl(LeftControlItem.RECONNECT)
                            },
                            onOpenSettings = { workspaceViewModel.openOrFocusWindow(CloudPcWindowType.SETTINGS) },
                            onClose = workspaceViewModel::closeStartMenu,
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                        )
                    }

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

                    if (settings.virtualKeyboardEnabled) {
                        VirtualKeyboardBar(
                            onCopyToClipboard = workspaceViewModel::copyToClipboard,
                            onReadClipboard = workspaceViewModel::readClipboardText,
                            onClose = { workspaceViewModel.updateDisplaySettings { it.copy(virtualKeyboardEnabled = false) } },
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }

        // Bottom Windows 11-style Taskbar
        WindowsTaskbar(
            windows = windows,
            startMenuOpen = startMenuOpen,
            splitScreenActive = splitScreenActive,
            touchMouseEnabled = settings.touchMouseEnabled,
            virtualKeyboardEnabled = settings.virtualKeyboardEnabled,
            notificationCount = notifications.size,
            onToggleStartMenu = workspaceViewModel::toggleStartMenu,
            onOpenSearch = { if (!startMenuOpen) workspaceViewModel.toggleStartMenu() },
            onToggleSplitScreen = workspaceViewModel::toggleSplitScreen,
            onClickWindowPill = workspaceViewModel::toggleMinimizeFromTaskbar,
            onToggleTouchMouse = { workspaceViewModel.updateDisplaySettings { it.copy(touchMouseEnabled = !it.touchMouseEnabled) } },
            onToggleVirtualKeyboard = { workspaceViewModel.updateDisplaySettings { it.copy(virtualKeyboardEnabled = !it.virtualKeyboardEnabled) } },
            onToggleNotificationCenter = workspaceViewModel::toggleNotificationCenter
        )
    }
}

@Composable
private fun WinDesktopIcon(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.28f),
        modifier = Modifier
            .width(74.dp)
            .height(74.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(26.dp))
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
