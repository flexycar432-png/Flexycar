package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectedInputDevices
import com.example.ui.components.PlayVerseArtworkImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val win11CursorSwatches = listOf(
    0xFFAA00FFL, // Purple
    0xFFB8FF2CL, // Lime
    0xFFFFEA00L, // Yellow
    0xFFFF9100L, // Orange
    0xFFFF0080L, // Magenta
    0xFF00B0FFL, // Sky Blue
    0xFF00E676L  // Mint
)

private fun iconForSection(section: SettingsSection): ImageVector = when (section) {
    SettingsSection.SYSTEM -> Icons.Outlined.Computer
    SettingsSection.DEVICES -> Icons.Outlined.Bluetooth
    SettingsSection.NETWORK -> Icons.Outlined.Wifi
    SettingsSection.PERSONALIZATION -> Icons.Outlined.Brush
    SettingsSection.APPS -> Icons.Outlined.Apps
    SettingsSection.ACCOUNTS -> Icons.Outlined.PersonOutline
    SettingsSection.TIME_LANGUAGE -> Icons.Outlined.Language
    SettingsSection.GAMING -> Icons.Outlined.SportsEsports
    SettingsSection.ACCESSIBILITY -> Icons.Outlined.AccessibilityNew
    SettingsSection.PRIVACY -> Icons.Outlined.Lock
    SettingsSection.UPDATE -> Icons.Outlined.SystemUpdate
}

@Composable
internal fun WindowsSettingsApp(
    context: Context,
    palette: WinPalette,
    pcName: String,
    initialSection: SettingsSection = SettingsSection.SYSTEM,
    themeMode: PcThemeMode,
    wallpaperIndex: Int,
    cursorEnabled: Boolean,
    cursorStyle: PcCursorStyle,
    cursorColorArgb: Long,
    cursorSizeScale: Float,
    touchIndicatorEnabled: Boolean,
    focusAssistEnabled: Boolean,
    nightLightEnabled: Boolean,
    gameModeEnabled: Boolean,
    showDesktopIcons: Boolean,
    connectedDevices: ConnectedInputDevices,
    rdpUser: String,
    rdpHost: String,
    registryPolicyVisibility: String,
    onRenamePc: (String) -> Unit,
    onSelectTheme: (PcThemeMode) -> Unit,
    onSelectWallpaper: (Int) -> Unit,
    onToggleCursor: (Boolean) -> Unit,
    onSelectCursorStyle: (PcCursorStyle) -> Unit,
    onSelectCursorColor: (Long) -> Unit,
    onChangeCursorSize: (Float) -> Unit,
    onToggleTouchIndicator: (Boolean) -> Unit,
    onToggleFocusAssist: (Boolean) -> Unit,
    onToggleNightLight: (Boolean) -> Unit,
    onToggleGameMode: (Boolean) -> Unit,
    onToggleDesktopIcons: (Boolean) -> Unit,
    onRunSpeedTest: () -> Unit,
    onOpenRdp: () -> Unit,
    onOpenRegedit: () -> Unit,
    onOpenBrowser: (String) -> Unit,
    onPlayGtaDemo: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    var searchQuery by remember { mutableStateOf("") }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember(pcName) { mutableStateOf(pcName) }
    var locationAccess by remember { mutableStateOf(false) }
    var micPrivacy by remember { mutableStateOf(true) }
    var telemetryOff by remember { mutableStateOf(true) }
    var notificationsOn by remember { mutableStateOf(true) }

    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeLevel by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    val hw = remember(context) { collectDeviceHardwareStats(context) }
    val currentWallpaper = pcWallpaperOptions.getOrElse(wallpaperIndex) { pcWallpaperOptions.first() }

    val sidebarItems = remember(searchQuery) {
        if (searchQuery.isBlank()) SettingsSection.entries
        else SettingsSection.entries.filter { it.label.contains(searchQuery, true) }
    }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Left Windows 11 Settings Sidebar (Profile + Search + 11 Categories)
        Column(modifier = Modifier.width(152.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                Surface(shape = CircleShape, color = palette.accent.copy(alpha = 0.16f), modifier = Modifier.size(32.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                    }
                }
                Column {
                    Text(rdpUser.ifBlank { "Play Verse User" }, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Local Account (Demo)", fontSize = 8.sp, color = palette.textSecondary, maxLines = 1)
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Find a setting", fontSize = 9.sp) },
                trailingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(14.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().height(46.dp)
            )
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(sidebarItems, key = { "setnav_${it.name}" }) { item ->
                    val selected = item == section
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) palette.accent.copy(alpha = 0.13f) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { section = item }
                            .testTag("settings_nav_${item.name.lowercase()}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
                            Box(modifier = Modifier.width(3.dp).height(14.dp).clip(CircleShape).background(if (selected) palette.accent else Color.Transparent))
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(iconForSection(item), contentDescription = null, tint = if (selected) palette.accent else palette.textSecondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(item.label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Right Settings Detail Pane
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(section.label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)

            when (section) {
                SettingsSection.SYSTEM -> {
                    // Windows 11 System Hero Header (matching screenshot 1!)
                    Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.8.dp, palette.border)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Surface(
                                    modifier = Modifier.size(width = 70.dp, height = 42.dp),
                                    shape = RoundedCornerShape(5.dp),
                                    border = BorderStroke(2.dp, Color(0xFF1F2937))
                                ) {
                                    if (currentWallpaper.drawableRes != null) {
                                        PlayVerseArtworkImage(currentWallpaper.drawableRes, contentDescription = "PC Preview", modifier = Modifier.fillMaxSize())
                                    } else {
                                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0078D4)))
                                    }
                                }
                                Column {
                                    Text(pcName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text("Windows 11 Pro Demo • RTX 5060", fontSize = 9.sp, color = palette.textSecondary)
                                    Text(
                                        "Rename",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent,
                                        modifier = Modifier.clickable { renameDraft = pcName; showRenameDialog = true }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                QuickHeaderAction("M365", palette) { onOpenBrowser("https://www.office.com/") }
                                QuickHeaderAction("OneDrive", palette) { onOpenBrowser("https://onedrive.live.com/") }
                                QuickHeaderAction("Update", palette) { section = SettingsSection.UPDATE }
                            }
                        }
                    }

                    // System Setting Rows (Display, Sound, Notifications, Focus Assist, Power & Battery)
                    SettingsToggleCard(palette, "Display — Night Light", "Warm colors for eye comfort • ${hw.displaySummary}", nightLightEnabled, onToggleNightLight)
                    SettingsCard(palette, "Sound — Master Volume", "Volume levels & output (${(volumeLevel * 100).toInt()}%)") {
                        Slider(
                            value = volumeLevel,
                            onValueChange = {
                                volumeLevel = it
                                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                            },
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                    SettingsToggleCard(palette, "Notifications", "Alerts from apps and system", notificationsOn) { notificationsOn = it }
                    SettingsToggleCard(palette, "Focus assist", "Hide interruptions while gaming", focusAssistEnabled, onToggleFocusAssist)
                    SettingsCard(palette, "Power & battery", "Battery level: ${hw.batteryPct}% • Performance mode") {
                        LinearProgressIndicator(
                            progress = { (hw.batteryPct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (hw.batteryPct > 25) WinSuccessGreen else WinDangerRed
                        )
                    }
                    GamingRigSpecCard(palette)
                }

                SettingsSection.ACCESSIBILITY -> {
                    // Exact match to screenshot 2: Mouse pointer and touch!
                    SettingsCard(palette, "Mouse pointer style", "Choose pointer style visible across the Cloud PC desktop") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                PcCursorStyle.WHITE to "White",
                                PcCursorStyle.BLACK to "Black",
                                PcCursorStyle.INVERTED to "Inverted",
                                PcCursorStyle.CUSTOM to "Custom"
                            ).forEach { (style, label) ->
                                val sel = cursorStyle == style
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable { onSelectCursorStyle(style) }
                                        .testTag("cursor_style_${style.name.lowercase()}"),
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (sel) palette.accent.copy(alpha = 0.14f) else palette.surfaceAlt,
                                    border = BorderStroke(if (sel) 2.dp else 0.8.dp, if (sel) palette.accent else palette.border)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        MiniPointerPreview(style = style, customColor = Color(cursorColorArgb))
                                        Text(label, fontSize = 9.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = palette.textPrimary)
                                    }
                                }
                            }
                        }
                    }

                    SettingsCard(palette, "Recommended colors", "Color tint when Custom pointer style is selected") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            win11CursorSwatches.forEach { argb ->
                                val sel = cursorColorArgb == argb
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(argb))
                                        .border(if (sel) 2.5.dp else 1.dp, if (sel) palette.accent else Color.Gray, RoundedCornerShape(5.dp))
                                        .clickable {
                                            onSelectCursorColor(argb)
                                            onSelectCursorStyle(PcCursorStyle.CUSTOM)
                                        }
                                )
                            }
                        }
                    }

                    SettingsCard(palette, "Size", "Pointer scale: ${"%.1f".format(cursorSizeScale)}x") {
                        Slider(
                            value = cursorSizeScale,
                            onValueChange = onChangeCursorSize,
                            valueRange = 0.75f..2.0f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }

                    SettingsToggleCard(palette, "Custom Gaming Mouse Cursor", "Show virtual pointer inside Cloud PC", cursorEnabled, onToggleCursor)
                    SettingsToggleCard(palette, "Touch indicator", "Show a circle on the screen where you touch it", touchIndicatorEnabled, onToggleTouchIndicator)
                }

                SettingsSection.DEVICES -> {
                    SettingsCard(palette, "Connected Hardware", "Mouse: ${if (connectedDevices.hasMouse) "Yes" else "No"} • KB: ${if (connectedDevices.hasKeyboard) "Yes" else "No"}") {
                        Text("Gamepads detected: ${connectedDevices.gamepadNames.joinToString().ifEmpty { "None" }}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                    OutlinedButton(onClick = { section = SettingsSection.ACCESSIBILITY }) {
                        Text("Open Mouse pointer and touch settings", fontSize = 10.sp)
                    }
                }

                SettingsSection.NETWORK -> {
                    SettingsCard(palette, "Wi-Fi & Cloud Latency", "Check ping, jitter & download bandwidth") {
                        Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = palette.accent)) {
                            Text("Run Speed Test", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }

                SettingsSection.PERSONALIZATION -> {
                    SettingsCard(palette, "Windows Theme Mode", if (themeMode == PcThemeMode.LIGHT) "Light (Windows 11)" else "Dark Mode") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onSelectTheme(PcThemeMode.LIGHT) }, modifier = Modifier.weight(1f)) { Text("Light", fontSize = 11.sp) }
                            OutlinedButton(onClick = { onSelectTheme(PcThemeMode.DARK) }, modifier = Modifier.weight(1f)) { Text("Dark", fontSize = 11.sp) }
                        }
                    }
                    SettingsCard(palette, "Background Wallpaper", currentWallpaper.label) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            pcWallpaperOptions.forEachIndexed { idx, opt ->
                                val sel = idx == wallpaperIndex
                                Surface(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).clickable { onSelectWallpaper(idx) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (sel) palette.accent else palette.surfaceAlt
                                ) {
                                    Text(opt.label.split(" ").first(), fontSize = 9.sp, color = if (sel) Color.White else palette.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp))
                                }
                            }
                        }
                    }
                    SettingsToggleCard(palette, "Show Desktop Icons", "Display shortcuts on the left edge", showDesktopIcons, onToggleDesktopIcons)
                }

                SettingsSection.APPS -> {
                    SettingsCard(palette, "Installed PC Workspace Apps", "21 built-in tools & games") {
                        Text("Chrome, Edge, YouTube, MS Store, GTA V Stream, Games Library, Registry Editor, .EXE Runner, Code IDE, Edit Studio, Reader, This PC, Recycle Bin, Notepad, Paint, Calc, Terminal, Task Mgr, Win RDP.", fontSize = 10.sp, color = palette.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = onOpenRegedit) {
                            Text("Open Registry Editor (regedit)", fontSize = 10.sp)
                        }
                    }
                }

                SettingsSection.ACCOUNTS -> {
                    SettingsCard(palette, "Saved RDP Account", rdpUser.ifEmpty { "Not configured" }) {
                        Text("Host: ${rdpHost.ifEmpty { "None" }} — Passwords are only entered inside official Microsoft RDP.", fontSize = 10.sp, color = palette.textSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(onClick = onOpenRdp) { Text("Configure Win RDP", fontSize = 10.sp) }
                    }
                }

                SettingsSection.TIME_LANGUAGE -> {
                    val tz = remember { TimeZone.getDefault().id }
                    val now = remember { SimpleDateFormat("EEEE, MMMM d, yyyy HH:mm", Locale.getDefault()).format(Date()) }
                    SettingsCard(palette, "Date, Time & Region", now) {
                        Text("Time zone: $tz • Locale: ${Locale.getDefault().displayName}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }

                SettingsSection.GAMING -> {
                    SettingsToggleCard(palette, "Game Mode", "Prioritize 60 FPS inside Cloud PC game windows", gameModeEnabled, onToggleGameMode)
                    SettingsCard(palette, "GTA V & Steam Cloud Streaming", "Play demo inside Cloud PC or connect real PC") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = onPlayGtaDemo, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), modifier = Modifier.fillMaxWidth()) {
                                Text("Play GTA V Demo inside Cloud PC", fontSize = 11.sp, color = Color.White)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = onLaunchSteamLink, modifier = Modifier.weight(1f)) { Text("Steam Link", fontSize = 10.sp) }
                                OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight", fontSize = 10.sp) }
                            }
                        }
                    }
                }

                SettingsSection.PRIVACY -> {
                    SettingsToggleCard(palette, "Location Services", "Demo workspace keeps device location private", locationAccess) { locationAccess = it }
                    SettingsToggleCard(palette, "Microphone & Camera Indicator", "Show privacy notice when web apps request media", micPrivacy) { micPrivacy = it }
                    SettingsToggleCard(palette, "Diagnostic Telemetry Off", "No passwords or personal browsing logs stored", telemetryOff) { telemetryOff = it }
                    SettingsCard(palette, "Registry Policy Link", "SettingsPageVisibility = $registryPolicyVisibility") {
                        OutlinedButton(onClick = onOpenRegedit) { Text("Edit in Registry Editor", fontSize = 10.sp) }
                    }
                }

                SettingsSection.UPDATE -> {
                    SettingsCard(palette, "Windows Update — Up to date", "Play Verse Cloud PC v1.0 (24H2 Demo Workspace)") {
                        Text("Last checked: just now. For real Windows 10/11 OS updates & native .exe apps, connect your PC via Win RDP.", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = palette.card,
            title = { Text("Rename your PC", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("PC Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onRenamePc(renameDraft); showRenameDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun QuickHeaderAction(label: String, palette: WinPalette, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = palette.surfaceAlt,
        border = BorderStroke(0.6.dp, palette.border),
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick)
    ) {
        Text(label, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = palette.accent, modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
    }
}

@Composable
private fun MiniPointerPreview(style: PcCursorStyle, customColor: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (style == PcCursorStyle.INVERTED) Color(0xFF1A1A1A) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width; val h = size.height
            val p = Path().apply {
                moveTo(w * 0.15f, h * 0.1f)
                lineTo(w * 0.15f, h * 0.85f)
                lineTo(w * 0.38f, h * 0.65f)
                lineTo(w * 0.56f, h * 0.92f)
                lineTo(w * 0.68f, h * 0.84f)
                lineTo(w * 0.50f, h * 0.58f)
                lineTo(w * 0.80f, h * 0.58f)
                close()
            }
            val fill = when (style) {
                PcCursorStyle.WHITE -> Color.White
                PcCursorStyle.BLACK -> Color(0xFF1A1A1A)
                PcCursorStyle.INVERTED -> Color.White
                PcCursorStyle.CUSTOM -> customColor
            }
            val stroke = if (style == PcCursorStyle.BLACK) Color.White else Color(0xFF1A1A1A)
            drawPath(p, color = fill)
            drawPath(p, color = stroke, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun SettingsCard(palette: WinPalette, title: String, subtitle: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.8.dp, palette.border)) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Text(subtitle, fontSize = 9.sp, color = palette.textSecondary)
            content()
        }
    }
}

@Composable
private fun SettingsToggleCard(palette: WinPalette, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.8.dp, palette.border)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text(subtitle, fontSize = 9.sp, color = palette.textSecondary)
            }
            Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = palette.accent))
        }
    }
}
