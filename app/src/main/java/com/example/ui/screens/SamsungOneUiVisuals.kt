package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.PlayVerseEmblem

private data class SamWallpaperColors(
    val top: Color,
    val mid: Color,
    val bot: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color
)

@Composable
internal fun SamsungGalaxyWallpaper(
    wallpaper: SamsungWallpaper,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val palette = when (wallpaper) {
            SamsungWallpaper.TITANIUM_VIOLET -> SamWallpaperColors(
                Color(0xFF0E0A1D),
                Color(0xFF1F163B),
                Color(0xFF080912),
                Color(0xFF8B5CF6).copy(alpha = 0.60f),
                Color(0xFFEC4899).copy(alpha = 0.42f),
                Color(0xFF38BDF8).copy(alpha = 0.34f)
            )
            SamsungWallpaper.GALAXY_AURORA -> SamWallpaperColors(
                Color(0xFF04101E),
                Color(0xFF0B2239),
                Color(0xFF040812),
                Color(0xFF06B6D4).copy(alpha = 0.58f),
                Color(0xFF3B82F6).copy(alpha = 0.46f),
                Color(0xFF10B981).copy(alpha = 0.34f)
            )
            SamsungWallpaper.OBSIDIAN_BLACK -> SamWallpaperColors(
                Color(0xFF050608),
                Color(0xFF11151E),
                Color(0xFF030406),
                Color(0xFF64748B).copy(alpha = 0.42f),
                Color(0xFF3B82F6).copy(alpha = 0.32f),
                Color(0xFFCBD5E1).copy(alpha = 0.22f)
            )
            SamsungWallpaper.PHANTOM_EMERALD -> SamWallpaperColors(
                Color(0xFF051511),
                Color(0xFF0B2A22),
                Color(0xFF040A09),
                Color(0xFF10B981).copy(alpha = 0.58f),
                Color(0xFF22D3EE).copy(alpha = 0.38f),
                Color(0xFFA7F3D0).copy(alpha = 0.26f)
            )
        }
        val (top, mid, bot, orb1, orb2, orb3) = palette
        drawRect(Brush.verticalGradient(listOf(top, mid, bot)))
        drawCircle(
            brush = Brush.radialGradient(listOf(orb1, Color.Transparent), center = Offset(w * 0.25f, h * 0.28f), radius = w * 0.72f),
            center = Offset(w * 0.25f, h * 0.28f),
            radius = w * 0.72f
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(orb2, Color.Transparent), center = Offset(w * 0.78f, h * 0.52f), radius = w * 0.68f),
            center = Offset(w * 0.78f, h * 0.52f),
            radius = w * 0.68f
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(orb3, Color.Transparent), center = Offset(w * 0.42f, h * 0.78f), radius = w * 0.55f),
            center = Offset(w * 0.42f, h * 0.78f),
            radius = w * 0.55f
        )
    }
}

@Composable
internal fun SamsungSquircleIcon(
    iconId: String,
    size: Dp = 50.dp
) {
    val shape = RoundedCornerShape((size.value * 0.34f).dp)
    if (iconId == "playverse") {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF0B111C)),
            contentAlignment = Alignment.Center
        ) {
            PlayVerseEmblem(size = size * 0.78f)
        }
        return
    }
    val (colors, icon, tint) = when (iconId) {
        "galaxy_store" -> Triple(listOf(Color(0xFFFF4B6E), Color(0xFFFF7A59)), Icons.Rounded.Storefront, Color.White)
        "internet" -> Triple(listOf(Color(0xFF6366F1), Color(0xFF4F46E5)), Icons.Rounded.Public, Color.White)
        "youtube" -> Triple(listOf(Color(0xFFFF2D55), Color(0xFFD90429)), Icons.Rounded.PlayArrow, Color.White)
        "gallery" -> Triple(listOf(Color(0xFFEC4899), Color(0xFFF43F5E)), Icons.Rounded.PhotoLibrary, Color.White)
        "camera" -> Triple(listOf(Color(0xFFEA580C), Color(0xFFEF4444)), Icons.Rounded.CameraAlt, Color.White)
        "settings" -> Triple(listOf(Color(0xFF475569), Color(0xFF334155)), Icons.Rounded.Settings, Color.White)
        "myfiles" -> Triple(listOf(Color(0xFFF59E0B), Color(0xFFD97706)), Icons.Rounded.Folder, Color.White)
        "notes" -> Triple(listOf(Color(0xFFFB7185), Color(0xFFE11D48)), Icons.Rounded.EditNote, Color.White)
        "calculator" -> Triple(listOf(Color(0xFF10B981), Color(0xFF059669)), Icons.Rounded.Calculate, Color.White)
        "clock" -> Triple(listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)), Icons.Rounded.Schedule, Color.White)
        "phone" -> Triple(listOf(Color(0xFF22C55E), Color(0xFF16A34A)), Icons.Rounded.Call, Color.White)
        "messages" -> Triple(listOf(Color(0xFF38BDF8), Color(0xFF2563EB)), Icons.Rounded.Message, Color.White)
        "gaminghub" -> Triple(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)), Icons.Rounded.SportsEsports, Color.White)
        "speedtest" -> Triple(listOf(Color(0xFF14B8A6), Color(0xFF0F766E)), Icons.Rounded.Speed, Color.White)
        "device_care" -> Triple(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)), Icons.Rounded.Memory, Color.White)
        else -> Triple(listOf(Color(0xFF64748B), Color(0xFF475569)), Icons.Rounded.AutoAwesome, Color.White)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

/**
 * Authentic Samsung One UI Pull-Down Quick Panel (Control Menu).
 */
@Composable
internal fun SamsungQuickPanelOverlay(
    samPrefs: SamsungRomPrefs,
    currentTime: String,
    currentDate: String,
    batteryPct: Int,
    brightnessFraction: Float,
    volumeFraction: Float,
    flashlightOn: Boolean,
    onUpdatePrefs: (SamsungRomPrefs) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDeviceCare: () -> Unit,
    onOpenGames: () -> Unit,
    onSwitchToIphoneRom: () -> Unit,
    onExitRom: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = Color(samPrefs.model.accentHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090B12).copy(alpha = 0.94f))
            .pointerInput(Unit) {
                var drag = 0f
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -70f) onDismiss() },
                    onVerticalDrag = { _, dy -> drag += dy }
                )
            }
            .testTag("samsung_quick_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // One UI Top Status & Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(currentTime, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("$currentDate • ${samPrefs.model.displayName}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Quick Panel", tint = Color.White)
                    }
                }
            }

            // One UI Quick Settings Tiles Card (4x3 grid)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF171A26),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        OneUiTile(Icons.Rounded.Wifi, "Wi-Fi", samPrefs.wifiEnabled && !samPrefs.airplaneMode, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(wifiEnabled = !samPrefs.wifiEnabled, airplaneMode = false))
                        }
                        OneUiTile(Icons.Rounded.Bluetooth, "Bluetooth", samPrefs.bluetoothEnabled, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(bluetoothEnabled = !samPrefs.bluetoothEnabled))
                        }
                        OneUiTile(
                            icon = if (samPrefs.soundMode == "Mute") Icons.Rounded.VolumeMute else Icons.Rounded.VolumeUp,
                            label = samPrefs.soundMode,
                            active = samPrefs.soundMode != "Mute",
                            accent = activeAccent
                        ) {
                            val next = when (samPrefs.soundMode) {
                                "Sound" -> "Vibrate"
                                "Vibrate" -> "Mute"
                                else -> "Sound"
                            }
                            onUpdatePrefs(samPrefs.copy(soundMode = next))
                        }
                        OneUiTile(Icons.Rounded.ScreenRotation, "Auto rotate", samPrefs.autoRotate, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(autoRotate = !samPrefs.autoRotate))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        OneUiTile(
                            icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            label = "Torch",
                            active = flashlightOn,
                            accent = Color(0xFFF59E0B),
                            onClick = onToggleFlashlight
                        )
                        OneUiTile(Icons.Rounded.DarkMode, "Dark mode", samPrefs.isDark, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(isDark = !samPrefs.isDark))
                        }
                        OneUiTile(Icons.Rounded.Visibility, "Eye comfort", samPrefs.eyeComfortShield, Color(0xFFF59E0B)) {
                            onUpdatePrefs(samPrefs.copy(eyeComfortShield = !samPrefs.eyeComfortShield))
                        }
                        OneUiTile(Icons.Rounded.SportsEsports, "Game Boost", samPrefs.gameBoosterOn, Color(0xFF10B981)) {
                            onUpdatePrefs(samPrefs.copy(gameBoosterOn = !samPrefs.gameBoosterOn))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        OneUiTile(Icons.Rounded.AirplanemodeActive, "Flight mode", samPrefs.airplaneMode, Color(0xFF38BDF8)) {
                            onUpdatePrefs(samPrefs.copy(airplaneMode = !samPrefs.airplaneMode))
                        }
                        OneUiTile(Icons.Rounded.BatterySaver, "Power save", samPrefs.powerSaving, Color(0xFF22C55E)) {
                            onUpdatePrefs(samPrefs.copy(powerSaving = !samPrefs.powerSaving))
                        }
                        OneUiTile(Icons.Rounded.WifiTethering, "Hotspot", samPrefs.hotspotEnabled, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(hotspotEnabled = !samPrefs.hotspotEnabled))
                        }
                        OneUiTile(Icons.Rounded.LocationOn, "Location", samPrefs.locationEnabled, activeAccent) {
                            onUpdatePrefs(samPrefs.copy(locationEnabled = !samPrefs.locationEnabled))
                        }
                    }
                }
            }

            // Real Display Brightness & Media Volume Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF171A26),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.BrightnessHigh, contentDescription = "Brightness", tint = Color.White, modifier = Modifier.size(20.dp))
                        Slider(
                            value = brightnessFraction,
                            onValueChange = onBrightnessChange,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = activeAccent),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(brightnessFraction * 100).toInt()}%", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = Color.White, modifier = Modifier.size(20.dp))
                        Slider(
                            value = volumeFraction,
                            onValueChange = onVolumeChange,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF38BDF8)),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(volumeFraction * 100).toInt()}%", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
            }

            // One UI Quick Actions (Device Care, Assistant Menu, Switch ROM, Exit)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OneUiActionPill(
                    icon = Icons.Rounded.Memory,
                    label = "Device Care",
                    accent = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenDeviceCare
                )
                OneUiActionPill(
                    icon = Icons.Rounded.TouchApp,
                    label = if (samPrefs.assistiveMenuEnabled) "Assistive: ON" else "Assistive: OFF",
                    accent = if (samPrefs.assistiveMenuEnabled) Color(0xFF22C55E) else Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdatePrefs(samPrefs.copy(assistiveMenuEnabled = !samPrefs.assistiveMenuEnabled)) }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OneUiActionPill(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Gaming Hub",
                    accent = Color(0xFFA855F7),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenGames
                )
                OneUiActionPill(
                    icon = Icons.Rounded.SwapHoriz,
                    label = "iPhone 16 ROM",
                    accent = Color(0xFFE09F67),
                    modifier = Modifier.weight(1f),
                    onClick = onSwitchToIphoneRom
                )
            }

            OneUiActionPill(
                icon = Icons.Rounded.Home,
                label = "Exit Samsung ROM • Back to Play Verse ($batteryPct%)",
                accent = Color(0xFFFF453A),
                modifier = Modifier.fillMaxWidth(),
                onClick = onExitRom
            )
        }
    }
}

@Composable
private fun OneUiTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color(0xFF2A2F42)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.Black else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            color = Color.White.copy(alpha = if (active) 1f else 0.7f),
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OneUiActionPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF171A26),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Slide-out Samsung One UI Edge Panel on the right edge.
 */
@Composable
internal fun SamsungEdgePanelOverlay(
    visible: Boolean,
    games: List<GameEntity>,
    accentColor: Color,
    onOpenBrowser: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDeviceCare: () -> Unit,
    onOpenGame: (GameEntity) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable(onClick = onDismiss)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
                color = Color(0xFF141824).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(124.dp)
                    .fillMaxHeight(0.76f)
                    .clickable(enabled = false) {}
                    .testTag("samsung_edge_panel")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "EDGE PANEL",
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    EdgeAppItem("internet", "Internet", onOpenBrowser)
                    EdgeAppItem("device_care", "Optimize", onOpenDeviceCare)
                    EdgeAppItem("settings", "Settings", onOpenSettings)
                    games.take(4).forEach { game ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenGame(game) }
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PlayVerseArtworkImage(
                                drawableRes = game.drawableRes,
                                contentDescription = game.title,
                                imageUrl = game.steamCoverUrl,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Text(
                                text = game.title,
                                color = Color.White,
                                fontSize = 9.sp,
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
}

@Composable
private fun EdgeAppItem(iconId: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SamsungSquircleIcon(iconId = iconId, size = 46.dp)
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}
