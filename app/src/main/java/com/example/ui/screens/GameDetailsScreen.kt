package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServer
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.GamingMode
import com.example.data.model.HostStatusState
import com.example.data.model.MembershipTier
import com.example.data.model.NetworkTestState
import com.example.data.model.SteamConnectionState
import com.example.data.model.StreamQuality
import com.example.data.model.UserPreferences
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.StatusPill
import com.example.ui.components.SteamSetupDialog
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameDetailsScreen(
    game: GameEntity,
    steamOwnedGames: List<GameEntity>,
    prefs: UserPreferences,
    steamState: SteamConnectionState,
    hostStatus: HostStatusState,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    isSteamLinkInstalled: Boolean,
    isMoonlightInstalled: Boolean,
    customServers: List<RealCloudServer> = emptyList(),
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onConnectSteam: (steamId: String, apiKey: String) -> Unit,
    onDisconnectSteam: () -> Unit,
    onSaveCloudHost: (url: String, name: String, uuid: String) -> Unit,
    onRefreshHost: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onSelectTier: (MembershipTier) -> Unit,
    onStartGame: (mode: GamingMode, quality: StreamQuality, forceDemo: Boolean) -> Unit,
    onOpenCloudWeb: (RealCloudServer) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedMode by remember(game.id) {
        mutableStateOf(
            if (game.platform == "ANDROID") GamingMode.ANDROID_NATIVE else GamingMode.CLOUD_STREAMING
        )
    }
    var selectedQuality by remember(prefs.defaultQuality) { mutableStateOf(prefs.defaultQuality) }
    var showSteamDialog by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }

    if (showSteamDialog) {
        SteamSetupDialog(
            initialSteamId = prefs.steamId64,
            initialApiKey = prefs.steamApiKey,
            isConnected = steamState is SteamConnectionState.Connected,
            onDismiss = { showSteamDialog = false },
            onConnect = onConnectSteam,
            onDisconnect = onDisconnectSteam
        )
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cover Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                PlayVerseArtworkImage(
                    drawableRes = game.drawableRes,
                    imageUrl = game.steamCoverUrl,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(8.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("details_back_btn")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.65f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Navigate back",
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("details_fav_btn")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.65f)
                        ) {
                            Icon(
                                imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (game.isFavorite) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = game.categoryEnum.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (game.badgeText.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color(game.accentHex).copy(alpha = 0.8f))
                            ) {
                                Text(
                                    text = game.badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(game.accentHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Text("${game.rating}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                        Text("${game.releaseYear}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${game.publisher}  •  ${game.recommendedSpec}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Description + Supported Devices
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Supported Devices & Input",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    game.deviceList.forEach { device ->
                        val icon: ImageVector = when {
                            device.contains("Controller", true) -> Icons.Rounded.SportsEsports
                            device.contains("Keyboard", true) -> Icons.Rounded.Keyboard
                            device.contains("Touch", true) -> Icons.Rounded.TouchApp
                            else -> Icons.Rounded.Android
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                Text(device, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
                if (game.isComingSoon) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DemoAmberBg,
                        border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "COMING SOON (${game.releaseYear})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DemoAmber
                            )
                            Text(
                                text = "${game.title} is an upcoming release. Cloud streaming will unlock automatically on Play Verse & GeForce NOW when launched.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Game Info Grid
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoStatTile("Platform", game.platformEnum.label, Modifier.weight(1f))
                InfoStatTile("Steam ID", game.steamAppId?.toString() ?: "N/A", Modifier.weight(1f))
                InfoStatTile("Playtime", "${game.playtimeMinutes}m", Modifier.weight(1f))
            }
        }

        // Native Android Launch Section if Android-only
        if (game.platform == "ANDROID") {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Android, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Native Android Game", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "Package: ${game.androidPackage ?: "Unknown"}. Launches directly if installed on your device, or opens Google Play.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartGame(GamingMode.ANDROID_NATIVE, selectedQuality, false) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.weight(1f).testTag("launch_android_game_btn")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("START GAME")
                            }
                            OutlinedButton(
                                onClick = { onStartGame(GamingMode.DEMO_PREVIEW, selectedQuality, true) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, DemoAmber)
                            ) {
                                Text("DEMO HUD", color = DemoAmber)
                            }
                        }
                    }
                }
            }
        } else {
            // MANDATORY SIDE-BY-SIDE DUAL MODE SELECTOR FOR PC GAMES
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CHOOSE YOUR GAMING MODE",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Select one of two independent launch modes before starting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // OPTION 1: STEAM PLAY
                        DualModeCard(
                            title = "OPTION 1",
                            modeTitle = "STEAM PLAY",
                            subtitle = when (steamState) {
                                is SteamConnectionState.Connected -> "Connected • ${steamState.ownedCount} games"
                                is SteamConnectionState.Syncing -> "Syncing library..."
                                is SteamConnectionState.Error -> "Sync error"
                                SteamConnectionState.Disconnected -> "Connect Steam account"
                            },
                            badgeText = if (isSteamLinkInstalled) "CLIENT READY" else "STEAM LINK",
                            accent = SteamCyan,
                            icon = Icons.Rounded.Computer,
                            selected = selectedMode == GamingMode.STEAM_PLAY,
                            onClick = { selectedMode = GamingMode.STEAM_PLAY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_card_steam_play")
                        )

                        // OPTION 2: CLOUD STREAMING
                        DualModeCard(
                            title = "OPTION 2",
                            modeTitle = "CLOUD STREAMING",
                            subtitle = when (hostStatus) {
                                is HostStatusState.Online -> "Online • ${hostStatus.latencyMs}ms"
                                is HostStatusState.Checking -> "Checking host..."
                                is HostStatusState.Offline -> "Host offline"
                                HostStatusState.DemoOnly -> "Demo / Setup host"
                            },
                            badgeText = when (hostStatus) {
                                is HostStatusState.Online -> "GPU ONLINE"
                                else -> "DEMO READY"
                            },
                            accent = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.CloudQueue,
                            selected = selectedMode == GamingMode.CLOUD_STREAMING,
                            onClick = { selectedMode = GamingMode.CLOUD_STREAMING },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_card_cloud_streaming")
                        )
                    }
                }
            }

            // Dynamic Connection & Start Game Panel
            item {
                AnimatedVisibility(
                    visible = selectedMode == GamingMode.STEAM_PLAY,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    SteamPlayConnectionPanel(
                        game = game,
                        steamOwnedGames = steamOwnedGames,
                        steamState = steamState,
                        isSteamLinkInstalled = isSteamLinkInstalled,
                        onOpenSetup = { showSteamDialog = true },
                        onLaunchSteam = { onStartGame(GamingMode.STEAM_PLAY, selectedQuality, false) },
                        onLaunchDemo = { onStartGame(GamingMode.STEAM_PLAY, selectedQuality, true) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                AnimatedVisibility(
                    visible = selectedMode == GamingMode.CLOUD_STREAMING,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    CloudStreamingConnectionPanel(
                        game = game,
                        prefs = prefs,
                        hostStatus = hostStatus,
                        networkTestState = networkTestState,
                        selectedQuality = selectedQuality,
                        isMoonlightInstalled = isMoonlightInstalled,
                        onSelectQuality = { selectedQuality = it },
                        onSelectTier = onSelectTier,
                        onOpenHostSetup = { showHostDialog = true },
                        onRefreshHost = onRefreshHost,
                        onRunSpeedTest = onRunSpeedTest,
                        onStartCloud = { onStartGame(GamingMode.CLOUD_STREAMING, selectedQuality, false) },
                        onStartDemo = { onStartGame(GamingMode.CLOUD_STREAMING, selectedQuality, true) },
                        onOpenCloudWeb = onOpenCloudWeb,
                        customServers = customServers,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Connected Input Summary
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = if (connectedDevices.hasGamepad) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Input Devices Detected",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = buildString {
                                    append(if (connectedDevices.hasGamepad) "Gamepad: ${connectedDevices.gamepadNames.first()}" else "On-screen Touch Controls")
                                    if (connectedDevices.hasKeyboard) append("  •  Keyboard")
                                    if (connectedDevices.hasMouse) append("  •  Mouse")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DualModeCard(
    title: String,
    modeTitle: String,
    subtitle: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Selected",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = modeTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun SteamPlayConnectionPanel(
    game: GameEntity,
    steamOwnedGames: List<GameEntity>,
    steamState: SteamConnectionState,
    isSteamLinkInstalled: Boolean,
    onOpenSetup: () -> Unit,
    onLaunchSteam: () -> Unit,
    onLaunchDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Computer, contentDescription = null, tint = SteamCyan)
                    Text("Steam Play Connection", style = MaterialTheme.typography.titleMedium)
                }
                StatusPill(
                    text = when (steamState) {
                        is SteamConnectionState.Connected -> "CONNECTED"
                        is SteamConnectionState.Syncing -> "SYNCING"
                        is SteamConnectionState.Error -> "ERROR"
                        SteamConnectionState.Disconnected -> "NOT LINKED"
                    },
                    dotColor = if (steamState is SteamConnectionState.Connected) OnlineGreen else DemoAmber,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    textColor = if (steamState is SteamConnectionState.Connected) OnlineGreen else DemoAmber
                )
            }

            when (steamState) {
                is SteamConnectionState.Connected -> {
                    Text(
                        "Signed in as ${steamState.personaName} (${steamState.ownedCount} owned titles). " +
                            if (game.isSteamOwned) "${game.title} is verified in your Steam library!" else "Launch Steam Link to browse your full PC library.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is SteamConnectionState.Syncing -> {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                        color = SteamCyan
                    )
                    Text("Fetching owned games from Steam Web API...", style = MaterialTheme.typography.bodySmall, color = SteamCyan)
                }
                is SteamConnectionState.Error -> {
                    Text(steamState.message, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                }
                SteamConnectionState.Disconnected -> {
                    Text(
                        "Connect your own SteamID64 & Web API key to inspect compatible games. Streaming uses Valve's legitimate Steam Link Android app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (steamOwnedGames.isNotEmpty()) {
                Text("Compatible Steam Library", style = MaterialTheme.typography.labelLarge, color = SteamCyan)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(steamOwnedGames.take(6), key = { "st_${it.id}" }) { owned ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = owned.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            val steamCtx = LocalContext.current

            // Primary: Official Steam Account Sign-In Redirect (safe login strictly on Valve's official site/app)
            Button(
                onClick = { LaunchBridge.openSteamLogin(steamCtx) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SteamCyan,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("steam_official_login_btn")
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SIGN IN WITH STEAM (OFFICIAL)", style = MaterialTheme.typography.labelLarge)
            }

            if (game.steamAppId != null) {
                OutlinedButton(
                    onClick = { LaunchBridge.openSteamGamePage(steamCtx, game.steamAppId, game.title) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("steam_open_store_page_btn")
                ) {
                    Icon(Icons.Rounded.Computer, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OPEN ${game.title.uppercase()} ON STEAM", color = SteamCyan, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Text(
                text = "Steam Link app: ${if (isSteamLinkInstalled) "Installed" else "Not installed (Play Store prompt ready)"}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSteamLinkInstalled) OnlineGreen else DemoAmber
            )

            Text(
                text = "Note: Enter your Steam ID & password ONLY on Steam's official login page. Streaming the real PC game requires your signed-in Steam PC via Steam Link, or a real cloud PC server under Cloud Streaming.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenSetup,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SteamCyan),
                    modifier = Modifier.weight(1f).testTag("steam_connect_btn")
                ) {
                    Text(
                        if (steamState is SteamConnectionState.Connected) "SYNCED" else "API SYNC",
                        color = SteamCyan,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onLaunchSteam,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier.weight(1.3f).testTag("start_steam_play_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("LAUNCH STEAM LINK", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                }
            }

            OutlinedButton(
                onClick = onLaunchDemo,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().testTag("steam_demo_hud_btn")
            ) {
                Text("Preview Xbox Controls (Local Demo)", color = DemoAmber, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CloudStreamingConnectionPanel(
    game: GameEntity,
    prefs: UserPreferences,
    hostStatus: HostStatusState,
    networkTestState: NetworkTestState,
    selectedQuality: StreamQuality,
    isMoonlightInstalled: Boolean,
    onSelectQuality: (StreamQuality) -> Unit,
    onSelectTier: (MembershipTier) -> Unit,
    onOpenHostSetup: () -> Unit,
    onRefreshHost: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onStartCloud: () -> Unit,
    onStartDemo: () -> Unit,
    onOpenCloudWeb: (RealCloudServer) -> Unit,
    customServers: List<RealCloudServer> = emptyList(),
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val canUseLiveHost = hostStatus is HostStatusState.Online && !prefs.demoModeEnabled

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = primary)
                    Text("Cloud GPU Streaming", style = MaterialTheme.typography.titleMedium)
                }
                when (hostStatus) {
                    is HostStatusState.Online -> StatusPill("ONLINE ${hostStatus.latencyMs}ms", OnlineGreen, MaterialTheme.colorScheme.secondaryContainer, OnlineGreen)
                    is HostStatusState.Checking -> StatusPill("CHECKING", primary, MaterialTheme.colorScheme.primaryContainer, primary)
                    is HostStatusState.Offline -> StatusPill("OFFLINE", ErrorCrimson, MaterialTheme.colorScheme.errorContainer, ErrorCrimson)
                    HostStatusState.DemoOnly -> StatusPill("DEMO MODE", DemoAmber, DemoAmberBg, DemoAmber)
                }
            }

            // Server status line
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (hostStatus) {
                                is HostStatusState.Online -> "${hostStatus.hostName} • ${hostStatus.details}"
                                is HostStatusState.Offline -> hostStatus.reason
                                is HostStatusState.Checking -> "Probing remote host endpoint..."
                                HostStatusState.DemoOnly -> "No live Sunshine/Cloud GPU host configured"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Moonlight client: ${if (isMoonlightInstalled) "Installed" else "Not installed"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenHostSetup,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, primary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("cloud_host_config_btn")
                    ) {
                        Text("SERVER", color = primary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Free vs Premium Cloud tier toggle
            Text("Cloud Gaming Tier", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MembershipTier.entries.take(2).forEach { tier ->
                    val selected = prefs.selectedTier == tier || (tier == MembershipTier.PREMIUM && prefs.selectedTier == MembershipTier.ULTRA)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTier(tier) },
                        label = {
                            Text(
                                text = if (tier == MembershipTier.FREE) "Free Cloud" else "Premium Cloud",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("cloud_tier_${tier.name.lowercase()}")
                    )
                }
            }

            // 720p / 1080p / 4K Quality Selector
            Text("Stream Resolution", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StreamQuality.entries.forEach { quality ->
                    val locked = quality.requiresPremium && prefs.selectedTier == MembershipTier.FREE
                    FilterChip(
                        selected = selectedQuality == quality,
                        onClick = { onSelectQuality(quality) },
                        label = {
                            Text(
                                text = if (locked) "${quality.label} (Pro)" else quality.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("quality_${quality.label.lowercase()}")
                    )
                }
            }

            // Network Speed Test Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Speed, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                            Text("Network Speed Test", style = MaterialTheme.typography.titleSmall)
                        }
                        OutlinedButton(
                            onClick = onRunSpeedTest,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("details_speed_test_btn")
                        ) {
                            Text(
                                if (networkTestState is NetworkTestState.Running) "TESTING..." else "RUN TEST",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = primary
                            )
                        }
                    }

                    when (networkTestState) {
                        is NetworkTestState.Running -> {
                            LinearProgressIndicator(
                                progress = { networkTestState.progress },
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                                color = primary
                            )
                            Text(networkTestState.phase, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        is NetworkTestState.Completed -> {
                            val m = networkTestState.metrics
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ping: ${m.pingMs} ms", style = MaterialTheme.typography.labelMedium, color = primary)
                                Text("Jitter: ${m.jitterMs} ms", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("${"%.1f".format(m.downloadMbps)} Mbps", style = MaterialTheme.typography.labelMedium, color = OnlineGreen)
                            }
                            Text(m.verdict, style = MaterialTheme.typography.bodySmall, color = OnlineGreen)
                        }
                        is NetworkTestState.Failed -> {
                            Text(networkTestState.reason, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                        NetworkTestState.Idle -> {
                            Text(
                                "Recommended for ${selectedQuality.label}: ${selectedQuality.minBandwidthMbps}+ Mbps download.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Primary: Each player uses their own account on 3A Cloud Gaming (WeChat) or NVIDIA GeForce NOW / OpenNOW
            val geForceServer = remember(game.id) { RealCloudServerCatalog.geForceNowForGame(game) }
            val threeAServer = remember(game.id) { RealCloudServerCatalog.threeAForGame(game) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenCloudWeb(threeAServer) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB5F22B),
                        contentColor = Color(0xFF0A1403)
                    ),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("play_three_a_primary_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3A云游",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { onOpenCloudWeb(geForceServer) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF76B900),
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("play_geforce_now_primary_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "GEFORCE NOW",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }
            }

            // Secondary: Custom Sunshine/Moonlight host or Local Demo HUD
            OutlinedButton(
                onClick = if (canUseLiveHost) onStartCloud else onStartDemo,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (canUseLiveHost) primary else DemoAmber.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_cloud_session_btn")
            ) {
                Icon(
                    Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = if (canUseLiveHost) primary else DemoAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (canUseLiveHost) "STREAM FROM CUSTOM SUNSHINE PC" else "PREVIEW LOCAL DEMO HUD",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (canUseLiveHost) primary else DemoAmber
                )
            }

            // Real Official Cloud Gaming Servers (3A云游, GeForce NOW, GameHub, Xbox Cloud, OnePlay, JioGamesCloud, etc.)
            val ctx = LocalContext.current
            val recommendedServers = remember(game.id, customServers) {
                RealCloudServerCatalog.recommendedForGame(game, customServers)
            }

            // Native Android launch option for hybrid titles like Minecraft PE/Bedrock
            if (game.platform == "BOTH" && !game.androidPackage.isNullOrBlank()) {
                val pkg = game.androidPackage
                val installed = remember(pkg) { LaunchBridge.isPackageInstalled(ctx, pkg) }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OnlineGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, OnlineGreen.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Android, contentDescription = null, tint = OnlineGreen, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (installed) "Native Android App Installed" else "Play Native on Android",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = if (installed) "Launch ${game.title} directly on this device." else "Install from Google Play Store for native mobile gameplay.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (installed) LaunchBridge.launchAndroidGame(ctx, pkg, game.title)
                                else LaunchBridge.openPlayStore(ctx, pkg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OnlineGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("native_android_launch_btn")
                        ) {
                            Text(
                                text = if (installed) "LAUNCH" else "PLAY STORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.Black
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "REAL CLOUD GAMING SERVERS",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                color = primary
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Every player signs into their own 3A Cloud Gaming (WeChat) or NVIDIA GeForce NOW / OpenNOW account — no shared passwords are stored. You can also launch the official GameHub (GameSir) app or pair your own Sunshine/Moonlight PC.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recommendedServers.forEach { server ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("real_server_${server.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, if (server.isFreeTier) OnlineGreen.copy(alpha = 0.55f) else primary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = server.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (server.isFreeTier) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = OnlineGreen.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = "FREE TIER",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = OnlineGreen,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Region: ${server.region}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteamCyan
                                )
                                Text(
                                    text = server.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = server.tierInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val targetServer = if (server.id == "geforce_now") {
                                            RealCloudServerCatalog.geForceNowForGame(game)
                                        } else {
                                            server
                                        }
                                        onOpenCloudWeb(targetServer)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("play_in_app_${server.id}")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "PLAY IN APP",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { RealCloudServerCatalog.openServer(ctx, server) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, primary.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("open_external_${server.id}")
                                ) {
                                    Text(
                                        text = "OPEN APP/WEB",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
