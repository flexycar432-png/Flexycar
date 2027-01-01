package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.HostStatusState
import com.example.data.model.SteamConnectionState
import kotlinx.coroutines.delay

/**
 * Complete interactive iOS 18 Settings app backed by the iPhone 18 Pro Demo Profile
 * (512 GB, Apple A19 Pro, 12 GB Unified RAM, iOS 18.4 Demo).
 * Every row navigates to a working sub-page or toggles real persisted state.
 */
@Composable
internal fun IPhoneSettingsApp(
    iosPrefs: IosDemoPrefs,
    onUpdatePrefs: (IosDemoPrefs) -> Unit,
    volumeFraction: Float,
    onVolumeChange: (Float) -> Unit,
    brightnessDim: Float,
    onBrightnessDimChange: (Float) -> Unit,
    batteryPct: Int,
    gamesCount: Int,
    hostStatus: HostStatusState,
    steamState: SteamConnectionState,
    connectedDevices: ConnectedInputDevices,
    onRunSpeedTest: () -> Unit,
    onOpenHostDialog: () -> Unit,
    onOpenGames: () -> Unit
) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(IosSettingsPage.ROOT) }
    var query by remember { mutableStateOf("") }
    var showEditName by remember { mutableStateOf(false) }
    var nameDraft by remember(iosPrefs.deviceName) { mutableStateOf(iosPrefs.deviceName) }

    fun openAndroidSetting(action: String) {
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    val isDark = iosPrefs.isDark
    val bg = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    fun parentPage(current: IosSettingsPage): IosSettingsPage = when (current) {
        IosSettingsPage.ABOUT,
        IosSettingsPage.SOFTWARE_UPDATE,
        IosSettingsPage.STORAGE,
        IosSettingsPage.AIRDROP,
        IosSettingsPage.DATE_TIME,
        IosSettingsPage.LANGUAGE_REGION -> IosSettingsPage.GENERAL
        else -> IosSettingsPage.ROOT
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            title = { Text("Device Name") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    placeholder = { Text(iosPrefs.activeProfile.displayName) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = nameDraft.trim().ifEmpty { iosPrefs.activeProfile.displayName }
                    onUpdatePrefs(iosPrefs.copy(deviceName = v))
                    showEditName = false
                }) { Text("Save", color = IosBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) { Text("Cancel") }
            }
        )
    }

    BackHandler(enabled = page != IosSettingsPage.ROOT) {
        page = parentPage(page)
    }

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
        // iOS Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (page != IosSettingsPage.ROOT) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { page = parentPage(page) }.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = "Back", tint = IosBlue, modifier = Modifier.size(18.dp))
                    Text(parentPage(page).title, color = IosBlue, fontSize = 15.sp)
                }
                Text(page.title, color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(36.dp))
            } else {
                Text("Settings", color = fg, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
                Surface(shape = RoundedCornerShape(999.dp), color = IosBlue.copy(alpha = 0.16f)) {
                    Text(iosPrefs.activeProfile.osLabel, color = IosBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }

        when (page) {
            IosSettingsPage.ROOT -> {
                val q = query.trim().lowercase()
                val show = { label: String -> q.isEmpty() || label.lowercase().contains(q) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = sub, modifier = Modifier.size(18.dp))
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = fg, fontSize = 15.sp),
                                cursorBrush = SolidColor(IosBlue),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) Text("Search", color = sub, fontSize = 15.sp)
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (q.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = card,
                                modifier = Modifier.fillMaxWidth().clickable { page = IosSettingsPage.ABOUT }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF2C2C2E)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(iosPrefs.deviceName, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                        Text("${iosPrefs.activeProfile.osLabel} • ${iosPrefs.activeProfile.specLine}", color = sub, fontSize = 12.sp)
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
                                }
                            }
                        }
                    }

                    // Connectivity
                    item {
                        IosSectionCard(card) {
                            if (show("Airplane Mode")) IosToggleRow("Airplane Mode", Icons.Rounded.AirplanemodeActive, IosAmber, iosPrefs.airplaneMode, fg) {
                                onUpdatePrefs(iosPrefs.copy(airplaneMode = it, wifiEnabled = if (it) false else true))
                            }
                            if (show("Wi-Fi")) IosNavRow("Wi-Fi", Icons.Rounded.Wifi, IosBlue, if (iosPrefs.wifiEnabled) iosPrefs.selectedWifi else "Off", fg, sub) { page = IosSettingsPage.WIFI }
                            if (show("Bluetooth")) IosNavRow("Bluetooth", Icons.Rounded.Bluetooth, Color(0xFF007AFF), if (iosPrefs.bluetoothEnabled) "On" else "Off", fg, sub) { page = IosSettingsPage.BLUETOOTH }
                            if (show("Cellular")) IosNavRow("Cellular", Icons.Rounded.CellTower, IosGreen, if (iosPrefs.airplaneMode) "No Service" else iosPrefs.cellularMode, fg, sub) { page = IosSettingsPage.CELLULAR }
                            if (show("Personal Hotspot")) IosNavRow("Personal Hotspot", Icons.Rounded.WifiTethering, IosGreen, if (iosPrefs.hotspotEnabled) "On" else "Off", fg, sub) { page = IosSettingsPage.HOTSPOT }
                        }
                    }

                    // Notifications, Sounds, Focus, Screen Time
                    item {
                        IosSectionCard(card) {
                            if (show("Notifications")) IosNavRow("Notifications", Icons.Rounded.Notifications, IosRed, if (iosPrefs.notificationsEnabled) "On" else "Off", fg, sub) { page = IosSettingsPage.NOTIFICATIONS }
                            if (show("Sounds & Haptics")) IosNavRow("Sounds & Haptics", Icons.Rounded.VolumeUp, Color(0xFFFF2D55), if (iosPrefs.silentMode) "Silent" else "${(volumeFraction * 100).toInt()}%", fg, sub) { page = IosSettingsPage.SOUNDS }
                            if (show("Focus")) IosNavRow("Focus", Icons.Rounded.DoNotDisturbOn, Color(0xFF5E5CE6), if (iosPrefs.focusEnabled) iosPrefs.focusMode else "Off", fg, sub) { page = IosSettingsPage.FOCUS }
                            if (show("Screen Time")) IosNavRow("Screen Time", Icons.Rounded.HourglassTop, Color(0xFF5E5CE6), if (iosPrefs.screenTimeEnabled) "3h 42m" else "Off", fg, sub) { page = IosSettingsPage.SCREEN_TIME }
                        }
                    }

                    // General, Display, Wallpaper, Battery, Accessibility, Camera
                    item {
                        val totalCapLabel = when (iosPrefs.activeProfile) {
                            CloudPhoneProfile.IPHONE_18_PRO -> "1 TB"
                            CloudPhoneProfile.IPHONE_16_PRO_MAX -> "512 GB"
                            else -> "256 GB"
                        }
                        val usedGb = IosDemoSpecs.totalUsedGb(iosPrefs.demoCacheGb)
                        IosSectionCard(card) {
                            if (show("General")) IosNavRow("General", Icons.Rounded.Settings, Color(0xFF8E8E93), "", fg, sub) { page = IosSettingsPage.GENERAL }
                            if (show("Control Center")) IosNavRow("Control Center", Icons.Rounded.Tune, Color(0xFF636366), if (iosPrefs.swipeDownCcEnabled) "On" else "Tap", fg, sub) { page = IosSettingsPage.CONTROL_CENTER }
                            if (show("About")) IosNavRow("About", Icons.Rounded.Info, Color(0xFF64D2FF), iosPrefs.activeProfile.osLabel, fg, sub) { page = IosSettingsPage.ABOUT }
                            if (show("iPhone Storage")) IosNavRow("iPhone Storage", Icons.Rounded.Storage, IosAmber, "%.0f / %s".format(usedGb, totalCapLabel), fg, sub) { page = IosSettingsPage.STORAGE }
                            if (show("Display & Brightness")) IosNavRow("Display & Brightness", Icons.Rounded.BrightnessHigh, IosBlue, if (isDark) "Dark" else "Light", fg, sub) { page = IosSettingsPage.DISPLAY }
                            if (show("Wallpaper")) IosNavRow("Wallpaper", Icons.Rounded.Wallpaper, Color(0xFF32ADE6), iosPrefs.wallpaper.label, fg, sub) { page = IosSettingsPage.WALLPAPER }
                            if (show("Battery")) IosNavRow("Battery", Icons.Rounded.BatteryChargingFull, IosGreen, "$batteryPct%", fg, sub) { page = IosSettingsPage.BATTERY }
                            if (show("Accessibility")) IosNavRow("Accessibility", Icons.Rounded.AccessibilityNew, IosBlue, "${(iosPrefs.iconScale * 100).toInt()}%", fg, sub) { page = IosSettingsPage.ACCESSIBILITY }
                            if (show("Camera")) IosNavRow("Camera", Icons.Rounded.CameraAlt, Color(0xFF8E8E93), iosPrefs.cameraFormat, fg, sub) { page = IosSettingsPage.CAMERA }
                        }
                    }

                    // Games, Real Android System Controls, Privacy, Reset
                    item {
                        IosSectionCard(card) {
                            if (show("Cloud Gaming")) IosNavRow("Cloud Gaming", Icons.Rounded.SportsEsports, IosGreen, "$gamesCount Games", fg, sub) { page = IosSettingsPage.CLOUD_GAMES }
                            if (show("Real Wi-Fi")) IosNavRow("Real Wi-Fi Settings", Icons.Rounded.Wifi, IosBlue, "System", fg, sub) { openAndroidSetting(Settings.ACTION_WIFI_SETTINGS) }
                            if (show("Real Bluetooth")) IosNavRow("Real Bluetooth Settings", Icons.Rounded.Bluetooth, Color(0xFF007AFF), "System", fg, sub) { openAndroidSetting(Settings.ACTION_BLUETOOTH_SETTINGS) }
                            if (show("Real Display")) IosNavRow("Real Display Settings", Icons.Rounded.BrightnessHigh, IosAmber, "System", fg, sub) { openAndroidSetting(Settings.ACTION_DISPLAY_SETTINGS) }
                            if (show("Real Sound")) IosNavRow("Real Sound Settings", Icons.Rounded.VolumeUp, Color(0xFFFF2D55), "System", fg, sub) { openAndroidSetting(Settings.ACTION_SOUND_SETTINGS) }
                            if (show("Privacy & Security")) IosNavRow("Privacy & Security", Icons.Rounded.Lock, IosBlue, "Protected", fg, sub) { page = IosSettingsPage.PRIVACY }
                            if (show("Reset")) IosNavRow("Reset iPhone Settings", Icons.Rounded.RestartAlt, IosRed, "", fg, sub) {
                                onUpdatePrefs(IosDemoPrefs())
                                onBrightnessDimChange(0f)
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                }
            }

            IosSettingsPage.GENERAL -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    IosSectionCard(card) {
                        IosNavRow("About", Icons.Rounded.Info, IosBlue, iosPrefs.deviceName, fg, sub) { page = IosSettingsPage.ABOUT }
                        IosNavRow("Software Update", Icons.Rounded.CloudQueue, Color(0xFF8E8E93), "iOS 18.4", fg, sub) { page = IosSettingsPage.SOFTWARE_UPDATE }
                        IosNavRow("iPhone Storage", Icons.Rounded.Storage, IosAmber, "%.1f GB Used".format(IosDemoSpecs.totalUsedGb(iosPrefs.demoCacheGb)), fg, sub) { page = IosSettingsPage.STORAGE }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosNavRow("AirDrop", Icons.Rounded.Share, IosBlue, iosPrefs.airDropMode, fg, sub) { page = IosSettingsPage.AIRDROP }
                        IosNavRow("Date & Time", Icons.Rounded.Schedule, Color(0xFF8E8E93), if (iosPrefs.use24HourClock) "24-Hour" else "12-Hour", fg, sub) { page = IosSettingsPage.DATE_TIME }
                        IosNavRow("Language & Region", Icons.Rounded.Language, Color(0xFF5856D6), iosPrefs.language, fg, sub) { page = IosSettingsPage.LANGUAGE_REGION }
                        IosToggleRow("Dynamic Island", Icons.Rounded.DarkMode, Color(0xFF5E5CE6), iosPrefs.dynamicIslandEnabled, fg) { onUpdatePrefs(iosPrefs.copy(dynamicIslandEnabled = it)) }
                    }
                }
            }

            IosSettingsPage.ABOUT -> {
                val activeProf = iosPrefs.activeProfile
                val totalGb = when (activeProf) {
                    CloudPhoneProfile.IPHONE_18_PRO -> 1024.0
                    CloudPhoneProfile.IPHONE_16_PRO_MAX -> 512.0
                    else -> 256.0
                }
                val capacityStr = if (totalGb >= 1024.0) "1 TB" else "${totalGb.toInt()} GB"
                val availGb = (totalGb - IosDemoSpecs.totalUsedGb(iosPrefs.demoCacheGb)).coerceAtLeast(16.0)
                val chipStr = when (activeProf) {
                    CloudPhoneProfile.IPHONE_15_PRO_MAX -> "Apple A17 Pro • 6-Core"
                    CloudPhoneProfile.IPHONE_16_PRO_MAX -> "Apple A18 Pro • 6-Core"
                    else -> IosDemoSpecs.CHIP_NAME
                }
                val ramStr = when (activeProf) {
                    CloudPhoneProfile.IPHONE_15_PRO_MAX, CloudPhoneProfile.IPHONE_16_PRO_MAX -> "8 GB Unified"
                    else -> IosDemoSpecs.RAM_LABEL
                }
                val modelNum = when (activeProf) {
                    CloudPhoneProfile.IPHONE_15_PRO_MAX -> "MU683LL/A"
                    CloudPhoneProfile.IPHONE_16_PRO_MAX -> "MYWV3LL/A"
                    else -> IosDemoSpecs.MODEL_NUMBER
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Select iPhone Model Profile", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(
                                        CloudPhoneProfile.IPHONE_15_PRO_MAX to "iPhone 15",
                                        CloudPhoneProfile.IPHONE_16_PRO_MAX to "iPhone 16",
                                        CloudPhoneProfile.IPHONE_18_PRO to "iPhone 18"
                                    ).forEach { (prof, label) ->
                                        val selected = activeProf == prof
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (selected) IosBlue else sub.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, if (selected) Color.White.copy(alpha = 0.4f) else Color.Transparent),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable {
                                                    onUpdatePrefs(iosPrefs.copy(activeProfile = prof, deviceName = prof.displayName))
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (selected) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                }
                                                Text(label, color = if (selected) Color.White else fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        IosSectionCard(card) {
                            IosKeyValueRow("Name", iosPrefs.deviceName, fg, sub) { nameDraft = iosPrefs.deviceName; showEditName = true }
                            IosKeyValueRow("iOS Version", activeProf.osLabel, fg, sub)
                            IosKeyValueRow("Model Name", activeProf.displayName, fg, sub)
                            IosKeyValueRow("Model Number", modelNum, fg, sub)
                            IosKeyValueRow("Serial Number", IosDemoSpecs.SERIAL_NUMBER, fg, sub)
                        }
                    }
                    item {
                        IosSectionCard(card) {
                            IosKeyValueRow("Capacity", capacityStr, fg, sub)
                            IosKeyValueRow("Available", "%.1f GB".format(availGb), fg, sub)
                            IosKeyValueRow("Memory", ramStr, fg, sub)
                            IosKeyValueRow("Chip", chipStr, fg, sub)
                            IosKeyValueRow("Display", IosDemoSpecs.DISPLAY_SPEC, fg, sub)
                            IosKeyValueRow("Carrier", IosDemoSpecs.CARRIER_NAME, fg, sub)
                            IosKeyValueRow("Games Ready", "$gamesCount Titles", fg, sub)
                        }
                    }
                    item {
                        IosSectionCard(card) {
                            IosKeyValueRow("Host Device", "${Build.MANUFACTURER} ${Build.MODEL}", fg, sub)
                            IosKeyValueRow("Host OS", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})", fg, sub)
                            IosKeyValueRow("Battery", "$batteryPct%", fg, sub)
                        }
                    }
                }
            }

            IosSettingsPage.SOFTWARE_UPDATE -> {
                var checking by remember { mutableStateOf(false) }
                var checkedDone by remember { mutableStateOf(false) }
                LaunchedEffect(checking) {
                    if (checking) {
                        delay(1200)
                        checking = false
                        checkedDone = true
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (checking) {
                                    CircularProgressIndicator(color = IosBlue, modifier = Modifier.size(30.dp))
                                    Text("Checking for Update...", color = fg, fontSize = 14.sp)
                                } else {
                                    Text(iosPrefs.activeProfile.osLabel, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Text(if (checkedDone) "${iosPrefs.activeProfile.displayName} is up to date." else "Tap below to check software status.", color = IosGreen, fontSize = 12.sp)
                                    Button(onClick = { checking = true }, colors = ButtonDefaults.buttonColors(containerColor = IosBlue)) {
                                        Text("Check Again", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        IosSectionCard(card) {
                            IosToggleRow("Automatic Updates", Icons.Rounded.CloudQueue, IosBlue, iosPrefs.autoUpdates, fg) { onUpdatePrefs(iosPrefs.copy(autoUpdates = it)) }
                        }
                    }
                }
            }

            IosSettingsPage.STORAGE -> {
                val total = when (iosPrefs.activeProfile) {
                    CloudPhoneProfile.IPHONE_18_PRO -> 1024.0
                    CloudPhoneProfile.IPHONE_16_PRO_MAX -> 512.0
                    else -> 256.0
                }
                val totalLabel = if (total >= 1024.0) "1 TB" else "${total.toInt()} GB"
                val used = IosDemoSpecs.totalUsedGb(iosPrefs.demoCacheGb).coerceAtMost(total)
                val free = (total - used).coerceAtLeast(0.0)
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("iPhone Storage", color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("%.1f GB of %s Used".format(used, totalLabel), color = sub, fontSize = 12.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA))) {
                                    Box(modifier = Modifier.fillMaxHeight().weight((IosDemoSpecs.BASE_GAMES_GB / total).toFloat()).background(IosRed))
                                    Box(modifier = Modifier.fillMaxHeight().weight((IosDemoSpecs.BASE_MEDIA_GB / total).toFloat()).background(Color(0xFFFFD60A)))
                                    Box(modifier = Modifier.fillMaxHeight().weight((IosDemoSpecs.BASE_IOS_SYSTEM_GB / total).toFloat()).background(Color(0xFF8E8E93)))
                                    if (iosPrefs.demoCacheGb > 0.1f) {
                                        Box(modifier = Modifier.fillMaxHeight().weight((iosPrefs.demoCacheGb / total).toFloat().coerceAtLeast(0.01f)).background(IosBlue))
                                    }
                                    Box(modifier = Modifier.fillMaxHeight().weight((free / total).toFloat().coerceAtLeast(0.05f)))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StorageLegendDot("Games", IosRed, sub)
                                    StorageLegendDot("Media", Color(0xFFFFD60A), sub)
                                    StorageLegendDot("iOS", Color(0xFF8E8E93), sub)
                                    StorageLegendDot("Cache", IosBlue, sub)
                                }
                                Text("%.1f GB Free Available".format(free), color = IosGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    item {
                        IosSectionCard(card) {
                            IosKeyValueRow("Cloud Games ($gamesCount titles)", "%.1f GB".format(IosDemoSpecs.BASE_GAMES_GB), fg, sub)
                            IosKeyValueRow("Photos & Media", "%.1f GB".format(IosDemoSpecs.BASE_MEDIA_GB), fg, sub)
                            IosKeyValueRow("${iosPrefs.activeProfile.osLabel} System", "%.1f GB".format(IosDemoSpecs.BASE_IOS_SYSTEM_GB), fg, sub)
                            IosKeyValueRow("Cached Data", "%.1f GB".format(iosPrefs.demoCacheGb), fg, sub)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { onUpdatePrefs(iosPrefs.copy(demoCacheGb = 0f)) },
                            enabled = iosPrefs.demoCacheGb > 0.1f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = if (iosPrefs.demoCacheGb > 0.1f) IosBlue else sub)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (iosPrefs.demoCacheGb > 0.1f) "Clear Cached Data (Free %.1f GB)".format(iosPrefs.demoCacheGb) else "Cache Cleared", color = if (iosPrefs.demoCacheGb > 0.1f) IosBlue else sub)
                        }
                    }
                }
            }

            IosSettingsPage.AIRDROP -> LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    IosSectionCard(card) {
                        listOf("Receiving Off", "Contacts Only", "Everyone for 10 Min").forEach { opt ->
                            IosCheckRow(opt, iosPrefs.airDropMode == opt, fg) { onUpdatePrefs(iosPrefs.copy(airDropMode = opt)) }
                        }
                    }
                }
            }

            IosSettingsPage.DATE_TIME -> LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("24-Hour Time", Icons.Rounded.Schedule, IosBlue, iosPrefs.use24HourClock, fg) { onUpdatePrefs(iosPrefs.copy(use24HourClock = it)) }
                        IosKeyValueRow("Time Zone", iosPrefs.region, fg, sub)
                    }
                }
            }

            IosSettingsPage.LANGUAGE_REGION -> LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Text("PREFERRED LANGUAGE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("English", "नेपाली", "हिन्दी").forEach { lang ->
                            IosCheckRow(lang, iosPrefs.language == lang, fg) { onUpdatePrefs(iosPrefs.copy(language = lang)) }
                        }
                    }
                }
                item { Text("REGION", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("Nepal", "United States", "India", "United Kingdom", "Japan").forEach { reg ->
                            IosCheckRow(reg, iosPrefs.region == reg, fg) { onUpdatePrefs(iosPrefs.copy(region = reg)) }
                        }
                    }
                }
            }

            else -> IosSecondarySettingsContent(
                page = page,
                iosPrefs = iosPrefs,
                onUpdatePrefs = onUpdatePrefs,
                volumeFraction = volumeFraction,
                onVolumeChange = onVolumeChange,
                brightnessDim = brightnessDim,
                onBrightnessDimChange = onBrightnessDimChange,
                batteryPct = batteryPct,
                gamesCount = gamesCount,
                hostStatus = hostStatus,
                steamState = steamState,
                connectedDevices = connectedDevices,
                onNavigate = { page = it },
                onRunSpeedTest = onRunSpeedTest,
                onOpenHostDialog = onOpenHostDialog,
                onOpenGames = onOpenGames
            )
        }
        }

        // Authentic iOS Left-Edge Swipe-Right to go back inside Settings sub-pages
        if (page != IosSettingsPage.ROOT) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(26.dp)
                    .fillMaxHeight()
                    .pointerInput(page) {
                        var totalX = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalX = 0f },
                            onDragCancel = { totalX = 0f },
                            onDragEnd = {
                                if (totalX > 56f) page = parentPage(page)
                                totalX = 0f
                            },
                            onHorizontalDrag = { _, dx ->
                                totalX = (totalX + dx).coerceAtLeast(0f)
                            }
                        )
                    }
            )
        }
    }
}
