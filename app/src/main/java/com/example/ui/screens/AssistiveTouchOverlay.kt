package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Floating draggable AssistiveTouch orb + dark-glass action menu
 * shared by iPhone 15/16 Pro Max Custom ROM and Samsung S23/S26 Ultra Assistant Menu.
 */
@Composable
internal fun AssistiveTouchOverlay(
    enabled: Boolean,
    title: String,
    accentColor: Color,
    switchRomLabel: String,
    onHome: () -> Unit,
    onControlMenu: () -> Unit,
    onSwitcher: () -> Unit,
    onScreenshot: () -> Unit,
    onLockScreen: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onSwitchRom: () -> Unit,
    onExitRom: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    var menuOpen by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val density = LocalDensity.current
        val orbSizePx = with(density) { 54.dp.toPx() }
        val maxX = (with(density) { maxWidth.toPx() } - orbSizePx - with(density) { 8.dp.toPx() }).coerceAtLeast(0f)
        val maxY = (with(density) { maxHeight.toPx() } - orbSizePx - with(density) { 56.dp.toPx() }).coerceAtLeast(0f)

        var offsetX by remember(maxWidth) { mutableFloatStateOf(maxX) }
        var offsetY by remember(maxHeight) { mutableFloatStateOf(maxY * 0.58f) }

        if (!menuOpen) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            offsetX.coerceIn(0f, maxX).roundToInt(),
                            offsetY.coerceIn(0f, maxY).roundToInt()
                        )
                    }
                    .size(54.dp)
                    .alpha(0.92f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF12141B).copy(alpha = 0.84f))
                    .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                    .pointerInput(maxX, maxY) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(0f, maxX)
                            offsetY = (offsetY + dragAmount.y).coerceIn(0f, maxY)
                        }
                    }
                    .clickable { menuOpen = true }
                    .testTag("assistive_touch_orb"),
                contentAlignment = Alignment.Center
            ) {
                // Authentic concentric AssistiveTouch rings
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.90f))
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = menuOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.86f),
            exit = fadeOut() + scaleOut(targetScale = 0.86f),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { menuOpen = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF141722).copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .width(304.dp)
                        .clickable(enabled = false) {}
                        .testTag("assistive_touch_menu")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { menuOpen = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close AssistiveTouch",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AssistiveMenuButton(Icons.Rounded.Tune, "Control", accentColor) {
                                menuOpen = false
                                onControlMenu()
                            }
                            AssistiveMenuButton(Icons.Rounded.Home, "Home", Color(0xFF38BDF8)) {
                                menuOpen = false
                                onHome()
                            }
                            AssistiveMenuButton(Icons.Rounded.Apps, "Recents", Color(0xFF30D158)) {
                                menuOpen = false
                                onSwitcher()
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AssistiveMenuButton(Icons.Rounded.PhotoCamera, "Screenshot", Color(0xFFF59E0B)) {
                                menuOpen = false
                                onScreenshot()
                            }
                            AssistiveMenuButton(Icons.Rounded.Lock, "Lock", Color(0xFFA855F7)) {
                                menuOpen = false
                                onLockScreen()
                            }
                            AssistiveMenuButton(Icons.Rounded.VolumeUp, "Vol +", Color(0xFF60A5FA)) {
                                onVolumeUp()
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AssistiveMenuButton(Icons.Rounded.VolumeDown, "Vol -", Color(0xFF60A5FA)) {
                                onVolumeDown()
                            }
                            AssistiveMenuButton(Icons.Rounded.SwapHoriz, switchRomLabel, accentColor) {
                                menuOpen = false
                                onSwitchRom()
                            }
                            AssistiveMenuButton(Icons.Rounded.ExitToApp, "Exit ROM", Color(0xFFFF453A)) {
                                menuOpen = false
                                onExitRom()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistiveMenuButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f))
                .border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Interactive Lock Screen overlay used when user taps Lock from AssistiveTouch / Control Center.
 */
@Composable
internal fun CustomRomLockScreenOverlay(
    visible: Boolean,
    deviceTitle: String,
    osBadge: String,
    timeText: String,
    dateText: String,
    isSamsung: Boolean,
    accentColor: Color,
    onUnlock: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF060913),
                            accentColor.copy(alpha = 0.28f),
                            Color(0xFF04060B)
                        )
                    )
                )
                .clickable(onClick = onUnlock)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .testTag("custom_rom_lock_screen")
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 38.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "$deviceTitle • $osBadge",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = dateText,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                        .border(1.5.dp, accentColor, CircleShape)
                        .clickable(onClick = onUnlock),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSamsung) Icons.Rounded.Fingerprint else Icons.Rounded.Lock,
                        contentDescription = "Unlock",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = if (isSamsung) "Tap Fingerprint to Unlock" else "Tap Face ID / Screen to Unlock",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
