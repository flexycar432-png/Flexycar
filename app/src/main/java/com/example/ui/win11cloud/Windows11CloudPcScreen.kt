package com.example.ui.win11cloud

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Win11BgTop = Color(0xFF06101E)
private val Win11BgBottom = Color(0xFF040914)
private val Win11Accent = Color(0xFF00A4EF)
private val Win11BorderColor = Color(0xFF1E3554)

@Composable
fun Windows11CloudPcScreen(
    viewModel: Windows11CloudPcViewModel,
    onFullscreenChanged: (Boolean) -> Unit = {},
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }

    val uploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadDocument(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        if (state.config.hasGateway) {
            viewModel.refreshStatus()
        }
    }

    LaunchedEffect(isFullscreen) {
        onFullscreenChanged(isFullscreen)
    }

    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onFullscreenChanged(false)
            onBack()
        }
    }

    if (isFullscreen && state.activeStreamUrl != null) {
        Windows11RemoteDesktopView(
            streamUrl = state.activeStreamUrl,
            status = state.status,
            statusMessage = state.statusMessage,
            isFullscreen = true,
            onToggleFullscreen = { isFullscreen = false },
            onDisconnect = {
                isFullscreen = false
                viewModel.disconnect()
            },
            onUploadClick = { uploadLauncher.launch(arrayOf("*/*")) },
            onOpenWindowsAppRdp = viewModel::openNativeRdpClient,
            onOpenSetupTab = {
                isFullscreen = false
                selectedTab = 2
            },
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        )
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF10243D),
                    contentColor = Color.White
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Win11BgTop, Win11BgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                onFullscreenChanged(false)
                                onBack()
                            },
                            modifier = Modifier.testTag("win11_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to dashboard",
                                tint = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Win11Accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Win11Accent.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DesktopWindows,
                                contentDescription = null,
                                tint = Win11Accent,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Windows 11 Cloud PC",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Persistent VM • Tailscale • NLA Protected",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9BB2CE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Win11StatusPill(
                            status = state.status,
                            latencyMs = state.latencyMs
                        )
                    }
                }

                // Primary Connect / Disconnect Controls
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = viewModel::connect,
                            enabled = !state.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Win11Accent),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("win11_connect_btn")
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.status == Win11ConnectionStatus.CONNECTING) "Connecting..." else "Connect",
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = viewModel::disconnect,
                            enabled = state.activeStreamUrl != null || state.status == Win11ConnectionStatus.ONLINE,
                            border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("win11_disconnect_btn")
                        ) {
                            Icon(
                                Icons.Rounded.LinkOff,
                                contentDescription = null,
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Disconnect", color = Color(0xFFFCA5A5), maxLines = 1)
                        }
                        IconButton(
                            onClick = viewModel::refreshStatus,
                            enabled = !state.isBusy,
                            modifier = Modifier.testTag("win11_header_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh Windows VM status",
                                tint = Color(0xFF9BB2CE)
                            )
                        }
                        if (state.activeStreamUrl != null) {
                            IconButton(
                                onClick = { isFullscreen = true },
                                modifier = Modifier.testTag("win11_header_fullscreen_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen remote desktop",
                                    tint = Win11Accent
                                )
                            }
                        }
                    }
                }

                // Embedded Remote Desktop Viewport
                item {
                    Windows11RemoteDesktopView(
                        streamUrl = state.activeStreamUrl,
                        status = state.status,
                        statusMessage = state.statusMessage,
                        isFullscreen = false,
                        onToggleFullscreen = { isFullscreen = true },
                        onDisconnect = viewModel::disconnect,
                        onUploadClick = { uploadLauncher.launch(arrayOf("*/*")) },
                        onOpenWindowsAppRdp = viewModel::openNativeRdpClient,
                        onOpenSetupTab = { selectedTab = 2 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                    )
                }

                // Tab Bar
                item {
                    val tabs = listOf("Workspace & Tools", "Files & Clipboard", "Setup & Security")
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A1628),
                        border = BorderStroke(1.dp, Win11BorderColor)
                    ) {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = Win11Accent,
                            indicator = { positions ->
                                if (selectedTab < positions.size) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                                        color = Win11Accent
                                    )
                                }
                            },
                            divider = {}
                        ) {
                            tabs.forEachIndexed { index, label ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    modifier = Modifier.testTag("win11_tab_$index"),
                                    text = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selectedTab == index) Color.White else Color(0xFF9BB2CE),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Tab Content
                item {
                    when (selectedTab) {
                        0 -> Win11WorkspaceToolsTab(
                            state = state,
                            onRefreshStatus = viewModel::refreshStatus
                        )
                        1 -> Win11FilesClipboardTab(
                            state = state,
                            onUploadClick = { uploadLauncher.launch(arrayOf("*/*")) },
                            onRefreshFiles = viewModel::refreshFiles,
                            onDownloadFile = { name -> viewModel.downloadAndShareFile(context, name) },
                            onPushClipboard = { viewModel.pushAndroidClipboard(context) },
                            onPullClipboard = { viewModel.pullClipboard(copyToAndroid = false) },
                            onCopyRemoteClipboard = { viewModel.pullClipboard(copyToAndroid = true, context = context) }
                        )
                        else -> Win11SetupSecurityTab(
                            state = state,
                            onSaveConfig = viewModel::saveConfig,
                            onClearConfig = viewModel::clearConfig,
                            onOpenWindowsAppRdp = viewModel::openNativeRdpClient
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Win11StatusPill(
    status: Win11ConnectionStatus,
    latencyMs: Int?
) {
    val dotColor = when (status) {
        Win11ConnectionStatus.ONLINE -> Color(0xFF34D399)
        Win11ConnectionStatus.CONNECTING -> Color(0xFFFBBF24)
        Win11ConnectionStatus.OFFLINE -> Color(0xFFF87171)
        Win11ConnectionStatus.SETUP_REQUIRED -> Color(0xFF38BDF8)
    }
    val text = if (status == Win11ConnectionStatus.ONLINE && latencyMs != null) {
        "${status.label} • ${latencyMs}ms"
    } else {
        status.label
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = dotColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f)),
        modifier = Modifier.testTag("win11_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = dotColor,
                maxLines = 1
            )
        }
    }
}
