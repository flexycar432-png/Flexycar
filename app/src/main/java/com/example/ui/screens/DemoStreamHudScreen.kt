package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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

/**
 * Interactive local Demo Mode HUD.
 * Honestly labeled DEMO MODE — lets users verify virtual touch controls,
 * paired hardware gamepads, keyboards, and mice without faking a remote GPU stream.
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
    onExit: (elapsedSeconds: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val primary = MaterialTheme.colorScheme.primary
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var lastPressed by remember { mutableStateOf("None") }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    BackHandler {
        onExit(elapsedSeconds.coerceAtLeast(1))
    }

    fun triggerControl(name: String) {
        lastPressed = name
        onTouchInput("Touch input: $name")
        if (vibrationEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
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
            contentDescription = game.title,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.35f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.85f),
                            Color.Black.copy(alpha = 0.50f),
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Telemetry HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        text = "DEMO MODE • NO LIVE HOST",
                        dotColor = DemoAmber,
                        containerColor = DemoAmberBg,
                        textColor = DemoAmber
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "${quality.label} • $mm:$ss",
                            style = MaterialTheme.typography.labelSmall,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Exit Demo HUD", tint = Color.White, modifier = Modifier.padding(8.dp))
                    }
                }
            }

            // Center Live Status & Input Echo
            Column(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = game.title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                    color = Color.White
                )
                Text(
                    text = "${mode.label} • Local Controller & Touch Preview",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "LAST INPUT: $lastInputFeedback",
                            style = MaterialTheme.typography.labelMedium,
                            color = primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InputBadge(Icons.Rounded.TouchApp, "Touch", true, primary)
                            InputBadge(Icons.Rounded.SportsEsports, "Gamepad", connectedDevices.hasGamepad, SteamCyan)
                            InputBadge(Icons.Rounded.Keyboard, "KB/Mouse", connectedDevices.hasKeyboard || connectedDevices.hasMouse, DemoAmber)
                        }
                    }
                }
            }

            // Bottom Virtual Gamepad Overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(touchOpacity),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Shoulder Triggers Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShoulderButton("L2") { triggerControl("L2") }
                        ShoulderButton("L1") { triggerControl("L1") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShoulderButton("R1") { triggerControl("R1") }
                        ShoulderButton("R2") { triggerControl("R2") }
                    }
                }

                // Main D-Pad | Start/Select | ABXY Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // D-Pad
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PadButton("▲") { triggerControl("D-Pad UP") }
                        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                            PadButton("◄") { triggerControl("D-Pad LEFT") }
                            PadButton("►") { triggerControl("D-Pad RIGHT") }
                        }
                        PadButton("▼") { triggerControl("D-Pad DOWN") }
                    }

                    // Select / Start
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniPillButton("SELECT") { triggerControl("SELECT") }
                        MiniPillButton("START") { triggerControl("START") }
                    }

                    // ABXY Face Buttons
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ActionCircle("Y", DemoAmber, lastPressed == "Y") { triggerControl("Y") }
                        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                            ActionCircle("X", SteamCyan, lastPressed == "X") { triggerControl("X") }
                            ActionCircle("B", Color(0xFFFF5252), lastPressed == "B") { triggerControl("B") }
                        }
                        ActionCircle("A", primary, lastPressed == "A") { triggerControl("A") }
                    }
                }
            }
        }
    }
}

@Composable
private fun InputBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = if (active) color else Color.Gray, modifier = Modifier.size(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) color else Color.Gray)
    }
}

@Composable
private fun ShoulderButton(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(width = 62.dp, height = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("hud_btn_${label.lowercase()}"),
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
private fun PadButton(symbol: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}

@Composable
private fun ActionCircle(label: String, color: Color, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("hud_btn_${label.lowercase()}"),
        shape = CircleShape,
        color = if (active) color.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.55f),
        border = BorderStroke(2.dp, color.copy(alpha = 0.85f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = color)
        }
    }
}

@Composable
private fun MiniPillButton(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}
