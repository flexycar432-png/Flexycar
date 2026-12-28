package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import kotlinx.coroutines.delay

enum class VirtualDesktopTarget(
    val displayName: String,
    val serverNode: String,
    val streamSpec: String,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val icon: ImageVector,
    val useRooftopBackdrop: Boolean
) {
    GAMEHUB_DESKTOP(
        displayName = "GameHub Desktop",
        serverNode = "SG-GH-01",
        streamSpec = "1080p • 60 FPS",
        accentPrimary = Color(0xFFA855F7),
        accentSecondary = Color(0xFFEC4899),
        icon = Icons.Rounded.SportsEsports,
        useRooftopBackdrop = true
    ),
    CLOUD_PC(
        displayName = "Cloud PC",
        serverNode = "SG-PC-04",
        streamSpec = "1080p • 60 FPS",
        accentPrimary = Color(0xFF38BDF8),
        accentSecondary = Color(0xFF6366F1),
        icon = Icons.Rounded.Computer,
        useRooftopBackdrop = true
    ),
    CLOUD_PHONE(
        displayName = "Cloud Phone",
        serverNode = "SG-IOS-02",
        streamSpec = "120Hz • HDR",
        accentPrimary = Color(0xFF22C55E),
        accentSecondary = Color(0xFF06B6D4),
        icon = Icons.Rounded.PhoneIphone,
        useRooftopBackdrop = false
    )
}

/**
 * Full-screen GameHub-style connecting overlay that smoothly spins and counts
 * from 1% to 100% with server handshake status text before revealing the
 * live Cloud Phone, Cloud PC, or GameHub Desktop workspace.
 */
@Composable
fun VirtualDesktopConnectorOverlay(
    visible: Boolean,
    target: VirtualDesktopTarget,
    onConnected: () -> Unit,
    modifier: Modifier = Modifier
) {
    var percent by remember(target) { mutableIntStateOf(1) }
    val currentOnConnected by rememberUpdatedState(onConnected)

    LaunchedEffect(visible, target) {
        if (!visible) return@LaunchedEffect
        percent = 1
        for (p in 1..100) {
            percent = p
            val stepDelay = when {
                p == 28 || p == 64 || p == 88 -> 52L
                p in 1..20 -> 20L
                p in 21..75 -> 18L
                p in 76..95 -> 24L
                else -> 32L
            }
            delay(stepDelay)
        }
        delay(420L)
        currentOnConnected()
    }

    val infinite = rememberInfiniteTransition(label = "vd_connect_spin")
    val spinDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vd_outer_spin"
    )
    val counterSpinDeg by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vd_inner_spin"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vd_glow_pulse"
    )

    val statusText = when {
        percent < 20 -> "Connecting to virtual server..."
        percent < 40 -> "Authenticating secure session..."
        percent < 62 -> "Starting virtual GPU & audio engine..."
        percent < 84 -> "Loading desktop environment & apps..."
        percent < 100 -> "Synchronizing display stream..."
        else -> "Virtual Desktop is connected"
    }

    val isDone = percent >= 100
    val ringColor = if (isDone) Color(0xFF22C55E) else target.accentPrimary
    val ringColor2 = if (isDone) Color(0xFF4ADE80) else target.accentSecondary

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(360)),
        modifier = modifier
            .fillMaxSize()
            .zIndex(200f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07060F))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("virtual_desktop_connector_overlay")
        ) {
            // Atmospheric background matching GameHub aesthetic
            if (target.useRooftopBackdrop) {
                PlayVerseArtworkImage(
                    drawableRes = R.drawable.img_gamehub_wallpaper_1798420143464,
                    contentDescription = "",
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.28f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0A0618).copy(alpha = 0.88f),
                                Color(0xFF0B0A1A).copy(alpha = 0.82f),
                                Color(0xFF05040B).copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            // Ambient radial glow behind spinner
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.24f * glowPulse),
                            ringColor2.copy(alpha = 0.08f * glowPulse),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width / 2f, size.height * 0.44f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Top Brand Chip
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ringColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = target.icon,
                            contentDescription = null,
                            tint = ringColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = target.displayName.uppercase(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // GameHub-style 1% -> 100% Spinning Ring
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val outerStroke = 4.dp.toPx()
                        val mainStroke = 9.dp.toPx()
                        val insetMain = 14.dp.toPx()

                        // Subtle orbital outer ring
                        drawArc(
                            color = Color.White.copy(alpha = 0.09f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = outerStroke)
                        )
                        // Fast spinning outer comet arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, ringColor2.copy(alpha = 0.85f), ringColor)
                            ),
                            startAngle = spinDeg,
                            sweepAngle = 115f,
                            useCenter = false,
                            style = Stroke(width = outerStroke, cap = StrokeCap.Round)
                        )
                        // Counter-spinning inner accent arc
                        drawArc(
                            color = ringColor2.copy(alpha = 0.45f),
                            startAngle = counterSpinDeg,
                            sweepAngle = 68f,
                            useCenter = false,
                            topLeft = Offset(insetMain + 10.dp.toPx(), insetMain + 10.dp.toPx()),
                            size = Size(
                                size.width - (insetMain + 10.dp.toPx()) * 2f,
                                size.height - (insetMain + 10.dp.toPx()) * 2f
                            ),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Main progress track
                        val trackSize = Size(size.width - insetMain * 2f, size.height - insetMain * 2f)
                        drawArc(
                            color = Color.White.copy(alpha = 0.12f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(insetMain, insetMain),
                            size = trackSize,
                            style = Stroke(width = mainStroke)
                        )
                        // Main progress arc (1%..100%)
                        drawArc(
                            brush = Brush.linearGradient(listOf(ringColor, ringColor2)),
                            startAngle = -90f,
                            sweepAngle = (percent / 100f) * 360f,
                            useCenter = false,
                            topLeft = Offset(insetMain, insetMain),
                            size = trackSize,
                            style = Stroke(width = mainStroke, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Connected",
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Text(
                            text = "$percent%",
                            color = Color.White,
                            fontSize = if (isDone) 24.sp else 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("virtual_desktop_connect_percent")
                        )
                        if (!isDone) {
                            Text(
                                text = "LOADING",
                                color = ringColor.copy(alpha = 0.9f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = if (isDone) "Virtual Desktop is connected" else "Connecting to ${target.displayName}",
                    color = if (isDone) Color(0xFF4ADE80) else Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusText,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { percent / 100f },
                    modifier = Modifier
                        .widthIn(max = 280.dp)
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ringColor,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Server Telemetry Strip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ConnectorInfoChip(Icons.Rounded.Dns, target.serverNode, ringColor)
                    ConnectorInfoChip(Icons.Rounded.Speed, target.streamSpec, ringColor2)
                }
            }
        }
    }
}

@Composable
private fun ConnectorInfoChip(icon: ImageVector, label: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
            Text(label, color = Color.White.copy(alpha = 0.88f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Clean top status pill displayed inside Cloud PC, GameHub Desktop, and Cloud Phone
 * after connection completes — replaces legacy "Demo" labels.
 */
@Composable
fun VirtualDesktopConnectedBadge(
    text: String = "Virtual Desktop is connected",
    darkSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "vd_dot_pulse")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vd_dot_alpha"
    )
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (darkSurface) Color(0xFF0E1B14).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.88f),
        border = BorderStroke(0.8.dp, Color(0xFF22C55E).copy(alpha = 0.65f)),
        modifier = modifier.testTag("virtual_desktop_connected_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E).copy(alpha = dotAlpha))
            )
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (darkSurface) Color(0xFFDCFCE7) else Color(0xFF14532D),
                maxLines = 1
            )
        }
    }
}
