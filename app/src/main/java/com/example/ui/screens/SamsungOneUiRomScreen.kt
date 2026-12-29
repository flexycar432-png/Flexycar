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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.GameEntity
import com.example.data.model.NetworkTestState
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.VirtualDesktopConnectedBadge
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SamsungAppId(val label: String, val iconId: String) {
    INTERNET("Samsung Internet", "internet"),
    GALAXY_STORE("Galaxy Store", "galaxy_store"),
    YOUTUBE("YouTube", "youtube"),
    MY_FILES("My Files", "myfiles"),
    NOTES("Samsung Notes", "notes"),
    CALCULATOR("Calculator", "calculator"),
    CLOCK("Clock", "clock"),
    GAMING_HUB("Gaming Hub", "gaminghub"),
    SPEED_TEST("Speed Test", "speedtest"),
    SETTINGS("Settings", "settings")
}

private data class OpenSamsungTask(
    val id: SamsungAppId,
    val url: String = "https://www.google.com/",
    val settingsPage: SamsungSettingsPage = SamsungSettingsPage.ROOT
)

private data class SamsungHomeApp(
    val id: String,
    val label: String,
    val iconId: String,
    val onTap: () -> Unit
)

@Composable
fun SamsungOneUiRomScreen(
    allGames: List<GameEntity>,
    networkTestState: NetworkTestState,
    initialModelName: String? = null,
    onOpenGameDetails: (GameEntity) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onOpenGamepadTest: (GameEntity) -> Unit,
    onRunSpeedTest: () -> Unit,
    onSwitchToIphoneRom: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sp = remember(context) { samsungRomPrefs(context) }
    val batteryMgr = remember(context) { context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager }
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var samPrefs by remember { mutableStateOf(loadSamsungRomPrefs(sp)) }
    fun updateSamPrefs(next: SamsungRomPrefs) {
        samPrefs = next
        saveSamsungRomPrefs(sp, next)
    }

    LaunchedEffect(initialModelName) {
        if (!initialModelName.isNullOrBlank()) {
            val target = runCatching { SamsungDeviceModel.valueOf(initialModelName) }.getOrNull()
            if (target != null && samPrefs.model != target) {
                updateSamPrefs(samPrefs.copy(model = target))
            }
        }
    }

    var currentTime by remember { mutableStateOf(formatSamClock(samPrefs.use24HourClock)) }
    var currentDate by remember { mutableStateOf(formatSamDate()) }
    var batteryPct by remember { mutableIntStateOf(batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)) }
    var volumeFraction by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    var brightnessFraction by remember { mutableFloatStateOf(0.85f) }

    val hostActivity = remember(context) { context.findSamActivity() }
    val initialBrightness = remember(hostActivity) {
        hostActivity?.window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    DisposableEffect(hostActivity) {
        onDispose {
            hostActivity?.window?.let { win ->
                win.attributes = win.attributes.apply { screenBrightness = initialBrightness }
            }
        }
    }

    fun applyBrightness(level: Float) {
        val clamped = level.coerceIn(0.08f, 1f)
        brightnessFraction = clamped
        hostActivity?.window?.let { win ->
            win.attributes = win.attributes.apply { screenBrightness = clamped }
        }
    }

    val openTasks = remember { mutableStateListOf<OpenSamsungTask>() }
    var visibleTaskId by remember { mutableStateOf<SamsungAppId?>(null) }
    var quickPanelOpen by remember { mutableStateOf(false) }
    var edgePanelOpen by remember { mutableStateOf(false) }
    var switcherOpen by remember { mutableStateOf(false) }
    var lockScreenVisible by remember { mutableStateOf(false) }
    var flashlightOn by remember { mutableStateOf(false) }
    var screenshotFlash by remember { mutableStateOf(false) }
    var screenshotToast by remember { mutableStateOf(false) }

    val accent = Color(samPrefs.model.accentHex)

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
    val torchId = remember(cameraMgr) {
        runCatching {
            cameraMgr?.cameraIdList?.firstOrNull { id ->
                cameraMgr.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun toggleFlashlight() {
        val next = !flashlightOn
        if (cameraMgr != null && torchId != null) {
            val ok = runCatching { cameraMgr.setTorchMode(torchId, next) }.isSuccess
            flashlightOn = if (ok) next else false
        } else {
            flashlightOn = next
        }
    }

    DisposableEffect(cameraMgr, torchId) {
        onDispose {
            if (flashlightOn && cameraMgr != null && torchId != null) {
                runCatching { cameraMgr.setTorchMode(torchId, false) }
            }
        }
    }

    LaunchedEffect(samPrefs.use24HourClock) {
        while (true) {
            currentTime = formatSamClock(samPrefs.use24HourClock)
            currentDate = formatSamDate()
            batteryPct = batteryMgr.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(1, 100)
            delay(10_000)
        }
    }

    fun openTask(id: SamsungAppId, url: String? = null, settingsPage: SamsungSettingsPage = SamsungSettingsPage.ROOT) {
        quickPanelOpen = false
        edgePanelOpen = false
        switcherOpen = false
        val idx = openTasks.indexOfFirst { it.id == id }
        val resolvedUrl = url ?: when (id) {
            SamsungAppId.YOUTUBE -> "https://m.youtube.com/"
            SamsungAppId.GALAXY_STORE -> "https://galaxystore.samsung.com/"
            else -> "https://www.google.com/"
        }
        if (idx >= 0) {
            openTasks[idx] = openTasks[idx].copy(url = resolvedUrl, settingsPage = settingsPage)
        } else {
            openTasks.add(OpenSamsungTask(id = id, url = resolvedUrl, settingsPage = settingsPage))
        }
        visibleTaskId = id
    }

    fun closeTask(id: SamsungAppId) {
        openTasks.removeAll { it.id == id }
        if (visibleTaskId == id) visibleTaskId = null
    }

    fun goHome() {
        quickPanelOpen = false
        edgePanelOpen = false
        switcherOpen = false
        visibleTaskId = null
    }

    BackHandler {
        when {
            lockScreenVisible -> lockScreenVisible = false
            quickPanelOpen -> quickPanelOpen = false
            edgePanelOpen -> edgePanelOpen = false
            switcherOpen -> switcherOpen = false
            visibleTaskId != null -> goHome()
            else -> onExit()
        }
    }

    val homeApps = remember(allGames) {
        listOf(
            SamsungHomeApp("sam_store", "Galaxy Store", "galaxy_store") { openTask(SamsungAppId.GALAXY_STORE) },
            SamsungHomeApp("sam_gallery", "Gallery", "gallery") {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW).apply { type = "image/*"; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                }.onFailure { openTask(SamsungAppId.MY_FILES) }
            },
            SamsungHomeApp("sam_camera", "Camera", "camera") {
                runCatching {
                    context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            },
            SamsungHomeApp("sam_settings", "Settings", "settings") { openTask(SamsungAppId.SETTINGS) },
            SamsungHomeApp("sam_youtube", "YouTube", "youtube") { openTask(SamsungAppId.YOUTUBE) },
            SamsungHomeApp("sam_files", "My Files", "myfiles") { openTask(SamsungAppId.MY_FILES) },
            SamsungHomeApp("sam_notes", "Notes", "notes") { openTask(SamsungAppId.NOTES) },
            SamsungHomeApp("sam_calc", "Calculator", "calculator") { openTask(SamsungAppId.CALCULATOR) },
            SamsungHomeApp("sam_clock", "Clock", "clock") { openTask(SamsungAppId.CLOCK) },
            SamsungHomeApp("sam_device", "Device Care", "device_care") {
                openTask(SamsungAppId.SETTINGS, settingsPage = SamsungSettingsPage.DEVICE_CARE)
            },
            SamsungHomeApp("sam_steam", "Steam Link", "gaminghub") { onLaunchSteamLink() },
            SamsungHomeApp("sam_moonlight", "Moonlight", "playverse") { onLaunchMoonlight() },
            SamsungHomeApp("sam_controller", "Gamepad", "gaminghub") { allGames.firstOrNull()?.let(onOpenGamepadTest) },
            SamsungHomeApp("sam_speed", "Speed Test", "speedtest") { openTask(SamsungAppId.SPEED_TEST); onRunSpeedTest() },
            SamsungHomeApp("sam_internet", "Internet", "internet") { openTask(SamsungAppId.INTERNET) },
            SamsungHomeApp("sam_games", "Gaming Hub", "gaminghub") { openTask(SamsungAppId.GAMING_HUB) }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("samsung_oneui_rom_root")
    ) {
        SamsungGalaxyWallpaper(wallpaper = samPrefs.wallpaper, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    var drag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { drag = 0f },
                        onDragEnd = { if (drag > 90f) quickPanelOpen = true },
                        onVerticalDrag = { _, dy -> drag += dy }
                    )
                }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            // Samsung One UI Status Bar + Punch-Hole Camera
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clickable { quickPanelOpen = true }
                    .testTag("samsung_status_bar")
            ) {
                Text(
                    text = currentTime,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                )
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Signal",
                        tint = if (samPrefs.airplaneMode) Color.White.copy(alpha = 0.35f) else Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    if (samPrefs.wifiEnabled && !samPrefs.airplaneMode) {
                        Icon(Icons.Rounded.SignalWifi4Bar, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                    Text(
                        text = "$batteryPct%",
                        color = if (samPrefs.powerSaving) Color(0xFF4ADE80) else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        Icons.Rounded.Tune,
                        contentDescription = "Open Quick Panel",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                // One UI Hero Weather & Device Widget
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openTask(SamsungAppId.SETTINGS, settingsPage = SamsungSettingsPage.ABOUT_PHONE) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${samPrefs.model.oneUiVersion.uppercase()} • ${samPrefs.model.androidVersion.uppercase()}",
                                        color = accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                                Text(
                                    text = samPrefs.model.displayName,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${samPrefs.model.chipset} • ${samPrefs.model.ramLabel}",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                                VirtualDesktopConnectedBadge(
                                    text = if (samPrefs.gameBoosterOn) "Game Booster 120Hz Active" else "One UI ROM Ready",
                                    darkSurface = true
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(currentTime, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text(currentDate, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                            }
                        }
                    }
                }

                // Quick Model Switcher + Switch to iPhone ROM Pill Row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SamsungDeviceModel.entries, key = { it.name }) { mdl ->
                            val selected = samPrefs.model == mdl
                            val mdlColor = Color(mdl.accentHex)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) mdlColor.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.36f),
                                border = BorderStroke(if (selected) 1.2.dp else 0.7.dp, if (selected) mdlColor else Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { updateSamPrefs(samPrefs.copy(model = mdl)) }
                                    .testTag("samsung_model_${mdl.name.lowercase()}")
                            ) {
                                Text(
                                    text = mdl.shortLabel,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF1F1612).copy(alpha = 0.88f),
                                border = BorderStroke(0.9.dp, Color(0xFFE09F67).copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onSwitchToIphoneRom)
                                    .testTag("switch_to_iphone_rom_btn")
                            ) {
                                Text(
                                    text = "Switch to iPhone 16 ROM ›",
                                    color = Color(0xFFF5CCA0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                // Samsung Search Pill
                item {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { openTask(SamsungAppId.INTERNET, "https://www.google.com/") }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                            Text("Search Galaxy, Google & Cloud Games...", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                    }
                }

                // 4x4 One UI Apps Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        homeApps.chunked(4).forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                rowApps.forEach { app ->
                                    Column(
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(onClick = app.onTap)
                                            .padding(vertical = 2.dp)
                                            .testTag(app.id),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        SamsungSquircleIcon(iconId = app.iconId, size = 50.dp)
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

                // Play Verse Games Row inside Samsung Gaming Hub
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Gaming Hub (${allGames.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "Open Hub ›",
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { openTask(SamsungAppId.GAMING_HUB) }
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(allGames, key = { "samg_${it.id}" }) { game ->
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
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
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

            // Samsung Bottom Dock
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth().height(72.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).clickable {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }, contentAlignment = Alignment.Center) {
                        SamsungSquircleIcon("phone", 48.dp)
                    }
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).clickable {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }, contentAlignment = Alignment.Center) {
                        SamsungSquircleIcon("messages", 48.dp)
                    }
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).clickable {
                        openTask(SamsungAppId.INTERNET)
                    }, contentAlignment = Alignment.Center) {
                        SamsungSquircleIcon("internet", 48.dp)
                    }
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).clickable {
                        openTask(SamsungAppId.GAMING_HUB)
                    }, contentAlignment = Alignment.Center) {
                        SamsungSquircleIcon("gaminghub", 48.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(44.dp))
        }

        // Right-Edge Samsung Edge Panel Handle
        if (samPrefs.edgePanelEnabled && !edgePanelOpen && !quickPanelOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp)
                    .width(24.dp)
                    .height(92.dp)
                    .zIndex(62f)
                    .clickable { edgePanelOpen = true }
                    .testTag("samsung_edge_handle"),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent.copy(alpha = 0.78f))
                )
            }
        }

        // Keep-Alive Open Samsung App Windows
        openTasks.forEach { task ->
            key(task.id) {
                val isVisible = visibleTaskId == task.id && !switcherOpen && !quickPanelOpen && !edgePanelOpen
                val mod = if (isVisible) {
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(bottom = 44.dp)
                        .zIndex(25f)
                } else {
                    Modifier.size(0.dp).alpha(0f)
                }
                Box(modifier = mod) {
                    val chromeBg = if (samPrefs.isDark) Color(0xFF0A0C12) else Color(0xFFF3F4F8)
                    val chromeFg = if (samPrefs.isDark) Color.White else Color.Black
                    Surface(modifier = Modifier.fillMaxSize(), color = chromeBg) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (samPrefs.isDark) Color(0xFF141824) else Color(0xFFE5E7EB))
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SamsungSquircleIcon(task.id.iconId, size = 22.dp)
                                    Text(task.id.label, color = chromeFg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { goHome() }) {
                                        Text("Home", fontSize = 11.sp, color = accent)
                                    }
                                    IconButton(onClick = { closeTask(task.id) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close app", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                                when (task.id) {
                                    SamsungAppId.INTERNET, SamsungAppId.GALAXY_STORE, SamsungAppId.YOUTUBE -> InAppWebBrowser(
                                        initialUrl = task.url,
                                        isDark = samPrefs.isDark,
                                        brandAccent = accent
                                    )
                                    SamsungAppId.SETTINGS -> SamsungOneUiSettingsApp(
                                        samPrefs = samPrefs,
                                        initialPage = task.settingsPage,
                                        volumeFraction = volumeFraction,
                                        brightnessFraction = brightnessFraction,
                                        batteryPct = batteryPct,
                                        gamesCount = allGames.size,
                                        onUpdatePrefs = ::updateSamPrefs,
                                        onVolumeChange = {
                                            volumeFraction = it
                                            audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                                        },
                                        onBrightnessChange = ::applyBrightness,
                                        onOpenGames = { openTask(SamsungAppId.GAMING_HUB) }
                                    )
                                    SamsungAppId.NOTES -> IPhoneNotesApp(samPrefs.isDark)
                                    SamsungAppId.CALCULATOR -> IPhoneCalculatorApp()
                                    SamsungAppId.CLOCK -> IPhoneClockApp(samPrefs.isDark)
                                    SamsungAppId.MY_FILES -> IPhoneFilesApp(allGames, samPrefs.isDark, 14.2f) {
                                        openTask(SamsungAppId.GAMING_HUB)
                                    }
                                    SamsungAppId.GAMING_HUB -> LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxSize().padding(12.dp)
                                    ) {
                                        items(allGames, key = { "samgh_${it.id}" }) { game ->
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (samPrefs.isDark) Color(0xFF171A24) else Color.White,
                                                modifier = Modifier.clickable { goHome(); onOpenGameDetails(game) }
                                            ) {
                                                Column {
                                                    PlayVerseArtworkImage(game.drawableRes, game.title, Modifier.fillMaxWidth().height(92.dp), imageUrl = game.steamCoverUrl)
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Text(game.title, color = chromeFg, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(game.platformEnum.label, color = accent, fontSize = 10.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    SamsungAppId.SPEED_TEST -> Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        when (networkTestState) {
                                            is NetworkTestState.Running -> {
                                                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = accent)
                                                Text(networkTestState.phase, color = chromeFg)
                                            }
                                            is NetworkTestState.Completed -> {
                                                val m = networkTestState.metrics
                                                Text("Ping: ${m.pingMs} ms • Jitter: ${m.jitterMs} ms", color = Color(0xFF22C55E), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                Text("Download: ${"%.1f".format(m.downloadMbps)} Mbps", color = chromeFg, fontSize = 14.sp)
                                                Text(m.verdict, color = Color.Gray, fontSize = 12.sp)
                                            }
                                            is NetworkTestState.Failed -> Text(networkTestState.reason, color = Color(0xFFFF453A))
                                            NetworkTestState.Idle -> Text("Tap below to run Galaxy 5G network speed test.", color = Color.Gray)
                                        }
                                        Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)) {
                                            Text("Run Speed Test", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // One UI Quick Panel (Pull-Down Control Menu)
        AnimatedVisibility(
            visible = quickPanelOpen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(80f)
        ) {
            SamsungQuickPanelOverlay(
                samPrefs = samPrefs,
                currentTime = currentTime,
                currentDate = currentDate,
                batteryPct = batteryPct,
                brightnessFraction = brightnessFraction,
                volumeFraction = volumeFraction,
                flashlightOn = flashlightOn,
                onUpdatePrefs = ::updateSamPrefs,
                onBrightnessChange = ::applyBrightness,
                onVolumeChange = { vol ->
                    volumeFraction = vol
                    audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (vol * maxVol).toInt(), 0)
                },
                onToggleFlashlight = ::toggleFlashlight,
                onOpenSettings = { openTask(SamsungAppId.SETTINGS) },
                onOpenDeviceCare = { openTask(SamsungAppId.SETTINGS, settingsPage = SamsungSettingsPage.DEVICE_CARE) },
                onOpenGames = { openTask(SamsungAppId.GAMING_HUB) },
                onSwitchToIphoneRom = { quickPanelOpen = false; onSwitchToIphoneRom() },
                onExitRom = { quickPanelOpen = false; onExit() },
                onDismiss = { quickPanelOpen = false }
            )
        }

        // Edge Panel Overlay
        Box(modifier = Modifier.fillMaxSize().zIndex(75f)) {
            SamsungEdgePanelOverlay(
                visible = edgePanelOpen,
                games = allGames,
                accentColor = accent,
                onOpenBrowser = { openTask(SamsungAppId.INTERNET) },
                onOpenSettings = { openTask(SamsungAppId.SETTINGS) },
                onOpenDeviceCare = { openTask(SamsungAppId.SETTINGS, settingsPage = SamsungSettingsPage.DEVICE_CARE) },
                onOpenGame = { game -> edgePanelOpen = false; onOpenGameDetails(game) },
                onDismiss = { edgePanelOpen = false }
            )
        }

        // Recents Switcher
        AnimatedVisibility(
            visible = switcherOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(65f)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF06080E).copy(alpha = 0.94f)) {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent Apps (${openTasks.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (openTasks.isNotEmpty()) {
                            TextButton(onClick = { openTasks.clear(); visibleTaskId = null; switcherOpen = false }) {
                                Text("Close All", color = accent)
                            }
                        }
                    }
                    if (openTasks.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No recent apps.\nOpen Samsung Internet, Settings, or Gaming Hub!", color = Color.LightGray, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(openTasks, key = { "samrec_${it.id.name}" }) { task ->
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFF171A24),
                                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .width(208.dp)
                                        .height(330.dp)
                                        .clickable { switcherOpen = false; visibleTaskId = task.id }
                                ) {
                                    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                SamsungSquircleIcon(task.id.iconId, size = 28.dp)
                                                Text(task.id.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                            IconButton(onClick = { closeTask(task.id) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFFF453A))
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                            SamsungSquircleIcon(task.id.iconId, size = 72.dp)
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text("Tap to resume", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(44.dp))
                }
            }
        }

        // Samsung 3-Button Navigation Bar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(Color.Black.copy(alpha = 0.52f))
                .height(44.dp)
                .zIndex(70f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                quickPanelOpen = false
                edgePanelOpen = false
                switcherOpen = !switcherOpen
            }, modifier = Modifier.testTag("samsung_nav_recents")) {
                Icon(Icons.Rounded.Menu, contentDescription = "Recents", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { goHome() }, modifier = Modifier.testTag("samsung_nav_home")) {
                Icon(Icons.Rounded.RadioButtonUnchecked, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = {
                when {
                    quickPanelOpen -> quickPanelOpen = false
                    edgePanelOpen -> edgePanelOpen = false
                    switcherOpen -> switcherOpen = false
                    visibleTaskId != null -> goHome()
                    else -> onExit()
                }
            }, modifier = Modifier.testTag("samsung_nav_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        // Top Pull-Down Strip for Quick Panel
        if (!quickPanelOpen && !lockScreenVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(44.dp)
                    .zIndex(68f)
                    .pointerInput(Unit) {
                        var drag = 0f
                        detectVerticalDragGestures(
                            onDragStart = { drag = 0f },
                            onDragEnd = { if (drag > 24f) quickPanelOpen = true },
                            onVerticalDrag = { _, dy -> drag += dy }
                        )
                    }
            )
        }

        if (samPrefs.eyeComfortShield) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFF9800).copy(alpha = 0.14f)).zIndex(94f))
        }

        // Draggable Samsung Assistant Menu (AssistiveTouch)
        AssistiveTouchOverlay(
            enabled = samPrefs.assistiveMenuEnabled && !lockScreenVisible,
            title = "Assistant Menu • ${samPrefs.model.shortLabel}",
            accentColor = accent,
            switchRomLabel = "iPhone ROM",
            onHome = { goHome() },
            onControlMenu = { quickPanelOpen = true },
            onSwitcher = {
                quickPanelOpen = false
                edgePanelOpen = false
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
            onSwitchRom = onSwitchToIphoneRom,
            onExitRom = onExit,
            modifier = Modifier.zIndex(92f)
        )

        if (screenshotFlash) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)).zIndex(99f))
        }
        if (screenshotToast) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF171A24).copy(alpha = 0.95f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 48.dp)
                    .zIndex(99f)
            ) {
                Text(
                    text = "Screenshot saved (${samPrefs.model.shortLabel} ROM)",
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
                deviceTitle = samPrefs.model.displayName,
                osBadge = samPrefs.model.oneUiVersion,
                timeText = currentTime,
                dateText = currentDate,
                isSamsung = true,
                accentColor = accent,
                onUnlock = { lockScreenVisible = false }
            )
        }
    }
}

private tailrec fun Context.findSamActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findSamActivity()
    else -> null
}

private fun formatSamClock(use24h: Boolean): String {
    val pattern = if (use24h) "HH:mm" else "h:mm"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

private fun formatSamDate(): String = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
