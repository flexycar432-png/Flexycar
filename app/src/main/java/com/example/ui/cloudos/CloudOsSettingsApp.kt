package com.example.ui.cloudos

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import java.io.File
import java.util.Locale

internal enum class CloudOsSettingsPage(
    val title: String,
    val icon: ImageVector,
    val badgeColor: Color
) {
    GENERAL("General", Icons.Rounded.Settings, Color(0xFF8E8E93)),
    ABOUT("About", Icons.Rounded.Info, Color(0xFF0A84FF)),
    WIFI("Wi-Fi", Icons.Rounded.Wifi, Color(0xFF0A84FF)),
    BLUETOOTH("Bluetooth", Icons.Rounded.Bluetooth, Color(0xFF007AFF)),
    CELLULAR("Cellular", Icons.Rounded.CellTower, Color(0xFF30D158)),
    HOTSPOT("Personal Hotspot", Icons.Rounded.WifiTethering, Color(0xFF30D158)),
    NOTIFICATIONS("Notifications", Icons.Rounded.Notifications, Color(0xFFFF453A)),
    SOUNDS("Sounds & Haptics", Icons.Rounded.VolumeUp, Color(0xFFFF2D55)),
    FOCUS("Focus", Icons.Rounded.DoNotDisturbOn, Color(0xFF5E5CE6)),
    SCREEN_TIME("Screen Time", Icons.Rounded.HourglassTop, Color(0xFF5E5CE6)),
    CONTROL_CENTER("Control Center", Icons.Rounded.Tune, Color(0xFF636366)),
    DISPLAY("Display & Brightness", Icons.Rounded.Brightness6, Color(0xFF0A84FF)),
    WALLPAPER("Wallpaper", Icons.Rounded.Wallpaper, Color(0xFF32ADE6)),
    BATTERY("Battery", Icons.Rounded.BatteryFull, Color(0xFF30D158)),
    ACCESSIBILITY("Accessibility", Icons.Rounded.AccessibilityNew, Color(0xFF0A84FF)),
    CAMERA("Camera", Icons.Rounded.CameraAlt, Color(0xFF8E8E93)),
    STORAGE("iPhone Storage", Icons.Rounded.Storage, Color(0xFFFF9F0A)),
    AIRDROP("AirDrop", Icons.Rounded.Share, Color(0xFF0A84FF)),
    LANGUAGE("Language & Region", Icons.Rounded.Language, Color(0xFF5856D6)),
    DATE_TIME("Date & Time", Icons.Rounded.Schedule, Color(0xFF8E8E93)),
    SOFTWARE_UPDATE("Software Update", Icons.Rounded.SystemUpdate, Color(0xFF30D158)),
    PRIVACY("Privacy & Security", Icons.Rounded.Lock, Color(0xFF0A84FF)),
    CLOUD_GAMING("Cloud Gaming", Icons.Rounded.SportsEsports, Color(0xFF30D158))
}

@Composable
internal fun CloudOsSettingsApp(
    prefs: CloudOsSessionPrefs,
    gamesCount: Int,
    sessionRootDir: File,
    onUpdatePrefs: (CloudOsSessionPrefs) -> Unit,
    onClearSessionMedia: () -> Unit,
    onOpenSessionsDialog: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenAppStore: () -> Unit,
    onOpenPlayStore: () -> Unit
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
    val divider = if (prefs.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)

    var searchQuery by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember(prefs.deviceLabel) { mutableStateOf(prefs.deviceLabel) }

    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val activity = context as? Activity
    var windowBrightness by remember {
        mutableFloatStateOf(
            (activity?.window?.attributes?.screenBrightness ?: 0.78f).let { if (it < 0f) 0.78f else it }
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
                statusBanner = "Custom wallpaper applied"
            }
        }
    }

    fun launchAndroidSettings(action: String, fallback: String = Settings.ACTION_SETTINGS) {
        val primary = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val ok = runCatching { context.startActivity(primary) }.isSuccess
        if (!ok) {
            runCatching { context.startActivity(Intent(fallback).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    fun parentOf(page: CloudOsSettingsPage): CloudOsSettingsPage? = when (page) {
        CloudOsSettingsPage.ABOUT,
        CloudOsSettingsPage.SOFTWARE_UPDATE,
        CloudOsSettingsPage.STORAGE,
        CloudOsSettingsPage.AIRDROP,
        CloudOsSettingsPage.LANGUAGE,
        CloudOsSettingsPage.DATE_TIME -> CloudOsSettingsPage.GENERAL
        else -> null
    }

    BackHandler(enabled = activePage != null) {
        activePage = activePage?.let(::parentOf)
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Device Name", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    placeholder = { Text(prefs.romProfile.displayName) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = renameDraft.trim().ifEmpty { prefs.romProfile.displayName }
                    onUpdatePrefs(prefs.copy(deviceLabel = v))
                    showRenameDialog = false
                    statusBanner = "Renamed to $v"
                }) { Text("Save", color = CloudIosBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("cloud_os_settings_root")
    ) {
        // Authentic iOS Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val current = activePage
            if (current != null) {
                val parentLabel = parentOf(current)?.title ?: "Settings"
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activePage = parentOf(current) }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBackIos,
                        contentDescription = "Back to $parentLabel",
                        tint = CloudIosBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(parentLabel, color = CloudIosBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Text(
                    text = current.title,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
            } else {
                Text(
                    text = "Settings",
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    modifier = Modifier.weight(1f).padding(start = 6.dp)
                )
            }
            IconButton(
                onClick = { probeTick += 1 },
                modifier = Modifier.testTag("settings_refresh_hw_btn")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Hardware", tint = CloudIosBlue)
            }
        }

        statusBanner?.let { banner ->
            Text(
                text = banner,
                color = CloudIosGreen,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        val page = activePage
        if (page == null) {
            val q = searchQuery.trim().lowercase(Locale.US)
            val show: (String) -> Boolean = { label -> q.isEmpty() || label.lowercase(Locale.US).contains(q) }
            val usedGb = 129.8
            val totalStr = prefs.romProfile.virtualStorage.replace(" NVMe", "")

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search", fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = sub) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = card,
                            unfocusedContainerColor = card,
                            focusedBorderColor = CloudIosBlue,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = fg,
                            unfocusedTextColor = fg
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("ios_settings_search")
                    )
                }

                if (q.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = card,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { activePage = CloudOsSettingsPage.ABOUT }
                                .testTag("ios_settings_profile_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF2C2C2E)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prefs.deviceLabel, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                                    Text(
                                        text = "${prefs.romProfile.osTag} • $totalStr",
                                        color = sub,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Apple Account, iCloud+, Media & Purchases",
                                        color = CloudIosBlue,
                                        fontSize = 11.sp
                                    )
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
                            }
                        }
                    }
                }

                // 1. Connectivity
                item {
                    CloudIosSectionCard(card) {
                        if (show("Airplane Mode")) {
                            CloudIosToggleRow("Airplane Mode", Icons.Rounded.AirplanemodeActive, CloudIosAmber, prefs.airplaneMode, fg) {
                                onUpdatePrefs(prefs.copy(airplaneMode = it))
                            }
                        }
                        if (show("Wi-Fi")) {
                            CloudIosNavRow("Wi-Fi", Icons.Rounded.Wifi, CloudIosBlue, if (prefs.airplaneMode) "Off" else hw.networkSummary, fg, sub, "settings_row_wifi") {
                                activePage = CloudOsSettingsPage.WIFI
                            }
                        }
                        if (show("Bluetooth")) {
                            CloudIosNavRow("Bluetooth", Icons.Rounded.Bluetooth, Color(0xFF007AFF), if (prefs.airplaneMode) "Off" else hw.bluetoothSummary, fg, sub, "settings_row_bluetooth") {
                                activePage = CloudOsSettingsPage.BLUETOOTH
                            }
                        }
                        if (show("Cellular")) {
                            CloudIosNavRow("Cellular", Icons.Rounded.CellTower, CloudIosGreen, if (prefs.airplaneMode) "No Service" else prefs.cellularMode, fg, sub, "settings_row_cellular") {
                                activePage = CloudOsSettingsPage.CELLULAR
                            }
                        }
                        if (show("Personal Hotspot")) {
                            CloudIosNavRow("Personal Hotspot", Icons.Rounded.WifiTethering, CloudIosGreen, if (prefs.hotspotEnabled) "On" else "Off", fg, sub, "settings_row_hotspot", showDivider = false) {
                                activePage = CloudOsSettingsPage.HOTSPOT
                            }
                        }
                    }
                }

                // 2. Notifications, Sounds & Haptics, Focus, Screen Time
                item {
                    CloudIosSectionCard(card) {
                        if (show("Notifications")) {
                            CloudIosNavRow("Notifications", Icons.Rounded.Notifications, CloudIosRed, if (hw.notificationsEnabled) "Allowed" else "Blocked", fg, sub, "settings_row_notifications") {
                                activePage = CloudOsSettingsPage.NOTIFICATIONS
                            }
                        }
                        if (show("Sounds & Haptics")) {
                            val vol = audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC)
                            val maxVol = audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                            CloudIosNavRow("Sounds & Haptics", Icons.Rounded.VolumeUp, Color(0xFFFF2D55), if (prefs.silentMode) "Silent" else "${(vol * 100) / maxVol}%", fg, sub, "settings_row_sounds") {
                                activePage = CloudOsSettingsPage.SOUNDS
                            }
                        }
                        if (show("Focus")) {
                            CloudIosNavRow("Focus", Icons.Rounded.DoNotDisturbOn, Color(0xFF5E5CE6), if (prefs.focusEnabled) prefs.focusMode else "Off", fg, sub, "settings_row_focus") {
                                activePage = CloudOsSettingsPage.FOCUS
                            }
                        }
                        if (show("Screen Time")) {
                            CloudIosNavRow("Screen Time", Icons.Rounded.HourglassTop, Color(0xFF5E5CE6), if (prefs.screenTimeEnabled) "On" else "Off", fg, sub, "settings_row_screen_time", showDivider = false) {
                                activePage = CloudOsSettingsPage.SCREEN_TIME
                            }
                        }
                    }
                }

                // 3. General, About, Storage, Control Center, Display, Wallpaper, Battery, Accessibility, Camera
                item {
                    CloudIosSectionCard(card) {
                        if (show("General")) {
                            CloudIosNavRow("General", Icons.Rounded.Settings, Color(0xFF8E8E93), "", fg, sub, "settings_row_general") {
                                activePage = CloudOsSettingsPage.GENERAL
                            }
                        }
                        if (show("About")) {
                            CloudIosNavRow("About", Icons.Rounded.Info, Color(0xFF64D2FF), "${prefs.romProfile.shortLabel} • ${prefs.romProfile.iosVersionShort}", fg, sub, "settings_row_about") {
                                activePage = CloudOsSettingsPage.ABOUT
                            }
                        }
                        if (show("iPhone Storage")) {
                            CloudIosNavRow("iPhone Storage", Icons.Rounded.Storage, CloudIosAmber, "${"%.0f".format(usedGb)} / $totalStr", fg, sub, "settings_row_storage") {
                                activePage = CloudOsSettingsPage.STORAGE
                            }
                        }
                        if (show("Control Center")) {
                            CloudIosNavRow("Control Center", Icons.Rounded.Tune, Color(0xFF636366), if (prefs.dynamicIslandEnabled) "Dynamic Island" else "Standard", fg, sub, "settings_row_control_center") {
                                activePage = CloudOsSettingsPage.CONTROL_CENTER
                            }
                        }
                        if (show("Display & Brightness")) {
                            CloudIosNavRow("Display & Brightness", Icons.Rounded.Brightness6, CloudIosBlue, if (prefs.isDark) "Dark" else "Light", fg, sub, "settings_row_display") {
                                activePage = CloudOsSettingsPage.DISPLAY
                            }
                        }
                        if (show("Wallpaper")) {
                            CloudIosNavRow("Wallpaper", Icons.Rounded.Wallpaper, Color(0xFF32ADE6), prefs.wallpaper.label, fg, sub, "settings_row_wallpaper") {
                                activePage = CloudOsSettingsPage.WALLPAPER
                            }
                        }
                        if (show("Battery")) {
                            CloudIosNavRow("Battery", Icons.Rounded.BatteryFull, CloudIosGreen, "${hw.batteryPct}%", fg, sub, "settings_row_battery") {
                                activePage = CloudOsSettingsPage.BATTERY
                            }
                        }
                        if (show("Accessibility")) {
                            CloudIosNavRow("Accessibility", Icons.Rounded.AccessibilityNew, CloudIosBlue, "${(prefs.iconScale * 100).toInt()}%", fg, sub, "settings_row_accessibility") {
                                activePage = CloudOsSettingsPage.ACCESSIBILITY
                            }
                        }
                        if (show("Camera")) {
                            CloudIosNavRow("Camera", Icons.Rounded.CameraAlt, Color(0xFF8E8E93), prefs.cameraFormat, fg, sub, "settings_row_camera", showDivider = false) {
                                activePage = CloudOsSettingsPage.CAMERA
                            }
                        }
                    }
                }

                // 4. App Store, Play Store, Cloud Gaming, Privacy, Reset
                item {
                    CloudIosSectionCard(card) {
                        if (show("Cloud Gaming")) {
                            CloudIosNavRow("Cloud Gaming", Icons.Rounded.SportsEsports, CloudIosGreen, "$gamesCount Games", fg, sub, "settings_row_cloud_gaming") {
                                activePage = CloudOsSettingsPage.CLOUD_GAMING
                            }
                        }
                        if (show("App Store")) {
                            CloudIosNavRow("App Store", Icons.Rounded.Storefront, CloudIosBlue, "Free Fire & Apps", fg, sub, "settings_row_app_store") {
                                onOpenAppStore()
                            }
                        }
                        if (show("Play Store")) {
                            CloudIosNavRow("Google Play Store", Icons.Rounded.Shop, Color(0xFF01875F), "Install Games", fg, sub, "settings_row_play_store") {
                                onOpenPlayStore()
                            }
                        }
                        if (show("Privacy & Security")) {
                            CloudIosNavRow("Privacy & Security", Icons.Rounded.Lock, CloudIosBlue, "Session Isolated", fg, sub, "settings_row_privacy") {
                                activePage = CloudOsSettingsPage.PRIVACY
                            }
                        }
                        if (show("Software Update")) {
                            CloudIosNavRow("Software Update", Icons.Rounded.SystemUpdate, CloudIosGreen, prefs.romProfile.iosVersionShort, fg, sub, "settings_row_software_update") {
                                activePage = CloudOsSettingsPage.SOFTWARE_UPDATE
                            }
                        }
                        if (show("Reset")) {
                            CloudIosNavRow("Reset iPhone Settings", Icons.Rounded.RestartAlt, CloudIosRed, "", fg, sub, "settings_row_reset", showDivider = false) {
                                onUpdatePrefs(CloudOsSessionPrefs(sessionId = prefs.sessionId, romProfile = prefs.romProfile, deviceLabel = prefs.romProfile.displayName))
                                statusBanner = "Settings reset to ${prefs.romProfile.displayName} defaults"
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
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
                            CloudIosSectionCard(card) {
                                CloudIosNavRow("About", Icons.Rounded.Info, CloudIosBlue, prefs.deviceLabel, fg, sub, "general_row_about") {
                                    activePage = CloudOsSettingsPage.ABOUT
                                }
                                CloudIosNavRow("Software Update", Icons.Rounded.SystemUpdate, CloudIosGreen, prefs.romProfile.iosVersionShort, fg, sub, "general_row_update") {
                                    activePage = CloudOsSettingsPage.SOFTWARE_UPDATE
                                }
                                CloudIosNavRow("iPhone Storage", Icons.Rounded.Storage, CloudIosAmber, prefs.romProfile.virtualStorage.replace(" NVMe", ""), fg, sub, "general_row_storage", showDivider = false) {
                                    activePage = CloudOsSettingsPage.STORAGE
                                }
                            }
                        }
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosNavRow("AirDrop", Icons.Rounded.Share, CloudIosBlue, prefs.airDropMode, fg, sub, "general_row_airdrop") {
                                    activePage = CloudOsSettingsPage.AIRDROP
                                }
                                CloudIosNavRow("Date & Time", Icons.Rounded.Schedule, Color(0xFF8E8E93), if (prefs.use24HourClock) "24-Hour" else "12-Hour", fg, sub, "general_row_date_time") {
                                    activePage = CloudOsSettingsPage.DATE_TIME
                                }
                                CloudIosNavRow("Language & Region", Icons.Rounded.Language, Color(0xFF5856D6), prefs.language, fg, sub, "general_row_language") {
                                    activePage = CloudOsSettingsPage.LANGUAGE
                                }
                                CloudIosToggleRow("Dynamic Island", Icons.Rounded.DarkMode, Color(0xFF5E5CE6), prefs.dynamicIslandEnabled, fg, showDivider = false) {
                                    onUpdatePrefs(prefs.copy(dynamicIslandEnabled = it))
                                }
                            }
                        }
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosNavRow("Session & Cloud VM", Icons.Rounded.Person, CloudIosBlue, prefs.sessionId, fg, sub, "general_row_sessions", showDivider = false) {
                                    onOpenSessionsDialog()
                                }
                            }
                        }
                        item {
                            CloudIosSystemButton("Open Android System Settings") {
                                launchAndroidSettings(Settings.ACTION_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.WIFI -> {
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosKeyValueRow("Wi-Fi Status", if (prefs.airplaneMode) "Off (Airplane Mode)" else hw.networkSummary, fg, sub)
                                CloudIosKeyValueRow("Active Profile", prefs.romProfile.displayName, fg, sub)
                            }
                        }
                        item {
                            CloudIosSystemButton("Open Wi-Fi & Internet Panel") {
                                val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                                } else Settings.ACTION_WIFI_SETTINGS
                                launchAndroidSettings(action, Settings.ACTION_WIFI_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.BLUETOOTH -> {
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosKeyValueRow("Bluetooth State", if (prefs.airplaneMode) "Off" else hw.bluetoothSummary, fg, sub)
                            }
                        }
                        item {
                            CloudIosSystemButton("Open Bluetooth Devices & Pairing") {
                                launchAndroidSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.NOTIFICATIONS -> {
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosKeyValueRow("System Notifications", if (hw.notificationsEnabled) "Allowed" else "Blocked", fg, sub)
                            }
                        }
                        item {
                            CloudIosSystemButton("Manage App Notifications") {
                                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                } else {
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                }
                                runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            }
                        }
                    }

                    CloudOsSettingsPage.DISPLAY -> {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("APPEARANCE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf("Light" to false, "Dark" to true).forEach { (label, darkVal) ->
                                            val selected = prefs.isDark == darkVal
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (darkVal) Color(0xFF0A0C10) else Color(0xFFF2F2F7),
                                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CloudIosBlue else Color.Gray.copy(alpha = 0.3f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onUpdatePrefs(prefs.copy(isDark = darkVal)) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                                    Text(label, color = if (darkVal) Color.White else Color.Black, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("BRIGHTNESS (${(windowBrightness * 100).toInt()}%)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = CloudIosBlue)
                                    )
                                }
                            }
                        }
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosToggleRow("True Tone", Icons.Rounded.Brightness6, CloudIosAmber, prefs.trueToneEnabled, fg) {
                                    onUpdatePrefs(prefs.copy(trueToneEnabled = it))
                                }
                                CloudIosToggleRow("Night Shift", Icons.Rounded.DarkMode, Color(0xFFFF7A00), prefs.nightShiftEnabled, fg, showDivider = false) {
                                    onUpdatePrefs(prefs.copy(nightShiftEnabled = it))
                                }
                            }
                        }
                        item {
                            CloudIosSystemButton("Open System Display Settings") {
                                launchAndroidSettings(Settings.ACTION_DISPLAY_SETTINGS)
                            }
                        }
                    }

                    CloudOsSettingsPage.WALLPAPER -> {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("iPhone Wallpapers", color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    CloudOsWallpaper.entries.forEach { wp ->
                                        val selected = prefs.customWallpaperPath == null && prefs.wallpaper == wp
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) CloudIosBlue.copy(alpha = 0.22f) else Color.Transparent)
                                                .border(1.dp, if (selected) CloudIosBlue else Color.Transparent, RoundedCornerShape(12.dp))
                                                .clickable {
                                                    onUpdatePrefs(prefs.copy(wallpaper = wp, customWallpaperPath = null))
                                                    statusBanner = "Wallpaper set to ${wp.label}"
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(wp.label, color = fg, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                            if (selected) Text("Active", color = CloudIosBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                    Button(
                                        onClick = { wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CloudIosBlue),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Choose Photo from Gallery", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }

                    CloudOsSettingsPage.SOUNDS -> {
                        item {
                            CloudIosSectionCard(card) {
                                CloudIosToggleRow("Silent Mode", Icons.Rounded.VolumeOff, CloudIosRed, prefs.silentMode, fg) {
                                    onUpdatePrefs(prefs.copy(silentMode = it))
                                }
                                CloudIosToggleRow("System Haptics", Icons.Rounded.VolumeUp, Color(0xFFFF2D55), prefs.hapticsEnabled, fg, showDivider = false) {
                                    onUpdatePrefs(prefs.copy(hapticsEnabled = it))
                                }
                            }
                        }
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    RealVolumeSlider("Media Volume", AudioManager.STREAM_MUSIC, audioMgr, fg)
                                    RealVolumeSlider("Ringtone & Alerts", AudioManager.STREAM_RING, audioMgr, fg)
                                    RealVolumeSlider("Alarm Volume", AudioManager.STREAM_ALARM, audioMgr, fg)
                                    Button(
                                        onClick = {
                                            triggerHapticPulse(context)
                                            statusBanner = "Haptic pulse triggered"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2D55)),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Test Haptics", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                        item {
                            CloudIosSectionCard(card) {
                                listOf("Reflection", "Radial", "Beacon", "Chimes").forEach { tone ->
                                    CloudIosCheckRow(tone, prefs.ringtoneName == tone, fg) {
                                        onUpdatePrefs(prefs.copy(ringtoneName = tone))
                                    }
                                }
                            }
                        }
                        item {
                            CloudIosSystemButton("Open Android Sound Settings") {
                                launchAndroidSettings(Settings.ACTION_SOUND_SETTINGS)
                            }
                        }
                    }

                    else -> renderCloudIosSecondaryPage(
                        page = page,
                        prefs = prefs,
                        hw = hw,
                        gamesCount = gamesCount,
                        sessionRootDir = sessionRootDir,
                        probeTick = probeTick,
                        card = card,
                        fg = fg,
                        sub = sub,
                        divider = divider,
                        context = context,
                        scope = scope,
                        onUpdatePrefs = onUpdatePrefs,
                        onClearSessionMedia = onClearSessionMedia,
                        onBumpProbe = { probeTick += 1 },
                        onStatus = { statusBanner = it },
                        onLaunchAndroidSettings = { act, fb -> launchAndroidSettings(act, fb) },
                        onOpenGames = onOpenGames,
                        onOpenAppStore = onOpenAppStore,
                        onOpenPlayStore = onOpenPlayStore,
                        onShowRenameDialog = {
                            renameDraft = prefs.deviceLabel
                            showRenameDialog = true
                        }
                    )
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
