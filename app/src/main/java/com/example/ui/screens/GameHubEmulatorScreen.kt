package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.launch.RealCloudServer
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.GameEntity
import com.example.data.model.SteamConnectionState
import com.example.data.model.UserPreferences
import com.example.ui.components.AddRealServerDialog
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.VirtualDesktopConnectedBadge
import com.example.ui.components.VirtualDesktopConnectorOverlay
import com.example.ui.components.VirtualDesktopTarget
import kotlinx.coroutines.delay

private enum class RealHubStage {
    PIN_LOCK,
    HUB,
    CONNECTING_SERVER
}

@Composable
private fun GameHubPinLockScreen(
    pinInput: String,
    pinError: Boolean,
    onPinChange: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onBack: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04060E))
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding(),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .testTag("gamehub_pin_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        val infoSection: @Composable (Modifier) -> Unit = { sectionMod ->
            Column(
                modifier = sectionMod,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1D4ED8).copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, Color(0xFF60A5FA))
                ) {
                    Text(
                        "🔒 GAMEHUB CLOUD GAMING",
                        color = Color(0xFF93C5FD),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    "Enter 4-Digit Security PIN",
                    color = Color.White,
                    fontSize = if (isLandscape) 16.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    "Enter your secret PIN to unlock GameHub Cloud Gaming Library & Steam Vault",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // PIN dots display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    for (i in 0 until 4) {
                        val filled = i < pinInput.length
                        Surface(
                            shape = CircleShape,
                            color = when {
                                pinError -> Color(0xFFEF4444)
                                filled -> Color(0xFF3B82F6)
                                else -> Color(0xFF1E293B)
                            },
                            border = BorderStroke(
                                1.2.dp,
                                when {
                                    pinError -> Color(0xFFFCA5A5)
                                    filled -> Color(0xFF93C5FD)
                                    else -> Color(0xFF475569)
                                }
                            ),
                            modifier = Modifier.size(16.dp)
                        ) {}
                    }
                }

                if (pinError) {
                    Text(
                        text = "Incorrect PIN — please try again",
                        color = Color(0xFFFCA5A5),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("gamehub_pin_error_text")
                    )
                } else {
                    Text(
                        text = "🔒 Secure Vault Protected",
                        color = Color(0xFF60A5FA),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        val keypadSection: @Composable (Modifier) -> Unit = { padMod ->
            Column(
                modifier = padMod,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("⌫", "0", "✓")
                )
                rows.forEach { r ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        r.forEach { digit ->
                            val isEnter = digit == "✓"
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isEnter) Color(0xFF2563EB) else Color(0xFF1E293B),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isEnter) Color(0xFF93C5FD) else Color.White.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        when (digit) {
                                            "⌫" -> if (pinInput.isNotEmpty()) onPinChange(pinInput.dropLast(1))
                                            "✓" -> onUnlock(pinInput)
                                            else -> {
                                                if (pinInput.length < 4) {
                                                    val next = pinInput + digit
                                                    onPinChange(next)
                                                    if (next.length == 4) {
                                                        onUnlock(next)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    .testTag(
                                        when (digit) {
                                            "⌫" -> "gamehub_pin_backspace"
                                            "✓" -> "gamehub_pin_enter"
                                            else -> "gamehub_pin_digit_$digit"
                                        }
                                    )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = digit,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F1423),
            border = BorderStroke(1.2.dp, Color(0xFF3B82F6)),
            modifier = Modifier
                .widthIn(max = if (isLandscape) 660.dp else 400.dp)
                .fillMaxWidth(if (isLandscape) 0.90f else 0.88f)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    infoSection(Modifier.weight(1f))
                    keypadSection(Modifier.weight(1.1f))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    infoSection(Modifier.fillMaxWidth())
                    keypadSection(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/**
 * Full-screen in-app "New Cloud Gaming" Hub powered exclusively by REAL cloud gaming
 * providers (GeForce NOW, Xbox Cloud Gaming, Boosteroid, JioGamesCloud, Amazon Luna,
 * Shadow Cloud PC) plus real PC streaming bridges (Steam Link & Moonlight).
 * Opens official cloud web players directly inside Play Verse (no Chrome bounce, no fake games).
 */
@Composable
fun GameHubEmulatorScreen(
    allGames: List<GameEntity>,
    prefs: UserPreferences = UserPreferences(),
    steamState: SteamConnectionState = SteamConnectionState.Disconnected,
    customServers: List<RealCloudServer> = emptyList(),
    serverLatencies: Map<String, Int> = emptyMap(),
    isPingingServers: Boolean = false,
    onAddCustomServer: (name: String, region: String, url: String) -> String? = { _, _, _ -> null },
    onRemoveCustomServer: (String) -> Unit = {},
    onPingServers: () -> Unit = {},
    onSaveCloudHost: (url: String, hostName: String, hostUuid: String) -> Unit = { _, _, _ -> },
    isGameHubInstalled: Boolean = false,
    onLaunchGameHubApp: () -> Unit = {},
    onOpenNvidiaPcHost: () -> Unit = {},
    onOpenCloudServer: (RealCloudServer) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onLaunchOpenNow: () -> Unit = {},
    onOpenThreeACloud: () -> Unit = {},
    onLaunchSteamLogin: () -> Unit = {},
    onGamepadInput: (String) -> Unit = {},
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    DisposableEffect(context) {
        val activity = context.findEmuActivity()
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity?.requestedOrientation = prev }
    }

    var isConnected by remember { mutableStateOf(false) }
    var stage by remember { mutableStateOf(RealHubStage.PIN_LOCK) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All Real Games") }
    var pickedGameForServer by remember { mutableStateOf<GameEntity?>(null) }
    var launchingGame by remember { mutableStateOf<GameEntity?>(null) }
    var launchingServer by remember { mutableStateOf<RealCloudServer?>(null) }
    var showAddServerDialog by remember { mutableStateOf(false) }
    var showHostSetupDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showAddServerDialog -> showAddServerDialog = false
            showHostSetupDialog -> showHostSetupDialog = false
            pickedGameForServer != null -> pickedGameForServer = null
            stage == RealHubStage.CONNECTING_SERVER -> {
                stage = RealHubStage.HUB
                launchingServer = null
            }
            else -> onExit()
        }
    }

    val orderedGames = remember(allGames) {
        val priority = listOf("gta_v", "forza_horizon_5", "rdr2", "cyberpunk_2077", "minecraft_java_bedrock")
        val top = priority.mapNotNull { id -> allGames.firstOrNull { it.id == id } }
        val rest = allGames.filter { g -> top.none { it.id == g.id } && !g.title.contains("GTA VI", true) }
        top + rest
    }

    val filteredGames = remember(orderedGames, selectedFilter) {
        when (selectedFilter) {
            "Free Tier" -> orderedGames.filter {
                it.title.contains("Fortnite", true) ||
                    it.title.contains("Apex", true) ||
                    it.title.contains("Genshin", true) ||
                    it.title.contains("Rocket", true) ||
                    it.title.contains("Counter-Strike", true) ||
                    it.title.contains("Minecraft", true)
            }
            "Open World" -> orderedGames.filter {
                it.title.contains("Grand Theft Auto", true) ||
                    it.title.contains("Red Dead", true) ||
                    it.title.contains("Cyberpunk", true) ||
                    it.title.contains("ANANTA", true) ||
                    it.title.contains("NTE", true)
            }
            "Racing" -> orderedGames.filter { it.category.equals("RACING", true) || it.title.contains("Forza", true) }
            "Action" -> orderedGames.filter { it.category.equals("ACTION", true) }
            else -> orderedGames
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06060B))
            .testTag("gamehub_emulator_root")
    ) {
        when (stage) {
            RealHubStage.PIN_LOCK -> {
                GameHubPinLockScreen(
                    pinInput = pinInput,
                    pinError = pinError,
                    onPinChange = {
                        pinInput = it
                        if (pinError) pinError = false
                    },
                    onUnlock = { candidate ->
                        if (candidate == "2580") {
                            pinError = false
                            stage = RealHubStage.HUB
                        } else {
                            pinError = true
                            pinInput = ""
                        }
                    },
                    onBack = onExit
                )
            }

            RealHubStage.HUB -> {
                val allRealServers = remember(customServers) {
                    customServers + RealCloudServerCatalog.servers
                }
                RealCloudGamingHubContent(
                    games = filteredGames,
                    servers = allRealServers,
                    serverLatencies = serverLatencies,
                    isPingingServers = isPingingServers,
                    selectedFilter = selectedFilter,
                    onSelectFilter = { selectedFilter = it },
                    onBack = onExit,
                    steamState = steamState,
                    onOpenSteamLogin = onLaunchSteamLogin,
                    onOpenAddServer = { showAddServerDialog = true },
                    onRemoveCustomServer = onRemoveCustomServer,
                    onPingServers = onPingServers,
                    onSelectServer = { server ->
                        onGamepadInput("Server:${server.id}")
                        launchingGame = null
                        launchingServer = server
                        stage = RealHubStage.CONNECTING_SERVER
                    },
                    onSelectGame = { game ->
                        pickedGameForServer = game
                    },
                    onLaunchSteamLink = onLaunchSteamLink,
                    onLaunchMoonlight = onLaunchMoonlight,
                    onLaunchOpenNow = onLaunchOpenNow,
                    onOpenThreeACloud = onOpenThreeACloud,
                    isGameHubInstalled = isGameHubInstalled,
                    onLaunchGameHubApp = onLaunchGameHubApp,
                    onOpenNvidiaPcHost = onOpenNvidiaPcHost
                )

                pickedGameForServer?.let { game ->
                    RealServerPickerDialog(
                        game = game,
                        servers = RealCloudServerCatalog.recommendedForGame(game, customServers),
                        serverLatencies = serverLatencies,
                        onDismiss = { pickedGameForServer = null },
                        onPickServer = { server ->
                            pickedGameForServer = null
                            launchingGame = game
                            launchingServer = server.copy(name = "${server.name} • ${game.title}")
                            stage = RealHubStage.CONNECTING_SERVER
                        },
                        onLaunchOpenNow = {
                            pickedGameForServer = null
                            onLaunchOpenNow()
                        },
                        onOpenThreeACloud = {
                            pickedGameForServer = null
                            onOpenThreeACloud()
                        },
                        onLaunchSteamLink = {
                            pickedGameForServer = null
                            onLaunchSteamLink()
                        },
                        onLaunchMoonlight = {
                            pickedGameForServer = null
                            onLaunchMoonlight()
                        }
                    )
                }

                if (showAddServerDialog) {
                    AddRealServerDialog(
                        onDismiss = { showAddServerDialog = false },
                        onAddServer = onAddCustomServer,
                        onOpenHostPairing = { showHostSetupDialog = true }
                    )
                }

                if (showHostSetupDialog) {
                    CloudHostSetupDialog(
                        initialUrl = prefs.cloudHostUrl,
                        initialName = prefs.cloudHostName,
                        initialUuid = prefs.cloudHostUuid,
                        onDismiss = { showHostSetupDialog = false },
                        onSaveAndCheck = onSaveCloudHost
                    )
                }
            }

            RealHubStage.CONNECTING_SERVER -> {
                val targetServer = launchingServer
                RealCloudLaunchingScreen(
                    game = launchingGame,
                    server = targetServer,
                    onCancel = {
                        stage = RealHubStage.HUB
                        launchingServer = null
                    },
                    onReady = {
                        stage = RealHubStage.HUB
                        if (targetServer != null) {
                            onOpenCloudServer(targetServer)
                        }
                    }
                )
            }
        }

        VirtualDesktopConnectorOverlay(
            visible = !isConnected,
            target = VirtualDesktopTarget.GAMEHUB_DESKTOP,
            onConnected = { isConnected = true }
        )
    }
}

@Composable
private fun RealCloudGamingHubContent(
    games: List<GameEntity>,
    servers: List<RealCloudServer>,
    serverLatencies: Map<String, Int>,
    isPingingServers: Boolean,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onBack: () -> Unit,
    steamState: SteamConnectionState,
    onOpenSteamLogin: () -> Unit,
    onOpenAddServer: () -> Unit,
    onRemoveCustomServer: (String) -> Unit,
    onPingServers: () -> Unit,
    onSelectServer: (RealCloudServer) -> Unit,
    onSelectGame: (GameEntity) -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onLaunchOpenNow: () -> Unit,
    onOpenThreeACloud: () -> Unit,
    isGameHubInstalled: Boolean,
    onLaunchGameHubApp: () -> Unit,
    onOpenNvidiaPcHost: () -> Unit
) {
    val filters = listOf("All Real Games", "Free Tier", "Open World", "Racing", "Action")

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF090D16), Color(0xFF06080E))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("gamehub_emu_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("GameHub Cloud Gaming", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1D4ED8).copy(alpha = 0.28f),
                            border = BorderStroke(0.7.dp, Color(0xFF60A5FA))
                        ) {
                            Text(
                                "GAMEHUB CLOUD",
                                color = Color(0xFF93C5FD),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "Official GameHub (GameSir) • Each player uses own 3A (WeChat) or NVIDIA/OpenNOW account",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp
                    )
                }

                // Real Steam account button
                val steamConnected = steamState is SteamConnectionState.Connected
                val steamLabel = if (steamState is SteamConnectionState.Connected) {
                    "Steam: ${steamState.ownedCount} Games"
                } else {
                    "Steam Login"
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (steamConnected) Color(0xFF1E3A8A).copy(alpha = 0.85f) else Color(0xFF1E293B),
                    border = BorderStroke(1.dp, if (steamConnected) Color(0xFF60A5FA) else Color(0xFF475569)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenSteamLogin)
                        .testTag("gamehub_steam_login_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Steam",
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = steamLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                VirtualDesktopConnectedBadge(text = "GameHub Cloud Connected", darkSurface = true)
            }

            // Real Cloud Servers Carousel (Add custom server, live ping test, 3A云游, OpenNOW, official servers)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF172554),
                        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.85f)),
                        modifier = Modifier
                            .width(142.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenAddServer)
                            .testTag("gamehub_add_server_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add Server", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                                Text("Add Server", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("Custom / Own PC", color = Color(0xFFBFDBFE), fontSize = 9.sp, maxLines = 1)
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(0.9.dp, Color(0xFF94A3B8).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .width(114.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isPingingServers, onClick = onPingServers)
                            .testTag("gamehub_ping_servers_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isPingingServers) {
                                CircularProgressIndicator(
                                    color = Color(0xFF4ADE80),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Test Ping", tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                            }
                            Text(if (isPingingServers) "Testing..." else "Test Ping", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF142407),
                        border = BorderStroke(1.dp, Color(0xFFB5F22B).copy(alpha = 0.85f)),
                        modifier = Modifier
                            .width(172.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenThreeACloud)
                            .testTag("gamehub_open_3a_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = Color(0xFFB5F22B), modifier = Modifier.size(16.dp))
                            Text("3A云游 (3A Cloud)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("WeChat Login & App", color = Color(0xFFD9F99D), fontSize = 9.sp)
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0A2A1C),
                        border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.85f)),
                        modifier = Modifier
                            .width(168.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLaunchOpenNow)
                            .testTag("gamehub_open_opennow_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                            Text("OpenNOW App", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Play Store RTX Client", color = Color(0xFFBBF7D0), fontSize = 9.sp)
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E1B4B),
                        border = BorderStroke(1.dp, Color(0xFF818CF8).copy(alpha = 0.9f)),
                        modifier = Modifier
                            .width(172.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLaunchGameHubApp)
                            .testTag("gamehub_open_real_app_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFFA5B4FC), modifier = Modifier.size(16.dp))
                            Text("Real GameHub App", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isGameHubInstalled) "Launch com.xiaoji.egggame" else "Install from Play Store",
                                color = Color(0xFFC7D2FE),
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0A1410),
                        border = BorderStroke(1.dp, Color(0xFF76B900).copy(alpha = 0.9f)),
                        modifier = Modifier
                            .width(172.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenNvidiaPcHost)
                            .testTag("gamehub_open_nvidia_pc_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Computer, contentDescription = null, tint = Color(0xFF76B900), modifier = Modifier.size(16.dp))
                            Text("NVIDIA PC Host", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("NVENC • Sunshine + RDP", color = Color(0xFFBEF264), fontSize = 9.sp, maxLines = 1)
                        }
                    }
                }
                items(servers, key = { it.id }) { server ->
                    val latency = serverLatencies[server.id]
                    val badgeText = when {
                        latency != null && latency > 0 -> "${latency}ms"
                        latency == -1 -> "OFFLINE"
                        server.isCustom -> "CUSTOM"
                        server.isFreeTier -> "FREE TIER"
                        else -> "PRO CLOUD"
                    }
                    val badgeColor = when {
                        latency != null && latency in 1..120 -> Color(0xFF86EFAC)
                        latency != null && latency > 120 -> Color(0xFFFDE047)
                        latency == -1 -> Color(0xFFFCA5A5)
                        server.isCustom -> Color(0xFFC4B5FD)
                        server.isFreeTier -> Color(0xFF86EFAC)
                        else -> Color(0xFFBAE6FD)
                    }
                    val borderColor = when {
                        server.isCustom -> Color(0xFFA78BFA).copy(alpha = 0.8f)
                        server.isFreeTier -> Color(0xFF22C55E).copy(alpha = 0.7f)
                        else -> Color(0xFF38BDF8).copy(alpha = 0.55f)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (server.isCustom) Color(0xFF1F1635) else Color(0xFF131426).copy(alpha = 0.94f),
                        border = BorderStroke(0.9.dp, borderColor),
                        modifier = Modifier
                            .width(if (server.isCustom) 224.dp else 198.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectServer(server) }
                            .testTag("real_server_card_${server.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(start = 10.dp, end = if (server.isCustom) 2.dp else 10.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Cloud, contentDescription = null, tint = badgeColor, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = badgeText,
                                        color = badgeColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(server.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(server.region, color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (server.isCustom) {
                                IconButton(
                                    onClick = { onRemoveCustomServer(server.id) },
                                    modifier = Modifier.testTag("delete_server_${server.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove ${server.name}",
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0C2233),
                        border = BorderStroke(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .width(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLaunchSteamLink)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Computer, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                            Text("Steam Link", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Stream your own PC", color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp)
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF102A1E),
                        border = BorderStroke(0.9.dp, Color(0xFF4ADE80).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .width(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLaunchMoonlight)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                            Text("Moonlight PC", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Low-latency Sunshine", color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp)
                        }
                    }
                }
            }

            // Filter row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                items(filters) { f ->
                    val selected = f == selectedFilter
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) Color(0xFF22C55E) else Color.White.copy(alpha = 0.09f),
                        border = BorderStroke(0.7.dp, if (selected) Color(0xFFDCFCE7) else Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { onSelectFilter(f) }
                    ) {
                        Text(
                            text = f,
                            color = if (selected) Color(0xFF052E16) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Real Games Grid (tap any game to pick its real cloud server!)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 175.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131120),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectGame(game) }
                            .testTag("gamehub_game_card_${game.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            GameArtBackdrop(game = game, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.90f))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF14532D).copy(alpha = 0.92f),
                                modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)
                            ) {
                                Text(
                                    text = "REAL CLOUD",
                                    color = Color(0xFFBBF7D0),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(game.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Tap to choose server", color = Color(0xFF86EFAC), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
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
private fun RealServerPickerDialog(
    game: GameEntity,
    servers: List<RealCloudServer>,
    serverLatencies: Map<String, Int>,
    onDismiss: () -> Unit,
    onPickServer: (RealCloudServer) -> Unit,
    onLaunchOpenNow: () -> Unit,
    onOpenThreeACloud: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .clickable(onClick = onDismiss)
            .zIndex(50f),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF101320),
            border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.7f)),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.90f)
                .height(340.dp)
                .clickable(enabled = false) {}
                .testTag("real_server_picker_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Play Real ${game.title}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Opens the official cloud service directly inside Play Verse", color = Color.White.copy(alpha = 0.68f), fontSize = 10.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(servers, key = { it.id }) { server ->
                        val latency = serverLatencies[server.id]
                        val pingLabel = when {
                            latency != null && latency > 0 -> " • ${latency}ms"
                            latency == -1 -> " • Unreachable"
                            else -> ""
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (server.isCustom) Color(0xFF1F1635) else Color(0xFF181D31),
                            border = BorderStroke(
                                0.7.dp,
                                when {
                                    server.isCustom -> Color(0xFFA78BFA).copy(alpha = 0.7f)
                                    server.isFreeTier -> Color(0xFF22C55E).copy(alpha = 0.55f)
                                    else -> Color.White.copy(alpha = 0.14f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPickServer(server) }
                                .testTag("pick_real_server_${server.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = if (server.isCustom) Color(0xFFC4B5FD) else if (server.isFreeTier) Color(0xFF4ADE80) else Color(0xFF38BDF8),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(server.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("${server.tierInfo} • ${server.region}$pingLabel", color = Color.White.copy(alpha = 0.68f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Surface(shape = RoundedCornerShape(999.dp), color = if (server.isCustom) Color(0xFF7C3AED) else if (server.isFreeTier) Color(0xFF16A34A) else Color(0xFF0284C7)) {
                                    Text("PLAY", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF142407),
                                    border = BorderStroke(0.8.dp, Color(0xFFB5F22B).copy(alpha = 0.7f)),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onOpenThreeACloud)
                                ) {
                                    Text("3A云游 Hub (WeChat)", color = Color(0xFFB5F22B), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), maxLines = 1)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0A2A1C),
                                    border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.7f)),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onLaunchOpenNow)
                                ) {
                                    Text("Open OpenNOW App", color = Color(0xFFBBF7D0), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), maxLines = 1)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0C2233),
                                    border = BorderStroke(0.7.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onLaunchSteamLink)
                                ) {
                                    Text("Your PC (Steam Link)", color = Color(0xFFBAE6FD), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), maxLines = 1)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF102A1E),
                                    border = BorderStroke(0.7.dp, Color(0xFF4ADE80).copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onLaunchMoonlight)
                                ) {
                                    Text("Your PC (Moonlight)", color = Color(0xFFBBF7D0), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), maxLines = 1)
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
private fun RealCloudLaunchingScreen(
    game: GameEntity?,
    server: RealCloudServer?,
    onCancel: () -> Unit,
    onReady: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "real_launch_bar")
    val barShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1150, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "barShift"
    )

    LaunchedEffect(server?.id, game?.id) {
        delay(1750L)
        onReady()
    }

    val badgeSymbol = when {
        game?.title?.contains("Grand Theft Auto", true) == true && !game.title.contains("VI", true) -> "V"
        game?.title?.contains("Forza", true) == true -> "FH5"
        game != null -> game.title.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
        else -> "CL"
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF050508)).testTag("gamehub_launching_screen")) {
        IconButton(
            onClick = onCancel,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().displayCutoutPadding().padding(8.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White.copy(alpha = 0.7f))
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1F242D).copy(alpha = 0.85f),
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().displayCutoutPadding().padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Column {
                    Text("Device connected", color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp)
                    Text("Virtual Controller", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                Canvas(modifier = Modifier.size(54.dp)) {
                    val w = size.width; val h = size.height; val gap = 4.dp.toPx()
                    val c = Color(0xFFE5EEF8)
                    drawPath(Path().apply { moveTo(w * 0.08f, h * 0.22f); lineTo(w * 0.46f - gap / 2f, h * 0.15f); lineTo(w * 0.46f - gap / 2f, h * 0.48f - gap / 2f); lineTo(w * 0.04f, h * 0.48f - gap / 2f); close() }, c)
                    drawPath(Path().apply { moveTo(w * 0.50f + gap / 2f, h * 0.14f); lineTo(w * 0.96f, h * 0.05f); lineTo(w * 0.92f, h * 0.48f - gap / 2f); lineTo(w * 0.50f + gap / 2f, h * 0.48f - gap / 2f); close() }, c)
                    drawPath(Path().apply { moveTo(w * 0.04f, h * 0.52f + gap / 2f); lineTo(w * 0.46f - gap / 2f, h * 0.52f + gap / 2f); lineTo(w * 0.46f - gap / 2f, h * 0.85f); lineTo(w * 0.08f, h * 0.78f); close() }, c)
                    drawPath(Path().apply { moveTo(w * 0.50f + gap / 2f, h * 0.52f + gap / 2f); lineTo(w * 0.92f, h * 0.52f + gap / 2f); lineTo(w * 0.96f, h * 0.95f); lineTo(w * 0.50f + gap / 2f, h * 0.86f); close() }, c)
                }
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(28.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0E2A1A),
                    border = BorderStroke(2.dp, Color(0xFF4ADE80)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(badgeSymbol, color = Color.White, fontSize = if (badgeSymbol.length == 1) 30.sp else 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Connecting to ${server?.name ?: "Cloud Server"}...",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium
                )
                Canvas(modifier = Modifier.width(220.dp).height(4.dp).clip(RoundedCornerShape(999.dp))) {
                    drawRect(color = Color.White.copy(alpha = 0.14f))
                    val barW = size.width * 0.45f
                    val x = (size.width + barW) * barShift - barW
                    drawRect(Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFF1D4ED8))), topLeft = Offset(x, 0f), size = Size(barW, size.height))
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().displayCutoutPadding().padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text("Powered by", color = Color.White.copy(alpha = 0.55f), fontSize = 9.sp)
            Text("GAMEHUB • OPENNOW • 3A云游", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun GameArtBackdrop(game: GameEntity, modifier: Modifier = Modifier) {
    PlayVerseArtworkImage(
        drawableRes = game.drawableRes,
        imageUrl = game.steamCoverUrl,
        contentDescription = game.title,
        modifier = modifier
    )
}

private tailrec fun Context.findEmuActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findEmuActivity()
    else -> null
}
