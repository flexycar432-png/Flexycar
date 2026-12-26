package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private enum class PhoneOverlayApp {
    BROWSER,
    GAMES_DRAWER,
    SPEED_TEST,
    DEVICE_INFO
}

private data class PhoneAppShortcut(
    val id: String,
    val label: String,
    val bgColor: Color,
    val onTap: () -> Unit,
    val iconContent: @Composable () -> Unit
)

/**
 * Full-screen "Cloud Phone Demo" filling 100% of the user's real mobile display.
 * Styled after the clean Pixel/Android home screen from the user's screenshot:
 * - Luminous horizon-blue to obsidian abstract wallpaper
 * - Live date header & real device battery % status bar
 * - Gmail, Photos, YouTube, Steam Link, Moonlight, Settings, Games & Chrome
 * - Bottom dock (Phone, Messages, Chrome, Play Verse) + Google Search bar
 * - Real embedded WebView for Chrome/YouTube/Gmail/Search (stays INSIDE Cloud Phone!)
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
    var currentTime by remember { mutableStateOf(formatPhoneClock()) }
    var currentDate by remember { mutableStateOf(formatPhoneDate()) }
    var batteryPct by remember {
        mutableIntStateOf(batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100))
    }

    var activeOverlay by remember { mutableStateOf<PhoneOverlayApp?>(null) }
    var browserUrl by remember { mutableStateOf("https://www.google.com/") }
    var browserTitle by remember { mutableStateOf("Chrome") }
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

    fun openPhoneWeb(url: String, title: String) {
        browserUrl = url
        browserTitle = title
        activeOverlay = PhoneOverlayApp.BROWSER
    }

    BackHandler {
        if (activeOverlay != null) activeOverlay = null else onExit()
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
            PhoneAppShortcut("cp_gmail", "Gmail", Color.White, { openPhoneWeb("https://mail.google.com/", "Gmail") }) {
                Icon(Icons.Rounded.Mail, contentDescription = "Gmail", tint = Color(0xFFEA4335), modifier = Modifier.size(28.dp))
            },
            PhoneAppShortcut("cp_photos", "Photos", Color.White, {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                        type = "image/*"
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                }.onFailure { openPhoneWeb("https://photos.google.com/", "Photos") }
            }) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Photos", tint = Color(0xFF4285F4), modifier = Modifier.size(28.dp))
            },
            PhoneAppShortcut("cp_youtube", "YouTube", Color.White, { openPhoneWeb("https://m.youtube.com/", "YouTube") }) {
                PcAppIcon("pc_youtube", size = 34.dp)
            },
            PhoneAppShortcut("cp_steam", "Steam Link", Color(0xFF1B2838), onLaunchSteamLink) {
                PcAppIcon("pc_steam", size = 34.dp)
            },
            PhoneAppShortcut("cp_moonlight", "Moonlight", Color(0xFF0E2118), onLaunchMoonlight) {
                Icon(Icons.Rounded.CloudQueue, contentDescription = "Moonlight", tint = OnlineGreen, modifier = Modifier.size(28.dp))
            },
            PhoneAppShortcut("cp_controller", "Controller", Color(0xFF10242E), {
                allGames.firstOrNull()?.let(onOpenGamepadTest)
            }) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = "Controller", tint = SteamCyan, modifier = Modifier.size(28.dp))
            },
            PhoneAppShortcut("cp_speed", "Speed Test", Color(0xFF231D0F), {
                activeOverlay = PhoneOverlayApp.SPEED_TEST
                onRunSpeedTest()
            }) {
                Icon(Icons.Outlined.Speed, contentDescription = "Speed Test", tint = DemoAmber, modifier = Modifier.size(28.dp))
            },
            PhoneAppShortcut("cp_settings", "Settings", Color(0xFF1B242B), { activeOverlay = PhoneOverlayApp.DEVICE_INFO }) {
                Icon(Icons.Outlined.Settings, contentDescription = "Device Info", tint = Color(0xFFB0BEC5), modifier = Modifier.size(28.dp))
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Luminous blue-horizon-to-obsidian Pixel-style abstract wallpaper (matches user screenshot)
        CloudPhoneHorizonWallpaper(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status Bar + Date + Demo badge
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentTime,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(0.6.dp, if (isLiveHost) OnlineGreen else DemoAmber.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = if (isLiveHost) "LIVE HOST" else "CLOUD PHONE DEMO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLiveHost) OnlineGreen else DemoAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(15.dp))
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = "Battery", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("$batteryPct%", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    }
                }

                // Live Date Header (matches screenshot top-left style)
                Text(
                    text = currentDate,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // Center/Lower App Icons Grid (Gmail, Photos, YouTube + Cloud Gaming apps)
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxWidth().height(190.dp)
                ) {
                    items(homeApps, key = { it.id }) { app ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = app.onTap)
                                .padding(vertical = 2.dp)
                                .testTag(app.id),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(app.bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                app.iconContent()
                            }
                            Text(
                                text = app.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Bottom Dock: Phone, Messages, Chrome (in-app WebView), Play Verse (Games drawer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockCircleButton(Color.White, "Phone", "cp_dock_phone", {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }) {
                        Icon(Icons.Rounded.Call, contentDescription = "Phone", tint = Color(0xFF1A73E8), modifier = Modifier.size(26.dp))
                    }
                    DockCircleButton(Color.White, "Messages", "cp_dock_messages", {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }) {
                        Icon(Icons.Rounded.ChatBubble, contentDescription = "Messages", tint = Color(0xFF1A73E8), modifier = Modifier.size(24.dp))
                    }
                    DockCircleButton(Color.White, "Chrome", "cp_dock_chrome", {
                        openPhoneWeb("https://www.google.com/", "Google Chrome")
                    }) {
                        PcAppIcon("pc_chrome", size = 34.dp)
                    }
                    DockCircleButton(Color(0xFF0B140E), "Play Verse", "cp_dock_playverse", {
                        activeOverlay = PhoneOverlayApp.GAMES_DRAWER
                    }) {
                        PlayVerseEmblem(size = 28.dp)
                    }
                }

                // Bottom Google Search Pill (opens search right inside in-app Chrome WebView!)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF222428).copy(alpha = 0.92f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("G", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4285F4))
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            cursorBrush = SolidColor(Color(0xFF4285F4)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                val q = searchText.trim()
                                val url = if (q.isEmpty()) "https://www.google.com/"
                                else "https://www.google.com/search?q=${Uri.encode(q)}"
                                openPhoneWeb(url, "Search")
                            }),
                            decorationBox = { inner ->
                                if (searchText.isEmpty()) {
                                    Text("Search Google...", color = Color.LightGray.copy(alpha = 0.7f), fontSize = 14.sp)
                                }
                                inner()
                            },
                            modifier = Modifier.weight(1f).testTag("cp_google_search")
                        )
                        IconButton(
                            onClick = {
                                val q = searchText.trim()
                                val url = if (q.isEmpty()) "https://www.google.com/"
                                else "https://www.google.com/search?q=${Uri.encode(q)}"
                                openPhoneWeb(url, "Search")
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Icon(Icons.Rounded.Mic, contentDescription = "Voice search", tint = Color(0xFF34A853), modifier = Modifier.size(20.dp))
                    }
                }

                // Navigation Gesture Bar (Back / Home / Exit)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (activeOverlay != null) activeOverlay = null else onExit() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.82f))
                            .clickable { activeOverlay = null }
                    )
                    IconButton(onClick = onExit, modifier = Modifier.testTag("cp_exit_btn")) {
                        Icon(Icons.Outlined.Home, contentDescription = "Exit Cloud Phone", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Full-Screen In-Phone App Overlays (Browser stays INSIDE Cloud Phone!)
        androidx.compose.animation.AnimatedVisibility(
            visible = activeOverlay != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF13161A)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color(0xFF1E2228)).padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (activeOverlay) {
                                PhoneOverlayApp.BROWSER -> browserTitle
                                PhoneOverlayApp.GAMES_DRAWER -> "Play Verse Games (${allGames.size})"
                                PhoneOverlayApp.SPEED_TEST -> "Cloud Network Test"
                                PhoneOverlayApp.DEVICE_INFO -> "Cloud Phone Specs & Settings"
                                null -> ""
                            },
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        IconButton(onClick = { activeOverlay = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                        when (activeOverlay) {
                            PhoneOverlayApp.BROWSER -> InAppWebBrowser(
                                initialUrl = browserUrl,
                                isDark = true,
                                brandAccent = SteamCyan
                            )
                            PhoneOverlayApp.GAMES_DRAWER -> LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize().padding(12.dp)
                            ) {
                                items(allGames, key = { "cpg_${it.id}" }) { game ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF1E242B),
                                        modifier = Modifier.clickable {
                                            activeOverlay = null
                                            onOpenGameDetails(game)
                                        }
                                    ) {
                                        Column {
                                            PlayVerseArtworkImage(
                                                drawableRes = game.drawableRes,
                                                imageUrl = game.steamCoverUrl,
                                                contentDescription = game.title,
                                                modifier = Modifier.fillMaxWidth().height(92.dp)
                                            )
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(game.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(game.platformEnum.label, color = SteamCyan, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            PhoneOverlayApp.SPEED_TEST -> Column(
                                modifier = Modifier.fillMaxSize().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                when (networkTestState) {
                                    is NetworkTestState.Running -> {
                                        LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = SteamCyan)
                                        Text(networkTestState.phase, color = Color.White)
                                    }
                                    is NetworkTestState.Completed -> {
                                        val m = networkTestState.metrics
                                        Text("Ping: ${m.pingMs} ms • Jitter: ${m.jitterMs} ms", color = OnlineGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("Download: ${"%.1f".format(m.downloadMbps)} Mbps", color = Color.White, fontSize = 14.sp)
                                        Text(m.verdict, color = Color.LightGray, fontSize = 13.sp)
                                    }
                                    is NetworkTestState.Failed -> Text(networkTestState.reason, color = ErrorCrimson)
                                    NetworkTestState.Idle -> Text("Tap below to test streaming speed.", color = Color.LightGray)
                                }
                                Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = SteamCyan, contentColor = Color.Black)) {
                                    Text("Run Speed Test Again")
                                }
                                OutlinedButton(onClick = { showHostDialog = true }) {
                                    Text("Configure Cloud Host (Sunshine)", color = Color.White)
                                }
                            }
                            PhoneOverlayApp.DEVICE_INFO -> {
                                val hw = remember(context) { collectDeviceHardwareStats(context) }
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Cloud Phone Demo — Real Device Hardware", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                                    Text("Model: ${hw.deviceName}", color = Color.White, fontSize = 12.sp)
                                    Text("CPU: ${hw.cpuSummary}", color = Color.LightGray, fontSize = 12.sp)
                                    Text("RAM: ${hw.ramSummary}", color = OnlineGreen, fontSize = 12.sp)
                                    Text("Storage: ${hw.storageSummary}", color = SteamCyan, fontSize = 12.sp)
                                    Text("Display: ${hw.displaySummary}", color = Color.LightGray, fontSize = 12.sp)
                                    Text("Battery: $batteryPct% • Android ${hw.androidVersion}", color = Color.LightGray, fontSize = 12.sp)
                                    Text(
                                        "Input: Mouse=${if (connectedDevices.hasMouse) "Yes" else "Touch"} • KB=${if (connectedDevices.hasKeyboard) "Yes" else "Touch"} • Gamepad=${if (connectedDevices.hasGamepad) "Yes" else "None"}",
                                        color = Color.LightGray,
                                        fontSize = 11.sp
                                    )
                                    OutlinedButton(onClick = { showHostDialog = true }) {
                                        Text("Pair Real Cloud Host", color = SteamCyan)
                                    }
                                }
                            }
                            null -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockCircleButton(
    bgColor: Color,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, if (bgColor == Color.White) Color.Transparent else OnlineGreen.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun CloudPhoneHorizonWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFEDF3FD), Color(0xFFB3C8EC), Color(0xFF141824), Color(0xFF010205), Color.Black)
            )
        )
        val wave = Path().apply {
            moveTo(0f, h * 0.28f)
            cubicTo(w * 0.35f, h * 0.36f, w * 0.55f, h * 0.14f, w, h * 0.12f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = wave,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF050810), Color(0xFF000103), Color.Black),
                startY = h * 0.12f,
                endY = h * 0.65f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF28559A).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.4f, h * 0.85f),
                radius = w * 0.7f
            )
        )
    }
}

private fun formatPhoneClock(): String = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
private fun formatPhoneDate(): String = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
