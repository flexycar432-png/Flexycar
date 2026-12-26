package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServerCatalog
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class DesktopWindow(val title: String) {
    RDP("Windows 10/11 RDP Connection"),
    NOTEPAD("Notepad — notes.txt"),
    CALCULATOR("Calculator"),
    EXPLORER("File Explorer — Play Verse"),
    BROWSER("Microsoft Edge & Cloud Hub"),
    TASK_MANAGER("Task Manager & Network")
}

private data class DesktopIconItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val onOpen: () -> Unit
)

private val pcWallpapers = listOf(
    "Horizon Race" to R.drawable.img_card_horizon_race,
    "Coastal Heist" to R.drawable.img_hero_coastal_heist,
    "Cyber Night" to R.drawable.img_card_cyber_night,
    "Frontier Dusk" to R.drawable.img_card_western_frontier
)

/**
 * Full-screen landscape Gaming Cloud PC Desktop workspace with:
 * - Real Microsoft RDP (Windows 10/11) launch & TCP port reachability test
 * - Touch-controlled virtual mouse cursor overlay + soft keyboard toggle
 * - Switchable gaming wallpapers (default: Horizon Race — distinct from Cloud Phone!)
 * - Working persistent Notepad, Calculator, File Explorer, Web/Microsoft 365 Hub, Speed Test
 * - Honest DEMO CLOUD PC badge when no live remote Windows host is connected
 */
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

    // Hidden system cursor so ONLY our single blue-green gaming arrow appears when a physical mouse is connected
    val hiddenAndroidPointer = remember(context) {
        android.view.PointerIcon.getSystemIcon(context, android.view.PointerIcon.TYPE_NULL)
    }
    val hiddenComposePointer = remember(hiddenAndroidPointer) {
        PointerIcon(hiddenAndroidPointer)
    }

    DisposableEffect(context) {
        val activity = context.findPcActivity()
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity?.requestedOrientation = prev }
    }

    val pcPrefs = remember(context) {
        context.getSharedPreferences("play_verse_cloud_pc_notes", Context.MODE_PRIVATE)
    }

    var activeWindow by remember { mutableStateOf<DesktopWindow?>(DesktopWindow.RDP) }
    var startMenuOpen by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }
    var wallpaperIndex by remember { mutableIntStateOf(pcPrefs.getInt("wallpaper_idx", 0).coerceIn(0, pcWallpapers.lastIndex)) }
    var clock by remember { mutableStateOf(formatPcTime()) }
    var dateStr by remember { mutableStateOf(formatPcDate()) }

    // Saved real Windows 10/11 RDP connection info
    var rdpHost by remember { mutableStateOf(pcPrefs.getString("rdp_host", "").orEmpty()) }
    var rdpPort by remember { mutableStateOf(pcPrefs.getString("rdp_port", "3389").orEmpty()) }
    var rdpUser by remember { mutableStateOf(pcPrefs.getString("rdp_user", "").orEmpty()) }
    var rdpStatusMsg by remember { mutableStateOf<String?>(null) }
    var rdpTesting by remember { mutableStateOf(false) }
    var rdpOnline by remember { mutableStateOf(false) }

    // Single blue-green gaming cursor (tracks real mouse 1:1 AND touch fallback without hiding clicks)
    var cursorEnabled by remember { mutableStateOf(true) }
    var cursorPos by remember { mutableStateOf(Offset(420f, 220f)) }

    // Ensure the underlying Android View also suppresses the default white system cursor while custom cursor is active
    DisposableEffect(view, cursorEnabled, hiddenAndroidPointer) {
        val prevIcon = view.pointerIcon
        if (cursorEnabled) {
            view.pointerIcon = hiddenAndroidPointer
        }
        onDispose {
            view.pointerIcon = prevIcon
        }
    }

    var notepadText by remember {
        mutableStateOf(
            pcPrefs.getString(
                "notes_txt",
                "Play Verse Cloud PC — Notepad\n\n- Type here with your phone or Bluetooth keyboard!\n- Drag anywhere to glide the mouse cursor.\n- Use Windows 10/11 RDP to connect a real PC or cloud VM.\n"
            ).orEmpty()
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            clock = formatPcTime()
            dateStr = formatPcDate()
            delay(15_000)
        }
    }

    BackHandler {
        when {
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
                    Socket().use { s ->
                        s.connect(InetSocketAddress(h, p), 3500)
                    }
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
        pcPrefs.edit()
            .putString("rdp_host", h)
            .putString("rdp_port", p.toString())
            .putString("rdp_user", rdpUser.trim())
            .apply()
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

    val desktopIcons = remember(primary) {
        listOf(
            DesktopIconItem("pc_rdp", "Win RDP", Icons.Rounded.DesktopWindows, SteamCyan) {
                activeWindow = DesktopWindow.RDP; startMenuOpen = false
            },
            DesktopIconItem("pc_notepad", "Notepad", Icons.Outlined.Description, Color(0xFF90CAF9)) {
                activeWindow = DesktopWindow.NOTEPAD; startMenuOpen = false
            },
            DesktopIconItem("pc_calc", "Calculator", Icons.Outlined.Calculate, primary) {
                activeWindow = DesktopWindow.CALCULATOR; startMenuOpen = false
            },
            DesktopIconItem("pc_explorer", "My Games", Icons.Outlined.FolderOpen, DemoAmber) {
                activeWindow = DesktopWindow.EXPLORER; startMenuOpen = false
            },
            DesktopIconItem("pc_browser", "Edge / Web", Icons.Outlined.Public, SteamCyan) {
                activeWindow = DesktopWindow.BROWSER; startMenuOpen = false
            },
            DesktopIconItem("pc_steam", "Steam", Icons.Rounded.Computer, SteamCyan) {
                LaunchBridge.openSteamLogin(context)
            },
            DesktopIconItem("pc_task", "Speed & Info", Icons.Outlined.Speed, OnlineGreen) {
                activeWindow = DesktopWindow.TASK_MANAGER; startMenuOpen = false; onRunSpeedTest()
            },
            DesktopIconItem("pc_wallpaper", "Wallpaper", Icons.Outlined.Wallpaper, DemoAmber) {
                val next = (wallpaperIndex + 1) % pcWallpapers.size
                wallpaperIndex = next
                pcPrefs.edit().putInt("wallpaper_idx", next).apply()
            }
        )
    }

    val currentWallpaper = pcWallpapers[wallpaperIndex]

    val defaultPointerIcon = remember(context) {
        PointerIcon(android.view.PointerIcon.getSystemIcon(context, android.view.PointerIcon.TYPE_ARROW))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040706))
            .pointerHoverIcon(
                icon = if (cursorEnabled) hiddenComposePointer else defaultPointerIcon,
                overrideDescendants = true
            )
            .pointerInput(cursorEnabled) {
                if (cursorEnabled) {
                    awaitPointerEventScope {
                        while (true) {
                            // Observe on Initial pass without consuming so real mouse clicks, hovers, scrolling & text selection work natively
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull() ?: continue
                            val isMouseEvent = change.type == PointerType.Mouse
                            val isMoveOrEnter =
                                event.type == PointerEventType.Move ||
                                    event.type == PointerEventType.Enter ||
                                    event.type == PointerEventType.Press
                            if (isMouseEvent && isMoveOrEnter) {
                                cursorPos = Offset(
                                    change.position.x.coerceIn(0f, size.width.toFloat()),
                                    change.position.y.coerceIn(0f, size.height.toFloat())
                                )
                            } else if (!isMouseEvent && (event.type == PointerEventType.Press || event.type == PointerEventType.Move)) {
                                cursorPos = Offset(
                                    change.position.x.coerceIn(0f, size.width.toFloat()),
                                    change.position.y.coerceIn(0f, size.height.toFloat())
                                )
                            }
                        }
                    }
                }
            }
    ) {
        // Fresh Gaming PC Wallpaper (default: Horizon Race supercar dusk)
        PlayVerseArtworkImage(
            drawableRes = currentWallpaper.second,
            contentDescription = "Cloud PC wallpaper: ${currentWallpaper.first}",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.62f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.56f),
                            Color(0xFF051109).copy(alpha = 0.35f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                StatusPill(
                    text = when {
                        rdpOnline -> "RDP ONLINE"
                        isLiveHost -> "LIVE HOST • ${(hostStatus as HostStatusState.Online).latencyMs}ms"
                        else -> "DEMO CLOUD PC • LOCAL WORKSPACE"
                    },
                    dotColor = if (rdpOnline || isLiveHost) OnlineGreen else DemoAmber,
                    containerColor = if (rdpOnline || isLiveHost) MaterialTheme.colorScheme.secondaryContainer else DemoAmberBg.copy(alpha = 0.92f),
                    textColor = if (rdpOnline || isLiveHost) OnlineGreen else DemoAmber,
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                // Desktop Icons on the Left — compact spacing so all 4 rows fit cleanly above the taskbar
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .width(184.dp)
                        .fillMaxHeight()
                        .align(Alignment.TopStart),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(desktopIcons, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = item.onOpen)
                                .padding(vertical = 3.dp, horizontal = 3.dp)
                                .testTag(item.id),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.62f))
                                    .border(1.dp, item.accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = item.label, tint = item.accent, modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Active Desktop Window
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeWindow != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 186.dp, end = 6.dp, top = 28.dp, bottom = 6.dp)
                ) {
                    activeWindow?.let { win ->
                        DesktopWindowFrame(
                            title = win.title,
                            accent = if (win == DesktopWindow.RDP) SteamCyan else primary,
                            onClose = { activeWindow = null }
                        ) {
                            when (win) {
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
                                    onOpenUrl = { url ->
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        }
                                    }
                                )
                                DesktopWindow.NOTEPAD -> NotepadApp(
                                    text = notepadText,
                                    onTextChange = {
                                        notepadText = it
                                        pcPrefs.edit().putString("notes_txt", it).apply()
                                    }
                                )
                                DesktopWindow.CALCULATOR -> CalculatorApp(accent = primary)
                                DesktopWindow.EXPLORER -> ExplorerApp(
                                    games = allGames,
                                    onOpenGame = { onOpenGameDetails(it) }
                                )
                                DesktopWindow.BROWSER -> BrowserHubApp(
                                    context = context,
                                    onOpenSteam = { LaunchBridge.openSteamLogin(context) }
                                )
                                DesktopWindow.TASK_MANAGER -> TaskManagerApp(
                                    networkTestState = networkTestState,
                                    connectedDevices = connectedDevices,
                                    onRunTest = onRunSpeedTest,
                                    onConnectHost = { showHostDialog = true },
                                    onLaunchMoonlight = onLaunchMoonlight
                                )
                            }
                        }
                    }
                }

                // Start Menu
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Surface(
                        modifier = Modifier
                            .width(308.dp)
                            .padding(bottom = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0E1411).copy(alpha = 0.97f),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PlayVerseEmblem(size = 24.dp)
                                    Column {
                                        Text("Play Verse Cloud PC", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                        Text("Wallpaper: ${currentWallpaper.first}", style = MaterialTheme.typography.labelSmall, color = primary)
                                    }
                                }
                                IconButton(onClick = onExit) {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = ErrorCrimson)
                                }
                            }
                            desktopIcons.chunked(4).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    rowItems.forEach { item ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { item.onOpen() },
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.White.copy(alpha = 0.06f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(item.icon, contentDescription = item.label, tint = item.accent, modifier = Modifier.size(18.dp))
                                                Text(item.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { startMenuOpen = false; onLaunchSteamLink() },
                                    border = BorderStroke(1.dp, SteamCyan),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Steam Link", style = MaterialTheme.typography.labelSmall, color = SteamCyan)
                                }
                                Button(
                                    onClick = onExit,
                                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson.copy(alpha = 0.85f), contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Exit PC", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Windows-style Taskbar with Mouse Cursor & Keyboard toggles
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                color = Color(0xFF0A0F0C).copy(alpha = 0.96f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { startMenuOpen = !startMenuOpen }
                                .testTag("pc_start_btn"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (startMenuOpen) primary.copy(alpha = 0.25f) else Color.Transparent
                        ) {
                            Box(modifier = Modifier.padding(8.dp)) {
                                PlayVerseEmblem(size = 20.dp)
                            }
                        }
                        TaskbarIcon(Icons.Rounded.DesktopWindows, "RDP", activeWindow == DesktopWindow.RDP, SteamCyan) {
                            activeWindow = DesktopWindow.RDP; startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Description, "Notepad", activeWindow == DesktopWindow.NOTEPAD, Color(0xFF90CAF9)) {
                            activeWindow = DesktopWindow.NOTEPAD; startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Calculate, "Calculator", activeWindow == DesktopWindow.CALCULATOR, primary) {
                            activeWindow = DesktopWindow.CALCULATOR; startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Public, "Web", activeWindow == DesktopWindow.BROWSER, SteamCyan) {
                            activeWindow = DesktopWindow.BROWSER; startMenuOpen = false
                        }
                    }

                    // Right System Tray: Cursor toggle + Keyboard toggle + Clock + Power
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { cursorEnabled = !cursorEnabled },
                            modifier = Modifier.testTag("pc_cursor_toggle")
                        ) {
                            Icon(
                                Icons.Rounded.Mouse,
                                contentDescription = "Toggle mouse cursor",
                                tint = if (cursorEnabled) primary else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (activeWindow == null) activeWindow = DesktopWindow.NOTEPAD
                                keyboardController?.show()
                            },
                            modifier = Modifier.testTag("pc_keyboard_toggle")
                        ) {
                            Icon(
                                Icons.Rounded.Keyboard,
                                contentDescription = "Show keyboard",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = primary, modifier = Modifier.size(15.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(clock, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(dateStr, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onExit, modifier = Modifier.testTag("pc_exit_btn")) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Single Blue-Green Gaming Cursor Overlay (hotspot aligned exactly at (0, 0) tip)
        if (cursorEnabled) {
            VirtualMouseCursor(
                offset = cursorPos,
                accentGreen = primary,
                accentCyan = SteamCyan
            )
        }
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
            brush = Brush.linearGradient(
                colors = listOf(Color.White, accentCyan, accentGreen),
                start = Offset.Zero,
                end = Offset(w * 0.6f, h * 0.85f)
            )
        )
        drawPath(
            pointer,
            brush = Brush.linearGradient(
                colors = listOf(accentCyan, accentGreen),
                start = Offset.Zero,
                end = Offset(w * 0.6f, h * 0.85f)
            ),
            style = Stroke(width = 3.2f, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun RdpConnectionApp(
    host: String,
    port: String,
    username: String,
    statusMsg: String?,
    testing: Boolean,
    online: Boolean,
    isRdpAppInstalled: Boolean,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUserChange: (String) -> Unit,
    onTestPort: () -> Unit,
    onLaunchRdp: () -> Unit,
    onOpenSunshine: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = DemoAmberBg,
            border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.55f))
        ) {
            Text(
                text = "Honest Note: Play Verse cannot host a free 6-hr Windows 10/11 Ultimate VM inside the APK. Connect your real Windows 10/11 PC (free with Tailscale) or a real cloud Windows PC below via Microsoft RDP.",
                style = MaterialTheme.typography.bodySmall,
                color = DemoAmber,
                modifier = Modifier.padding(8.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = host,
                onValueChange = onHostChange,
                label = { Text("Windows IP / Hostname") },
                singleLine = true,
                modifier = Modifier.weight(2f).testTag("rdp_host_input"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            OutlinedTextField(
                value = port,
                onValueChange = onPortChange,
                label = { Text("Port") },
                singleLine = true,
                modifier = Modifier.weight(0.8f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
        }

        OutlinedTextField(
            value = username,
            onValueChange = onUserChange,
            label = { Text("Windows Username (password entered inside Microsoft RDP)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )

        if (statusMsg != null) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.labelSmall,
                color = if (online) OnlineGreen else DemoAmber
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onTestPort,
                border = BorderStroke(1.dp, SteamCyan),
                modifier = Modifier.weight(1f).testTag("rdp_test_btn")
            ) {
                Text(if (testing) "TESTING..." else "CHECK PORT", color = SteamCyan, style = MaterialTheme.typography.labelSmall)
            }
            Button(
                onClick = onLaunchRdp,
                colors = ButtonDefaults.buttonColors(containerColor = SteamCyan, contentColor = Color.Black),
                modifier = Modifier.weight(1.3f).testTag("rdp_connect_btn")
            ) {
                Text(
                    if (isRdpAppInstalled) "CONNECT RDP" else "GET WIN APP / RDP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onOpenSunshine, modifier = Modifier.weight(1f)) {
                Text("Sunshine PC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            OutlinedButton(onClick = { onOpenUrl("https://shadow.tech/") }, modifier = Modifier.weight(1f)) {
                Text("Shadow PC", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            OutlinedButton(onClick = { onOpenUrl("https://www.microsoft.com/windows-365") }, modifier = Modifier.weight(1f)) {
                Text("Win 365", style = MaterialTheme.typography.labelSmall, color = SteamCyan)
            }
        }
    }
}

@Composable
private fun TaskbarIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (active) 14.dp else 0.dp)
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
        color = Color(0xFF0E1411).copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF141D18))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close window", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun NotepadApp(text: String, onTextChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "Auto-saved locally on this device (notes.txt)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxSize().testTag("pc_notepad_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF070B09),
                unfocusedContainerColor = Color(0xFF070B09),
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
        )
    }
}

@Composable
private fun CalculatorApp(accent: Color) {
    var display by remember { mutableStateOf("0") }
    var first by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun press(key: String) {
        when (key) {
            "C" -> { display = "0"; first = null; op = null; resetNext = false }
            "+", "-", "×", "÷" -> { first = display.toDoubleOrNull() ?: 0.0; op = key; resetNext = true }
            "=" -> {
                val a = first ?: return
                val b = display.toDoubleOrNull() ?: 0.0
                val res = when (op) {
                    "+" -> a + b
                    "-" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else Double.NaN
                    else -> b
                }
                display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else "%.4f".format(res).trimEnd('0').trimEnd('.')
                first = null; op = null; resetNext = true
            }
            else -> {
                display = if (display == "0" || resetNext) key else display + key
                resetNext = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF060A08)
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { k ->
                    val isOp = k in setOf("÷", "×", "-", "+", "=")
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { press(k) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (k == "=") accent else if (isOp) Color(0xFF1A2820) else Color(0xFF121A16)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(k, style = MaterialTheme.typography.titleMedium, color = if (k == "=") Color.Black else Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorerApp(games: List<GameEntity>, onOpenGame: (GameEntity) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(games, key = { "exp_${it.id}" }) { game ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenGame(game) },
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.06f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(game.title, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Text(game.platformEnum.label, style = MaterialTheme.typography.labelSmall, color = SteamCyan)
                }
            }
        }
    }
}

@Composable
private fun BrowserHubApp(context: Context, onOpenSteam: () -> Unit) {
    val links = listOf(
        "Official Steam Login" to "https://steamcommunity.com/login/home/",
        "Microsoft 365 Web (Word / Excel / Docs)" to "https://www.office.com/",
        "Windows 365 Cloud PC" to "https://www.microsoft.com/windows-365",
        "Shadow PC (Real Windows 11 Gaming PC)" to "https://shadow.tech/",
        "NVIDIA GeForce NOW" to RealCloudServerCatalog.servers[0].webUrl,
        "Xbox Cloud Gaming (Forza Horizon 5)" to RealCloudServerCatalog.servers[1].webUrl,
        "Boosteroid (Steam GTA V / RDR2)" to RealCloudServerCatalog.servers[2].webUrl
    )
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(links) { (label, url) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (label.startsWith("Official Steam")) {
                            onOpenSteam()
                        } else {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                    },
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.07f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("OPEN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SteamCyan)
                }
            }
        }
    }
}

@Composable
private fun TaskManagerApp(
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onRunTest: () -> Unit,
    onConnectHost: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Input: Gamepad=${if (connectedDevices.hasGamepad) "Connected" else "Touch"} • KB=${if (connectedDevices.hasKeyboard) "Yes" else "No"} • Mouse=${if (connectedDevices.hasMouse) "Yes" else "No"}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White
        )
        when (networkTestState) {
            is NetworkTestState.Running -> {
                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
                Text(networkTestState.phase, style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            is NetworkTestState.Completed -> {
                val m = networkTestState.metrics
                Text("Ping: ${m.pingMs}ms  •  Jitter: ${m.jitterMs}ms  •  ${"%.1f".format(m.downloadMbps)} Mbps", style = MaterialTheme.typography.labelMedium, color = OnlineGreen)
                Text(m.verdict, style = MaterialTheme.typography.bodySmall, color = OnlineGreen)
            }
            is NetworkTestState.Failed -> Text(networkTestState.reason, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
            NetworkTestState.Idle -> Text("Run speed test to check streaming quality.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onRunTest, modifier = Modifier.weight(1f)) { Text("Speed Test") }
            OutlinedButton(onClick = onConnectHost, modifier = Modifier.weight(1f)) { Text("Sunshine PC") }
            OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight") }
        }
    }
}

private fun formatPcTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
private fun formatPcDate(): String = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())

private tailrec fun Context.findPcActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPcActivity()
    else -> null
}
