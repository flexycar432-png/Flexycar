package com.example.ui.cloudos

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.TimeZone

internal enum class CloudOsSettingsPage(
    val title: String,
    val icon: ImageVector,
    val badgeColor: Color
) {
    GENERAL("General", Icons.Rounded.Settings, Color(0xFF8E8E93)),
    ABOUT("About Device", Icons.Rounded.Info, Color(0xFF0A84FF)),
    WIFI("Wi-Fi", Icons.Rounded.Wifi, Color(0xFF0A84FF)),
    BLUETOOTH("Bluetooth", Icons.Rounded.Bluetooth, Color(0xFF007AFF)),
    DISPLAY("Display & Brightness", Icons.Rounded.Brightness6, Color(0xFF5E5CE6)),
    WALLPAPER("Wallpaper", Icons.Rounded.Wallpaper, Color(0xFF32ADE6)),
    NOTIFICATIONS("Notifications", Icons.Rounded.Notifications, Color(0xFFFF453A)),
    PRIVACY("Privacy & Security", Icons.Rounded.Lock, Color(0xFF0A84FF)),
    ACCESSIBILITY("Accessibility", Icons.Rounded.AccessibilityNew, Color(0xFF0A84FF)),
    BATTERY("Battery", Icons.Rounded.BatteryFull, Color(0xFF30D158)),
    STORAGE("Storage", Icons.Rounded.Storage, Color(0xFF636366)),
    LANGUAGE("Language & Region", Icons.Rounded.Language, Color(0xFF5856D6)),
    DATE_TIME("Date & Time", Icons.Rounded.Schedule, Color(0xFFFF9F0A)),
    SOUNDS("Sounds & Haptics", Icons.Rounded.VolumeUp, Color(0xFFFF2D55)),
    SOFTWARE_UPDATE("Software Update", Icons.Rounded.SystemUpdate, Color(0xFF30D158))
}

@Composable
internal fun CloudOsSettingsApp(
    prefs: CloudOsSessionPrefs,
    sessionRootDir: File,
    onUpdatePrefs: (CloudOsSessionPrefs) -> Unit,
    onClearSessionMedia: () -> Unit,
    onOpenSessionsDialog: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activePage by remember { mutableStateOf<CloudOsSettingsPage?>(null) }
    var probeTick by remember { mutableIntStateOf(0) }
    val hw = remember(context, probeTick) { CloudOsSystemProbe.read(context) }

    val bg = if (prefs.isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (prefs.isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (prefs.isDark) Color.White else Color.Black
    val sub = if (prefs.isDark) Color(0xFF98989D) else Color(0xFF6C6C70)
    val divider = if (prefs.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)

    var searchQuery by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val activity = context as? Activity
    var windowBrightness by remember {
        mutableFloatStateOf(
            (activity?.window?.attributes?.screenBrightness ?: 0.72f).let {
                if (it < 0f) 0.72f else it
            }
        )
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val dest = File(sessionRootDir, "custom_wallpaper.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { out -> input.copyTo(out) }
                }
                onUpdatePrefs(prefs.copy(customWallpaperPath = dest.absolutePath))
                statusBanner = "Custom wallpaper applied to ${prefs.sessionId}"
            }
        }
    }

    fun launchAndroidSettings(action: String, fallback: String = Settings.ACTION_SETTINGS) {
        val primary = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val ok = runCatching { context.startActivity(primary) }.isSuccess
        if (!ok) {
            runCatching {
                context.startActivity(Intent(fallback).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("cloud_os_settings_root")
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activePage != null) {
                IconButton(
                    onClick = { activePage = null },
                    modifier = Modifier.testTag("settings_back_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = Color(0xFF0A84FF)
                    )
                }
            }
            Text(
                text = activePage?.title ?: "Settings",
                color = fg,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { probeTick += 1 },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Refresh", fontSize = 11.sp, color = Color(0xFF0A84FF))
            }
        }

        statusBanner?.let { banner ->
            Text(
                text = banner,
                color = Color(0xFF30D158),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        val page = activePage
        if (page == null) {
            val filtered = remember(searchQuery) {
                val q = searchQuery.trim()
                if (q.isEmpty()) CloudOsSettingsPage.entries
                else CloudOsSettingsPage.entries.filter { it.title.contains(q, ignoreCase = true) }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Settings") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = card,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenSessionsDialog)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A84FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    prefs.sessionId.take(2).uppercase(Locale.US),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prefs.deviceLabel, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "Session: ${prefs.sessionId} • Android ${hw.androidVersion} (AOSP)",
                                    color = sub,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            filtered.forEachIndexed { idx, item ->
                                val summary = when (item) {
                                    CloudOsSettingsPage.WIFI -> hw.networkSummary
                                    CloudOsSettingsPage.BLUETOOTH -> hw.bluetoothSummary
                                    CloudOsSettingsPage.BATTERY -> "${hw.batteryPct}%${if (hw.isCharging) " • Charging" else ""}"
                                    CloudOsSettingsPage.STORAGE -> "${"%.1f".format(hw.availStorageGb)} GB free"
                                    CloudOsSettingsPage.DISPLAY -> if (prefs.isDark) "Dark" else "Light"
                                    CloudOsSettingsPage.WALLPAPER -> prefs.wallpaper.label
                                    CloudOsSettingsPage.NOTIFICATIONS -> if (hw.notificationsEnabled) "Allowed" else "Blocked"
                                    CloudOsSettingsPage.SOFTWARE_UPDATE -> prefs.remoteContainerState
                                    else -> ""
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .clickable { activePage = item }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("settings_row_${item.name.lowercase(Locale.US)}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(item.badgeColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Text(item.title, color = fg, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    if (summary.isNotBlank()) {
                                        Text(summary, color = sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
                                }
                                if (idx < filtered.lastIndex) {
                                    HorizontalDivider(color = divider, modifier = Modifier.padding(start = 56.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (page) {
                    CloudOsSettingsPage.GENERAL -> {
                        item {
                            var labelDraft by remember(prefs.deviceLabel) { mutableStateOf(prefs.deviceLabel) }
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Cloud Device Label", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    OutlinedTextField(
                                        value = labelDraft,
                                        onValueChange = { labelDraft = it },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onUpdatePrefs(prefs.copy(deviceLabel = labelDraft.ifBlank { "iPhone 16 Cloud OS" }))
                                            statusBanner = "Device name updated"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text("Save Name", color = Color.White) }
                                }
                            }
                        }
                        item {
                            SettingsToggleCard(
                                title = "Dynamic Island Overlay",
                                subtitle = "Shows active recording & cloud session state",
                                checked = prefs.dynamicIslandEnabled,
                                cardColor = card,
                                fg = fg,
                                sub = sub,
                                onCheckedChange = { onUpdatePrefs(prefs.copy(dynamicIslandEnabled = it)) }
                            )
                        }
                        item {
                            SystemIntentButton(
                                label = "Open Android System Settings",
                                onClick = { launchAndroidSettings(Settings.ACTION_SETTINGS) }
                            )
                        }
                    }

                    CloudOsSettingsPage.ABOUT -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card,
                                fg = fg,
                                sub = sub,
                                divider = divider,
                                rows = listOf(
                                    "OS Shell" to "iPhone 16 Cloud OS (Android AOSP)",
                                    "Android Version" to "Android ${hw.androidVersion} (API ${hw.sdkInt})",
                                    "Device Model" to "${hw.manufacturer} ${hw.model}",
                                    "CPU Architecture" to hw.abi,
                                    "RAM" to "${"%.2f".format(hw.availRamGb)} GB free / ${"%.2f".format(hw.totalRamGb)} GB total",
                                    "Storage" to "${"%.1f".format(hw.availStorageGb)} GB free / ${"%.1f".format(hw.totalStorageGb)} GB total",
                                    "Active Session ID" to prefs.sessionId,
                                    "Play Verse Build" to hw.appVersionName
                                )
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = card,
                                border = BorderStroke(1.dp, Color(0xFF0A84FF).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Architecture Disclosure: Built on Android Open Source Project (AOSP) + Redroid. Does not claim to run proprietary Apple iOS or .ipa binaries.",
                                    color = sub,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        item {
                            SystemIntentButton("Open Android About Phone") {
                                launchAndroidSettings(Settings.ACTION_DEVICE_INFO_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.WIFI -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf("Live Connectivity" to hw.networkSummary)
                            )
                        }
                        item {
                            SystemIntentButton("Open System Wi-Fi Panel") {
                                val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                                } else {
                                    Settings.ACTION_WIFI_SETTINGS
                                }
                                launchAndroidSettings(action, Settings.ACTION_WIFI_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.BLUETOOTH -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf("Adapter State" to hw.bluetoothSummary)
                            )
                        }
                        item {
                            SystemIntentButton("Open Android Bluetooth Settings") {
                                launchAndroidSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.DISPLAY -> {
                        item {
                            SettingsToggleCard(
                                title = "Dark Appearance",
                                subtitle = "Applies immediately across Cloud OS apps",
                                checked = prefs.isDark,
                                cardColor = card, fg = fg, sub = sub,
                                onCheckedChange = { onUpdatePrefs(prefs.copy(isDark = it)) }
                            )
                        }
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Window Brightness (${(windowBrightness * 100).toInt()}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Slider(
                                        value = windowBrightness,
                                        onValueChange = { value ->
                                            windowBrightness = value
                                            activity?.window?.let { win ->
                                                val lp = win.attributes
                                                lp.screenBrightness = value.coerceIn(0.05f, 1.0f)
                                                win.attributes = lp
                                            }
                                        },
                                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF0A84FF))
                                    )
                                }
                            }
                        }
                        item {
                            SystemIntentButton("Open System Display Settings") {
                                launchAndroidSettings(Settings.ACTION_DISPLAY_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.WALLPAPER -> {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Select Cloud OS Wallpaper", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    CloudOsWallpaper.entries.forEach { wp ->
                                        val selected = prefs.customWallpaperPath == null && prefs.wallpaper == wp
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) Color(0xFF0A84FF).copy(alpha = 0.22f) else Color.Transparent)
                                                .clickable {
                                                    onUpdatePrefs(prefs.copy(wallpaper = wp, customWallpaperPath = null))
                                                    statusBanner = "Wallpaper set to ${wp.label}"
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(wp.label, color = fg, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                            if (selected) Text("Active", color = Color(0xFF0A84FF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Pick Custom Wallpaper Photo", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }

                    CloudOsSettingsPage.NOTIFICATIONS -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf("App Notifications" to if (hw.notificationsEnabled) "Enabled by Android" else "Blocked in Android Settings")
                            )
                        }
                        item {
                            SystemIntentButton("Open App Notification Settings") {
                                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                } else {
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                }
                                runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            }
                        }
                    }

                    CloudOsSettingsPage.PRIVACY -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf(
                                    "Session Isolation" to "Active (${sessionRootDir.name})",
                                    "Media Access" to "Zero-permission Android Photo Picker",
                                    "Security Rules" to "HTTPS + Bearer Token Backend Auth"
                                )
                            )
                        }
                        item {
                            SystemIntentButton("Manage App Permissions in Android") {
                                val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                runCatching { context.startActivity(i) }
                            }
                        }
                    }

                    CloudOsSettingsPage.ACCESSIBILITY -> {
                        item {
                            SettingsToggleCard(
                                title = "AssistiveTouch Menu",
                                subtitle = "Floating draggable quick menu overlay",
                                checked = prefs.assistiveTouchEnabled,
                                cardColor = card, fg = fg, sub = sub,
                                onCheckedChange = { onUpdatePrefs(prefs.copy(assistiveTouchEnabled = it)) }
                            )
                        }
                        item {
                            SettingsToggleCard(
                                title = "Bold Label Text",
                                subtitle = "Increases contrast of icon & shell labels",
                                checked = prefs.boldText,
                                cardColor = card, fg = fg, sub = sub,
                                onCheckedChange = { onUpdatePrefs(prefs.copy(boldText = it)) }
                            )
                        }
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Icon Display Scale (${"%.0f".format(prefs.iconScale * 100)}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Slider(
                                        value = prefs.iconScale,
                                        valueRange = 0.85f..1.15f,
                                        onValueChange = { onUpdatePrefs(prefs.copy(iconScale = it)) }
                                    )
                                }
                            }
                        }
                        item {
                            SystemIntentButton("Open Android Accessibility Settings") {
                                launchAndroidSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.BATTERY -> {
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf(
                                    "Battery Level" to "${hw.batteryPct}%",
                                    "Power State" to if (hw.isCharging) "Charging / AC" else "On Battery",
                                    "Temperature" to "${"%.1f".format(hw.batteryTempC)} °C",
                                    "Voltage" to "${hw.batteryVoltageMv} mV"
                                )
                            )
                        }
                        item {
                            SystemIntentButton("Open Battery Usage Settings") {
                                launchAndroidSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS, Settings.ACTION_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.STORAGE -> {
                        item {
                            val sessionKb = remember(sessionRootDir, probeTick) {
                                sessionRootDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } / 1024L
                            }
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf(
                                    "Device Storage Free" to "${"%.1f".format(hw.availStorageGb)} GB / ${"%.1f".format(hw.totalStorageGb)} GB",
                                    "Session Storage Used" to "$sessionKb KB (${sessionRootDir.name})"
                                )
                            )
                        }
                        item {
                            Button(
                                onClick = {
                                    onClearSessionMedia()
                                    probeTick += 1
                                    statusBanner = "Cleared files in ${prefs.sessionId}"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF453A)),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text("Clear Current Session Files", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                        item {
                            SystemIntentButton("Open Android Internal Storage") {
                                launchAndroidSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.LANGUAGE -> {
                        item {
                            val loc = Locale.getDefault()
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf(
                                    "Active Language" to loc.displayLanguage,
                                    "Region" to loc.displayCountry.ifBlank { loc.country }
                                )
                            )
                        }
                        item {
                            SystemIntentButton("Open Android Language Settings") {
                                launchAndroidSettings(Settings.ACTION_LOCALE_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.DATE_TIME -> {
                        item {
                            SettingsToggleCard(
                                title = "24-Hour Time (Cloud OS Shell)",
                                subtitle = "Android system uses 24h: ${DateFormat.is24HourFormat(context)}",
                                checked = prefs.use24HourClock,
                                cardColor = card, fg = fg, sub = sub,
                                onCheckedChange = { onUpdatePrefs(prefs.copy(use24HourClock = it)) }
                            )
                        }
                        item {
                            SettingsInfoGroup(
                                cardColor = card, fg = fg, sub = sub, divider = divider,
                                rows = listOf("Time Zone" to TimeZone.getDefault().id)
                            )
                        }
                        item {
                            SystemIntentButton("Open Android Date & Time") {
                                launchAndroidSettings(Settings.ACTION_DATE_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.SOUNDS -> {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    RealVolumeSlider("Media Volume", AudioManager.STREAM_MUSIC, audioMgr, fg)
                                    RealVolumeSlider("Ring Volume", AudioManager.STREAM_RING, audioMgr, fg)
                                    RealVolumeSlider("Alarm Volume", AudioManager.STREAM_ALARM, audioMgr, fg)
                                    Button(
                                        onClick = {
                                            triggerHapticPulse(context)
                                            statusBanner = "Vibrator hardware pulse triggered"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2D55)),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Test Real Haptic Vibration", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                        item {
                            SystemIntentButton("Open Android Sound Settings") {
                                launchAndroidSettings(Settings.ACTION_SOUND_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.SOFTWARE_UPDATE -> {
                        item {
                            var urlDraft by remember(prefs.backendUrl) { mutableStateOf(prefs.backendUrl) }
                            var tokenDraft by remember(prefs.backendToken) { mutableStateOf(prefs.backendToken) }
                            var checkState by remember { mutableStateOf("Idle • Configure Redroid Backend Orchestrator URL") }
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Cloud OS / AOSP Redroid Backend", color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        "Connect your self-hosted backend/iphone16-cloud-os server (free Redroid + ws-scrcpy) to check container health and manage remote Android VMs.",
                                        color = sub, fontSize = 12.sp
                                    )
                                    OutlinedTextField(
                                        value = urlDraft,
                                        onValueChange = { urlDraft = it },
                                        label = { Text("Orchestrator URL (e.g. https://...)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = tokenDraft,
                                        onValueChange = { tokenDraft = it },
                                        label = { Text("Bearer Token") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            val updated = prefs.copy(backendUrl = urlDraft.trim(), backendToken = tokenDraft.trim())
                                            onUpdatePrefs(updated)
                                            scope.launch {
                                                checkState = "Checking Redroid backend..."
                                                val res = CloudOsBackendClient.checkHealth(updated.backendUrl, updated.backendToken)
                                                checkState = res.fold(
                                                    onSuccess = { it },
                                                    onFailure = { "Unavailable: ${it.message}" }
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Save & Check Cloud OS Health", color = Color.White, fontWeight = FontWeight.Bold) }
                                    Text(checkState, color = Color(0xFF30D158), fontSize = 12.sp)
                                }
                            }
                        }
                        item {
                            SystemIntentButton("Check Host Android System Update") {
                                launchAndroidSettings("android.settings.SYSTEM_UPDATE_SETTINGS", Settings.ACTION_DEVICE_INFO_SETTINGS)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RealVolumeSlider(
    title: String,
    stream: Int,
    audioManager: AudioManager,
    fg: Color
) {
    val max = remember(stream) { audioManager.getStreamMaxVolume(stream).coerceAtLeast(1) }
    var level by remember(stream) { mutableIntStateOf(audioManager.getStreamVolume(stream)) }
    Column {
        Text("$title ($level / $max)", color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = level.toFloat(),
            valueRange = 0f..max.toFloat(),
            onValueChange = { next ->
                val v = next.toInt().coerceIn(0, max)
                level = v
                runCatching { audioManager.setStreamVolume(stream, v, 0) }
            },
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFFF2D55))
        )
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    cardColor: Color,
    fg: Color,
    sub: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(shape = RoundedCornerShape(16.dp), color = cardColor, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = sub, fontSize = 11.sp)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsInfoGroup(
    cardColor: Color,
    fg: Color,
    sub: Color,
    divider: Color,
    rows: List<Pair<String, String>>
) {
    Surface(shape = RoundedCornerShape(16.dp), color = cardColor, modifier = Modifier.fillMaxWidth()) {
        Column {
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, color = fg, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(value, color = sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (idx < rows.lastIndex) HorizontalDivider(color = divider)
            }
        }
    }
}

@Composable
private fun SystemIntentButton(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    ) {
        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
