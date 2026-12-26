package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.SteamConnectionState
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class CloudPhoneAppTile(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val artworkRes: Int? = null,
    val imageUrl: String? = null,
    val accent: Color,
    val onTap: () -> Unit
)

/**
 * Full-screen virtual Cloud Phone interface inside Play Verse.
 * Honestly labeled DEMO CLOUD PHONE when no live Sunshine/Moonlight host is connected,
 * while launching real Steam Link, Moonlight, speed tests, and controller HUD directly.
 */
@Composable
fun CloudPhoneScreen(
    allGames: List<GameEntity>,
    prefs: UserPreferences,
    hostStatus: HostStatusState,
    steamState: SteamConnectionState,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onOpenGameDetails: (GameEntity) -> Unit,
    onOpenGamepadTest: (GameEntity) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onSaveCloudHost: (url: String, name: String, uuid: String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExit)

    val primary = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    var clockText by remember { mutableStateOf(currentClock()) }
    var showSpeedOverlay by remember { mutableStateOf(false) }
    var showRecentsOverlay by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = currentClock()
            delay(15_000)
        }
    }

    if (showHostDialog) {
        CloudHostSetupDialog(
            initialUrl = prefs.cloudHostUrl,
            initialName = prefs.cloudHostName,
            initialUuid = prefs.cloudHostUuid,
            onDismiss = { showHostDialog = false },
            onSaveAndCheck = onSaveCloudHost
        )
    }

    val featuredApps = remember(allGames, primary, mutedColor) {
        val topGames = allGames.take(4).map { game ->
            CloudPhoneAppTile(
                id = "cp_${game.id}",
                label = when (game.id) {
                    "gta_v" -> "GTA V"
                    "forza_horizon_5" -> "Forza 5"
                    "rdr2" -> "RDR 2"
                    "cyberpunk_2077" -> "Cyberpunk"
                    else -> game.title
                },
                artworkRes = game.drawableRes,
                imageUrl = game.steamCoverUrl,
                accent = Color(game.accentHex),
                onTap = { onOpenGameDetails(game) }
            )
        }
        val utilities = listOf(
            CloudPhoneAppTile(
                id = "cp_steam",
                label = "Steam Link",
                icon = Icons.Rounded.Computer,
                accent = SteamCyan,
                onTap = onLaunchSteamLink
            ),
            CloudPhoneAppTile(
                id = "cp_moonlight",
                label = "Moonlight",
                icon = Icons.Rounded.CloudQueue,
                accent = primary,
                onTap = onLaunchMoonlight
            ),
            CloudPhoneAppTile(
                id = "cp_gamepad",
                label = "Controller",
                icon = Icons.Rounded.SportsEsports,
                accent = OnlineGreen,
                onTap = {
                    val target = allGames.firstOrNull() ?: return@CloudPhoneAppTile
                    onOpenGamepadTest(target)
                }
            ),
            CloudPhoneAppTile(
                id = "cp_speed",
                label = "Speed Test",
                icon = Icons.Outlined.Speed,
                accent = DemoAmber,
                onTap = {
                    showSpeedOverlay = true
                    onRunSpeedTest()
                }
            ),
            CloudPhoneAppTile(
                id = "cp_settings",
                label = "Host Setup",
                icon = Icons.Rounded.Settings,
                accent = mutedColor,
                onTap = { showHostDialog = true }
            )
        )
        topGames + utilities
    }

    val isLiveHost = hostStatus is HostStatusState.Online && !prefs.demoModeEnabled

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Virtual Cloud Phone full-bleed wallpaper
        PlayVerseArtworkImage(
            drawableRes = R.drawable.img_card_cyber_night,
            contentDescription = "Cloud Phone wallpaper",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.72f),
                            Color(0xFF040D07).copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Virtual Phone Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = clockText,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    StatusPill(
                        text = if (isLiveHost) "LIVE HOST • ${(hostStatus as HostStatusState.Online).latencyMs}ms" else "DEMO CLOUD PHONE",
                        dotColor = if (isLiveHost) OnlineGreen else DemoAmber,
                        containerColor = if (isLiveHost) MaterialTheme.colorScheme.secondaryContainer else DemoAmberBg,
                        textColor = if (isLiveHost) OnlineGreen else DemoAmber
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = "Network", tint = primary, modifier = Modifier.size(16.dp))
                    Icon(Icons.Rounded.BatteryFull, contentDescription = "Virtual power", tint = Color.White, modifier = Modifier.size(16.dp))
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("cloud_phone_exit_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Exit Cloud Phone", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Virtual Cloud Phone Home Clock & Specs Widget
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "PLAY VERSE  •  VIRTUAL CLOUD PHONE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = primary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpecMini("MODE", if (isLiveHost) "LIVE" else "DEMO", if (isLiveHost) OnlineGreen else DemoAmber)
                        SpecMini("RES", prefs.defaultQuality.label, primary)
                        SpecMini("INPUT", if (connectedDevices.hasGamepad) "PAD" else "TOUCH", SteamCyan)
                        SpecMini("STEAM", if (steamState is SteamConnectionState.Connected) "ON" else "OFF", SteamCyan)
                    }
                }
                if (!isLiveHost) {
                    Text(
                        text = "Local preview shell — connect a Sunshine/Moonlight host or Steam Link to stream real remote sessions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Virtual Phone App Icon Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredApps, key = { it.id }) { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = app.onTap)
                            .padding(vertical = 4.dp)
                            .testTag(app.id),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF101814))
                                .border(1.5.dp, app.accent.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (app.artworkRes != null) {
                                PlayVerseArtworkImage(
                                    drawableRes = app.artworkRes,
                                    imageUrl = app.imageUrl,
                                    contentDescription = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (app.icon != null) {
                                Icon(
                                    imageVector = app.icon,
                                    contentDescription = app.label,
                                    tint = app.accent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Virtual Android Phone Bottom Dock + Navigation Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showHostDialog = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Host Settings", tint = Color.White)
                        }
                        IconButton(onClick = onLaunchSteamLink) {
                            Icon(Icons.Rounded.Computer, contentDescription = "Steam Link", tint = SteamCyan)
                        }
                        IconButton(onClick = onLaunchMoonlight) {
                            Icon(Icons.Rounded.CloudQueue, contentDescription = "Moonlight", tint = primary)
                        }
                        IconButton(onClick = { showSpeedOverlay = true; onRunSpeedTest() }) {
                            Icon(Icons.Outlined.Speed, contentDescription = "Speed Test", tint = DemoAmber)
                        }
                    }
                }

                // Virtual Android 3-button nav strip (Back / Home / Recents)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        when {
                            showSpeedOverlay -> showSpeedOverlay = false
                            showRecentsOverlay -> showRecentsOverlay = false
                            else -> onExit()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Virtual Back", tint = Color.White.copy(alpha = 0.85f))
                    }
                    IconButton(onClick = {
                        showSpeedOverlay = false
                        showRecentsOverlay = false
                    }) {
                        Icon(Icons.Rounded.Home, contentDescription = "Virtual Home", tint = primary)
                    }
                    IconButton(onClick = { showRecentsOverlay = !showRecentsOverlay }) {
                        Icon(Icons.Rounded.ViewAgenda, contentDescription = "Virtual Apps", tint = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }

        // Inline Live Speed Test Overlay inside Cloud Phone
        AnimatedVisibility(
            visible = showSpeedOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, primary)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cloud Phone Speed Test", style = MaterialTheme.typography.titleMedium, color = primary)
                        IconButton(onClick = { showSpeedOverlay = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    when (networkTestState) {
                        is NetworkTestState.Running -> {
                            LinearProgressIndicator(
                                progress = { networkTestState.progress },
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                                color = primary
                            )
                            Text(networkTestState.phase, style = MaterialTheme.typography.bodySmall)
                        }
                        is NetworkTestState.Completed -> {
                            val m = networkTestState.metrics
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                SpecMini("PING", "${m.pingMs}ms", primary)
                                SpecMini("JITTER", "${m.jitterMs}ms", Color.White)
                                SpecMini("DOWN", "${"%.1f".format(m.downloadMbps)}Mbps", OnlineGreen)
                            }
                            Text(m.verdict, style = MaterialTheme.typography.bodySmall, color = OnlineGreen)
                        }
                        is NetworkTestState.Failed -> {
                            Text(networkTestState.reason, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                        NetworkTestState.Idle -> {
                            Text("Tap Run Test to measure live latency and download speed.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Button(
                        onClick = onRunSpeedTest,
                        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("RUN AGAIN")
                    }
                }
            }
        }

        // Virtual Recents / Quick Switcher Overlay
        AnimatedVisibility(
            visible = showRecentsOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, SteamCyan)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Apps, contentDescription = null, tint = SteamCyan)
                            Text("Quick App Switcher", style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { showRecentsOverlay = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    allGames.take(3).forEach { game ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showRecentsOverlay = false; onOpenGameDetails(game) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = primary)
                                Text(game.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            }
                        }
                    }
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Exit Full-Screen Cloud Phone")
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecMini(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

private fun currentClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
