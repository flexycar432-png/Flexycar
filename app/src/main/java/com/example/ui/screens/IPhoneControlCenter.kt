package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Realistic centered black iPhone 18 Pro Dynamic Island / pill notch.
 * Shows camera lens optical ring, infrared Face ID sensor, speaker slit,
 * and smoothly expands to show live running apps and quick shortcuts.
 */
@Composable
internal fun IPhoneDynamicIslandPill(
    runningCount: Int,
    expanded: Boolean,
    deviceName: String,
    activeAppLabel: String?,
    onToggleExpand: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(if (expanded) 28.dp else 999.dp),
        color = Color(0xFF040406),
        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.20f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .animateContentSize(animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f))
            .clip(RoundedCornerShape(if (expanded) 28.dp else 999.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("ios_dynamic_island")
    ) {
        if (!expanded) {
            Row(
                modifier = Modifier
                    .height(30.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Live indicator dot when apps are running
                if (runningCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF30D158))
                    )
                } else {
                    // Infrared sensor dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141822))
                    )
                }
                // Speaker slit mesh
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF1E1E24))
                )
                // Front TrueDepth Camera lens with subtle dark blue optical reflection
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0C1020))
                        .border(1.dp, Color(0xFF28304A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1D4E89).copy(alpha = 0.85f))
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .width(252.dp)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (runningCount > 0) Color(0xFF30D158) else Color(0xFF0A84FF))
                        )
                        Column {
                            Text(
                                text = activeAppLabel ?: deviceName,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (runningCount > 0) "$runningCount app(s) live in memory" else "iOS 18.4 • Ready",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 9.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF132238))
                            .border(1.dp, Color(0xFF334A6C), CircleShape)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0A84FF),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenControlCenter)
                    ) {
                        Text(
                            text = "Control Center",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenSwitcher)
                    ) {
                        Text(
                            text = "Switcher ($runningCount)",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Authentic iOS 18 frosted-glass Control Center with:
 * - 2x2 Connectivity Pod (Airplane, Cellular 5G, Wi-Fi, Bluetooth) + AirDrop & Hotspot
 * - Now Playing / Cloud Games Media Card
 * - Iconic Vertical Capsule Sliders for real Volume & Display Brightness
 * - Real hardware Flashlight toggle (CameraManager torch), Rotation Lock, Focus, Low Power
 * - Quick Launch Grid (Calculator, Camera, Clock, Notes, Dark Mode, True Tone, Night Shift, Speed Test, Settings, Exit)
 */
@Composable
internal fun IPhoneControlCenterOverlay(
    iosPrefs: IosDemoPrefs,
    currentTime: String,
    batteryPct: Int,
    openTasksCount: Int,
    activeLabel: String?,
    brightnessFraction: Float, // 0.3..1.0 (1.0 brightest)
    volumeFraction: Float,     // 0.0..1.0
    flashlightOn: Boolean,
    onUpdatePrefs: (IosDemoPrefs) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitPhone: () -> Unit,
    onDismiss: () -> Unit,
    onSwitchToSamsungRom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var mediaPlaying by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0D14).copy(alpha = 0.90f),
                        Color(0xFF101521).copy(alpha = 0.94f),
                        Color(0xFF080A10).copy(alpha = 0.96f)
                    )
                )
            )
            .pointerInput(Unit) {
                var drag = 0f
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -70f) onDismiss() },
                    onVerticalDrag = { _, dy -> drag += dy }
                )
            }
            .testTag("ios_control_center")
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
            // Top Header Strip (iOS 18 style: carrier + signal + battery + power + close)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentTime,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Play Verse 5G",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        contentDescription = null,
                        tint = if (iosPrefs.airplaneMode) Color.White.copy(alpha = 0.3f) else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    if (iosPrefs.wifiEnabled && !iosPrefs.airplaneMode) {
                        Icon(
                            Icons.Rounded.SignalWifi4Bar,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "$batteryPct%",
                        color = if (iosPrefs.lowPowerMode) Color(0xFFFFD60A) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onExitPhone) {
                        Icon(
                            Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Exit iPhone",
                            tint = Color(0xFFFF453A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("ios_cc_close")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close Control Center",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Row 1: Connectivity 2x2 Pod + Now Playing / Cloud Games Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IosCcCircleToggle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                label = "Airplane",
                                active = iosPrefs.airplaneMode,
                                activeColor = Color(0xFFFF9500)
                            ) {
                                val next = !iosPrefs.airplaneMode
                                onUpdatePrefs(iosPrefs.copy(airplaneMode = next, wifiEnabled = if (next) false else iosPrefs.wifiEnabled))
                            }
                            IosCcCircleToggle(
                                icon = Icons.Rounded.CellTower,
                                label = "5G",
                                active = iosPrefs.cellularEnabled && !iosPrefs.airplaneMode,
                                activeColor = Color(0xFF30D158)
                            ) {
                                onUpdatePrefs(iosPrefs.copy(cellularEnabled = !iosPrefs.cellularEnabled))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IosCcCircleToggle(
                                icon = Icons.Rounded.SignalWifi4Bar,
                                label = "Wi-Fi",
                                active = iosPrefs.wifiEnabled && !iosPrefs.airplaneMode,
                                activeColor = Color(0xFF0A84FF)
                            ) {
                                onUpdatePrefs(iosPrefs.copy(wifiEnabled = !iosPrefs.wifiEnabled, airplaneMode = false))
                            }
                            IosCcCircleToggle(
                                icon = Icons.Rounded.Bluetooth,
                                label = "BT",
                                active = iosPrefs.bluetoothEnabled,
                                activeColor = Color(0xFF0A84FF)
                            ) {
                                onUpdatePrefs(iosPrefs.copy(bluetoothEnabled = !iosPrefs.bluetoothEnabled))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IosCcMiniPill(
                                icon = Icons.Rounded.Share,
                                label = "AirDrop",
                                active = iosPrefs.airDropMode != "Receiving Off",
                                activeColor = Color(0xFF0A84FF),
                                modifier = Modifier.weight(1f)
                            ) {
                                val next = if (iosPrefs.airDropMode == "Receiving Off") "Contacts Only" else "Receiving Off"
                                onUpdatePrefs(iosPrefs.copy(airDropMode = next))
                            }
                            IosCcMiniPill(
                                icon = Icons.Rounded.WifiTethering,
                                label = "Hotspot",
                                active = iosPrefs.hotspotEnabled,
                                activeColor = Color(0xFF30D158),
                                modifier = Modifier.weight(1f)
                            ) {
                                onUpdatePrefs(iosPrefs.copy(hotspotEnabled = !iosPrefs.hotspotEnabled))
                            }
                        }
                    }
                }

                if (iosPrefs.showMediaInCc) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White.copy(alpha = 0.13f),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(176.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF0A84FF).copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (openTasksCount > 0) Icons.Rounded.SportsEsports else Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = Color(0xFF64D2FF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = if (openTasksCount > 0) "$openTasksCount Live" else "Ready",
                                    color = Color(0xFF30D158),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = activeLabel ?: "Not Playing",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (openTasksCount > 0) "Active in background" else "Cloud Audio • iOS 18",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { mediaPlaying = !mediaPlaying }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = if (openTasksCount > 0) onOpenSwitcher else onOpenGames)
                                ) {
                                    Text(
                                        text = if (openTasksCount > 0) "Switch" else "Games",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Row 2: Quick 2x2 toggles + Authentic iOS Vertical Brightness & Volume Capsule Sliders!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IosCcSquareTile(
                            icon = Icons.Rounded.ScreenLockRotation,
                            label = if (iosPrefs.orientationLocked) "Locked" else "Rotation",
                            active = iosPrefs.orientationLocked,
                            activeColor = Color(0xFFFF453A),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            onUpdatePrefs(iosPrefs.copy(orientationLocked = !iosPrefs.orientationLocked))
                        }
                        IosCcSquareTile(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            label = "Focus",
                            active = iosPrefs.focusEnabled,
                            activeColor = Color(0xFF5E5CE6),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            onUpdatePrefs(iosPrefs.copy(focusEnabled = !iosPrefs.focusEnabled))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IosCcSquareTile(
                            icon = if (iosPrefs.isDark) Icons.Rounded.DarkMode else Icons.Rounded.WbSunny,
                            label = if (iosPrefs.isDark) "Dark" else "Light",
                            active = iosPrefs.isDark,
                            activeColor = Color(0xFF0A84FF),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            onUpdatePrefs(iosPrefs.copy(isDark = !iosPrefs.isDark))
                        }
                        IosCcSquareTile(
                            icon = Icons.Rounded.BatterySaver,
                            label = "Low Pwr",
                            active = iosPrefs.lowPowerMode,
                            activeColor = Color(0xFFFFD60A),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            onUpdatePrefs(iosPrefs.copy(lowPowerMode = !iosPrefs.lowPowerMode))
                        }
                    }
                }

                // Authentic iOS Vertical Brightness Capsule Slider
                IosVerticalCapsuleSlider(
                    value = brightnessFraction,
                    onValueChange = onBrightnessChange,
                    icon = Icons.Rounded.BrightnessHigh,
                    label = "${(brightnessFraction * 100).toInt()}%",
                    fillColor = Color.White,
                    iconTint = if (brightnessFraction > 0.45f) Color(0xFF1C1C1E) else Color.White,
                    modifier = Modifier.weight(0.55f).fillMaxHeight().testTag("ios_cc_brightness")
                )

                // Authentic iOS Vertical Volume Capsule Slider
                IosVerticalCapsuleSlider(
                    value = volumeFraction,
                    onValueChange = onVolumeChange,
                    icon = if (volumeFraction > 0.02f) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    label = "${(volumeFraction * 100).toInt()}%",
                    fillColor = Color.White,
                    iconTint = if (volumeFraction > 0.45f) Color(0xFF1C1C1E) else Color.White,
                    modifier = Modifier.weight(0.55f).fillMaxHeight().testTag("ios_cc_volume")
                )
            }

            // Row 3: Quick Utility Controls (Flashlight, Timer/Clock, Calculator, Camera)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (iosPrefs.showFlashlightInCc) {
                    IosCcRoundTool(
                        icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (flashlightOn) "On" else "Torch",
                        active = flashlightOn,
                        activeColor = Color(0xFF0A84FF),
                        modifier = Modifier.weight(1f)
                    ) { onToggleFlashlight() }
                }
                IosCcRoundTool(
                    icon = Icons.Rounded.Timer,
                    label = "Clock",
                    active = false,
                    activeColor = Color(0xFFFF9F0A),
                    modifier = Modifier.weight(1f)
                ) { onOpenClock() }
                IosCcRoundTool(
                    icon = Icons.Rounded.Calculate,
                    label = "Calc",
                    active = false,
                    activeColor = Color(0xFFFF9F0A),
                    modifier = Modifier.weight(1f)
                ) { onOpenCalculator() }
                IosCcRoundTool(
                    icon = Icons.Rounded.CameraAlt,
                    label = "Camera",
                    active = false,
                    activeColor = Color(0xFF0A84FF),
                    modifier = Modifier.weight(1f)
                ) { onOpenCamera() }
            }

            // Row 4: Display & Sound Controls (True Tone, Night Shift, Silent, Notes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IosCcRoundTool(
                    icon = Icons.Rounded.WbSunny,
                    label = "TrueTone",
                    active = iosPrefs.trueToneEnabled,
                    activeColor = Color(0xFF0A84FF),
                    modifier = Modifier.weight(1f)
                ) { onUpdatePrefs(iosPrefs.copy(trueToneEnabled = !iosPrefs.trueToneEnabled)) }
                IosCcRoundTool(
                    icon = Icons.Rounded.NightsStay,
                    label = "Night",
                    active = iosPrefs.nightShiftEnabled,
                    activeColor = Color(0xFFFF9500),
                    modifier = Modifier.weight(1f)
                ) { onUpdatePrefs(iosPrefs.copy(nightShiftEnabled = !iosPrefs.nightShiftEnabled)) }
                IosCcRoundTool(
                    icon = Icons.Rounded.VolumeMute,
                    label = "Silent",
                    active = iosPrefs.silentMode,
                    activeColor = Color(0xFFFF453A),
                    modifier = Modifier.weight(1f)
                ) { onUpdatePrefs(iosPrefs.copy(silentMode = !iosPrefs.silentMode)) }
                IosCcRoundTool(
                    icon = Icons.Rounded.EditNote,
                    label = "Notes",
                    active = false,
                    activeColor = Color(0xFFFFD60A),
                    modifier = Modifier.weight(1f)
                ) { onOpenNotes() }
            }

            // Row 5: Cloud Gaming & Settings Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosCcWideAction(
                    icon = Icons.Rounded.Speed,
                    label = "Speed Test",
                    modifier = Modifier.weight(1f),
                    onClick = onRunSpeedTest
                )
                IosCcWideAction(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Cloud Games",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenGames
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosCcWideAction(
                    icon = Icons.Rounded.TouchApp,
                    label = if (iosPrefs.assistiveTouchEnabled) "AssistiveTouch: ON" else "AssistiveTouch: OFF",
                    accent = if (iosPrefs.assistiveTouchEnabled) Color(0xFF30D158) else Color(0xFF8E8E93),
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdatePrefs(iosPrefs.copy(assistiveTouchEnabled = !iosPrefs.assistiveTouchEnabled)) }
                )
                if (onSwitchToSamsungRom != null) {
                    IosCcWideAction(
                        icon = Icons.Rounded.SwapHoriz,
                        label = "Samsung S26 ROM",
                        accent = Color(0xFF8B5CF6),
                        modifier = Modifier.weight(1f),
                        onClick = onSwitchToSamsungRom
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosCcWideAction(
                    icon = Icons.Rounded.Settings,
                    label = "All Settings (A–Z)",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSettings
                )
                IosCcWideAction(
                    icon = Icons.Rounded.Home,
                    label = "Exit iPhone",
                    accent = Color(0xFFFF453A),
                    modifier = Modifier.weight(1f),
                    onClick = onExitPhone
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            // Bottom swipe-up indicator pill to dismiss
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
private fun IosCcCircleToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun IosCcMiniPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) activeColor.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.13f),
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun IosCcSquareTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (active) activeColor else Color.White.copy(alpha = 0.13f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = if (active) 0.35f else 0.14f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active && activeColor == Color(0xFFFFD60A)) Color.Black else Color.White, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = if (active && activeColor == Color(0xFFFFD60A)) Color.Black else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun IosVerticalCapsuleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: ImageVector,
    label: String,
    fillColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableStateOf(1f) }
    val clamped = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .border(0.6.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(26.dp))
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val next = (1f - (offset.y / heightPx)).coerceIn(0f, 1f)
                    onValueChange(next)
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val next = (1f - (change.position.y / heightPx)).coerceIn(0f, 1f)
                    onValueChange(next)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(fillColor.copy(alpha = 0.92f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(22.dp))
            Text(
                text = label,
                color = iconTint,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun IosCcRoundTool(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (active) activeColor else Color.White.copy(alpha = 0.14f),
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = if (active) 0.4f else 0.16f)),
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun IosCcWideAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.15f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(19.dp))
            Text(label, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
