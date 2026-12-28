package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private val FrostFill = Color(0xFFFFFFFF).copy(alpha = 0.14f)
private val FrostFillPressed = Color(0xFFD8B4FE).copy(alpha = 0.38f)
private val FrostBorder = Color(0xFFFFFFFF).copy(alpha = 0.36f)
private val FrostBorderPressed = Color(0xFFE9D5FF).copy(alpha = 0.90f)
private val FrostText = Color(0xFFF8FAFC)

/**
 * GameHub-style translucent frosted Xbox gamepad overlay for the Virtual Desktop.
 * Center area stays completely touch-transparent so desktop windows, browsers, and games remain directly interactive.
 */
@Composable
internal fun GameHubGamepadOverlay(
    opacity: Float,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onButtonAction: (String) -> Unit,
    onDpadStep: (Float, Float) -> Unit,
    onToggleView: () -> Unit,
    onToggleMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeOpacity = opacity.coerceIn(0.35f, 1.0f)
    val haptics = LocalHapticFeedback.current

    fun press(label: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onButtonAction(label)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(safeOpacity)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // ===== LEFT CLUSTER: LT, LB, L3, Left Analog Stick, D-Pad =====
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            FrostedShoulderButton(
                label = "LT",
                width = 86.dp,
                height = 48.dp,
                tag = "gh_btn_lt",
                onPress = { press("LT") }
            )
            FrostedShoulderButton(
                label = "LB",
                width = 86.dp,
                height = 48.dp,
                tag = "gh_btn_lb",
                onPress = { press("LB") }
            )
            FrostedCircleButton(
                label = "L3",
                size = 48.dp,
                tag = "gh_btn_l3",
                onPress = { press("L3") }
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FrostedAnalogStick(
                    size = 114.dp,
                    tag = "gh_left_stick",
                    onStickDelta = onLeftStickMove
                )
                FrostedDPad(
                    onUp = { press("DPAD_UP"); onDpadStep(0f, -28f) },
                    onDown = { press("DPAD_DOWN"); onDpadStep(0f, 28f) },
                    onLeft = { press("DPAD_LEFT"); onDpadStep(-28f, 0f) },
                    onRight = { press("DPAD_RIGHT"); onDpadStep(28f, 0f) }
                )
            }
        }

        // ===== RIGHT CLUSTER: RT, RB, R3, Right Analog Stick, Y / X / B / A =====
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            FrostedShoulderButton(
                label = "RT",
                width = 86.dp,
                height = 48.dp,
                tag = "gh_btn_rt",
                onPress = { press("RT") }
            )
            FrostedShoulderButton(
                label = "RB",
                width = 86.dp,
                height = 48.dp,
                tag = "gh_btn_rb",
                onPress = { press("RB") }
            )
            FrostedCircleButton(
                label = "R3",
                size = 48.dp,
                tag = "gh_btn_r3",
                onPress = { press("R3") }
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FrostedAnalogStick(
                    size = 114.dp,
                    tag = "gh_right_stick",
                    onStickDelta = onRightStickMove
                )
                // Diamond Y / X / B / A Cluster
                Box(modifier = Modifier.size(144.dp)) {
                    FrostedCircleButton(
                        label = "Y",
                        size = 48.dp,
                        tag = "gh_btn_y",
                        modifier = Modifier.align(Alignment.TopCenter),
                        onPress = { press("Y") }
                    )
                    FrostedCircleButton(
                        label = "X",
                        size = 48.dp,
                        tag = "gh_btn_x",
                        modifier = Modifier.align(Alignment.CenterStart),
                        onPress = { press("X") }
                    )
                    FrostedCircleButton(
                        label = "B",
                        size = 48.dp,
                        tag = "gh_btn_b",
                        modifier = Modifier.align(Alignment.CenterEnd),
                        onPress = { press("B") }
                    )
                    FrostedCircleButton(
                        label = "A",
                        size = 48.dp,
                        tag = "gh_btn_a",
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onPress = { press("A") }
                    )
                }
            }
        }

        // ===== BOTTOM CENTER PILLS: View (Tasks / Desktop) & Menu (Start) =====
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = FrostFill,
                border = BorderStroke(1.dp, FrostBorder),
                modifier = Modifier
                    .width(68.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleView()
                    }
                    .testTag("gh_btn_view")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Show Desktop or Tasks",
                        tint = FrostText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = FrostFill,
                border = BorderStroke(1.dp, FrostBorder),
                modifier = Modifier
                    .width(68.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleMenu()
                    }
                    .testTag("gh_btn_menu")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open GameHub Start Menu",
                        tint = FrostText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FrostedShoulderButton(
    label: String,
    width: Dp,
    height: Dp,
    tag: String,
    onPress: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(stiffness = 700f), label = "shoulder_scale")

    Box(
        modifier = Modifier
            .scale(scale)
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(if (pressed) FrostFillPressed else FrostFill)
            .border(1.2.dp, if (pressed) FrostBorderPressed else FrostBorder, RoundedCornerShape(16.dp))
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPress()
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = FrostText, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
    }
}

@Composable
private fun FrostedCircleButton(
    label: String,
    size: Dp,
    tag: String,
    modifier: Modifier = Modifier,
    onPress: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.91f else 1f, spring(stiffness = 700f), label = "circle_scale")

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) FrostFillPressed else FrostFill)
            .border(1.2.dp, if (pressed) FrostBorderPressed else FrostBorder, CircleShape)
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPress()
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = FrostText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FrostedAnalogStick(
    size: Dp,
    tag: String,
    onStickDelta: (Float, Float) -> Unit
) {
    val density = LocalDensity.current
    val maxRadiusPx = remember(size, density) { with(density) { (size * 0.30f).toPx() } }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    // Continuous smooth cursor/movement emission while stick is deflected
    LaunchedEffect(isDragging, knobOffset) {
        if (!isDragging || maxRadiusPx <= 0f) return@LaunchedEffect
        while (isDragging) {
            val nx = (knobOffset.x / maxRadiusPx).coerceIn(-1f, 1f)
            val ny = (knobOffset.y / maxRadiusPx).coerceIn(-1f, 1f)
            if (hypot(nx, ny) > 0.14f) {
                onStickDelta(nx, ny)
            }
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.16f))
                )
            )
            .border(1.4.dp, if (isDragging) FrostBorderPressed else FrostBorder, CircleShape)
            .pointerInput(maxRadiusPx) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        knobOffset = Offset.Zero
                    },
                    onDragCancel = {
                        isDragging = false
                        knobOffset = Offset.Zero
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val dist = hypot(next.x, next.y)
                        knobOffset = if (dist > maxRadiusPx && dist > 0f) {
                            Offset(next.x / dist * maxRadiusPx, next.y / dist * maxRadiusPx)
                        } else {
                            next
                        }
                    }
                )
            }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(size * 0.44f)
                .clip(CircleShape)
                .background(
                    if (isDragging) Color(0xFFE9D5FF).copy(alpha = 0.72f)
                    else Color.White.copy(alpha = 0.50f)
                )
                .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
        )
    }
}

@Composable
private fun FrostedDPad(
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit
) {
    val btnSize = 48.dp
    Box(modifier = Modifier.size(120.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(btnSize)
                .clip(RoundedCornerShape(10.dp))
                .background(FrostFill)
                .border(1.dp, FrostBorder, RoundedCornerShape(10.dp))
                .clickable(onClick = onUp)
                .testTag("gh_dpad_up"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "D-Pad Up", tint = FrostText, modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(btnSize)
                .clip(RoundedCornerShape(10.dp))
                .background(FrostFill)
                .border(1.dp, FrostBorder, RoundedCornerShape(10.dp))
                .clickable(onClick = onDown)
                .testTag("gh_dpad_down"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "D-Pad Down", tint = FrostText, modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(btnSize)
                .clip(RoundedCornerShape(10.dp))
                .background(FrostFill)
                .border(1.dp, FrostBorder, RoundedCornerShape(10.dp))
                .clickable(onClick = onLeft)
                .testTag("gh_dpad_left"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "D-Pad Left", tint = FrostText, modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(btnSize)
                .clip(RoundedCornerShape(10.dp))
                .background(FrostFill)
                .border(1.dp, FrostBorder, RoundedCornerShape(10.dp))
                .clickable(onClick = onRight)
                .testTag("gh_dpad_right"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "D-Pad Right", tint = FrostText, modifier = Modifier.size(24.dp))
        }
    }
}
