package com.example.ui.cloudos

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.IPhoneSquircleIcon
import com.example.ui.screens.IPhoneTitaniumWallpaper
import com.example.ui.screens.IPhoneWallpaper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class CloudOsFolder(
    val id: String,
    val title: String,
    val apps: List<CloudOsAppId>
)

@Composable
internal fun CloudOsWallpaperBackground(prefs: CloudOsSessionPrefs) {
    val customBitmap = remember(prefs.customWallpaperPath) {
        prefs.customWallpaperPath?.let { p ->
            val f = File(p)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
        }
    }
    if (customBitmap != null) {
        Image(
            bitmap = customBitmap.asImageBitmap(),
            contentDescription = "Custom Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        val mapped = when (prefs.wallpaper) {
            CloudOsWallpaper.TITANIUM_BLUE -> IPhoneWallpaper.COSMIC_BLUE
            CloudOsWallpaper.DESERT_GOLD -> IPhoneWallpaper.DESERT_TITANIUM
            CloudOsWallpaper.AURORA_GLASS -> IPhoneWallpaper.NATURAL_TITANIUM
            CloudOsWallpaper.OBSIDIAN_PRO -> IPhoneWallpaper.MIDNIGHT_OBSIDIAN
        }
        IPhoneTitaniumWallpaper(wallpaper = mapped, modifier = Modifier.fillMaxSize())
    }
}

@Composable
internal fun CloudOsAppIconGlyph(app: CloudOsAppId, size: Dp = 54.dp) {
    when (app) {
        CloudOsAppId.PHONE -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Brush.verticalGradient(listOf(Color(0xFF63E675), Color(0xFF28CD41)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Call, contentDescription = app.label, tint = Color.White, modifier = Modifier.size(size * 0.56f))
            }
        }
        CloudOsAppId.MESSAGES -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Brush.verticalGradient(listOf(Color(0xFF5AE874), Color(0xFF34C759)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = app.label, tint = Color.White, modifier = Modifier.size(size * 0.54f))
            }
        }
        CloudOsAppId.ALL_APPS -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = Color.White, modifier = Modifier.size(size * 0.58f))
            }
        }
        CloudOsAppId.REAL_SETTINGS -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Brush.verticalGradient(listOf(Color(0xFF9CA3AF), Color(0xFF4B5563)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = app.label, tint = Color.White, modifier = Modifier.size(size * 0.58f))
            }
        }
        CloudOsAppId.PLAY_STORE -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Shop, contentDescription = app.label, tint = Color(0xFF01875F), modifier = Modifier.size(size * 0.58f))
            }
        }
        CloudOsAppId.CALENDAR -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = app.label, tint = Color(0xFFFF3B30), modifier = Modifier.size(size * 0.60f))
            }
        }
        CloudOsAppId.MUSIC -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, RoundedCornerShape(size * 0.24f), clip = false)
                    .clip(RoundedCornerShape(size * 0.24f))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFB5C74), Color(0xFFFA233B)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = app.label, tint = Color.White, modifier = Modifier.size(size * 0.60f))
            }
        }
        else -> IPhoneSquircleIcon(iconId = app.iconId, size = size)
    }
}

@Composable
internal fun CloudOsAppTile(
    app: CloudOsAppId,
    iconScale: Float,
    boldText: Boolean,
    showLabel: Boolean = true,
    onClick: () -> Unit
) {
    val iconDp = (54f * iconScale).dp
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("cloudos_app_${app.iconId}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        CloudOsAppIconGlyph(app = app, size = iconDp)
        if (showLabel) {
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = if (boldText) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun CloudOsFolderTile(
    folder: CloudOsFolder,
    iconScale: Float,
    boldText: Boolean,
    onClick: () -> Unit
) {
    val boxSize = (54f * iconScale).dp
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("cloudos_folder_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(RoundedCornerShape(boxSize * 0.24f))
                .background(Color.White.copy(alpha = 0.22f))
                .padding(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val rows = folder.apps.take(4).chunked(2)
                rows.forEach { rowApps ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowApps.forEach { a ->
                            CloudOsAppIconGlyph(app = a, size = (boxSize - 16.dp) / 2f)
                        }
                    }
                }
            }
        }
        Text(
            text = folder.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = if (boldText) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CloudOsDynamicIsland(
    expanded: Boolean,
    activeApp: CloudOsAppId?,
    hw: RealAndroidHardwareInfo,
    prefs: CloudOsSessionPrefs,
    onToggle: () -> Unit,
    onOpenSessions: () -> Unit,
    onOpenStream: () -> Unit
) {
    if (!prefs.dynamicIslandEnabled) return
    Surface(
        shape = RoundedCornerShape(if (expanded) 24.dp else 999.dp),
        color = Color(0xFF0A0A0C),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .clickable(onClick = onToggle)
            .testTag("cloudos_dynamic_island")
    ) {
        if (!expanded) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (prefs.remoteContainerState == "running") Color(0xFF30D158) else Color(0xFF0A84FF))
                )
                Text(
                    text = activeApp?.label ?: prefs.deviceLabel,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text("${hw.batteryPct}%", color = Color(0xFF30D158), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Column(
                modifier = Modifier.width(310.dp).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(prefs.deviceLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Session: ${prefs.sessionId}", color = Color(0xFF0A84FF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    "${hw.networkSummary} • ${hw.batteryPct}% • Container: ${prefs.remoteContainerState}",
                    color = Color(0xFFAEAEB2),
                    fontSize = 11.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenSessions,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Sessions", color = Color.White, fontSize = 11.sp) }
                    if (prefs.activeCloudStreamUrl.isNotBlank()) {
                        Button(
                            onClick = onOpenStream,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158)),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Stream VM", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CloudOsLockScreenOverlay(
    prefs: CloudOsSessionPrefs,
    hw: RealAndroidHardwareInfo,
    torchOn: Boolean,
    onToggleTorch: () -> Unit,
    onOpenCamera: () -> Unit,
    onUnlock: () -> Unit
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    val timeFormat = if (prefs.use24HourClock) "HH:mm" else "h:mm"
    val timeStr = SimpleDateFormat(timeFormat, Locale.getDefault()).format(now)
    val dateStr = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(dateStr, color = Color.White.copy(alpha = 0.88f), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(timeStr, color = Color.White, fontSize = 70.sp, fontWeight = FontWeight.Thin)
            Surface(shape = RoundedCornerShape(16.dp), color = Color.Black.copy(alpha = 0.45f)) {
                Text(
                    text = "${prefs.deviceLabel} • ${hw.networkSummary} • ${hw.batteryPct}%",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleTorch,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (torchOn) Color.White else Color.Black.copy(alpha = 0.48f))
            ) {
                Icon(
                    if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = "Flashlight",
                    tint = if (torchOn) Color.Black else Color.White
                )
            }

            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.24f)),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("cloudos_unlock_btn")
            ) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tap to Unlock", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            IconButton(
                onClick = onOpenCamera,
                modifier = Modifier.size(54.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.48f))
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Open Camera", tint = Color.White)
            }
        }
    }
}

@Composable
internal fun CloudOsControlCenterOverlay(
    prefs: CloudOsSessionPrefs,
    hw: RealAndroidHardwareInfo,
    torchOn: Boolean,
    onToggleTorch: () -> Unit,
    onRefreshHardware: () -> Unit,
    onUpdatePrefs: (CloudOsSessionPrefs) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenSessions: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var mediaVol by remember { mutableIntStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC)) }
    var brightness by remember {
        mutableFloatStateOf((activity?.window?.attributes?.screenBrightness ?: 0.75f).let { if (it < 0f) 0.75f else it })
    }
    val wifiActive = hw.networkSummary.contains("Wi-Fi", ignoreCase = true) ||
        hw.networkSummary.contains("Connected", ignoreCase = true)
    val btActive = hw.bluetoothSummary.equals("Enabled", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1C1C1E).copy(alpha = 0.96f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("cloudos_control_panel_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Quick Control Panel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "${prefs.romProfile.displayName} • ${hw.networkSummary} • ${hw.batteryPct}%",
                            color = if (wifiActive) Color(0xFF30D158) else Color(0xFFAEAEB2),
                            fontSize = 11.sp
                        )
                    }
                    Row {
                        IconButton(onClick = onRefreshHardware, modifier = Modifier.testTag("control_refresh_hw_btn")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Network & Hardware", tint = Color(0xFF0A84FF))
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("control_close_btn")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Control Panel", tint = Color.White)
                        }
                    }
                }

                // Live Internet / Wi-Fi Banner Pill (shows real connected state + opens Android floating panel)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (wifiActive) Color(0xFF0A84FF).copy(alpha = 0.22f) else Color(0xFF2C2C2E),
                    border = BorderStroke(1.dp, if (wifiActive) Color(0xFF0A84FF) else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                            } else Settings.ACTION_WIFI_SETTINGS
                            runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            onRefreshHardware()
                        }
                        .testTag("control_wifi_tile")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (wifiActive) Color(0xFF0A84FF) else Color(0xFF48484A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Wifi, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Internet / Wi-Fi", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(hw.networkSummary, color = if (wifiActive) Color(0xFF93C5FD) else Color(0xFFAEAEB2), fontSize = 11.sp)
                            }
                        }
                        Text("Manage", color = Color(0xFF0A84FF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ControlTile(
                        label = if (btActive) "BT On" else "Bluetooth",
                        icon = Icons.Rounded.Bluetooth,
                        active = btActive,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            onRefreshHardware()
                        }
                    )
                    ControlTile(
                        label = if (torchOn) "Torch On" else "Torch",
                        icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        active = torchOn,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleTorch
                    )
                    ControlTile(
                        label = if (prefs.isDark) "Dark" else "Light",
                        icon = Icons.Rounded.DarkMode,
                        active = prefs.isDark,
                        modifier = Modifier.weight(1f),
                        onClick = { onUpdatePrefs(prefs.copy(isDark = !prefs.isDark)) }
                    )
                    ControlTile(
                        label = "Play Store",
                        icon = Icons.Rounded.Shop,
                        active = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onOpenPlayStore()
                        }
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Display Brightness", color = Color.White, fontSize = 12.sp)
                    }
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            activity?.window?.let { win ->
                                val lp = win.attributes
                                lp.screenBrightness = it.coerceIn(0.05f, 1.0f)
                                win.attributes = lp
                            }
                        },
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF0A84FF))
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Media Volume ($mediaVol/$maxVol)", color = Color.White, fontSize = 12.sp)
                    }
                    Slider(
                        value = mediaVol.toFloat(),
                        valueRange = 0f..maxVol.toFloat(),
                        onValueChange = { next ->
                            val v = next.toInt().coerceIn(0, maxVol)
                            mediaVol = v
                            runCatching { audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0) }
                        },
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF30D158))
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onDismiss(); onOpenSessions() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Cloud VM", color = Color.White, fontSize = 12.sp) }
                    Button(
                        onClick = { onDismiss(); onOpenSettings() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Settings", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) Color(0xFF0A84FF) else Color(0xFF2C2C2E),
        modifier = modifier.heightIn(min = 64.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
internal fun CloudOsFolderModalOverlay(
    folder: CloudOsFolder,
    onSelectApp: (CloudOsAppId) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF242428).copy(alpha = 0.94f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier
                .width(300.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(folder.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.heightIn(max = 260.dp)
                ) {
                    items(folder.apps) { app ->
                        CloudOsAppTile(app = app, iconScale = 0.95f, boldText = false) {
                            onDismiss()
                            onSelectApp(app)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CloudOsAppSwitcherOverlay(
    recentApps: List<CloudOsAppId>,
    onSelectApp: (CloudOsAppId) -> Unit,
    onCloseApp: (CloudOsAppId) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Multitasking Switcher", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (recentApps.isEmpty()) {
                Text("No active apps in switcher yet.", color = Color(0xFFAEAEB2))
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(recentApps) { app ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF1C1C1E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.width(170.dp).height(240.dp).clickable {
                                onDismiss()
                                onSelectApp(app)
                            }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(app.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    IconButton(onClick = { onCloseApp(app) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close ${app.label}", tint = Color(0xFFFF453A))
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CloudOsAppIconGlyph(app = app, size = 66.dp)
                                }
                                Text("Tap to resume", color = Color(0xFF98989D), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Done", color = Color.White)
            }
        }
    }
}

@Composable
internal fun CloudOsNotificationCenterOverlay(
    prefs: CloudOsSessionPrefs,
    hw: RealAndroidHardwareInfo,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .padding(18.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1C1C1E),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notification Center", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Notifications", tint = Color.White)
                    }
                }
                Text("System • ${hw.networkSummary} • Battery ${hw.batteryPct}%", color = Color(0xFF30D158), fontSize = 12.sp)
                Text("Session Isolation • Active profile '${prefs.sessionId}'", color = Color(0xFF0A84FF), fontSize = 12.sp)
                Text(
                    "Android Notifications: ${if (hw.notificationsEnabled) "Enabled" else "Blocked in Android Settings"}",
                    color = Color(0xFFAEAEB2),
                    fontSize = 12.sp
                )
                Button(
                    onClick = { onDismiss(); onOpenSettings() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Manage in Settings", color = Color.White) }
            }
        }
    }
}

@Composable
internal fun CloudOsSessionManagerDialog(
    sessions: List<CloudOsSessionInfo>,
    activePrefs: CloudOsSessionPrefs,
    onSwitchSession: (String) -> Unit,
    onCreateSession: (String) -> Unit,
    onUpdatePrefs: (CloudOsSessionPrefs) -> Unit,
    onOpenCloudStream: (url: String, title: String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var newName by remember { mutableStateOf("") }
    var actionStatus by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cloud OS Sessions & Redroid VM", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Each session isolates its own files, media, calendar, and preferences.", fontSize = 12.sp)
                sessions.forEach { s ->
                    val selected = s.sessionId == activePrefs.sessionId
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onSwitchSession(s.sessionId) }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.displayName, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                            if (selected) Text("ACTIVE", color = Color(0xFF0A84FF), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("New session name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateSession(trimmed)
                            newName = ""
                        }
                    }) { Icon(Icons.Rounded.Add, contentDescription = "Add Session") }
                }

                Text("Remote Redroid Container (${activePrefs.remoteContainerState})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            if (activePrefs.backendUrl.isBlank()) {
                                actionStatus = "Set Orchestrator URL in Settings -> Software Update first."
                            } else {
                                scope.launch {
                                    actionStatus = "Starting Redroid container..."
                                    val r = CloudOsBackendClient.createOrStartSession(
                                        activePrefs.backendUrl, activePrefs.backendToken, activePrefs.sessionId, activePrefs.sessionId
                                    )
                                    r.onSuccess { (st, url) ->
                                        onUpdatePrefs(activePrefs.copy(remoteContainerState = st, activeCloudStreamUrl = url.orEmpty()))
                                        actionStatus = "Container $st"
                                    }.onFailure { actionStatus = "Start failed: ${it.message}" }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Start", fontSize = 11.sp) }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val r = CloudOsBackendClient.controlSession(
                                    activePrefs.backendUrl, activePrefs.backendToken, activePrefs.sessionId, activePrefs.sessionId, "stop"
                                )
                                actionStatus = r.fold({ onUpdatePrefs(activePrefs.copy(remoteContainerState = "stopped")); it }, { it.message })
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Stop", fontSize = 11.sp) }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val r = CloudOsBackendClient.controlSession(
                                    activePrefs.backendUrl, activePrefs.backendToken, activePrefs.sessionId, activePrefs.sessionId, "restart"
                                )
                                actionStatus = r.fold({ it }, { it.message })
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Restart", fontSize = 11.sp) }
                }
                if (activePrefs.activeCloudStreamUrl.isNotBlank()) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenCloudStream(activePrefs.activeCloudStreamUrl, activePrefs.deviceLabel)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Open Cloud OS Stream", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
                actionStatus?.let { Text(it, fontSize = 11.sp, color = Color(0xFF0A84FF)) }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Close") } }
    )
}

internal fun toggleDeviceTorch(context: Context, enable: Boolean): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val camId = cm.cameraIdList.firstOrNull { id ->
            cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return false
        cm.setTorchMode(camId, enable)
        true
    }.getOrDefault(false)
}
