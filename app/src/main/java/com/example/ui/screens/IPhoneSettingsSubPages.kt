package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.HostStatusState
import com.example.data.model.SteamConnectionState

internal val IosBlue = Color(0xFF0A84FF)
internal val IosGreen = Color(0xFF30D158)
internal val IosRed = Color(0xFFFF453A)
internal val IosAmber = Color(0xFFFF9F0A)

@Composable
internal fun IosSecondarySettingsContent(
    page: IosSettingsPage,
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
    onNavigate: (IosSettingsPage) -> Unit,
    onRunSpeedTest: () -> Unit,
    onOpenHostDialog: () -> Unit,
    onOpenGames: () -> Unit
) {
    val isDark = iosPrefs.isDark
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)
    val sep = if (isDark) Color(0xFF38383A) else Color(0xFFE5E5EA)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (page) {
            IosSettingsPage.WIFI -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Wi-Fi", Icons.Rounded.Wifi, IosBlue, iosPrefs.wifiEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(wifiEnabled = it, airplaneMode = if (it) false else iosPrefs.airplaneMode))
                        }
                    }
                }
                if (iosPrefs.wifiEnabled) {
                    item { Text("NETWORKS (DEMO)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                    item {
                        IosSectionCard(card) {
                            listOf("PlayVerse-5G-Ultra", "Home-Fiber-6E", "CloudGaming-LowPing", "Cafe-WiFi-Guest").forEach { net ->
                                IosCheckRow(net, iosPrefs.selectedWifi == net, fg) {
                                    onUpdatePrefs(iosPrefs.copy(selectedWifi = net))
                                }
                            }
                        }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosKeyValueRow("Host Status", when (hostStatus) {
                            is HostStatusState.Online -> "Online (${hostStatus.latencyMs}ms)"
                            is HostStatusState.Checking -> "Checking..."
                            else -> "Demo Mode"
                        }, fg, sub)
                    }
                }
                item {
                    Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = IosBlue), modifier = Modifier.fillMaxWidth()) {
                        Text("Run Network Speed Test", color = Color.White)
                    }
                }
            }

            IosSettingsPage.BLUETOOTH -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Bluetooth", Icons.Rounded.Bluetooth, IosBlue, iosPrefs.bluetoothEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(bluetoothEnabled = it))
                        }
                    }
                }
                item { Text("MY DEVICES", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        IosKeyValueRow("AirPods Pro 3 (Demo)", if (iosPrefs.bluetoothEnabled) "Connected" else "Off", fg, sub)
                        IosKeyValueRow("Mouse", if (connectedDevices.hasMouse) "Connected" else "Touch Mode", fg, sub)
                        IosKeyValueRow("Keyboard", if (connectedDevices.hasKeyboard) "Connected" else "On-Screen", fg, sub)
                        IosKeyValueRow("Controller / Gamepad", if (connectedDevices.hasGamepad) "Connected" else "Ready", fg, sub)
                    }
                }
            }

            IosSettingsPage.CELLULAR -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Cellular Data", Icons.Rounded.CellTower, IosGreen, iosPrefs.cellularEnabled && !iosPrefs.airplaneMode, fg) {
                            onUpdatePrefs(iosPrefs.copy(cellularEnabled = it))
                        }
                        IosKeyValueRow("Carrier", if (iosPrefs.airplaneMode) "No Service" else IosDemoSpecs.CARRIER_NAME, fg, sub)
                    }
                }
                item { Text("VOICE & DATA", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("5G On", "5G Auto", "LTE").forEach { mode ->
                            IosCheckRow(mode, iosPrefs.cellularMode == mode, fg) {
                                onUpdatePrefs(iosPrefs.copy(cellularMode = mode))
                            }
                        }
                    }
                }
            }

            IosSettingsPage.HOTSPOT -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Allow Others to Join", Icons.Rounded.WifiTethering, IosGreen, iosPrefs.hotspotEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(hotspotEnabled = it))
                        }
                    }
                }
                item {
                    var nameDraft by remember(iosPrefs.hotspotName) { mutableStateOf(iosPrefs.hotspotName) }
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Hotspot Name (Demo UI)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { onUpdatePrefs(iosPrefs.copy(hotspotName = nameDraft.trim().ifEmpty { "iPhone 18 Pro Hotspot" })) }, colors = ButtonDefaults.buttonColors(containerColor = IosBlue)) {
                                Text("Save Name", color = Color.White)
                            }
                        }
                    }
                }
            }

            IosSettingsPage.NOTIFICATIONS -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Allow Notifications", Icons.Rounded.Notifications, IosRed, iosPrefs.notificationsEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(notificationsEnabled = it))
                        }
                    }
                }
                item { Text("SHOW PREVIEWS", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("Always", "When Unlocked", "Never").forEach { opt ->
                            IosCheckRow(opt, iosPrefs.notificationPreview == opt, fg) {
                                onUpdatePrefs(iosPrefs.copy(notificationPreview = opt))
                            }
                        }
                    }
                }
            }

            IosSettingsPage.SOUNDS -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Silent Mode", Icons.Rounded.VolumeOff, IosRed, iosPrefs.silentMode, fg) {
                            onUpdatePrefs(iosPrefs.copy(silentMode = it))
                        }
                        IosToggleRow("System Haptics", Icons.Rounded.VolumeUp, IosRed, iosPrefs.hapticsEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(hapticsEnabled = it))
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("RINGTONE & MEDIA VOLUME (${(volumeFraction * 100).toInt()}%)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Slider(value = volumeFraction, onValueChange = onVolumeChange, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosBlue))
                        }
                    }
                }
                item { Text("RINGTONE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("Reflection", "Radial", "Beacon", "Chimes", "Play Verse Tone").forEach { tone ->
                            IosCheckRow(tone, iosPrefs.ringtoneName == tone, fg) {
                                onUpdatePrefs(iosPrefs.copy(ringtoneName = tone))
                            }
                        }
                    }
                }
            }

            IosSettingsPage.FOCUS -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Enable Focus", Icons.Rounded.DoNotDisturbOn, Color(0xFF5E5CE6), iosPrefs.focusEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(focusEnabled = it))
                        }
                    }
                }
                item { Text("SELECT MODE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("Do Not Disturb", "Gaming", "Work", "Sleep").forEach { mode ->
                            IosCheckRow(mode, iosPrefs.focusMode == mode, fg) {
                                onUpdatePrefs(iosPrefs.copy(focusMode = mode, focusEnabled = true))
                            }
                        }
                    }
                }
            }

            IosSettingsPage.SCREEN_TIME -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Track Screen Time", Icons.Rounded.HourglassTop, Color(0xFF5E5CE6), iosPrefs.screenTimeEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(screenTimeEnabled = it))
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DAILY AVERAGE (DEMO)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("3h 42m today", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(sep)) {
                                Box(modifier = Modifier.fillMaxHeight().weight(0.45f).background(IosBlue))
                                Box(modifier = Modifier.fillMaxHeight().weight(0.30f).background(IosGreen))
                                Box(modifier = Modifier.fillMaxHeight().weight(0.15f).background(IosAmber))
                                Box(modifier = Modifier.fillMaxHeight().weight(0.10f).background(Color(0xFF5E5CE6)))
                            }
                            Text("Gaming 1h 40m • Safari 1h 05m • YouTube 35m • Other 22m", color = sub, fontSize = 11.sp)
                        }
                    }
                }
            }

            IosSettingsPage.DISPLAY -> {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("APPEARANCE", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AppearanceCard("Light", !isDark, Modifier.weight(1f)) { onUpdatePrefs(iosPrefs.copy(isDark = false)) }
                                AppearanceCard("Dark", isDark, Modifier.weight(1f)) { onUpdatePrefs(iosPrefs.copy(isDark = true)) }
                            }
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("BRIGHTNESS (${((1f - brightnessDim) * 100).toInt()}%)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Slider(value = 1f - brightnessDim, onValueChange = { onBrightnessDimChange((1f - it).coerceIn(0f, 0.6f)) }, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosBlue))
                        }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("True Tone", Icons.Rounded.BrightnessHigh, IosAmber, iosPrefs.trueToneEnabled, fg) { onUpdatePrefs(iosPrefs.copy(trueToneEnabled = it)) }
                        IosToggleRow("Night Shift (Warm)", Icons.Rounded.DarkMode, Color(0xFFFF7A00), iosPrefs.nightShiftEnabled, fg) { onUpdatePrefs(iosPrefs.copy(nightShiftEnabled = it)) }
                        IosToggleRow("Always-On Display", Icons.Rounded.DarkMode, IosBlue, iosPrefs.alwaysOnDisplay, fg) { onUpdatePrefs(iosPrefs.copy(alwaysOnDisplay = it)) }
                        IosNavRow("Wallpaper", Icons.Rounded.Wallpaper, Color(0xFF32ADE6), iosPrefs.wallpaper.label, fg, sub) { onNavigate(IosSettingsPage.WALLPAPER) }
                    }
                }
                item { Text("AUTO-LOCK", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("30 Seconds", "1 Minute", "2 Minutes", "5 Minutes", "Never").forEach { opt ->
                            IosCheckRow(opt, iosPrefs.autoLockOption == opt, fg) { onUpdatePrefs(iosPrefs.copy(autoLockOption = opt)) }
                        }
                    }
                }
            }

            IosSettingsPage.WALLPAPER -> {
                item { Text("iPhone 18 Pro Titanium Wallpapers", color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(IPhoneWallpaper.entries) { wp ->
                            val selected = iosPrefs.wallpaper == wp
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.clickable { onUpdatePrefs(iosPrefs.copy(wallpaper = wp)) }
                            ) {
                                Box(
                                    modifier = Modifier.width(108.dp).height(190.dp).clip(RoundedCornerShape(18.dp))
                                        .border(if (selected) 3.dp else 1.dp, if (selected) IosBlue else sep, RoundedCornerShape(18.dp))
                                ) { IPhoneTitaniumWallpaper(wp) }
                                Text(wp.label, color = if (selected) IosBlue else fg, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            IosSettingsPage.BATTERY -> {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Battery Level: $batteryPct%", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Box(modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF2C2C2E))) {
                                Box(
                                    modifier = Modifier.fillMaxHeight().fillMaxWidth(batteryPct / 100f)
                                        .background(if (iosPrefs.lowPowerMode) Color(0xFFFFD60A) else if (batteryPct > 20) IosGreen else IosRed)
                                )
                            }
                            Text("Maximum Capacity: ${IosDemoSpecs.BATTERY_HEALTH_PCT}% • Peak Performance", color = IosGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Battery Percentage", Icons.Rounded.BatteryChargingFull, IosGreen, iosPrefs.showBatteryPct, fg) { onUpdatePrefs(iosPrefs.copy(showBatteryPct = it)) }
                        IosToggleRow("Low Power Mode", Icons.Rounded.BatteryChargingFull, Color(0xFFFFD60A), iosPrefs.lowPowerMode, fg) { onUpdatePrefs(iosPrefs.copy(lowPowerMode = it)) }
                    }
                }
            }

            IosSettingsPage.CAMERA -> {
                item { Text("RECORD VIDEO", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        listOf("4K at 60 fps", "4K at 30 fps", "1080p HD at 60 fps", "1080p HD at 30 fps").forEach { fmt ->
                            IosCheckRow(fmt, iosPrefs.cameraFormat == fmt, fg) { onUpdatePrefs(iosPrefs.copy(cameraFormat = fmt)) }
                        }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Grid", Icons.Rounded.CameraAlt, Color(0xFF8E8E93), iosPrefs.cameraGrid, fg) { onUpdatePrefs(iosPrefs.copy(cameraGrid = it)) }
                    }
                }
            }

            IosSettingsPage.PRIVACY -> {
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Location Services", Icons.Rounded.LocationOn, IosBlue, iosPrefs.locationServices, fg) { onUpdatePrefs(iosPrefs.copy(locationServices = it)) }
                        IosToggleRow("Face ID Unlock (Demo)", Icons.Rounded.Face, IosGreen, iosPrefs.faceIdUnlock, fg) { onUpdatePrefs(iosPrefs.copy(faceIdUnlock = it)) }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Demo Profile Transparency", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("All iOS 18 specs (iPhone 18 Pro, 512 GB, Apple A19 Pro, 12 GB RAM, iOS 18.4) are a local Demo Profile for UI exploration. Play Verse never collects or stores Apple ID, Steam, or Windows passwords.", color = sub, fontSize = 12.sp)
                        }
                    }
                }
            }

            IosSettingsPage.CLOUD_GAMES -> {
                item {
                    IosSectionCard(card) {
                        IosKeyValueRow("Catalog Games", "$gamesCount Titles", fg, sub)
                        IosKeyValueRow("Steam Status", when (steamState) {
                            is SteamConnectionState.Connected -> "Connected (${steamState.ownedCount})"
                            is SteamConnectionState.Syncing -> "Syncing..."
                            else -> "Ready via Steam Link"
                        }, fg, sub)
                    }
                }
                item {
                    Button(onClick = onOpenGames, colors = ButtonDefaults.buttonColors(containerColor = IosGreen), modifier = Modifier.fillMaxWidth()) {
                        Text("Open All Cloud Games", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenHostDialog, modifier = Modifier.fillMaxWidth()) {
                        Text("Pair Real Cloud PC / Sunshine Host", color = IosBlue)
                    }
                }
            }

            IosSettingsPage.ACCESSIBILITY -> {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Display Zoom & Icon Scale (${(iosPrefs.iconScale * 100).toInt()}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Slider(value = iosPrefs.iconScale, onValueChange = { onUpdatePrefs(iosPrefs.copy(iconScale = it.coerceIn(0.84f, 1.16f))) }, valueRange = 0.84f..1.16f, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosBlue))
                        }
                    }
                }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("AssistiveTouch", Icons.Rounded.Tune, IosGreen, iosPrefs.assistiveTouchEnabled, fg) { onUpdatePrefs(iosPrefs.copy(assistiveTouchEnabled = it)) }
                        IosToggleRow("Bold Text", Icons.Rounded.BrightnessHigh, IosBlue, iosPrefs.boldText, fg) { onUpdatePrefs(iosPrefs.copy(boldText = it)) }
                    }
                }
            }
            IosSettingsPage.CONTROL_CENTER -> {
                item { Text("ACCESS", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Swipe Down from Top", Icons.Rounded.SwipeDown, IosBlue, iosPrefs.swipeDownCcEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(swipeDownCcEnabled = it))
                        }
                        IosToggleRow("Status Bar Button", Icons.Rounded.Tune, Color(0xFF636366), iosPrefs.showCcInStatusBar, fg) {
                            onUpdatePrefs(iosPrefs.copy(showCcInStatusBar = it))
                        }
                        IosToggleRow("Dynamic Island Notch", Icons.Rounded.DarkMode, Color(0xFF5E5CE6), iosPrefs.dynamicIslandEnabled, fg) {
                            onUpdatePrefs(iosPrefs.copy(dynamicIslandEnabled = it))
                        }
                    }
                }
                item { Text("INCLUDED CONTROLS", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp)) }
                item {
                    IosSectionCard(card) {
                        IosToggleRow("Flashlight (Real Torch)", Icons.Rounded.FlashlightOn, IosAmber, iosPrefs.showFlashlightInCc, fg) {
                            onUpdatePrefs(iosPrefs.copy(showFlashlightInCc = it))
                        }
                        IosToggleRow("Now Playing Card", Icons.Rounded.MusicNote, IosRed, iosPrefs.showMediaInCc, fg) {
                            onUpdatePrefs(iosPrefs.copy(showMediaInCc = it))
                        }
                        IosToggleRow("Rotation Lock", Icons.Rounded.Check, IosGreen, iosPrefs.orientationLocked, fg) {
                            onUpdatePrefs(iosPrefs.copy(orientationLocked = it))
                        }
                    }
                }
            }
            else -> Unit
        }
        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
internal fun IosSectionCard(cardColor: Color, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = cardColor, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
internal fun IosIconBadge(icon: ImageVector, color: Color) {
    Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(color), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

@Composable
internal fun IosNavRow(title: String, icon: ImageVector, badgeColor: Color, value: String, fg: Color, sub: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IosIconBadge(icon, badgeColor)
        Text(title, color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (value.isNotBlank()) Text(value, color = sub, fontSize = 13.sp, maxLines = 1)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(color = sub.copy(alpha = 0.16f), modifier = Modifier.padding(start = 54.dp))
}

@Composable
internal fun IosToggleRow(title: String, icon: ImageVector, badgeColor: Color, checked: Boolean, fg: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IosIconBadge(icon, badgeColor)
        Text(title, color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = IosGreen, checkedThumbColor = Color.White))
    }
    HorizontalDivider(color = Color.Gray.copy(alpha = 0.16f), modifier = Modifier.padding(start = 54.dp))
}

@Composable
internal fun IosCheckRow(title: String, selected: Boolean, fg: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = fg, fontSize = 15.sp)
        if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = IosBlue, modifier = Modifier.size(20.dp))
    }
    HorizontalDivider(color = Color.Gray.copy(alpha = 0.16f), modifier = Modifier.padding(start = 14.dp))
}

@Composable
internal fun IosKeyValueRow(key: String, value: String, fg: Color, sub: Color, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, color = fg, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = sub, fontSize = 12.sp, maxLines = 1)
            if (onClick != null) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub, modifier = Modifier.size(16.dp))
        }
    }
    HorizontalDivider(color = sub.copy(alpha = 0.16f), modifier = Modifier.padding(start = 14.dp))
}

@Composable
internal fun StorageLegendDot(label: String, color: Color, textColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, color = textColor, fontSize = 10.sp)
    }
}

@Composable
internal fun AppearanceCard(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (label == "Dark") Color(0xFF0A0C10) else Color(0xFFF2F2F7),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) IosBlue else Color.Gray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = if (label == "Dark") Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
