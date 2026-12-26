package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.SteamConnectionState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.PlayVerseEmblem
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PhoneAppId(val label: String) {
    CHROME("Chrome"),
    YOUTUBE("YouTube"),
    GMAIL("Gmail"),
    GAMES("Play Verse Games"),
    SPEED_TEST("Network Speed Test"),
    SETTINGS("Settings & Specs")
}

private data class OpenPhoneTask(
    val id: PhoneAppId,
    val url: String = "https://www.google.com/"
)

private data class PhoneAppShortcut(
    val id: String,
    val label: String,
    val bgColor: Color,
    val onTap: () -> Unit,
    val iconContent: @Composable () -> Unit
)

/**
 * Full-screen comfortable-scale "Cloud Phone Demo" with:
 * - Pull-down Quick Settings & Notification Shade (top swipe or status bar tap) with REAL Volume slider!
 * - Swipe-up App Drawer (bottom swipe or chevron tap) with searchable phone apps + all 24+ Play Verse games!
 * - True Keep-Alive Minimize (Home button hides active app WITHOUT closing YouTube/Chrome tabs!)
 * - Real Recents App Switcher (Square button shows open app cards, resume / close / Clear All)
 * - Balanced, ergonomic mobile proportions
 */
@Composable
fun CloudPhoneScreen(
    allGames: List<GameEntity>,
    prefs: UserPreferences,
    hostStatus: HostStatusState,
    steamState: SteamConnectionState,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onOpenGameDetails: (GameEntity) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onOpenGamepadTest: (GameEntity) -> Unit,
    onRunSpeedTest: () -> Unit,
    onSaveCloudHost: (url: String, name: String, uuid: String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val batteryMgr = remember(context) { context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager }
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var currentTime by remember { mutableStateOf(formatPhoneClock()) }
    var currentDate by remember { mutableStateOf(formatPhoneDate()) }
    var batteryPct by remember { mutableIntStateOf(batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)) }
    var volumeFraction by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    var brightnessDim by remember { mutableFloatStateOf(0f) } // 0 = bright, 0.55 = dim

    // Multi-tasking state: openTasks STAY ALIVE when minimized to Home!
    val openTasks = remember { mutableStateListOf<OpenPhoneTask>() }
    var visibleTaskId by remember { mutableStateOf<PhoneAppId?>(null) }

    var shadeOpen by remember { mutableStateOf(false) }
    var appDrawerOpen by remember { mutableStateOf(false) }
    var recentsOpen by remember { mutableStateOf(false) }
    var drawerQuery by remember { mutableStateOf("") }
    var showHostDialog by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatPhoneClock()
            currentDate = formatPhoneDate()
            batteryPct = batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)
            delay(15_000)
        }
    }

    fun openAppTask(id: PhoneAppId, url: String? = null) {
        shadeOpen = false
        appDrawerOpen = false
        recentsOpen = false
        val idx = openTasks.indexOfFirst { it.id == id }
        val defaultUrl = url ?: when (id) {
            PhoneAppId.YOUTUBE -> "https://m.youtube.com/"
            PhoneAppId.GMAIL -> "https://mail.google.com/"
            else -> "https://www.google.com/"
        }
        if (idx >= 0) {
            if (url != null) openTasks[idx] = openTasks[idx].copy(url = url)
        } else {
            openTasks.add(OpenPhoneTask(id = id, url = defaultUrl))
        }
        visibleTaskId = id
    }

    fun closeTask(id: PhoneAppId) {
        openTasks.removeAll { it.id == id }
        if (visibleTaskId == id) visibleTaskId = null
    }

    fun goHomeMinimized() {
        shadeOpen = false
        appDrawerOpen = false
        recentsOpen = false
        visibleTaskId = null // Keeps openTasks alive in memory!
    }

    BackHandler {
        when {
            shadeOpen -> shadeOpen = false
            recentsOpen -> recentsOpen = false
            appDrawerOpen -> appDrawerOpen = false
            visibleTaskId != null -> goHomeMinimized()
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

    val isLiveHost = hostStatus is HostStatusState.Online && !prefs.demoModeEnabled

    val homeApps = remember(allGames) {
        listOf(
            PhoneAppShortcut("cp_gmail", "Gmail", Color.White, { openAppTask(PhoneAppId.GMAIL, "https://mail.google.com/") }) {
                Icon(Icons.Rounded.Mail, contentDescription = "Gmail", tint = Color(0xFFEA4335), modifier = Modifier.size(23.dp))
            },
            PhoneAppShortcut("cp_photos", "Photos", Color.White, {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                        type = "image/*"; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                }.onFailure { openAppTask(PhoneAppId.CHROME, "https://photos.google.com/") }
            }) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Photos", tint = Color(0xFF4285F4), modifier = Modifier.size(23.dp))
            },
            PhoneAppShortcut("cp_youtube", "YouTube", Color.White, { openAppTask(PhoneAppId.YOUTUBE, "https://m.youtube.com/") }) {
                PcAppIcon("pc_youtube", size = 28.dp)
            },
            PhoneAppShortcut("cp_steam", "Steam Link", Color(0xFF1B2838), onLaunchSteamLink) {
                PcAppIcon("pc_steam", size = 28.dp)
            },
            PhoneAppShortcut("cp_moonlight", "Moonlight", Color(0xFF0E2118), onLaunchMoonlight) {
                Icon(Icons.Rounded.CloudQueue, contentDescription = "Moonlight", tint = OnlineGreen, modifier = Modifier.size(23.dp))
            },
            PhoneAppShortcut("cp_controller", "Controller", Color(0xFF10242E), { allGames.firstOrNull()?.let(onOpenGamepadTest) }) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = "Controller", tint = SteamCyan, modifier = Modifier.size(23.dp))
            },
            PhoneAppShortcut("cp_speed", "Speed Test", Color(0xFF231D0F), { openAppTask(PhoneAppId.SPEED_TEST); onRunSpeedTest() }) {
                Icon(Icons.Outlined.Speed, contentDescription = "Speed Test", tint = DemoAmber, modifier = Modifier.size(23.dp))
            },
            PhoneAppShortcut("cp_settings", "Settings", Color(0xFF1B242B), { openAppTask(PhoneAppId.SETTINGS) }) {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color(0xFFB0BEC5), modifier = Modifier.size(23.dp))
            }
        )
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        CloudPhoneHorizonWallpaper(modifier = Modifier.fillMaxSize())

        // Main Home Screen (swipe up anywhere to open App Drawer, swipe down top bar for Quick Settings!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragEnd = {
                            if (totalDrag > 90f) shadeOpen = true
                            else if (totalDrag < -90f) appDrawerOpen = true
                        },
                        onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount }
                    )
                }
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status Bar (TAP or swipe down to open Quick Settings!)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { shadeOpen = true }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                        .testTag("cp_status_bar"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(currentTime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(0.6.dp, if (isLiveHost) OnlineGreen else DemoAmber.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (isLiveHost) "LIVE HOST" else "DEMO PHONE • SWIPE ↓",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLiveHost) OnlineGreen else DemoAmber,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(13.dp))
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = "Battery", tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("$batteryPct%", fontSize = 10.sp, color = Color.White)
                    }
                }
                Text(
                    text = currentDate,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Balanced, Comfortable App Grid & Dock (NOT oversized!)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // Swipe-up chevron hint for App Drawer
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { appDrawerOpen = true }
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("cp_open_drawer_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Open App Drawer", tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Swipe up for All Apps", fontSize = 9.sp, color = Color.White)
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().height(152.dp)
                ) {
                    items(homeApps, key = { it.id }) { app ->
                        Column(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = app.onTap).padding(2.dp).testTag(app.id),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(app.bgColor), contentAlignment = Alignment.Center) {
                                app.iconContent()
                            }
                            Text(app.label, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }

                // Bottom Dock
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    DockCircleButton(Color.White, "Phone", "cp_dock_phone", {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }) { Icon(Icons.Rounded.Call, contentDescription = "Phone", tint = Color(0xFF1A73E8), modifier = Modifier.size(21.dp)) }

                    DockCircleButton(Color.White, "Messages", "cp_dock_messages", {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }) { Icon(Icons.Rounded.ChatBubble, contentDescription = "Messages", tint = Color(0xFF1A73E8), modifier = Modifier.size(20.dp)) }

                    DockCircleButton(Color.White, "Chrome", "cp_dock_chrome", {
                        openAppTask(PhoneAppId.CHROME, "https://www.google.com/")
                    }) { PcAppIcon("pc_chrome", size = 28.dp) }

                    DockCircleButton(Color(0xFF0B140E), "Play Verse", "cp_dock_playverse", {
                        openAppTask(PhoneAppId.GAMES)
                    }) { PlayVerseEmblem(size = 24.dp) }
                }

                // Compact Google Search Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF222428).copy(alpha = 0.92f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("G", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4285F4))
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(Color(0xFF4285F4)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                val q = searchText.trim()
                                openAppTask(PhoneAppId.CHROME, if (q.isEmpty()) "https://www.google.com/" else "https://www.google.com/search?q=${Uri.encode(q)}")
                            }),
                            decorationBox = { inner ->
                                if (searchText.isEmpty()) Text("Search Google...", color = Color.LightGray.copy(alpha = 0.7f), fontSize = 13.sp)
                                inner()
                            },
                            modifier = Modifier.weight(1f).testTag("cp_google_search")
                        )
                        IconButton(onClick = {
                            val q = searchText.trim()
                            openAppTask(PhoneAppId.CHROME, if (q.isEmpty()) "https://www.google.com/" else "https://www.google.com/search?q=${Uri.encode(q)}")
                        }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Icon(Icons.Rounded.Mic, contentDescription = "Voice", tint = Color(0xFF34A853), modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(34.dp)) // Space for floating persistent nav bar
            }
        }

        // Keep-Alive Open App Tasks (Minimizing hides them WITHOUT destroying WebView / YouTube / Chrome!)
        openTasks.forEach { task ->
            key(task.id) {
                val isVisible = visibleTaskId == task.id && !recentsOpen && !appDrawerOpen && !shadeOpen
                val taskMod = if (isVisible) {
                    Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = 44.dp).zIndex(20f)
                } else {
                    Modifier.size(0.dp).alpha(0f)
                }
                Box(modifier = taskMod) {
                    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF13161A)) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFF1E2228)).padding(horizontal = 12.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(task.id.label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row {
                                    TextButton(onClick = { goHomeMinimized() }) { Text("Minimize", fontSize = 10.sp, color = SteamCyan) }
                                    IconButton(onClick = { closeTask(task.id) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ErrorCrimson, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                                when (task.id) {
                                    PhoneAppId.CHROME, PhoneAppId.YOUTUBE, PhoneAppId.GMAIL -> InAppWebBrowser(
                                        initialUrl = task.url,
                                        isDark = true,
                                        brandAccent = if (task.id == PhoneAppId.YOUTUBE) Color(0xFFFF0000) else SteamCyan
                                    )
                                    PhoneAppId.GAMES -> LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxSize().padding(10.dp)
                                    ) {
                                        items(allGames, key = { "cpg_${it.id}" }) { game ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFF1E242B),
                                                modifier = Modifier.clickable { goHomeMinimized(); onOpenGameDetails(game) }
                                            ) {
                                                Column {
                                                    PlayVerseArtworkImage(game.drawableRes, game.title, Modifier.fillMaxWidth().height(84.dp), imageUrl = game.steamCoverUrl)
                                                    Column(modifier = Modifier.padding(6.dp)) {
                                                        Text(game.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(game.platformEnum.label, color = SteamCyan, fontSize = 9.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    PhoneAppId.SPEED_TEST -> Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        when (networkTestState) {
                                            is NetworkTestState.Running -> {
                                                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = SteamCyan)
                                                Text(networkTestState.phase, color = Color.White)
                                            }
                                            is NetworkTestState.Completed -> {
                                                val m = networkTestState.metrics
                                                Text("Ping: ${m.pingMs} ms • Jitter: ${m.jitterMs} ms", color = OnlineGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text("Download: ${"%.1f".format(m.downloadMbps)} Mbps", color = Color.White, fontSize = 13.sp)
                                                Text(m.verdict, color = Color.LightGray, fontSize = 12.sp)
                                            }
                                            is NetworkTestState.Failed -> Text(networkTestState.reason, color = ErrorCrimson)
                                            NetworkTestState.Idle -> Text("Tap below to test streaming speed.", color = Color.LightGray)
                                        }
                                        Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = SteamCyan, contentColor = Color.Black)) { Text("Run Speed Test") }
                                        OutlinedButton(onClick = { showHostDialog = true }) { Text("Pair Sunshine Host", color = Color.White) }
                                    }
                                    PhoneAppId.SETTINGS -> {
                                        val hw = remember(context) { collectDeviceHardwareStats(context) }
                                        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Cloud Phone Demo — Device & Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                                            Text("Device: ${hw.deviceName}", color = Color.White, fontSize = 12.sp)
                                            Text("CPU: ${hw.cpuSummary}", color = Color.LightGray, fontSize = 11.sp)
                                            Text("RAM: ${hw.ramSummary}", color = OnlineGreen, fontSize = 11.sp)
                                            Text("Storage: ${hw.storageSummary}", color = SteamCyan, fontSize = 11.sp)
                                            Text("Display: ${hw.displaySummary} • Kernel: ${hw.kernelVersion}", color = Color.LightGray, fontSize = 11.sp)
                                            Text("Battery: $batteryPct% • Android ${hw.androidVersion}", color = Color.LightGray, fontSize = 11.sp)
                                            Text("Input: Mouse=${if (connectedDevices.hasMouse) "Yes" else "Touch"} • KB=${if (connectedDevices.hasKeyboard) "Yes" else "Touch"} • Gamepad=${if (connectedDevices.hasGamepad) "Yes" else "None"}", color = Color.LightGray, fontSize = 11.sp)
                                            Text("Volume: ${(volumeFraction * 100).toInt()}%", color = Color.White, fontSize = 11.sp)
                                            Slider(value = volumeFraction, onValueChange = {
                                                volumeFraction = it
                                                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                                            })
                                            OutlinedButton(onClick = { showHostDialog = true }) { Text("Pair Real Cloud Host", color = SteamCyan) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pull-Down Quick Settings & Notification Shade (from top!)
        AnimatedVisibility(
            visible = shadeOpen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(60f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0E131A).copy(alpha = 0.96f)) {
                Column(
                    modifier = Modifier.fillMaxSize().statusBarsPadding().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(currentTime, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(currentDate, fontSize = 12.sp, color = Color.LightGray)
                        }
                        Row {
                            IconButton(onClick = { openAppTask(PhoneAppId.SETTINGS) }) {
                                Icon(Icons.Outlined.Settings, contentDescription = "Open Settings", tint = Color.White)
                            }
                            IconButton(onClick = { shadeOpen = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close shade", tint = Color.White)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickToggleChip("Wi-Fi / Test", Icons.Rounded.SignalWifi4Bar, true, Modifier.weight(1f)) {
                            openAppTask(PhoneAppId.SPEED_TEST); onRunSpeedTest()
                        }
                        QuickToggleChip(if (volumeFraction > 0f) "Sound On" else "Muted", if (volumeFraction > 0f) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, volumeFraction > 0f, Modifier.weight(1f)) {
                            val next = if (volumeFraction > 0f) 0f else 0.6f
                            volumeFraction = next
                            audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (next * maxVol).toInt(), 0)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickToggleChip("Settings", Icons.Outlined.Settings, false, Modifier.weight(1f)) {
                            openAppTask(PhoneAppId.SETTINGS)
                        }
                        QuickToggleChip("Exit Phone", Icons.Rounded.Home, false, Modifier.weight(1f)) {
                            shadeOpen = false; onExit()
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.08f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.BrightnessHigh, contentDescription = null, tint = DemoAmber, modifier = Modifier.size(16.dp))
                                Text("Screen Dimmer (${((1f - brightnessDim) * 100).toInt()}%)", fontSize = 11.sp, color = Color.White)
                            }
                            Slider(value = 1f - brightnessDim, onValueChange = { brightnessDim = (1f - it).coerceIn(0f, 0.6f) }, colors = SliderDefaults.colors(thumbColor = DemoAmber, activeTrackColor = DemoAmber))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(16.dp))
                                Text("Volume (${(volumeFraction * 100).toInt()}%)", fontSize = 11.sp, color = Color.White)
                            }
                            Slider(value = volumeFraction, onValueChange = {
                                volumeFraction = it
                                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                            }, colors = SliderDefaults.colors(thumbColor = SteamCyan, activeTrackColor = SteamCyan))
                        }
                    }
                    Text("Notifications", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.08f)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Cloud Phone Demo Ready", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text("Swipe up from bottom for App Drawer • Tap □ for Recents (${openTasks.size} open)", fontSize = 11.sp, color = Color.LightGray)
                        }
                    }
                }
            }
        }

        // Swipe-Up Full App Drawer (All Phone Apps + All 24+ Play Verse Games!)
        AnimatedVisibility(
            visible = appDrawerOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(50f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0D1117).copy(alpha = 0.96f)) {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("All Apps & Games", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { appDrawerOpen = false }) { Icon(Icons.Rounded.Close, contentDescription = "Close drawer", tint = Color.White) }
                    }
                    OutlinedTextField(
                        value = drawerQuery,
                        onValueChange = { drawerQuery = it },
                        placeholder = { Text("Search apps & games...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val filteredApps = homeApps.filter { it.label.contains(drawerQuery, true) }
                    val filteredGames = allGames.filter { it.title.contains(drawerQuery, true) }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredApps, key = { "dr_${it.id}" }) { app ->
                            Column(
                                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = app.onTap).padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(app.bgColor), contentAlignment = Alignment.Center) { app.iconContent() }
                                Text(app.label, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        items(filteredGames, key = { "drg_${it.id}" }) { game ->
                            Column(
                                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { appDrawerOpen = false; onOpenGameDetails(game) }.padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PlayVerseArtworkImage(game.drawableRes, game.title, Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)), imageUrl = game.steamCoverUrl)
                                Text(game.title, fontSize = 9.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(36.dp))
                }
            }
        }

        // Real Recents / Minimize App Switcher (Square □ button!)
        AnimatedVisibility(
            visible = recentsOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(55f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0A0D12).copy(alpha = 0.94f)) {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent Apps (${openTasks.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (openTasks.isNotEmpty()) {
                            TextButton(onClick = { openTasks.clear(); visibleTaskId = null; recentsOpen = false }) {
                                Text("Clear All", color = ErrorCrimson)
                            }
                        }
                    }
                    if (openTasks.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No open apps right now.\nOpen Chrome, YouTube, or Settings to multitask!", color = Color.LightGray, textAlign = TextAlign.Center, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(openTasks, key = { "rec_${it.id.name}" }) { task ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF1A2029),
                                    border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth().clickable { recentsOpen = false; visibleTaskId = task.id }
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(task.id.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Tap to resume without reloading", color = OnlineGreen, fontSize = 11.sp)
                                        }
                                        IconButton(onClick = { closeTask(task.id) }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Close app", tint = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(38.dp))
                }
            }
        }

        // Persistent Bottom Navigation Bar (Back / Home-Minimize / Recents □)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(Color.Black.copy(alpha = 0.55f))
                .height(44.dp)
                .zIndex(70f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                when {
                    shadeOpen -> shadeOpen = false
                    recentsOpen -> recentsOpen = false
                    appDrawerOpen -> appDrawerOpen = false
                    visibleTaskId != null -> goHomeMinimized()
                    else -> onExit()
                }
            }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { goHomeMinimized() }, modifier = Modifier.testTag("cp_nav_home")) {
                Icon(Icons.Rounded.Home, contentDescription = "Minimize to Home", tint = Color.White, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = {
                shadeOpen = false; appDrawerOpen = false; recentsOpen = !recentsOpen
            }, modifier = Modifier.testTag("cp_nav_recents")) {
                Icon(Icons.Rounded.CropSquare, contentDescription = "Recent Apps", tint = if (openTasks.isNotEmpty()) SteamCyan else Color.White, modifier = Modifier.size(19.dp))
            }
        }

        // Brightness Dim Overlay (controlled from Quick Settings shade!)
        if (brightnessDim > 0f) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = brightnessDim)).zIndex(100f))
        }
    }
}

@Composable
private fun QuickToggleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (active) SteamCyan else Color.White.copy(alpha = 0.12f)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = label, tint = if (active) Color.Black else Color.White, modifier = Modifier.size(18.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.Black else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DockCircleButton(bgColor: Color, contentDescription: String, tag: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, if (bgColor == Color.White) Color.Transparent else OnlineGreen.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun CloudPhoneHorizonWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFEDF3FD), Color(0xFFB3C8EC), Color(0xFF141824), Color(0xFF010205), Color.Black)))
        val wave = Path().apply {
            moveTo(0f, h * 0.28f)
            cubicTo(w * 0.35f, h * 0.36f, w * 0.55f, h * 0.14f, w, h * 0.12f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(wave, brush = Brush.verticalGradient(listOf(Color(0xFF050810), Color(0xFF000103), Color.Black), startY = h * 0.12f, endY = h * 0.65f))
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF28559A).copy(alpha = 0.35f), Color.Transparent), center = Offset(w * 0.4f, h * 0.85f), radius = w * 0.7f))
    }
}

private fun formatPhoneClock(): String = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
private fun formatPhoneDate(): String = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
