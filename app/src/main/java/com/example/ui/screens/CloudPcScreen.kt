package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DesktopWindow(val title: String) {
    NOTEPAD("Notepad — notes.txt"),
    CALCULATOR("Calculator"),
    EXPLORER("File Explorer — Play Verse"),
    BROWSER("Web & Cloud Services"),
    TASK_MANAGER("Task Manager & Network")
}

private data class DesktopIconItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val onOpen: () -> Unit
)

/**
 * Full-screen landscape Gaming Cloud PC Desktop workspace.
 * Honestly labeled DEMO CLOUD PC when running locally without a live Windows/Sunshine host.
 * Includes working persistent Notepad, Calculator, File Explorer, Web/Cloud browser links,
 * Task Manager/Speed Test, Steam redirect, and 1-tap real PC streaming setup.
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
    val primary = MaterialTheme.colorScheme.primary
    val isLiveHost = hostStatus is HostStatusState.Online && !prefs.demoModeEnabled

    // Auto-rotate into immersive landscape desktop mode
    DisposableEffect(context) {
        val activity = context.findPcActivity()
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity?.requestedOrientation = prev }
    }

    var activeWindow by remember { mutableStateOf<DesktopWindow?>(null) }
    var startMenuOpen by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf(formatPcTime()) }
    var dateStr by remember { mutableStateOf(formatPcDate()) }

    val notesPrefs = remember(context) {
        context.getSharedPreferences("play_verse_cloud_pc_notes", Context.MODE_PRIVATE)
    }
    var notepadText by remember {
        mutableStateOf(
            notesPrefs.getString(
                "notes_txt",
                "Welcome to Play Verse Cloud PC!\n\n- Your notes are saved automatically on this device.\n- Connect a real Sunshine/Moonlight Windows PC to stream your full desktop.\n"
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

    val desktopIcons = remember(primary) {
        listOf(
            DesktopIconItem("pc_notepad", "Notepad", Icons.Outlined.Description, Color(0xFF90CAF9)) {
                activeWindow = DesktopWindow.NOTEPAD
                startMenuOpen = false
            },
            DesktopIconItem("pc_calc", "Calculator", Icons.Outlined.Calculate, primary) {
                activeWindow = DesktopWindow.CALCULATOR
                startMenuOpen = false
            },
            DesktopIconItem("pc_explorer", "My Games", Icons.Outlined.FolderOpen, DemoAmber) {
                activeWindow = DesktopWindow.EXPLORER
                startMenuOpen = false
            },
            DesktopIconItem("pc_browser", "Web / Edge", Icons.Outlined.Public, SteamCyan) {
                activeWindow = DesktopWindow.BROWSER
                startMenuOpen = false
            },
            DesktopIconItem("pc_steam", "Steam", Icons.Rounded.Computer, SteamCyan) {
                LaunchBridge.openSteamLogin(context)
            },
            DesktopIconItem("pc_task", "Speed & Info", Icons.Outlined.Speed, OnlineGreen) {
                activeWindow = DesktopWindow.TASK_MANAGER
                startMenuOpen = false
                onRunSpeedTest()
            },
            DesktopIconItem("pc_real", "Connect PC", Icons.Rounded.CloudQueue, primary) {
                showHostDialog = true
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040706))
    ) {
        // Gaming Desktop Wallpaper
        PlayVerseArtworkImage(
            drawableRes = R.drawable.img_card_cyber_night,
            contentDescription = "Cloud PC desktop wallpaper",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color(0xFF051109).copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.80f)
                        )
                    )
                )
        )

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
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // Honest mode badge top-right
                StatusPill(
                    text = if (isLiveHost) "LIVE HOST • ${(hostStatus as HostStatusState.Online).latencyMs}ms" else "DEMO CLOUD PC • LOCAL DESKTOP",
                    dotColor = if (isLiveHost) OnlineGreen else DemoAmber,
                    containerColor = if (isLiveHost) MaterialTheme.colorScheme.secondaryContainer else DemoAmberBg.copy(alpha = 0.92f),
                    textColor = if (isLiveHost) OnlineGreen else DemoAmber,
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                // Desktop Icons Grid on the left
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .width(196.dp)
                        .fillMaxHeight()
                        .align(Alignment.TopStart),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(desktopIcons, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = item.onOpen)
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag(item.id),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.58f))
                                    .border(1.dp, item.accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = item.label, tint = item.accent, modifier = Modifier.size(24.dp))
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Active Desktop Window Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeWindow != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 180.dp, end = 8.dp, top = 28.dp, bottom = 6.dp)
                ) {
                    activeWindow?.let { win ->
                        DesktopWindowFrame(
                            title = win.title,
                            accent = primary,
                            onClose = { activeWindow = null }
                        ) {
                            when (win) {
                                DesktopWindow.NOTEPAD -> NotepadApp(
                                    text = notepadText,
                                    onTextChange = {
                                        notepadText = it
                                        notesPrefs.edit().putString("notes_txt", it).apply()
                                    }
                                )
                                DesktopWindow.CALCULATOR -> CalculatorApp(accent = primary)
                                DesktopWindow.EXPLORER -> ExplorerApp(
                                    games = allGames,
                                    onOpenGame = { game -> onOpenGameDetails(game) }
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

                // Start Menu Popup
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Surface(
                        modifier = Modifier
                            .width(300.dp)
                            .padding(bottom = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0E1411).copy(alpha = 0.97f),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PlayVerseEmblem(size = 24.dp)
                                    Text("Play Verse Cloud PC", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                                IconButton(onClick = onExit) {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = ErrorCrimson)
                                }
                            }
                            desktopIcons.chunked(3).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(item.icon, contentDescription = item.label, tint = item.accent, modifier = Modifier.size(20.dp))
                                                Text(item.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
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

            // Windows-style Gaming Taskbar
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
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Start button
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { startMenuOpen = !startMenuOpen }
                                .testTag("pc_start_btn"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (startMenuOpen) primary.copy(alpha = 0.25f) else Color.Transparent
                        ) {
                            Box(modifier = Modifier.padding(8.dp)) {
                                PlayVerseEmblem(size = 22.dp)
                            }
                        }
                        TaskbarIcon(Icons.Outlined.Description, "Notepad", activeWindow == DesktopWindow.NOTEPAD, Color(0xFF90CAF9)) {
                            activeWindow = DesktopWindow.NOTEPAD
                            startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Calculate, "Calculator", activeWindow == DesktopWindow.CALCULATOR, primary) {
                            activeWindow = DesktopWindow.CALCULATOR
                            startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.FolderOpen, "Games", activeWindow == DesktopWindow.EXPLORER, DemoAmber) {
                            activeWindow = DesktopWindow.EXPLORER
                            startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Public, "Web", activeWindow == DesktopWindow.BROWSER, SteamCyan) {
                            activeWindow = DesktopWindow.BROWSER
                            startMenuOpen = false
                        }
                        TaskbarIcon(Icons.Outlined.Speed, "Network", activeWindow == DesktopWindow.TASK_MANAGER, OnlineGreen) {
                            activeWindow = DesktopWindow.TASK_MANAGER
                            startMenuOpen = false
                        }
                    }

                    // System Tray
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = primary, modifier = Modifier.size(16.dp))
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
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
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
        "Google Drive / Docs" to "https://docs.google.com/",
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
            OutlinedButton(onClick = onConnectHost, modifier = Modifier.weight(1f)) { Text("Real PC Host") }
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
