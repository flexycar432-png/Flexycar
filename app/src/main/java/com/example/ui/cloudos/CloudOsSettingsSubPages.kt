package com.example.ui.cloudos

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.TimeZone

internal val CloudIosBlue = Color(0xFF0A84FF)
internal val CloudIosGreen = Color(0xFF30D158)
internal val CloudIosRed = Color(0xFFFF453A)
internal val CloudIosAmber = Color(0xFFFF9F0A)

internal fun LazyListScope.renderCloudIosSecondaryPage(
    page: CloudOsSettingsPage,
    prefs: CloudOsSessionPrefs,
    hw: RealAndroidHardwareInfo,
    gamesCount: Int,
    sessionRootDir: File,
    probeTick: Int,
    card: Color,
    fg: Color,
    sub: Color,
    divider: Color,
    context: Context,
    scope: CoroutineScope,
    onUpdatePrefs: (CloudOsSessionPrefs) -> Unit,
    onClearSessionMedia: () -> Unit,
    onBumpProbe: () -> Unit,
    onStatus: (String) -> Unit,
    onLaunchAndroidSettings: (String, String) -> Unit,
    onOpenGames: () -> Unit,
    onOpenAppStore: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onShowRenameDialog: () -> Unit
) {
    when (page) {
        CloudOsSettingsPage.ABOUT -> {
            val prof = prefs.romProfile
            val baseUsedGb = 129.8
            val profileFreeGb = (prof.totalStorageGb - baseUsedGb).coerceAtLeast(16.0)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = card,
                    modifier = Modifier.fillMaxWidth().testTag("ios_about_profile_switcher")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(CloudIosBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PhoneIphone, contentDescription = null, tint = CloudIosBlue)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prof.displayName, color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${prof.osTag} • ${prof.virtualStorage}", color = CloudIosBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text("Active iPhone Model Profile", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            CloudOsDeviceProfile.entries.forEach { candidate ->
                                val selected = candidate == prof
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) CloudIosBlue else sub.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            onUpdatePrefs(prefs.copy(romProfile = candidate, deviceLabel = candidate.displayName))
                                            onStatus("Switched profile to ${candidate.displayName}")
                                        }
                                        .testTag("ios_about_select_${candidate.name.lowercase(Locale.US)}")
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
                                        Text(
                                            text = candidate.shortLabel,
                                            color = if (selected) Color.White else fg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Name", prefs.deviceLabel, fg, sub, onClick = onShowRenameDialog)
                    CloudIosKeyValueRow("iOS Version", prof.osTag, fg, sub)
                    CloudIosKeyValueRow("Model Name", prof.displayName, fg, sub)
                    CloudIosKeyValueRow("Model Number", prof.modelCode, fg, sub)
                    CloudIosKeyValueRow("Serial Number", prof.serialCode, fg, sub)
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Capacity", prof.virtualStorage.replace(" NVMe", ""), fg, sub)
                    CloudIosKeyValueRow("Available", "${"%.1f".format(profileFreeGb)} GB", fg, sub)
                    CloudIosKeyValueRow("Memory", prof.virtualRam, fg, sub)
                    CloudIosKeyValueRow("Chip", prof.chipName, fg, sub)
                    CloudIosKeyValueRow("Display", prof.displaySpec, fg, sub)
                    CloudIosKeyValueRow("Carrier", if (prefs.airplaneMode) "No Service" else "5G Ultra", fg, sub)
                    CloudIosKeyValueRow("Wi-Fi", hw.networkSummary, fg, sub)
                    CloudIosKeyValueRow("Bluetooth", hw.bluetoothSummary, fg, sub)
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Host Device", "${hw.manufacturer} ${hw.model}", fg, sub)
                    CloudIosKeyValueRow("Host OS", "Android ${hw.androidVersion} (API ${hw.sdkInt})", fg, sub)
                    CloudIosKeyValueRow("Host RAM", "${"%.2f".format(hw.availRamGb)} / ${"%.2f".format(hw.totalRamGb)} GB", fg, sub)
                    CloudIosKeyValueRow("Host Storage", "${"%.1f".format(hw.availStorageGb)} / ${"%.1f".format(hw.totalStorageGb)} GB", fg, sub)
                    CloudIosKeyValueRow("CPU ABI", hw.abi, fg, sub)
                }
            }
            item {
                CloudIosSystemButton("Open Native Hardware Info") {
                    onLaunchAndroidSettings(Settings.ACTION_DEVICE_INFO_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.CELLULAR -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Network", if (prefs.airplaneMode) "No Service" else "5G Ultra", fg, sub)
                    CloudIosKeyValueRow("Data Mode", prefs.cellularMode, fg, sub)
                    CloudIosKeyValueRow("Live Connection", hw.networkSummary, fg, sub)
                }
            }
            item { Text("VOICE & DATA", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
            item {
                CloudIosSectionCard(card) {
                    listOf("5G On", "5G Auto", "LTE").forEach { mode ->
                        CloudIosCheckRow(mode, prefs.cellularMode == mode, fg) {
                            onUpdatePrefs(prefs.copy(cellularMode = mode))
                        }
                    }
                }
            }
            item {
                CloudIosSystemButton("Open System Cellular Settings") {
                    onLaunchAndroidSettings(Settings.ACTION_DATA_ROAMING_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.HOTSPOT -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Allow Others to Join", Icons.Rounded.WifiTethering, CloudIosGreen, prefs.hotspotEnabled, fg) {
                        onUpdatePrefs(prefs.copy(hotspotEnabled = it))
                    }
                }
            }
            item {
                var nameDraft by remember(prefs.hotspotName) { mutableStateOf(prefs.hotspotName) }
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Wi-Fi Name", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onUpdatePrefs(prefs.copy(hotspotName = nameDraft.trim().ifEmpty { "${prefs.romProfile.displayName} Hotspot" }))
                                onStatus("Hotspot name saved")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CloudIosBlue),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Save Hotspot Name", color = Color.White) }
                    }
                }
            }
            item {
                CloudIosSystemButton("Open System Hotspot & Tethering") {
                    onLaunchAndroidSettings(Settings.ACTION_WIRELESS_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.FOCUS -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Focus Active", Icons.Rounded.DoNotDisturbOn, Color(0xFF5E5CE6), prefs.focusEnabled, fg) {
                        onUpdatePrefs(prefs.copy(focusEnabled = it))
                    }
                }
            }
            item { Text("FOCUS PROFILES", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
            item {
                CloudIosSectionCard(card) {
                    listOf("Do Not Disturb", "Gaming", "Personal", "Work", "Sleep").forEach { mode ->
                        CloudIosCheckRow(mode, prefs.focusMode == mode, fg) {
                            onUpdatePrefs(prefs.copy(focusMode = mode, focusEnabled = true))
                        }
                    }
                }
            }
        }

        CloudOsSettingsPage.SCREEN_TIME -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Screen Time Tracking", Icons.Rounded.HourglassTop, Color(0xFF5E5CE6), prefs.screenTimeEnabled, fg) {
                        onUpdatePrefs(prefs.copy(screenTimeEnabled = it))
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SESSION SUMMARY", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${prefs.romProfile.displayName} Active", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(divider)) {
                            Box(modifier = Modifier.fillMaxHeight().weight(0.45f).background(CloudIosBlue))
                            Box(modifier = Modifier.fillMaxHeight().weight(0.30f).background(CloudIosGreen))
                            Box(modifier = Modifier.fillMaxHeight().weight(0.15f).background(CloudIosAmber))
                            Box(modifier = Modifier.fillMaxHeight().weight(0.10f).background(Color(0xFF5E5CE6)))
                        }
                        Text("Cloud Games • Safari • App Store • Utilities", color = sub, fontSize = 11.sp)
                    }
                }
            }
        }

        CloudOsSettingsPage.CONTROL_CENTER -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Dynamic Island Overlay", Icons.Rounded.DarkMode, Color(0xFF5E5CE6), prefs.dynamicIslandEnabled, fg) {
                        onUpdatePrefs(prefs.copy(dynamicIslandEnabled = it))
                    }
                    CloudIosToggleRow("AssistiveTouch Menu", Icons.Rounded.Tune, CloudIosGreen, prefs.assistiveTouchEnabled, fg) {
                        onUpdatePrefs(prefs.copy(assistiveTouchEnabled = it))
                    }
                }
            }
        }

        CloudOsSettingsPage.CAMERA -> {
            item { Text("RECORD VIDEO", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
            item {
                CloudIosSectionCard(card) {
                    listOf("4K at 60 fps", "4K at 30 fps", "1080p HD at 60 fps", "1080p HD at 30 fps").forEach { fmt ->
                        CloudIosCheckRow(fmt, prefs.cameraFormat == fmt, fg) {
                            onUpdatePrefs(prefs.copy(cameraFormat = fmt))
                        }
                    }
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Grid Overlay", Icons.Rounded.CameraAlt, Color(0xFF8E8E93), prefs.cameraGrid, fg) {
                        onUpdatePrefs(prefs.copy(cameraGrid = it))
                    }
                }
            }
        }

        CloudOsSettingsPage.AIRDROP -> {
            item {
                CloudIosSectionCard(card) {
                    listOf("Receiving Off", "Contacts Only", "Everyone for 10 Minutes").forEach { mode ->
                        CloudIosCheckRow(mode, prefs.airDropMode == mode, fg) {
                            onUpdatePrefs(prefs.copy(airDropMode = mode))
                        }
                    }
                }
            }
        }

        CloudOsSettingsPage.CLOUD_GAMING -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Cloud Game Library", "$gamesCount Titles Ready", fg, sub)
                    CloudIosKeyValueRow("Network Status", hw.networkSummary, fg, sub)
                    CloudIosKeyValueRow("Free Fire & Mobile", "Direct Launch + Play Store", fg, sub)
                }
            }
            item {
                Button(
                    onClick = onOpenGames,
                    colors = ButtonDefaults.buttonColors(containerColor = CloudIosGreen),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("Open Cloud Games Library", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenAppStore, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("App Store", color = CloudIosBlue, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenPlayStore, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Play Store", color = CloudIosGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        CloudOsSettingsPage.PRIVACY -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Location Services", Icons.Rounded.LocationOn, CloudIosBlue, prefs.locationServices, fg) {
                        onUpdatePrefs(prefs.copy(locationServices = it))
                    }
                    CloudIosToggleRow("Face ID & Passcode", Icons.Rounded.Face, CloudIosGreen, prefs.faceIdUnlock, fg) {
                        onUpdatePrefs(prefs.copy(faceIdUnlock = it))
                    }
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosKeyValueRow("Session Isolation", "Active (${sessionRootDir.name})", fg, sub)
                    CloudIosKeyValueRow("Media Access", "Zero-permission Photo Picker", fg, sub)
                }
            }
            item {
                CloudIosSystemButton("Manage Android App Permissions") {
                    val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(i) }
                }
            }
        }

        CloudOsSettingsPage.ACCESSIBILITY -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("AssistiveTouch Menu", Icons.Rounded.Tune, CloudIosGreen, prefs.assistiveTouchEnabled, fg) {
                        onUpdatePrefs(prefs.copy(assistiveTouchEnabled = it))
                    }
                    CloudIosToggleRow("Bold Text", Icons.Rounded.BrightnessHigh, CloudIosBlue, prefs.boldText, fg) {
                        onUpdatePrefs(prefs.copy(boldText = it))
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Icon Display Zoom (${"%.0f".format(prefs.iconScale * 100)}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Slider(
                            value = prefs.iconScale,
                            valueRange = 0.85f..1.15f,
                            onValueChange = { onUpdatePrefs(prefs.copy(iconScale = it)) }
                        )
                    }
                }
            }
            item {
                CloudIosSystemButton("Open Android Accessibility Settings") {
                    onLaunchAndroidSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.BATTERY -> {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Battery Level: ${hw.batteryPct}%", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Box(modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF2C2C2E))) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((hw.batteryPct / 100f).coerceIn(0.04f, 1f))
                                    .background(if (prefs.lowPowerMode) Color(0xFFFFD60A) else if (hw.batteryPct > 20) CloudIosGreen else CloudIosRed)
                            )
                        }
                        Text("Maximum Capacity: 100% • ${if (hw.isCharging) "Charging" else "Peak Performance"}", color = CloudIosGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Battery Percentage", Icons.Rounded.BatteryChargingFull, CloudIosGreen, prefs.showBatteryPct, fg) {
                        onUpdatePrefs(prefs.copy(showBatteryPct = it))
                    }
                    CloudIosToggleRow("Low Power Mode", Icons.Rounded.BatteryChargingFull, Color(0xFFFFD60A), prefs.lowPowerMode, fg) {
                        onUpdatePrefs(prefs.copy(lowPowerMode = it))
                    }
                    CloudIosKeyValueRow("Temperature", "${"%.1f".format(hw.batteryTempC)} °C", fg, sub)
                    CloudIosKeyValueRow("Voltage", "${hw.batteryVoltageMv} mV", fg, sub)
                }
            }
            item {
                CloudIosSystemButton("Open Battery Usage Settings") {
                    onLaunchAndroidSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.STORAGE -> {
            item {
                val prof = prefs.romProfile
                val sessionKb = remember(sessionRootDir, probeTick) {
                    sessionRootDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } / 1024L
                }
                val total = prof.totalStorageGb
                val gamesGb = 61.2
                val mediaGb = 46.2
                val systemGb = 22.4
                val sessionGb = (sessionKb / (1024.0 * 1024.0))
                val used = (gamesGb + mediaGb + systemGb + sessionGb).coerceAtMost(total)
                val free = (total - used).coerceAtLeast(0.0)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("iPhone Storage", color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${"%.1f".format(used)} GB of ${prof.virtualStorage.replace(" NVMe", "")} Used", color = sub, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(divider)) {
                                Box(modifier = Modifier.fillMaxHeight().weight((gamesGb / total).toFloat().coerceAtLeast(0.04f)).background(CloudIosRed))
                                Box(modifier = Modifier.fillMaxHeight().weight((mediaGb / total).toFloat().coerceAtLeast(0.03f)).background(Color(0xFFFFD60A)))
                                Box(modifier = Modifier.fillMaxHeight().weight((systemGb / total).toFloat().coerceAtLeast(0.02f)).background(Color(0xFF8E8E93)))
                                Box(modifier = Modifier.fillMaxHeight().weight((free / total).toFloat().coerceAtLeast(0.10f)))
                            }
                            Text("${"%.1f".format(free)} GB Profile Free • Host Free: ${"%.1f".format(hw.availStorageGb)} GB / ${"%.1f".format(hw.totalStorageGb)} GB", color = CloudIosGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    CloudIosSectionCard(card) {
                        CloudIosKeyValueRow("Cloud Games ($gamesCount titles)", "${"%.1f".format(gamesGb)} GB", fg, sub)
                        CloudIosKeyValueRow("Photos & Media", "${"%.1f".format(mediaGb)} GB", fg, sub)
                        CloudIosKeyValueRow("${prof.iosVersionShort} System", "${"%.1f".format(systemGb)} GB", fg, sub)
                        CloudIosKeyValueRow("Isolated Session Data", "$sessionKb KB (${sessionRootDir.name})", fg, sub)
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        onClearSessionMedia()
                        onBumpProbe()
                        onStatus("Cleared session files in ${prefs.sessionId}")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CloudIosRed),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Clear Session Cache & Files", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            item {
                CloudIosSystemButton("Open Android Internal Storage") {
                    onLaunchAndroidSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.LANGUAGE -> {
            item { Text("PREFERRED LANGUAGE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
            item {
                CloudIosSectionCard(card) {
                    listOf("English", "नेपाली", "हिन्दी").forEach { lang ->
                        CloudIosCheckRow(lang, prefs.language == lang, fg) {
                            onUpdatePrefs(prefs.copy(language = lang))
                        }
                    }
                }
            }
            item { Text("REGION", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
            item {
                CloudIosSectionCard(card) {
                    listOf("Nepal", "India", "United States", "United Kingdom", "Japan").forEach { reg ->
                        CloudIosCheckRow(reg, prefs.region == reg, fg) {
                            onUpdatePrefs(prefs.copy(region = reg))
                        }
                    }
                }
            }
            item {
                CloudIosSystemButton("Open Android Language Settings") {
                    onLaunchAndroidSettings(Settings.ACTION_LOCALE_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.DATE_TIME -> {
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("24-Hour Time", Icons.Rounded.Schedule, CloudIosBlue, prefs.use24HourClock, fg) {
                        onUpdatePrefs(prefs.copy(use24HourClock = it))
                    }
                    CloudIosKeyValueRow("System 24h Format", if (DateFormat.is24HourFormat(context)) "On" else "Off", fg, sub)
                    CloudIosKeyValueRow("Time Zone", TimeZone.getDefault().id, fg, sub)
                }
            }
            item {
                CloudIosSystemButton("Open Android Date & Time") {
                    onLaunchAndroidSettings(Settings.ACTION_DATE_SETTINGS, Settings.ACTION_SETTINGS)
                }
            }
        }

        CloudOsSettingsPage.SOFTWARE_UPDATE -> {
            item {
                var checking by remember { mutableStateOf(false) }
                var checkedDone by remember { mutableStateOf(false) }
                LaunchedEffect(checking) {
                    if (checking) {
                        delay(900)
                        checking = false
                        checkedDone = true
                    }
                }
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (checking) {
                            CircularProgressIndicator(color = CloudIosBlue, modifier = Modifier.size(30.dp))
                            Text("Checking for iOS Update...", color = fg, fontSize = 14.sp)
                        } else {
                            Text(prefs.romProfile.osTag, color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (checkedDone) "${prefs.romProfile.displayName} is up to date." else "${prefs.romProfile.displayName} • Ready",
                                color = CloudIosGreen,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { checking = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CloudIosBlue),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) { Text("Check for Update", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            item {
                CloudIosSectionCard(card) {
                    CloudIosToggleRow("Automatic Updates", Icons.Rounded.CloudQueue, CloudIosBlue, prefs.autoUpdates, fg) {
                        onUpdatePrefs(prefs.copy(autoUpdates = it))
                    }
                }
            }
            item {
                var urlDraft by remember(prefs.backendUrl) { mutableStateOf(prefs.backendUrl) }
                var tokenDraft by remember(prefs.backendToken) { mutableStateOf(prefs.backendToken) }
                var checkState by remember { mutableStateOf("Optional: Connect Redroid Cloud OS Orchestrator") }
                Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Remote Cloud VM Orchestrator", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        OutlinedTextField(
                            value = urlDraft,
                            onValueChange = { urlDraft = it },
                            label = { Text("Orchestrator URL (https://...)") },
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
                                    checkState = res.fold(onSuccess = { it }, onFailure = { "Unavailable: ${it.message}" })
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CloudIosBlue),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Save & Check VM Backend", color = Color.White, fontWeight = FontWeight.Bold) }
                        Text(checkState, color = sub, fontSize = 12.sp)
                    }
                }
            }
        }

        else -> Unit
    }
}

@Composable
internal fun CloudIosSectionCard(cardColor: Color, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = cardColor, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
internal fun CloudIosIconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(color),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
internal fun CloudIosNavRow(
    title: String,
    icon: ImageVector,
    badgeColor: Color,
    value: String,
    fg: Color,
    sub: Color,
    tag: String = "",
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CloudIosIconBadge(icon, badgeColor)
        Text(title, color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (value.isNotBlank()) {
            Text(value, color = sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub, modifier = Modifier.size(18.dp))
    }
    if (showDivider) {
        HorizontalDivider(color = sub.copy(alpha = 0.16f), modifier = Modifier.padding(start = 56.dp))
    }
}

@Composable
internal fun CloudIosToggleRow(
    title: String,
    icon: ImageVector,
    badgeColor: Color,
    checked: Boolean,
    fg: Color,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CloudIosIconBadge(icon, badgeColor)
        Text(title, color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CloudIosGreen, checkedThumbColor = Color.White)
        )
    }
    if (showDivider) {
        HorizontalDivider(color = Color.Gray.copy(alpha = 0.16f), modifier = Modifier.padding(start = 56.dp))
    }
}

@Composable
internal fun CloudIosCheckRow(title: String, selected: Boolean, fg: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = fg, fontSize = 15.sp)
        if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = CloudIosBlue, modifier = Modifier.size(20.dp))
    }
    HorizontalDivider(color = Color.Gray.copy(alpha = 0.16f), modifier = Modifier.padding(start = 14.dp))
}

@Composable
internal fun CloudIosKeyValueRow(
    key: String,
    value: String,
    fg: Color,
    sub: Color,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, color = fg, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (onClick != null) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub, modifier = Modifier.size(16.dp))
        }
    }
    HorizontalDivider(color = sub.copy(alpha = 0.16f), modifier = Modifier.padding(start = 14.dp))
}

@Composable
internal fun CloudIosSystemButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = CloudIosBlue),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    ) {
        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
internal fun CloudIosToggleCard(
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
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = sub, fontSize = 11.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = CloudIosGreen, checkedThumbColor = Color.White)
            )
        }
    }
}
