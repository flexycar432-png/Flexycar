package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DoNotDisturb
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.cloudpc.CloudPcDisplaySettings
import com.example.data.cloudpc.CloudPcInputDeviceStatus
import com.example.data.cloudpc.CloudPcWallpaperPreset
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.WindowsSettingsCategory
import com.example.data.cloudpc.WindowsVersion

private val WinAccentPalette = listOf(
    0xFF00A4EFL, // Windows Azure
    0xFF3B82F6L, // Classic Blue
    0xFF8B5CF6L, // Fluent Purple
    0xFFEC4899L, // Rose
    0xFF10B981L, // Emerald
    0xFFF59E0BL, // Amber
    0xFFEF4444L  // Crimson
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WindowsSettingsWindowContent(
    ownerTag: String,
    config: RealCloudPcBackendConfig,
    settings: CloudPcDisplaySettings,
    inputDevices: CloudPcInputDeviceStatus,
    onSelectWindowsVersion: (WindowsVersion) -> Unit,
    onUpdateSettings: ((CloudPcDisplaySettings) -> CloudPcDisplaySettings) -> Unit,
    onOpenConfigDialog: () -> Unit,
    onRefreshInputDevices: () -> Unit,
    onOpenGaming: () -> Unit,
    onOpenStorage: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateSettings {
                it.copy(
                    wallpaperPresetId = CloudPcWallpaperPreset.CUSTOM_PHOTO.id,
                    customWallpaperUri = uri.toString(),
                    backgroundMode = "Picture"
                )
            }
        }
    }

    val isDark = settings.isDarkMode
    val accent = Color(settings.accentColorHex)
    val bg = if (isDark) Color(0xFF121521) else Color(0xFFF3F6FA)
    val cardBg = if (isDark) Color(0xFF1A1F31) else Color.White
    val border = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFD3DAE5)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    val filteredCategories = remember(search) {
        if (search.isBlank()) WindowsSettingsCategory.entries
        else WindowsSettingsCategory.entries.filter { it.label.contains(search, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("win_settings_root"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // User Header + Find a setting (Screenshots 1 & 5)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(ownerTag.ifBlank { "Cloud PC User" }, color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Local Account • ${config.preferredWindows.label}", color = textMuted, fontSize = 10.sp)
            }
            Button(
                onClick = onOpenConfigDialog,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.height(40.dp)
            ) {
                Text("Backend", fontSize = 11.sp, color = Color.White)
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Find a setting", fontSize = 11.sp, color = textMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = textMuted, modifier = Modifier.size(16.dp)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = border,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            ),
            modifier = Modifier.fillMaxWidth().testTag("win_settings_search")
        )

        // Category Rail (scrollable pill tabs matching Screenshots 1 & 5)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filteredCategories.forEach { cat ->
                val selected = settings.activeSettingsCategory == cat
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) accent.copy(alpha = 0.22f) else cardBg,
                    border = BorderStroke(0.8.dp, if (selected) accent else border),
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onUpdateSettings { it.copy(activeSettingsCategory = cat) } }
                        .testTag("win_settings_cat_${cat.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(categoryIcon(cat), contentDescription = null, tint = if (selected) accent else textMuted, modifier = Modifier.size(15.dp))
                        Text(cat.label, color = if (selected) textPrimary else textMuted, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }

        HorizontalDivider(color = border)

        when (settings.activeSettingsCategory) {
            WindowsSettingsCategory.DISPLAY -> {
                var selectedMonitor by remember { mutableIntStateOf(1) }
                var displayIdentifyText by remember { mutableStateOf<String?>(null) }

                Text("System › Display", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                // Windows 10 Rearrange your displays (1 | 2 monitor diagram)
                SettingCard(cardBg, border) {
                    Text("Rearrange your displays", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Select a display below to change the settings for it. Press and hold or drag to rearrange.",
                        color = textMuted,
                        fontSize = 10.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) Color(0xFF101420) else Color(0xFFE7ECF4),
                        border = BorderStroke(0.8.dp, border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (selectedMonitor == 1) accent else Color(0xFF64748B),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { selectedMonitor = 1 }
                                    .testTag("display_monitor_1")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("1", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (selectedMonitor == 2) accent else Color(0xFF94A3B8),
                                border = BorderStroke(1.5.dp, if (selectedMonitor == 2) Color.White else border),
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { selectedMonitor = 2 }
                                    .testTag("display_monitor_2")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("2", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                displayIdentifyText = "Display $selectedMonitor active • ${settings.targetResolution} @ ${settings.targetFps}Hz"
                            },
                            modifier = Modifier.height(48.dp).testTag("display_identify_btn")
                        ) {
                            Text("Identify", color = textPrimary, fontSize = 11.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                onRefreshInputDevices()
                                displayIdentifyText = "Detected virtual remote display ($selectedMonitor): ${settings.multipleDisplaysMode}"
                            },
                            modifier = Modifier.height(48.dp).testTag("display_detect_btn")
                        ) {
                            Text("Detect", color = textPrimary, fontSize = 11.sp)
                        }
                    }
                    if (!displayIdentifyText.isNullOrBlank()) {
                        Text(displayIdentifyText.orEmpty(), color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Color & Night light (from Screenshot 1 bottom-right card)
                SettingCard(cardBg, border) {
                    Text("Color", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    SettingToggle("Night light", settings.nightLightEnabled, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(nightLightEnabled = v) }
                    }
                    Text(
                        "Display warmer colors to help block blue light on your Cloud PC workspace.",
                        color = textMuted,
                        fontSize = 10.sp
                    )
                }

                Text("Scale and layout", color = textMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

                SettingCard(cardBg, border) {
                    Text("Change the size of text, apps, and other items", color = textPrimary, fontSize = 11.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(100, 125, 150, 175).forEach { scale ->
                            val label = if (scale == 125) "$scale% (Recommended)" else "$scale%"
                            FilterChip(
                                selected = settings.desktopScalePercent == scale,
                                onClick = { onUpdateSettings { it.copy(desktopScalePercent = scale) } },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    Slider(
                        value = settings.desktopScalePercent.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(desktopScalePercent = v.toInt().coerceIn(75, 175)) } },
                        valueRange = 75f..175f,
                        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                    )
                }

                SettingCard(cardBg, border) {
                    Text("Display resolution", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("1366x768", "1920x1080", "2560x1440", "3840x2160").forEach { res ->
                            FilterChip(
                                selected = settings.targetResolution == res,
                                onClick = { onUpdateSettings { it.copy(targetResolution = res) } },
                                label = { Text(if (res == "2560x1440") "$res (Recommended)" else res, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    Text("Display orientation (remote target)", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Landscape", "Portrait").forEach { orient ->
                            FilterChip(
                                selected = settings.displayOrientation == orient,
                                onClick = { onUpdateSettings { it.copy(displayOrientation = orient) } },
                                label = { Text(orient, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                }

                SettingCard(cardBg, border) {
                    Text("Multiple displays", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Extend these displays", "Duplicate", "Show only on 1").forEach { mode ->
                            FilterChip(
                                selected = settings.multipleDisplaysMode == mode,
                                onClick = { onUpdateSettings { it.copy(multipleDisplaysMode = mode) } },
                                label = { Text(mode, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = settings.makeMainDisplay,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(makeMainDisplay = v) } }
                        )
                        Text("Make this my main display", color = textPrimary, fontSize = 11.sp)
                    }
                    SettingToggle("Show desktop icons", settings.showDesktopIcons, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(showDesktopIcons = v) }
                    }
                    SettingToggle("Fullscreen Desktop Mode", settings.fullscreenMode, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(fullscreenMode = v) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenGaming, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Graphics settings", color = accent, fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = { onUpdateSettings { it.copy(activeSettingsCategory = WindowsSettingsCategory.PERSONALIZATION) } },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Personalize", color = accent, fontSize = 10.sp)
                        }
                    }
                }
            }

            WindowsSettingsCategory.PERSONALIZATION -> {
                Text("Personalization › Background & Colors", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                val activePreset = CloudPcWallpaperPreset.entries.firstOrNull { it.id == settings.wallpaperPresetId }
                    ?: CloudPcWallpaperPreset.WIN11_BLOOM

                // Live mini-monitor preview (Screenshot 5)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(3.dp, Color(0xFF0F172A)),
                    modifier = Modifier.fillMaxWidth().height(126.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        WallpaperPreviewFill(activePreset, settings.customWallpaperUri, settings.backgroundMode, settings.solidColorHex)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = (if (isDark) Color(0xFF15192B) else Color.White).copy(alpha = 0.88f),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).width(96.dp).height(52.dp)
                        ) {}
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(if (isDark) Color(0xCC0D1120) else Color(0xCCE2E8F0))
                        )
                    }
                }

                SettingCard(cardBg, border) {
                    Text("Personalize your background", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Picture", "Solid color", "Slideshow").forEach { mode ->
                            FilterChip(
                                selected = settings.backgroundMode == mode,
                                onClick = { onUpdateSettings { it.copy(backgroundMode = mode) } },
                                label = { Text(mode, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    Text("Recent images", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CloudPcWallpaperPreset.entries.filter { it != CloudPcWallpaperPreset.CUSTOM_PHOTO }.forEach { preset ->
                            val selected = settings.wallpaperPresetId == preset.id
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) accent else border),
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onUpdateSettings {
                                            it.copy(wallpaperPresetId = preset.id, backgroundMode = "Picture")
                                        }
                                    }
                                    .testTag("wallpaper_preset_${preset.id}")
                            ) {
                                WallpaperPreviewFill(preset, null, "Picture", preset.primaryHex)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Choose a photo", color = textPrimary, fontSize = 11.sp)
                        Button(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            modifier = Modifier.height(40.dp).testTag("wallpaper_browse_btn")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Browse photos", fontSize = 10.sp, color = Color.White)
                        }
                    }

                    Text("Choose a fit for your desktop image", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Fill", "Fit", "Stretch", "Tile", "Center").forEach { fit ->
                            FilterChip(
                                selected = settings.wallpaperFit == fit,
                                onClick = { onUpdateSettings { it.copy(wallpaperFit = fit) } },
                                label = { Text(fit, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                }

                // Colors section (Screenshot 5 bottom-right thumbnail)
                SettingCard(cardBg, border) {
                    Text("Colors", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = settings.isDarkMode,
                            onClick = { onUpdateSettings { it.copy(isDarkMode = true) } },
                            label = { Text("Dark", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                        )
                        FilterChip(
                            selected = !settings.isDarkMode,
                            onClick = { onUpdateSettings { it.copy(isDarkMode = false) } },
                            label = { Text("Light", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                        )
                    }
                    SettingToggle("Transparency effects", settings.transparencyEffects, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(transparencyEffects = v) }
                    }
                    Text("Accent color", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WinAccentPalette.forEach { hex ->
                            val selected = settings.accentColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(hex))
                                    .clickable { onUpdateSettings { it.copy(accentColorHex = hex) } }
                                    .testTag("accent_swatch_${hex.toString(16)}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected accent", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            WindowsSettingsCategory.DEVICES -> {
                Text("Bluetooth & devices", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                SettingCard(cardBg, border) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Detected Android Input Devices", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = onRefreshInputDevices, modifier = Modifier.height(40.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Scan", fontSize = 10.sp)
                        }
                    }
                    Text("External Keyboard: ${if (inputDevices.hasExternalKeyboard) "Connected" else "None"}", color = textMuted, fontSize = 11.sp)
                    Text("Bluetooth/USB Mouse: ${if (inputDevices.hasMouse) "Connected" else "None"}", color = textMuted, fontSize = 11.sp)
                    Text("Bluetooth Gamepad: ${if (inputDevices.hasGamepad) "Connected" else "None"}", color = textMuted, fontSize = 11.sp)
                    SettingToggle("Touch Mouse Trackpad", settings.touchMouseEnabled, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(touchMouseEnabled = v) }
                    }
                    SettingToggle("Virtual Keyboard Bar", settings.virtualKeyboardEnabled, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(virtualKeyboardEnabled = v) }
                    }
                }
            }

            else -> {
                val cat = settings.activeSettingsCategory
                Text(cat.label, color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                SettingCard(cardBg, border) {
                    Text("Default Windows Version", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WindowsVersion.entries.forEach { ver ->
                            FilterChip(
                                selected = config.preferredWindows == ver,
                                onClick = { onSelectWindowsVersion(ver) },
                                label = { Text(ver.label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    Text("Target FPS", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 120).forEach { fps ->
                            FilterChip(
                                selected = settings.targetFps == fps,
                                onClick = { onUpdateSettings { it.copy(targetFps = fps) } },
                                label = { Text("$fps FPS", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    SettingToggle("Clipboard Sync Helper", settings.clipboardSyncEnabled, textPrimary, accent) { v ->
                        onUpdateSettings { it.copy(clipboardSyncEnabled = v) }
                    }
                    if (cat == WindowsSettingsCategory.STORAGE) {
                        Button(onClick = onOpenStorage, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                            Text("Open Storage & Disks", color = Color.White, fontSize = 11.sp)
                        }
                    }
                    if (cat == WindowsSettingsCategory.GAMING) {
                        Button(onClick = onOpenGaming, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                            Text("Open Gaming & Steam Hub", color = Color.White, fontSize = 11.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                        Text("Use HTTPS, bearer tokens, and Tailscale/NLA rather than exposing RDP port 3389 publicly.", color = textMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperPreviewFill(
    preset: CloudPcWallpaperPreset,
    customUri: String?,
    backgroundMode: String,
    solidColorHex: Long
) {
    if (backgroundMode == "Solid color") {
        Box(modifier = Modifier.fillMaxSize().background(Color(solidColorHex)))
    } else if (preset == CloudPcWallpaperPreset.CUSTOM_PHOTO && !customUri.isNullOrBlank()) {
        AsyncImage(
            model = customUri,
            contentDescription = "Selected desktop wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(preset.primaryHex), Color(preset.glowAHex), Color(preset.secondaryHex))
                    )
                )
        )
    }
}

@Composable
private fun SettingCard(bg: Color, border: Color, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(0.8.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, textColor: Color, accent: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = textColor, fontSize = 11.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color.White)
        )
    }
}

private fun categoryIcon(cat: WindowsSettingsCategory): ImageVector = when (cat) {
    WindowsSettingsCategory.DISPLAY -> Icons.Rounded.DesktopWindows
    WindowsSettingsCategory.SOUND -> Icons.Rounded.VolumeUp
    WindowsSettingsCategory.NOTIFICATIONS -> Icons.Rounded.Notifications
    WindowsSettingsCategory.FOCUS_ASSIST -> Icons.Rounded.DoNotDisturb
    WindowsSettingsCategory.POWER -> Icons.Rounded.PowerSettingsNew
    WindowsSettingsCategory.STORAGE -> Icons.Rounded.Storage
    WindowsSettingsCategory.PERSONALIZATION -> Icons.Rounded.Brush
    WindowsSettingsCategory.DEVICES -> Icons.Rounded.Bluetooth
    WindowsSettingsCategory.NETWORK -> Icons.Rounded.Wifi
    WindowsSettingsCategory.APPS -> Icons.Rounded.Apps
    WindowsSettingsCategory.TIME_LANGUAGE -> Icons.Rounded.Language
    WindowsSettingsCategory.GAMING -> Icons.Rounded.SportsEsports
    WindowsSettingsCategory.ACCESSIBILITY -> Icons.Rounded.Accessibility
    WindowsSettingsCategory.PRIVACY -> Icons.Rounded.Security
    WindowsSettingsCategory.UPDATE -> Icons.Rounded.SystemUpdate
}
