package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.GamingMode
import com.example.data.model.StreamQuality
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Xbox / GameHub-style landscape controller HUD for Demo Mode.
 * Auto-rotates into full-screen sensor-landscape, features dual draggable analog sticks,
 * LT/LB/RB/RT triggers, cross D-pad, diamond Y/X/B/A buttons, View/Menu buttons,
 * and stays honestly labeled DEMO MODE when no live PC/cloud GPU host is connected.
 */
@Composable
fun DemoStreamHudScreen(
    game: GameEntity,
    mode: GamingMode,
    quality: StreamQuality,
    touchOpacity: Float,
    vibrationEnabled: Boolean,
    connectedDevices: ConnectedInputDevices,
    lastInputFeedback: String,
    onTouchInput: (String) -> Unit,
    onOpenCloudServer: () -> Unit = {},
    onExit: (elapsedSeconds: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val primary = MaterialTheme.colorScheme.primary

    // Lock into immersive landscape while the controller HUD is open (just like Xbox Cloud / GameHub)
    DisposableEffect(context) {
        val activity = context.findActivity()
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prevOrientation
        }
    }

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var activeButton by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    BackHandler { onExit(elapsedSeconds.coerceAtLeast(1)) }

    fun triggerControl(name: String, pressed: Boolean = true) {
        activeButton = if (pressed) name else null
        if (pressed) {
            onTouchInput(name)
            if (vibrationEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    val mm = (elapsedSeconds / 60).toString().padStart(2, '0')
    val ss = (elapsedSeconds % 60).toString().padStart(2, '0')

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        PlayVerseArtworkImage(
            drawableRes = game.drawableRes,
            imageUrl = game.steamCoverUrl,
            contentDescription = game.title,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.62f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.56f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.62f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val isLandscape = maxWidth >= maxHeight
            val stickSize = if (isLandscape) 108.dp else 90.dp
            val dpadBtnSize = if (isLandscape) 42.dp else 36.dp
            val faceBtnSize = if (isLandscape) 50.dp else 44.dp

            // TOP BAR: Minimal Xbox Cloud-style telemetry strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = if (isLandscape) "DEMO MODE • NO LIVE HOST" else "DEMO MODE",
                        dotColor = DemoAmber,
                        containerColor = DemoAmberBg.copy(alpha = 0.9f),
                        textColor = DemoAmber
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = "${quality.label} • $mm:$ss",
                            style = MaterialTheme.typography.labelSmall,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (isLandscape) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "${game.title}  •  $lastInputFeedback",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onOpenCloudServer,
                        shape = RoundedCornerShape(999.dp),
                        color = primary,
                        modifier = Modifier.testTag("demo_hud_open_cloud_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudQueue,
                                contentDescription = "Open Real Cloud Server",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "OPEN CLOUD SERVER",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = { onExit(elapsedSeconds.coerceAtLeast(1)) },
                        modifier = Modifier.testTag("demo_hud_exit_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Exit controller HUD",
                                tint = Color.White,
                                modifier = Modifier.padding(7.dp).size(18.dp)
                            )
                        }
                    }
                }
            }

            // CENTER: Subtle Xbox Guide + View / Menu + Connected Input Strip
            Row(
                modifier = Modifier
                    .align(if (isLandscape) Alignment.TopCenter else Alignment.Center)
                    .padding(top = if (isLandscape) 48.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CenterIconPill(label = "VIEW", active = activeButton == "VIEW") {
                    triggerControl("VIEW", it)
                }
                // Iconic glowing Xbox / Play Verse center button
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    triggerControl("GUIDE", true)
                                    tryAwaitRelease()
                                    triggerControl("GUIDE", false)
                                }
                            )
                        },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.75f),
                    border = BorderStroke(2.dp, primary)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = "Guide", tint = primary, modifier = Modifier.size(22.dp))
                    }
                }
                CenterIconPill(label = "MENU", active = activeButton == "MENU") {
                    triggerControl("MENU", it)
                }
            }

            val triggerBottomOffset = if (isLandscape) (faceBtnSize * 2.85f) + 12.dp else 185.dp

            // LEFT TRIGGER CLUSTER (LT + LB)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = triggerBottomOffset)
                    .alpha(touchOpacity),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    XboxTriggerButton("LT", 72.dp, activeButton == "LT", primary) { triggerControl("LT", it) }
                    XboxTriggerButton("LB", 62.dp, activeButton == "LB", Color.White) { triggerControl("LB", it) }
                }
            }

            // RIGHT TRIGGER CLUSTER (RB + RT)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = triggerBottomOffset)
                    .alpha(touchOpacity),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    XboxTriggerButton("RB", 62.dp, activeButton == "RB", Color.White) { triggerControl("RB", it) }
                    XboxTriggerButton("RT", 72.dp, activeButton == "RT", primary) { triggerControl("RT", it) }
                }
            }

            // BOTTOM-LEFT: Analog Stick (LS) + Cross D-Pad (Xbox layout)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .alpha(touchOpacity),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 14.dp else 8.dp)
            ) {
                VirtualAnalogStick(
                    label = "LS",
                    size = stickSize,
                    accent = primary,
                    onMove = { dx, dy ->
                        onTouchInput("LS (${"%.2f".format(dx)}, ${"%.2f".format(dy)})")
                    },
                    onRelease = { onTouchInput("LS center") }
                )
                if (isLandscape) {
                    XboxCrossDpad(
                        btnSize = dpadBtnSize,
                        activeButton = activeButton,
                        onPress = { label, down -> triggerControl(label, down) }
                    )
                }
            }

            // BOTTOM-RIGHT: Right Analog Stick (RS) + Classic Xbox Y/X/B/A Diamond
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .alpha(touchOpacity),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 14.dp else 8.dp)
            ) {
                if (isLandscape) {
                    VirtualAnalogStick(
                        label = "RS",
                        size = stickSize * 0.88f,
                        accent = SteamCyan,
                        onMove = { dx, dy ->
                            onTouchInput("RS (${"%.2f".format(dx)}, ${"%.2f".format(dy)})")
                        },
                        onRelease = { onTouchInput("RS center") }
                    )
                }
                XboxFaceDiamond(
                    btnSize = faceBtnSize,
                    activeButton = activeButton,
                    onPress = { label, down -> triggerControl(label, down) }
                )
            }

            // BOTTOM CENTER: L3 / R3 + Input Status Dots
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniInputChip(Icons.Rounded.TouchApp, "Touch", true, primary)
                MiniInputChip(Icons.Rounded.SportsEsports, "Gamepad", connectedDevices.hasGamepad, SteamCyan)
                MiniInputChip(Icons.Rounded.Keyboard, "KB/M", connectedDevices.hasKeyboard || connectedDevices.hasMouse, DemoAmber)
            }
        }
    }
}

@Composable
private fun XboxTriggerButton(
    label: String,
    width: Dp,
    active: Boolean,
    accent: Color,
    onPress: (Boolean) -> Unit
) {
    val scale by animateFloatAsState(if (active) 0.92f else 1f, spring(), label = "trig_scale")
    Surface(
        modifier = Modifier
            .size(width = width, height = 44.dp)
            .scale(scale)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        onPress(true)
                        tryAwaitRelease()
                        onPress(false)
                    }
                )
            }
            .testTag("hud_btn_${label.lowercase()}"),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
        color = if (active) accent.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.56f),
        border = BorderStroke(1.5.dp, if (active) accent else Color.White.copy(alpha = 0.36f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (active) accent else Color.White
            )
        }
    }
}

@Composable
private fun VirtualAnalogStick(
    label: String,
    size: Dp,
    accent: Color,
    onMove: (Float, Float) -> Unit,
    onRelease: () -> Unit
) {
    val density = LocalDensity.current
    val maxRadiusPx = with(density) { (size / 2 - 20.dp).toPx() }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(size)
            .pointerInput(label) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = {
                        dragging = false
                        knobOffset = Offset.Zero
                        onRelease()
                    },
                    onDragCancel = {
                        dragging = false
                        knobOffset = Offset.Zero
                        onRelease()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = knobOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        knobOffset = if (dist > maxRadiusPx && dist > 0f) {
                            Offset(raw.x / dist * maxRadiusPx, raw.y / dist * maxRadiusPx)
                        } else {
                            raw
                        }
                        onMove(knobOffset.x / maxRadiusPx, knobOffset.y / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer translucent ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = Color.Black.copy(alpha = 0.45f))
            drawCircle(
                color = if (dragging) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.28f),
                style = Stroke(width = 3f)
            )
            // Cardinal tick marks
            val r = this.size.minDimension / 2f
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = r * 0.55f,
                style = Stroke(width = 1.5f)
            )
        }

        // Draggable thumbstick cap
        Surface(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(size * 0.46f),
            shape = CircleShape,
            color = if (dragging) accent.copy(alpha = 0.42f) else Color(0xFF1A221E).copy(alpha = 0.85f),
            border = BorderStroke(2.dp, if (dragging) accent else Color.White.copy(alpha = 0.55f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (dragging) Color.White else Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun XboxCrossDpad(
    btnSize: Dp,
    activeButton: String?,
    onPress: (String, Boolean) -> Unit
) {
    val grid = btnSize * 2.55f
    Box(modifier = Modifier.size(grid), contentAlignment = Alignment.Center) {
        DpadArm("▲", "UP", btnSize, activeButton == "UP", Modifier.align(Alignment.TopCenter), onPress)
        DpadArm("▼", "DOWN", btnSize, activeButton == "DOWN", Modifier.align(Alignment.BottomCenter), onPress)
        DpadArm("◄", "LEFT", btnSize, activeButton == "LEFT", Modifier.align(Alignment.CenterStart), onPress)
        DpadArm("►", "RIGHT", btnSize, activeButton == "RIGHT", Modifier.align(Alignment.CenterEnd), onPress)
        // Center pivot
        Box(
            modifier = Modifier
                .size(btnSize * 0.6f)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
        )
    }
}

@Composable
private fun DpadArm(
    symbol: String,
    name: String,
    size: Dp,
    active: Boolean,
    modifier: Modifier,
    onPress: (String, Boolean) -> Unit
) {
    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .pointerInput(name) {
                detectTapGestures(
                    onPress = {
                        onPress(name, true)
                        tryAwaitRelease()
                        onPress(name, false)
                    }
                )
            },
        shape = RoundedCornerShape(10.dp),
        color = if (active) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.56f),
        border = BorderStroke(1.2.dp, if (active) Color.White else Color.White.copy(alpha = 0.32f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun XboxFaceDiamond(
    btnSize: Dp,
    activeButton: String?,
    onPress: (String, Boolean) -> Unit
) {
    val container = btnSize * 2.85f
    Box(modifier = Modifier.size(container), contentAlignment = Alignment.Center) {
        XboxFaceCircle("Y", Color(0xFFFFC107), btnSize, activeButton == "Y", Modifier.align(Alignment.TopCenter), onPress)
        XboxFaceCircle("X", Color(0xFF29B6F6), btnSize, activeButton == "X", Modifier.align(Alignment.CenterStart), onPress)
        XboxFaceCircle("B", Color(0xFFFF5252), btnSize, activeButton == "B", Modifier.align(Alignment.CenterEnd), onPress)
        XboxFaceCircle("A", Color(0xFF76FF03), btnSize, activeButton == "A", Modifier.align(Alignment.BottomCenter), onPress)
    }
}

@Composable
private fun XboxFaceCircle(
    letter: String,
    color: Color,
    size: Dp,
    active: Boolean,
    modifier: Modifier,
    onPress: (String, Boolean) -> Unit
) {
    val scale by animateFloatAsState(if (active) 0.9f else 1f, spring(), label = "face_scale")
    Surface(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .pointerInput(letter) {
                detectTapGestures(
                    onPress = {
                        onPress(letter, true)
                        tryAwaitRelease()
                        onPress(letter, false)
                    }
                )
            }
            .testTag("hud_btn_${letter.lowercase()}"),
        shape = CircleShape,
        color = if (active) color.copy(alpha = 0.48f) else Color.Black.copy(alpha = 0.65f),
        border = BorderStroke(2.2.dp, color.copy(alpha = if (active) 1f else 0.85f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (active) Color.White else color
            )
        }
    }
}

@Composable
private fun CenterIconPill(label: String, active: Boolean, onPress: (Boolean) -> Unit) {
    Surface(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        onPress(true)
                        tryAwaitRelease()
                        onPress(false)
                    }
                )
            },
        shape = RoundedCornerShape(999.dp),
        color = if (active) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}

@Composable
private fun MiniInputChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, contentDescription = null, tint = if (active) color else Color.Gray, modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) color else Color.Gray)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
