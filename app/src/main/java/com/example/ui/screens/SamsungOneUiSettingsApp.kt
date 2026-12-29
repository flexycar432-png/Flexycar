package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

internal enum class SamsungSettingsPage(val title: String) {
    ROOT("Settings"),
    CONNECTIONS("Connections"),
    DISPLAY("Display & Wallpaper"),
    SOUNDS("Sounds & Vibration"),
    DEVICE_CARE("Device Care"),
    ACCESSIBILITY("Accessibility & Assistive"),
    ABOUT_PHONE("About Phone")
}

@Composable
internal fun SamsungOneUiSettingsApp(
    samPrefs: SamsungRomPrefs,
    initialPage: SamsungSettingsPage = SamsungSettingsPage.ROOT,
    volumeFraction: Float,
    brightnessFraction: Float,
    batteryPct: Int,
    gamesCount: Int,
    onUpdatePrefs: (SamsungRomPrefs) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenGames: () -> Unit
) {
    var page by remember(initialPage) { mutableStateOf(initialPage) }
    val isDark = samPrefs.isDark
    val bg = if (isDark) Color(0xFF010205) else Color(0xFFF3F4F8)
    val card = if (isDark) Color(0xFF171A24) else Color.White
    val fg = if (isDark) Color.White else Color(0xFF111827)
    val sub = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accent = Color(samPrefs.model.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        // One UI Large-Header Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (page != SamsungSettingsPage.ROOT) {
                IconButton(onClick = { page = SamsungSettingsPage.ROOT }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = fg)
                }
            }
            Text(
                text = page.title,
                color = fg,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = if (page == SamsungSettingsPage.ROOT) 10.dp else 0.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (page) {
                SamsungSettingsPage.ROOT -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = card,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { page = SamsungSettingsPage.ABOUT_PHONE }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = accent)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(samPrefs.model.displayName, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("${samPrefs.model.oneUiVersion} • ${samPrefs.model.androidVersion} ROM", color = sub, fontSize = 12.sp)
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
                            }
                        }
                    }
                    item {
                        OneUiCard(card) {
                            OneUiRow("Connections", "Wi-Fi, Bluetooth, Hotspot", Icons.Rounded.Wifi, Color(0xFF3B82F6), fg, sub) {
                                page = SamsungSettingsPage.CONNECTIONS
                            }
                            OneUiRow("Display & Wallpaper", "${if (samPrefs.motionSmoothness120Hz) "120Hz" else "60Hz"} • ${samPrefs.wallpaper.label}", Icons.Rounded.Wallpaper, Color(0xFF22C55E), fg, sub) {
                                page = SamsungSettingsPage.DISPLAY
                            }
                            OneUiRow("Sounds & Vibration", "${samPrefs.soundMode} • Volume ${(volumeFraction * 100).toInt()}%", Icons.Rounded.VolumeUp, Color(0xFF8B5CF6), fg, sub) {
                                page = SamsungSettingsPage.SOUNDS
                            }
                        }
                    }
                    item {
                        OneUiCard(card) {
                            OneUiRow("Device Care", "RAM, Storage & Battery $batteryPct%", Icons.Rounded.Memory, Color(0xFF0EA5E9), fg, sub) {
                                page = SamsungSettingsPage.DEVICE_CARE
                            }
                            OneUiRow("Accessibility & Assistive", if (samPrefs.assistiveMenuEnabled) "Assistant Menu ON" else "Assistant Menu OFF", Icons.Rounded.AccessibilityNew, Color(0xFF10B981), fg, sub) {
                                page = SamsungSettingsPage.ACCESSIBILITY
                            }
                            OneUiRow("About Phone (S26 / S23 Ultra)", samPrefs.model.modelNumber, Icons.Rounded.PhoneAndroid, accent, fg, sub) {
                                page = SamsungSettingsPage.ABOUT_PHONE
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = onOpenGames,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Gaming Hub ($gamesCount Games)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                SamsungSettingsPage.CONNECTIONS -> {
                    item {
                        OneUiCard(card) {
                            OneUiToggle("Wi-Fi", Icons.Rounded.Wifi, Color(0xFF3B82F6), samPrefs.wifiEnabled, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(wifiEnabled = it, airplaneMode = false))
                            }
                            OneUiToggle("Bluetooth", Icons.Rounded.Tune, Color(0xFF0EA5E9), samPrefs.bluetoothEnabled, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(bluetoothEnabled = it))
                            }
                            OneUiToggle("Mobile Hotspot", Icons.Rounded.Wifi, Color(0xFF8B5CF6), samPrefs.hotspotEnabled, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(hotspotEnabled = it))
                            }
                        }
                    }
                }

                SamsungSettingsPage.DISPLAY -> {
                    item {
                        OneUiCard(card) {
                            OneUiToggle("Dark Mode", Icons.Rounded.DarkMode, accent, samPrefs.isDark, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(isDark = it))
                            }
                            OneUiToggle("120Hz Adaptive Smoothness", Icons.Rounded.BrightnessHigh, Color(0xFF22C55E), samPrefs.motionSmoothness120Hz, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(motionSmoothness120Hz = it))
                            }
                            OneUiToggle("Eye Comfort Shield", Icons.Rounded.BrightnessHigh, Color(0xFFF59E0B), samPrefs.eyeComfortShield, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(eyeComfortShield = it))
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Screen Brightness (${(brightnessFraction * 100).toInt()}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Slider(value = brightnessFraction, onValueChange = onBrightnessChange, colors = SliderDefaults.colors(activeTrackColor = accent))
                            }
                        }
                    }
                    item {
                        Text("Galaxy Ultra Wallpapers", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(SamsungWallpaper.entries) { wp ->
                                val selected = samPrefs.wallpaper == wp
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.clickable { onUpdatePrefs(samPrefs.copy(wallpaper = wp)) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(96.dp)
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(if (selected) 3.dp else 1.dp, if (selected) accent else sub.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    ) {
                                        SamsungGalaxyWallpaper(wp)
                                    }
                                    Text(wp.label, color = if (selected) accent else fg, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }

                SamsungSettingsPage.SOUNDS -> {
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Media Volume (${(volumeFraction * 100).toInt()}%)", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Slider(value = volumeFraction, onValueChange = onVolumeChange, colors = SliderDefaults.colors(activeTrackColor = accent))
                                Text("Sound Profile: ${samPrefs.soundMode}", color = sub, fontSize = 12.sp)
                            }
                        }
                    }
                }

                SamsungSettingsPage.DEVICE_CARE -> {
                    item {
                        var optimizing by remember { mutableStateOf(false) }
                        LaunchedEffect(optimizing) {
                            if (optimizing) {
                                delay(1100)
                                optimizing = false
                                onUpdatePrefs(samPrefs.copy(ramOptimizedBonusGb = 2.4f))
                            }
                        }
                        Surface(shape = RoundedCornerShape(22.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (samPrefs.ramOptimizedBonusGb > 0f) "100 / 100 • Great" else "92 / 100 • Good",
                                    color = Color(0xFF22C55E),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text("Memory: ${samPrefs.model.ramLabel} • Storage: ${samPrefs.model.storageLabel}", color = sub, fontSize = 12.sp)
                                LinearProgressIndicator(
                                    progress = { if (samPrefs.ramOptimizedBonusGb > 0f) 0.38f else 0.64f },
                                    color = accent,
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                                )
                                Text("Real Device Battery: $batteryPct% • Game Booster ${if (samPrefs.gameBoosterOn) "Active" else "Off"}", color = fg, fontSize = 12.sp)
                                Button(
                                    onClick = { optimizing = true },
                                    enabled = !optimizing,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    if (optimizing) {
                                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Optimizing Memory...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("Optimize Now", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                SamsungSettingsPage.ACCESSIBILITY -> {
                    item {
                        OneUiCard(card) {
                            OneUiToggle("Assistant Menu (AssistiveTouch)", Icons.Rounded.AccessibilityNew, Color(0xFF22C55E), samPrefs.assistiveMenuEnabled, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(assistiveMenuEnabled = it))
                            }
                            OneUiToggle("Samsung Edge Panel", Icons.Rounded.Tune, accent, samPrefs.edgePanelEnabled, fg, accent) {
                                onUpdatePrefs(samPrefs.copy(edgePanelEnabled = it))
                            }
                        }
                    }
                }

                SamsungSettingsPage.ABOUT_PHONE -> {
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Switch Galaxy Model", color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SamsungDeviceModel.entries.forEach { mdl ->
                                        val selected = samPrefs.model == mdl
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (selected) Color(mdl.accentHex) else Color.Transparent,
                                            border = BorderStroke(1.dp, if (selected) Color(mdl.accentHex) else sub.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable { onUpdatePrefs(samPrefs.copy(model = mdl)) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (selected) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text(mdl.shortLabel, color = if (selected) Color.Black else fg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        OneUiCard(card) {
                            OneUiSpecRow("Device Name", samPrefs.model.displayName, fg, sub)
                            OneUiSpecRow("Model Number", samPrefs.model.modelNumber, fg, sub)
                            OneUiSpecRow("One UI Version", samPrefs.model.oneUiVersion, fg, sub)
                            OneUiSpecRow("Android Version", samPrefs.model.androidVersion, fg, sub)
                            OneUiSpecRow("Processor", samPrefs.model.chipset, fg, sub)
                            OneUiSpecRow("Memory / Storage", "${samPrefs.model.ramLabel} • ${samPrefs.model.storageLabel}", fg, sub)
                            OneUiSpecRow("Display", samPrefs.model.displaySpec, fg, sub)
                            OneUiSpecRow("Host Device", "${Build.MANUFACTURER} ${Build.MODEL}", fg, sub)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun OneUiCard(cardColor: Color, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(22.dp), color = cardColor, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
private fun OneUiRow(title: String, subtitle: String, icon: ImageVector, badge: Color, fg: Color, sub: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(badge),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = sub, fontSize = 11.sp)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = sub)
    }
    HorizontalDivider(color = sub.copy(alpha = 0.14f), modifier = Modifier.padding(start = 62.dp))
}

@Composable
private fun OneUiToggle(title: String, icon: ImageVector, badge: Color, checked: Boolean, fg: Color, accent: Color, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(badge),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Text(title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color.White)
        )
    }
    HorizontalDivider(color = Color.Gray.copy(alpha = 0.14f), modifier = Modifier.padding(start = 62.dp))
}

@Composable
private fun OneUiSpecRow(key: String, value: String, fg: Color, sub: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(value, color = sub, fontSize = 12.sp)
    }
    HorizontalDivider(color = sub.copy(alpha = 0.14f), modifier = Modifier.padding(start = 16.dp))
}
