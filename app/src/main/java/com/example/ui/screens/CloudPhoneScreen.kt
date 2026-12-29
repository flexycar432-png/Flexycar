package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.MediaStore
import android.view.WindowManager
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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.launch.LaunchBridge
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.SteamConnectionState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.VirtualDesktopConnectedBadge
import com.example.ui.components.VirtualDesktopConnectorOverlay
import com.example.ui.components.VirtualDesktopTarget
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
    onOpenCloudVmUrl: (url: String, title: String) -> Unit = { _, _ -> },
    onExit: () -> Unit,
    initialProfileName: String? = null,
    onSwitchToSamsungRom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val demoSp = remember(context) { context.getSharedPreferences(PREF_IOS_DEMO, Context.MODE_PRIVATE) }
    val batteryMgr = remember(context) { context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager }
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var iosPrefs by remember { mutableStateOf(loadIosDemoPrefs(demoSp)) }
    var isCloudPhoneConnected by remember { mutableStateOf(false) }

    fun updateIosPrefs(next: IosDemoPrefs) {
        iosPrefs = next
        saveIosDemoPrefs(demoSp, next)
    }

    LaunchedEffect(initialProfileName) {
        if (!initialProfileName.isNullOrBlank()) {
            val target = runCatching { CloudPhoneProfile.valueOf(initialProfileName) }.getOrNull()
            if (target != null && iosPrefs.activeProfile != target) {
                updateIosPrefs(iosPrefs.copy(activeProfile = target, deviceName = target.displayName))
            }
        }
    }

    var currentTime by remember { mutableStateOf(formatIosClock(iosPrefs.use24HourClock)) }
    var currentDate by remember { mutableStateOf(formatIosDate()) }
    var batteryPct by remember { mutableIntStateOf(batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)) }
    var volumeFraction by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    var brightnessDim by remember { mutableFloatStateOf(0f) }

    // Apply REAL device window brightness so the Control Center slider actually adjusts screen backlight
    val hostActivity = remember(context) { context.findPhoneActivity() }
    val initialWindowBrightness = remember(hostActivity) {
        hostActivity?.window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    DisposableEffect(hostActivity) {
        onDispose {
            hostActivity?.window?.let { win ->
                win.attributes = win.attributes.apply { screenBrightness = initialWindowBrightness }
            }
        }
    }
    fun applyRealBrightness(level: Float) {
        val clamped = level.coerceIn(0.08f, 1f)
        brightnessDim = (1f - clamped).coerceIn(0f, 0.7f)
        hostActivity?.window?.let { win ->
            win.attributes = win.attributes.apply { screenBrightness = clamped }
        }
    }

    val openTasks = remember { mutableStateListOf<OpenIosTask>() }
    var visibleTaskId by remember { mutableStateOf<IosAppId?>(null) }

    var controlCenterOpen by remember { mutableStateOf(false) }
    var islandExpanded by remember { mutableStateOf(false) }
    var flashlightOn by remember { mutableStateOf(false) }
    var appLibraryOpen by remember { mutableStateOf(false) }
    var switcherOpen by remember { mutableStateOf(false) }
    var libraryQuery by remember { mutableStateOf("") }
    var showHostDialog by remember { mutableStateOf(false) }
    var showRealVmDialog by remember { mutableStateOf(false) }
    var lockScreenVisible by remember { mutableStateOf(false) }
    var screenshotFlash by remember { mutableStateOf(false) }
    var screenshotToast by remember { mutableStateOf(false) }
    val activeProfile = iosPrefs.activeProfile
    val profileAccent = Color(activeProfile.accentHex)

    LaunchedEffect(screenshotFlash) {
        if (screenshotFlash) {
            delay(140)
            screenshotFlash = false
            screenshotToast = true
        }
    }
    LaunchedEffect(screenshotToast) {
        if (screenshotToast) {
            delay(1900)
            screenshotToast = false
        }
    }

    val cameraMgr = remember(context) { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
    val torchCameraId = remember(cameraMgr) {
        runCatching {
            cameraMgr?.cameraIdList?.firstOrNull { id ->
                cameraMgr.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun toggleFlashlight() {
        val next = !flashlightOn
        val camId = torchCameraId
        if (cameraMgr != null && camId != null) {
            val ok = runCatching { cameraMgr.setTorchMode(camId, next) }.isSuccess
            flashlightOn = if (ok) next else false
        } else {
            flashlightOn = next
        }
    }

    DisposableEffect(cameraMgr, torchCameraId) {
        onDispose {
            if (flashlightOn && cameraMgr != null && torchCameraId != null) {
                runCatching { cameraMgr.setTorchMode(torchCameraId, false) }
            }
        }
    }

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

    if (showRealVmDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable { showRealVmDialog = false }
                .zIndex(95f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF101521),
                border = BorderStroke(1.dp, profileAccent.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .clickable(enabled = false) {}
                    .testTag("real_cloud_vm_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Real Cloud Phone VM Services", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("Opens official remote Android VM portals inside Play Verse", color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp)
                        }
                        IconButton(onClick = { showRealVmDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    RealCloudPhoneVmCatalog.providers.forEach { vm ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF182032),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showRealVmDialog = false
                                    val pkg = vm.packageName
                                    if (pkg != null && LaunchBridge.isPackageInstalled(context, pkg)) {
                                        LaunchBridge.launchVirtualMaster(context)
                                    } else {
                                        onOpenCloudVmUrl(vm.webUrl, vm.name)
                                    }
                                }
                                .testTag("real_vm_${vm.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(vm.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(vm.subtitle, color = Color.White.copy(alpha = 0.68f), fontSize = 10.sp)
                                }
                                Surface(shape = RoundedCornerShape(999.dp), color = profileAccent.copy(alpha = 0.22f)) {
                                    Text("OPEN", color = profileAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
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
            // Top Status Bar + Centered Black Dynamic Island Pill + Control Center button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (islandExpanded) 108.dp else 40.dp)
                    .padding(horizontal = 4.dp)
                    .testTag("ios_status_bar")
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { controlCenterOpen = true }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(currentTime, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                if (iosPrefs.dynamicIslandEnabled && activeProfile.showDynamicIsland) {
                    IPhoneDynamicIslandPill(
                        runningCount = openTasks.size,
                        expanded = islandExpanded,
                        deviceName = activeProfile.displayName,
                        activeAppLabel = openTasks.lastOrNull()?.id?.label,
                        onToggleExpand = { islandExpanded = !islandExpanded },
                        onOpenControlCenter = {
                            islandExpanded = false
                            controlCenterOpen = true
                        },
                        onOpenSwitcher = {
                            islandExpanded = false
                            switcherOpen = true
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                    )
                } else {
                    // Android 15 / 17 punch-hole camera style indicator
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { controlCenterOpen = true }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Signal",
                        tint = if (iosPrefs.airplaneMode) Color.White.copy(alpha = 0.35f) else Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    if (iosPrefs.wifiEnabled && !iosPrefs.airplaneMode) {
                        Icon(Icons.Rounded.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(13.dp))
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
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (iosPrefs.showCcInStatusBar) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = "Open Control Center",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .size(15.dp)
                                .testTag("ios_cc_status_btn")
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
                // Sleek Cloud Phone VM Card (shows active iPhone 18 Pro / Android 17 / Android 15 profile)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Black.copy(alpha = 0.38f),
                        border = BorderStroke(0.8.dp, profileAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openAppTask(IosAppId.SETTINGS) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(currentDate.uppercase(), color = profileAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("${activeProfile.displayName} • ${activeProfile.osLabel}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    activeProfile.specLine,
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                                VirtualDesktopConnectedBadge(
                                    text = "Virtual Phone Ready",
                                    darkSurface = true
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

                // Cloud Phone VM Selector (Switch between iPhone 18 Pro, Android 17, Android 15 + Real VM Services!)
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(CloudPhoneProfile.entries, key = { it.name }) { profile ->
                            val selected = profile == activeProfile
                            val accent = Color(profile.accentHex)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) accent.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.36f),
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 0.7.dp,
                                    color = if (selected) accent else Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { updateIosPrefs(iosPrefs.copy(activeProfile = profile, deviceName = profile.displayName)) }
                                    .testTag("cloud_vm_chip_${profile.name.lowercase()}")
                            ) {
                                Text(
                                    text = profile.shortLabel,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                                )
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF1E293B).copy(alpha = 0.85f),
                                border = BorderStroke(0.8.dp, Color(0xFF60A5FA).copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showRealVmDialog = true }
                                    .testTag("open_real_vm_services_btn")
                            ) {
                                Text(
                                    text = "Virtual Master ›",
                                    color = Color(0xFF93C5FD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                                )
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

        // Keep-Alive Open iOS App Tasks with live iOS slide-to-minimize feedback
        var appEdgeDragX by remember { mutableFloatStateOf(0f) }
        var homeIndicatorDragY by remember { mutableFloatStateOf(0f) }
        openTasks.forEach { task ->
            key(task.id) {
                val isVisible = visibleTaskId == task.id && !switcherOpen && !appLibraryOpen && !controlCenterOpen
                val activeDragX = if (isVisible) appEdgeDragX.coerceAtLeast(0f) else 0f
                val activeDragUp = if (isVisible) (-homeIndicatorDragY).coerceAtLeast(0f) else 0f
                val scaleFactor = (1f - (activeDragUp / 950f)).coerceIn(0.76f, 1f)
                val taskMod = if (isVisible) {
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = activeDragX
                            translationY = -activeDragUp * 0.45f
                            scaleX = scaleFactor
                            scaleY = scaleFactor
                        }
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(bottom = 42.dp)
                        .zIndex(25f)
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
                                        onBrightnessDimChange = { dim ->
                                            applyRealBrightness(1f - dim)
                                        },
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

        // Authentic Pull-Down iOS 18 Control Center
        AnimatedVisibility(
            visible = controlCenterOpen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(80f)
        ) {
            IPhoneControlCenterOverlay(
                iosPrefs = iosPrefs,
                currentTime = currentTime,
                batteryPct = batteryPct,
                openTasksCount = openTasks.size,
                activeLabel = openTasks.lastOrNull()?.id?.label ?: allGames.firstOrNull()?.title,
                brightnessFraction = (1f - brightnessDim).coerceIn(0.08f, 1f),
                volumeFraction = volumeFraction,
                flashlightOn = flashlightOn,
                onUpdatePrefs = ::updateIosPrefs,
                onBrightnessChange = { level -> applyRealBrightness(level) },
                onVolumeChange = { vol ->
                    volumeFraction = vol
                    audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (vol * maxVol).toInt(), 0)
                },
                onToggleFlashlight = ::toggleFlashlight,
                onOpenCalculator = { openAppTask(IosAppId.CALCULATOR) },
                onOpenCamera = {
                    controlCenterOpen = false
                    runCatching {
                        context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                onOpenClock = { openAppTask(IosAppId.CLOCK) },
                onOpenNotes = { openAppTask(IosAppId.NOTES) },
                onOpenGames = { openAppTask(IosAppId.GAMES) },
                onOpenSwitcher = { controlCenterOpen = false; switcherOpen = true },
                onRunSpeedTest = { openAppTask(IosAppId.SPEED_TEST); onRunSpeedTest() },
                onOpenSettings = { openAppTask(IosAppId.SETTINGS) },
                onExitPhone = { controlCenterOpen = false; onExit() },
                onDismiss = { controlCenterOpen = false },
                onSwitchToSamsungRom = onSwitchToSamsungRom?.let { switchFn ->
                    {
                        controlCenterOpen = false
                        switchFn()
                    }
                }
            )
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
            // Signature iOS Home Indicator Pill (tap or swipe up to minimize; swipe higher for App Switcher!)
            Box(
                modifier = Modifier
                    .width(148.dp)
                    .height(44.dp)
                    .pointerInput(Unit) {
                        var totalUp = 0f
                        detectVerticalDragGestures(
                            onDragStart = {
                                totalUp = 0f
                                homeIndicatorDragY = 0f
                            },
                            onDragCancel = {
                                totalUp = 0f
                                homeIndicatorDragY = 0f
                            },
                            onDragEnd = {
                                when {
                                    totalUp < -110f -> {
                                        controlCenterOpen = false
                                        appLibraryOpen = false
                                        switcherOpen = true
                                    }
                                    totalUp < -24f -> {
                                        if (visibleTaskId != null || appLibraryOpen || switcherOpen || controlCenterOpen) {
                                            goHomeMinimized()
                                        } else {
                                            appLibraryOpen = true
                                        }
                                    }
                                }
                                totalUp = 0f
                                homeIndicatorDragY = 0f
                            },
                            onVerticalDrag = { _, dy ->
                                totalUp += dy
                                homeIndicatorDragY = totalUp.coerceAtMost(0f)
                            }
                        )
                    }
                    .clickable { goHomeMinimized() }
                    .testTag("ios_home_indicator"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(114.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                )
            }
            IconButton(onClick = {
                controlCenterOpen = false; appLibraryOpen = false; switcherOpen = !switcherOpen
            }, modifier = Modifier.testTag("ios_nav_switcher")) {
                Icon(Icons.Rounded.CropSquare, contentDescription = "App Switcher", tint = if (openTasks.isNotEmpty()) Color(0xFF0A84FF) else Color.White, modifier = Modifier.size(19.dp))
            }
        }

        // Authentic iOS Left-Edge Swipe-Back / Minimize Strip (works over open apps & overlays!)
        if (!controlCenterOpen && (visibleTaskId != null || appLibraryOpen || switcherOpen)) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(24.dp)
                    .fillMaxSize()
                    .padding(top = 56.dp, bottom = 52.dp)
                    .zIndex(66f)
                    .pointerInput(visibleTaskId, appLibraryOpen, switcherOpen) {
                        var totalX = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalX = 0f
                                appEdgeDragX = 0f
                            },
                            onDragCancel = {
                                totalX = 0f
                                appEdgeDragX = 0f
                            },
                            onDragEnd = {
                                if (totalX > 72f) {
                                    when {
                                        switcherOpen -> switcherOpen = false
                                        appLibraryOpen -> appLibraryOpen = false
                                        visibleTaskId != null -> goHomeMinimized()
                                    }
                                }
                                totalX = 0f
                                appEdgeDragX = 0f
                            },
                            onHorizontalDrag = { _, dx ->
                                totalX = (totalX + dx).coerceAtLeast(0f)
                                appEdgeDragX = totalX
                            }
                        )
                    }
            )
        }

        // Always-available full-width top pull-down gesture strip (works inside apps & immersive mode!)
        if (iosPrefs.swipeDownCcEnabled && !controlCenterOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .zIndex(68f)
                    .pointerInput(Unit) {
                        var drag = 0f
                        detectVerticalDragGestures(
                            onDragStart = { drag = 0f },
                            onDragEnd = { if (drag > 24f) controlCenterOpen = true },
                            onVerticalDrag = { _, dy -> drag += dy }
                        )
                    }
            )
        }

        // True Tone & Night Shift Warm Tint overlays
        if (iosPrefs.trueToneEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFD699).copy(alpha = 0.04f)).zIndex(95f))
        }
        if (iosPrefs.nightShiftEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFF9800).copy(alpha = 0.14f)).zIndex(96f))
        }

        // Draggable iOS AssistiveTouch Orb & Quick Menu
        AssistiveTouchOverlay(
            enabled = iosPrefs.assistiveTouchEnabled && isCloudPhoneConnected && !lockScreenVisible,
            title = "AssistiveTouch • ${activeProfile.shortLabel}",
            accentColor = profileAccent,
            switchRomLabel = "Samsung ROM",
            onHome = { goHomeMinimized() },
            onControlMenu = { controlCenterOpen = true },
            onSwitcher = {
                controlCenterOpen = false
                appLibraryOpen = false
                switcherOpen = true
            },
            onScreenshot = { screenshotFlash = true },
            onLockScreen = { lockScreenVisible = true },
            onVolumeUp = {
                val nextVol = (volumeFraction + 0.12f).coerceIn(0f, 1f)
                volumeFraction = nextVol
                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (nextVol * maxVol).toInt(), 0)
            },
            onVolumeDown = {
                val nextVol = (volumeFraction - 0.12f).coerceIn(0f, 1f)
                volumeFraction = nextVol
                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (nextVol * maxVol).toInt(), 0)
            },
            onSwitchRom = {
                onSwitchToSamsungRom?.invoke() ?: onExit()
            },
            onExitRom = onExit,
            modifier = Modifier.zIndex(92f)
        )

        if (screenshotFlash) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)).zIndex(99f))
        }
        if (screenshotToast) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF1C1C1E).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 48.dp)
                    .zIndex(99f)
            ) {
                Text(
                    text = "Screenshot saved (${activeProfile.shortLabel} ROM)",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize().zIndex(98f)) {
            CustomRomLockScreenOverlay(
                visible = lockScreenVisible,
                deviceTitle = activeProfile.displayName,
                osBadge = activeProfile.osLabel,
                timeText = currentTime,
                dateText = currentDate,
                isSamsung = false,
                accentColor = profileAccent,
                onUnlock = { lockScreenVisible = false }
            )
        }

        VirtualDesktopConnectorOverlay(
            visible = !isCloudPhoneConnected,
            target = VirtualDesktopTarget.CLOUD_PHONE,
            onConnected = { isCloudPhoneConnected = true }
        )
    }
}

private tailrec fun Context.findPhoneActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPhoneActivity()
    else -> null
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

private fun formatIosClock(use24h: Boolean): String {
    val pattern = if (use24h) "HH:mm" else "h:mm"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

private fun formatIosDate(): String = SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date())
