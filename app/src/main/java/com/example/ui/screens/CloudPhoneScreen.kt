package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.MediaStore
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREF_IOS_DEMO = "iphone_18_pro_demo_prefs"

private enum class IosAppId(val label: String, val iconId: String) {
    SAFARI("Safari", "safari"),
    YOUTUBE("YouTube", "youtube"),
    MAIL("Mail", "mail"),
    MAPS("Maps", "maps"),
    APP_STORE("App Store", "appstore"),
    NOTES("Notes", "notes"),
    CALCULATOR("Calculator", "calculator"),
    CLOCK("Clock", "clock"),
    FILES("Files", "files"),
    WEATHER("Weather", "weather"),
    GAMES("Play Verse", "playverse"),
    SPEED_TEST("Speed Test", "speedtest"),
    SETTINGS("Settings", "settings")
}

private data class OpenIosTask(
    val id: IosAppId,
    val url: String = "https://www.google.com/"
)

private data class IosHomeApp(
    val id: String,
    val label: String,
    val iconId: String,
    val onTap: () -> Unit
)

/**
 * Full-screen iPhone 18 Pro Demo launcher replacing the previous Android phone skin.
 * Includes:
 * - Authentic iOS Titanium wallpapers, Dynamic Island pill & squircle app icons
 * - Pull-down iOS Control Center (real Volume slider, Brightness Dimmer, toggles, Exit)
 * - Swipe-up App Library (search across all iOS apps + all 24+ Play Verse games)
 * - Full interactive iOS Settings app (About, real Storage breakdown, RAM, CPU, Display, Wallpaper, Battery)
 * - True keep-alive multitasking + horizontal iOS card App Switcher
 * - All Play Verse games accessible directly with real Steam cover art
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
    val demoSp = remember(context) { context.getSharedPreferences(PREF_IOS_DEMO, Context.MODE_PRIVATE) }
    val batteryMgr = remember(context) { context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager }
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var iosPrefs by remember { mutableStateOf(loadIosDemoPrefs(demoSp)) }

    fun updateIosPrefs(next: IosDemoPrefs) {
        iosPrefs = next
        saveIosDemoPrefs(demoSp, next)
    }

    var currentTime by remember { mutableStateOf(formatIosClock(iosPrefs.use24HourClock)) }
    var currentDate by remember { mutableStateOf(formatIosDate()) }
    var batteryPct by remember { mutableIntStateOf(batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)) }
    var volumeFraction by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    var brightnessDim by remember { mutableFloatStateOf(0f) }

    val openTasks = remember { mutableStateListOf<OpenIosTask>() }
    var visibleTaskId by remember { mutableStateOf<IosAppId?>(null) }

    var controlCenterOpen by remember { mutableStateOf(false) }
    var appLibraryOpen by remember { mutableStateOf(false) }
    var switcherOpen by remember { mutableStateOf(false) }
    var libraryQuery by remember { mutableStateOf("") }
    var showHostDialog by remember { mutableStateOf(false) }

    LaunchedEffect(iosPrefs.use24HourClock) {
        while (true) {
            currentTime = formatIosClock(iosPrefs.use24HourClock)
            currentDate = formatIosDate()
            batteryPct = batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)
            delay(10_000)
        }
    }

    fun openAppTask(id: IosAppId, url: String? = null) {
        controlCenterOpen = false
        appLibraryOpen = false
        switcherOpen = false
        val idx = openTasks.indexOfFirst { it.id == id }
        val defaultUrl = url ?: when (id) {
            IosAppId.YOUTUBE -> "https://m.youtube.com/"
            IosAppId.MAIL -> "https://mail.google.com/"
            IosAppId.MAPS -> "https://www.google.com/maps"
            IosAppId.APP_STORE -> "https://apps.apple.com/"
            else -> "https://www.google.com/"
        }
        if (idx >= 0) {
            if (url != null) openTasks[idx] = openTasks[idx].copy(url = url)
        } else {
            openTasks.add(OpenIosTask(id = id, url = defaultUrl))
        }
        visibleTaskId = id
    }

    fun closeTask(id: IosAppId) {
        openTasks.removeAll { it.id == id }
        if (visibleTaskId == id) visibleTaskId = null
    }

    fun goHomeMinimized() {
        controlCenterOpen = false
        appLibraryOpen = false
        switcherOpen = false
        visibleTaskId = null
    }

    BackHandler {
        when {
            controlCenterOpen -> controlCenterOpen = false
            switcherOpen -> switcherOpen = false
            appLibraryOpen -> appLibraryOpen = false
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

    val homeApps = remember(allGames) {
        listOf(
            IosHomeApp("ios_appstore", "App Store", "appstore") { openAppTask(IosAppId.APP_STORE) },
            IosHomeApp("ios_photos", "Photos", "photos") {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW).apply { type = "image/*"; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                }.onFailure { openAppTask(IosAppId.SAFARI, "https://photos.google.com/") }
            },
            IosHomeApp("ios_camera", "Camera", "camera") {
                runCatching {
                    context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            },
            IosHomeApp("ios_settings", "Settings", "settings") { openAppTask(IosAppId.SETTINGS) },
            IosHomeApp("ios_youtube", "YouTube", "youtube") { openAppTask(IosAppId.YOUTUBE) },
            IosHomeApp("ios_mail", "Mail", "mail") { openAppTask(IosAppId.MAIL) },
            IosHomeApp("ios_maps", "Maps", "maps") { openAppTask(IosAppId.MAPS) },
            IosHomeApp("ios_weather", "Weather", "weather") { openAppTask(IosAppId.WEATHER) },
            IosHomeApp("ios_notes", "Notes", "notes") { openAppTask(IosAppId.NOTES) },
            IosHomeApp("ios_calc", "Calculator", "calculator") { openAppTask(IosAppId.CALCULATOR) },
            IosHomeApp("ios_clock", "Clock", "clock") { openAppTask(IosAppId.CLOCK) },
            IosHomeApp("ios_files", "Files", "files") { openAppTask(IosAppId.FILES) },
            IosHomeApp("ios_steam", "Steam Link", "steam") { onLaunchSteamLink() },
            IosHomeApp("ios_moonlight", "Moonlight", "moonlight") { onLaunchMoonlight() },
            IosHomeApp("ios_controller", "Controller", "controller") { allGames.firstOrNull()?.let(onOpenGamepadTest) },
            IosHomeApp("ios_speed", "Speed Test", "speedtest") { openAppTask(IosAppId.SPEED_TEST); onRunSpeedTest() }
        )
    }

    val iconSize = (50f * iosPrefs.iconScale).dp

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        IPhoneTitaniumWallpaper(wallpaper = iosPrefs.wallpaper, modifier = Modifier.fillMaxSize())

        // Main iPhone 18 Pro Home Screen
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
                            if (totalDrag > 90f) controlCenterOpen = true
                            else if (totalDrag < -90f) appLibraryOpen = true
                        },
                        onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount }
                    )
                }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            // Top Status Bar + Dynamic Island (Tap or swipe down for Control Center!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { controlCenterOpen = true }
                    .padding(horizontal = 6.dp)
                    .testTag("ios_status_bar"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(currentTime, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                if (iosPrefs.dynamicIslandEnabled) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black,
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                if (openTasks.isNotEmpty()) switcherOpen = true else controlCenterOpen = true
                            }
                            .testTag("ios_dynamic_island")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Camera lens dot
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF111115)))
                            // Speaker slit
                            Box(modifier = Modifier.width(14.dp).height(3.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF222226)))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (openTasks.isNotEmpty()) Color(0xFF30D158) else Color(0xFF0A84FF))
                            )
                            Text(
                                text = if (openTasks.isNotEmpty()) "${openTasks.size} Running" else "iPhone 18 Pro",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(60.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Signal",
                        tint = if (iosPrefs.airplaneMode) Color.White.copy(alpha = 0.35f) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    if (iosPrefs.wifiEnabled && !iosPrefs.airplaneMode) {
                        Icon(Icons.Rounded.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    if (iosPrefs.showBatteryPct) {
                        Text(
                            "$batteryPct%",
                            color = if (iosPrefs.lowPowerMode) Color(0xFFFFD60A) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Icon(
                            Icons.Rounded.BatteryChargingFull,
                            contentDescription = "Battery",
                            tint = if (iosPrefs.lowPowerMode) Color(0xFFFFD60A) else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Scrollable iOS Widgets + App Grid + All Play Verse Games!
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                // Sleek iOS Glass Top Widget (Date + Real Storage + Battery + Honest Demo tag)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Black.copy(alpha = 0.34f),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openAppTask(IosAppId.SETTINGS) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(currentDate.uppercase(), color = Color(0xFFFF9F0A), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("${iosPrefs.deviceName} • iOS 18.4", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "Storage: %.0f / 512 GB  •  RAM: 12 GB (Demo)".format(
                                        IosDemoSpecs.totalUsedGb(iosPrefs.demoCacheGb)
                                    ),
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.14f)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.BatteryChargingFull,
                                        contentDescription = null,
                                        tint = if (iosPrefs.lowPowerMode) Color(0xFFFFD60A) else Color(0xFF30D158),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("$batteryPct%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // 4x4 iPhone 18 Pro Apps Grid
                item {
                    val rows = homeApps.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                rowItems.forEach { app ->
                                    Column(
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(onClick = app.onTap)
                                            .padding(vertical = 2.dp)
                                            .testTag(app.id),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        IPhoneSquircleIcon(iconId = app.iconId, size = iconSize)
                                        Text(
                                            text = app.label,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // All Play Verse Cloud Games inside iPhone 18 Pro (real Steam covers!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All Cloud Games (${allGames.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "See Library ›",
                                color = Color(0xFF64D2FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { openAppTask(IosAppId.GAMES) }
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(allGames, key = { "iosg_${it.id}" }) { game ->
                                Column(
                                    modifier = Modifier
                                        .width(68.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenGameDetails(game) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    PlayVerseArtworkImage(
                                        drawableRes = game.drawableRes,
                                        contentDescription = game.title,
                                        imageUrl = game.steamCoverUrl,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .border(0.6.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(13.dp))
                                    )
                                    Text(
                                        text = game.title,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Spotlight Search Pill (Opens App Library!)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.20f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.26f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { appLibraryOpen = true }
                        .testTag("ios_spotlight_search")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(13.dp))
                        Text("Search & App Library", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Translucent Glass iOS Dock
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.18f),
                border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth().height(74.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockIosButton("phone", "Phone") {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }
                    DockIosButton("messages", "Messages") {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }
                    DockIosButton("safari", "Safari") { openAppTask(IosAppId.SAFARI) }
                    DockIosButton("playverse", "Games") { openAppTask(IosAppId.GAMES) }
                }
            }

            Spacer(modifier = Modifier.height(42.dp)) // Space for bottom home-indicator bar
        }

        // Keep-Alive Open iOS App Tasks
        openTasks.forEach { task ->
            key(task.id) {
                val isVisible = visibleTaskId == task.id && !switcherOpen && !appLibraryOpen && !controlCenterOpen
                val taskMod = if (isVisible) {
                    Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = 42.dp).zIndex(25f)
                } else {
                    Modifier.size(0.dp).alpha(0f)
                }
                Box(modifier = taskMod) {
                    val chromeBg = if (iosPrefs.isDark) Color(0xFF0A0A0C) else Color(0xFFF2F2F7)
                    val chromeFg = if (iosPrefs.isDark) Color.White else Color.Black
                    Surface(modifier = Modifier.fillMaxSize(), color = chromeBg) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Subtle iOS App Top Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (iosPrefs.isDark) Color(0xFF141418) else Color(0xFFE9E9EE))
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IPhoneSquircleIcon(task.id.iconId, size = 22.dp)
                                    Text(task.id.label, color = chromeFg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { goHomeMinimized() }) {
                                        Text("Home", fontSize = 11.sp, color = Color(0xFF0A84FF))
                                    }
                                    IconButton(onClick = { closeTask(task.id) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close app", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                                when (task.id) {
                                    IosAppId.SAFARI, IosAppId.YOUTUBE, IosAppId.MAIL, IosAppId.MAPS, IosAppId.APP_STORE -> InAppWebBrowser(
                                        initialUrl = task.url,
                                        isDark = iosPrefs.isDark,
                                        brandAccent = if (task.id == IosAppId.YOUTUBE) Color(0xFFFF2D55) else Color(0xFF0A84FF)
                                    )
                                    IosAppId.SETTINGS -> IPhoneSettingsApp(
                                        iosPrefs = iosPrefs,
                                        onUpdatePrefs = ::updateIosPrefs,
                                        volumeFraction = volumeFraction,
                                        onVolumeChange = {
                                            volumeFraction = it
                                            audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                                        },
                                        brightnessDim = brightnessDim,
                                        onBrightnessDimChange = { brightnessDim = it },
                                        batteryPct = batteryPct,
                                        gamesCount = allGames.size,
                                        hostStatus = hostStatus,
                                        steamState = steamState,
                                        connectedDevices = connectedDevices,
                                        onRunSpeedTest = { openAppTask(IosAppId.SPEED_TEST); onRunSpeedTest() },
                                        onOpenHostDialog = { showHostDialog = true },
                                        onOpenGames = { openAppTask(IosAppId.GAMES) }
                                    )
                                    IosAppId.NOTES -> IPhoneNotesApp(iosPrefs.isDark)
                                    IosAppId.CALCULATOR -> IPhoneCalculatorApp()
                                    IosAppId.CLOCK -> IPhoneClockApp(iosPrefs.isDark)
                                    IosAppId.FILES -> IPhoneFilesApp(allGames, iosPrefs.isDark, iosPrefs.demoCacheGb) { openAppTask(IosAppId.GAMES) }
                                    IosAppId.WEATHER -> IPhoneWeatherCardApp {
                                        openAppTask(IosAppId.SAFARI, "https://www.google.com/search?q=weather+today")
                                    }
                                    IosAppId.GAMES -> LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxSize().padding(12.dp)
                                    ) {
                                        items(allGames, key = { "ioslg_${it.id}" }) { game ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (iosPrefs.isDark) Color(0xFF1C1C1E) else Color.White,
                                                modifier = Modifier.clickable { goHomeMinimized(); onOpenGameDetails(game) }
                                            ) {
                                                Column {
                                                    PlayVerseArtworkImage(game.drawableRes, game.title, Modifier.fillMaxWidth().height(92.dp), imageUrl = game.steamCoverUrl)
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Text(game.title, color = chromeFg, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(game.platformEnum.label, color = Color(0xFF0A84FF), fontSize = 10.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    IosAppId.SPEED_TEST -> Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        when (networkTestState) {
                                            is NetworkTestState.Running -> {
                                                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF0A84FF))
                                                Text(networkTestState.phase, color = chromeFg)
                                            }
                                            is NetworkTestState.Completed -> {
                                                val m = networkTestState.metrics
                                                Text("Ping: ${m.pingMs} ms • Jitter: ${m.jitterMs} ms", color = Color(0xFF30D158), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                Text("Download: ${"%.1f".format(m.downloadMbps)} Mbps", color = chromeFg, fontSize = 14.sp)
                                                Text(m.verdict, color = Color.Gray, fontSize = 12.sp)
                                            }
                                            is NetworkTestState.Failed -> Text(networkTestState.reason, color = Color(0xFFFF453A))
                                            NetworkTestState.Idle -> Text("Tap below to test streaming speed.", color = Color.Gray)
                                        }
                                        Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))) { Text("Run Speed Test", color = Color.White) }
                                        OutlinedButton(onClick = { showHostDialog = true }) { Text("Pair Real Cloud Host", color = Color(0xFF0A84FF)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pull-Down iOS Control Center
        AnimatedVisibility(
            visible = controlCenterOpen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(60f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0C0E14).copy(alpha = 0.92f))
                    .statusBarsPadding()
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Control Center", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("iPhone 18 Pro Demo • $currentTime", color = Color.LightGray, fontSize = 12.sp)
                        }
                        IconButton(onClick = { controlCenterOpen = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Control Center", tint = Color.White)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.12f), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                    CcCircleToggle(Icons.Rounded.AirplanemodeActive, iosPrefs.airplaneMode, Color(0xFFFF9500)) {
                                        updateIosPrefs(iosPrefs.copy(airplaneMode = !iosPrefs.airplaneMode))
                                    }
                                    CcCircleToggle(Icons.Rounded.SignalWifi4Bar, iosPrefs.wifiEnabled, Color(0xFF0A84FF)) {
                                        updateIosPrefs(iosPrefs.copy(wifiEnabled = !iosPrefs.wifiEnabled))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                    CcCircleToggle(Icons.Rounded.Bluetooth, iosPrefs.bluetoothEnabled, Color(0xFF0A84FF)) {
                                        updateIosPrefs(iosPrefs.copy(bluetoothEnabled = !iosPrefs.bluetoothEnabled))
                                    }
                                    CcCircleToggle(Icons.Rounded.DoNotDisturbOn, iosPrefs.focusEnabled, Color(0xFF5E5CE6)) {
                                        updateIosPrefs(iosPrefs.copy(focusEnabled = !iosPrefs.focusEnabled))
                                    }
                                }
                            }
                        }
                        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.12f), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Now Running", color = Color.LightGray, fontSize = 11.sp)
                                Text(
                                    openTasks.lastOrNull()?.id?.label ?: "No Active App",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )
                                Text("${openTasks.size} background app(s)", color = Color(0xFF30D158), fontSize = 11.sp)
                                OutlinedButton(
                                    onClick = { controlCenterOpen = false; switcherOpen = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Switch Apps", color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.12f)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.BrightnessHigh, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(18.dp))
                                Text("Display Brightness (${((1f - brightnessDim) * 100).toInt()}%)", color = Color.White, fontSize = 12.sp)
                            }
                            Slider(value = 1f - brightnessDim, onValueChange = { brightnessDim = (1f - it).coerceIn(0f, 0.6f) }, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFFFD60A)))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(if (volumeFraction > 0f) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(18.dp))
                                Text("Volume (${(volumeFraction * 100).toInt()}%)", color = Color.White, fontSize = 12.sp)
                            }
                            Slider(value = volumeFraction, onValueChange = {
                                volumeFraction = it
                                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                            }, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF0A84FF)))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CcActionTile(if (iosPrefs.isDark) "Dark Mode" else "Light Mode", Icons.Rounded.DarkMode, iosPrefs.isDark, Modifier.weight(1f)) {
                            updateIosPrefs(iosPrefs.copy(isDark = !iosPrefs.isDark))
                        }
                        CcActionTile("Speed Test", Icons.Rounded.Speed, false, Modifier.weight(1f)) {
                            openAppTask(IosAppId.SPEED_TEST); onRunSpeedTest()
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CcActionTile("Settings", Icons.Rounded.Settings, false, Modifier.weight(1f)) {
                            openAppTask(IosAppId.SETTINGS)
                        }
                        CcActionTile("Exit iPhone", Icons.Rounded.Home, false, Modifier.weight(1f)) {
                            controlCenterOpen = false; onExit()
                        }
                    }
                }
            }
        }

        // Swipe-Up iOS App Library (All iPhone Apps + All 24+ Play Verse Games!)
        AnimatedVisibility(
            visible = appLibraryOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(50f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B0D14).copy(alpha = 0.96f)) {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("App Library", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        IconButton(onClick = { appLibraryOpen = false }) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White) }
                    }
                    OutlinedTextField(
                        value = libraryQuery,
                        onValueChange = { libraryQuery = it },
                        placeholder = { Text("Search iPhone apps & games...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val filteredApps = homeApps.filter { it.label.contains(libraryQuery, true) }
                    val filteredGames = allGames.filter { it.title.contains(libraryQuery, true) }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredApps, key = { "lib_${it.id}" }) { app ->
                            Column(
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = app.onTap).padding(2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IPhoneSquircleIcon(app.iconId, size = 48.dp)
                                Text(app.label, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        items(filteredGames, key = { "libg_${it.id}" }) { game ->
                            Column(
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { appLibraryOpen = false; onOpenGameDetails(game) }.padding(2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PlayVerseArtworkImage(game.drawableRes, game.title, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)), imageUrl = game.steamCoverUrl)
                                Text(game.title, fontSize = 9.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(38.dp))
                }
            }
        }

        // Horizontal iOS Card App Switcher (Keep-Alive Minimize & Resume!)
        AnimatedVisibility(
            visible = switcherOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(55f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF06080D).copy(alpha = 0.94f)) {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("App Switcher (${openTasks.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (openTasks.isNotEmpty()) {
                            TextButton(onClick = { openTasks.clear(); visibleTaskId = null; switcherOpen = false }) {
                                Text("Clear All", color = Color(0xFFFF453A))
                            }
                        }
                    }
                    if (openTasks.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No apps running in background.\nOpen Safari, Settings, Notes, or YouTube!", color = Color.LightGray, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(openTasks, key = { "sw_${it.id.name}" }) { task ->
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = Color(0xFF1C1C1E),
                                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .width(210.dp)
                                        .height(340.dp)
                                        .clickable { switcherOpen = false; visibleTaskId = task.id }
                                ) {
                                    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                IPhoneSquircleIcon(task.id.iconId, size = 28.dp)
                                                Text(task.id.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                            IconButton(onClick = { closeTask(task.id) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFFF453A))
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                            IPhoneSquircleIcon(task.id.iconId, size = 76.dp)
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text("Tap to resume live", color = Color(0xFF30D158), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }

        // Persistent iPhone Home Indicator & Easy Navigation Bar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(Color.Black.copy(alpha = 0.42f))
                .height(42.dp)
                .zIndex(70f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                when {
                    controlCenterOpen -> controlCenterOpen = false
                    switcherOpen -> switcherOpen = false
                    appLibraryOpen -> appLibraryOpen = false
                    visibleTaskId != null -> goHomeMinimized()
                    else -> onExit()
                }
            }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(19.dp))
            }
            // Signature iOS Home Indicator Pill (tap to minimize to Home!)
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(40.dp)
                    .clickable { goHomeMinimized() }
                    .testTag("ios_home_indicator"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.90f))
                )
            }
            IconButton(onClick = {
                controlCenterOpen = false; appLibraryOpen = false; switcherOpen = !switcherOpen
            }, modifier = Modifier.testTag("ios_nav_switcher")) {
                Icon(Icons.Rounded.CropSquare, contentDescription = "App Switcher", tint = if (openTasks.isNotEmpty()) Color(0xFF0A84FF) else Color.White, modifier = Modifier.size(19.dp))
            }
        }

        // Always-available top pull-down edge strip so Control Center opens smoothly EVEN inside apps!
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .height(24.dp)
                .zIndex(68f)
                .pointerInput(Unit) {
                    var drag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { drag = 0f },
                        onDragEnd = { if (drag > 28f) controlCenterOpen = true },
                        onVerticalDrag = { _, dy -> drag += dy }
                    )
                }
        )

        // True Tone & Night Shift Warm Tint overlays
        if (iosPrefs.trueToneEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFD699).copy(alpha = 0.04f)).zIndex(95f))
        }
        if (iosPrefs.nightShiftEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFF9800).copy(alpha = 0.14f)).zIndex(96f))
        }
        // Brightness Dim Overlay
        if (brightnessDim > 0f) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = brightnessDim)).zIndex(100f))
        }
    }
}

@Composable
private fun DockIosButton(iconId: String, label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        IPhoneSquircleIcon(iconId = iconId, size = 50.dp)
    }
}

@Composable
private fun CcCircleToggle(icon: ImageVector, active: Boolean, activeColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun CcActionTile(label: String, icon: ImageVector, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (active) Color(0xFF0A84FF) else Color.White.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(19.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

private fun formatIosClock(use24h: Boolean): String {
    val pattern = if (use24h) "HH:mm" else "h:mm"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

private fun formatIosDate(): String = SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date())
