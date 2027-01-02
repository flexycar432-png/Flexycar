package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.GamingMode
import com.example.data.model.StreamQuality
import com.example.ui.PlayVerseViewModel
import com.example.ui.CloudPcWorkspaceViewModel
import com.example.ui.RealCloudPcViewModel
import com.example.ui.UiEvent
import com.example.ui.components.MissingCompanionAppDialog
import com.example.ui.components.PlayVerseEmblem
import com.example.ui.screens.CloudPcScreen
import com.example.ui.screens.CloudPhoneScreen
import com.example.ui.screens.CloudWebPlayerScreen
import com.example.ui.screens.CustomRomHubScreen
import com.example.ui.screens.DemoStreamHudScreen
import com.example.ui.screens.GameDetailsScreen
import com.example.ui.screens.GameHubEmulatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NvidiaPcHostScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.NewCloudPcScreen
import com.example.ui.screens.RealCloudPcScreen
import com.example.ui.screens.SamsungDeviceModel
import com.example.ui.screens.SamsungOneUiRomScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThreeACloudScreen
import com.example.ui.screens.WelcomeLoginScreen
import com.example.ui.screens.WinlatorStudioScreen
import com.example.ui.cloudos.IPhone16CloudOsScreen
import com.example.ui.cloudos.IPhone18CloudVmScreen
import com.example.ui.win11cloud.Windows11CloudPcScreen
import com.example.ui.win11cloud.Windows11CloudPcViewModel
import com.example.ui.theme.PlayVerseTheme

private object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val PREMIUM = "premium"
    const val PROFILE = "profile"
    const val CLOUD_PHONE = "cloud_phone"
    const val CUSTOM_ROM = "custom_rom"
    const val IPHONE_16_CLOUD_OS = "iphone_16_cloud_os"
    const val IPHONE_18_CLOUD_VM = "iphone_18_cloud_vm"
    const val IPHONE_CUSTOM_ROM = "iphone_custom_rom?profile={profile}"
    const val SAMSUNG_ROM = "samsung_rom?model={model}"
    const val CLOUD_PC = "cloud_pc"
    const val GAMEHUB_DESKTOP = "gamehub_desktop"
    const val GAMEHUB_EMULATOR = "gamehub_emulator"
    const val THREE_A_CLOUD = "three_a_cloud"
    const val NVIDIA_PC_HOST = "nvidia_pc_host"
    const val REAL_CLOUD_PC = "real_cloud_pc"
    const val NEW_CLOUD_PC = "new_cloud_pc"
    const val WINDOWS_11_CLOUD_PC = "windows_11_cloud_pc"
    const val WINLATOR_STUDIO = "winlator_studio"
    const val DETAILS = "details/{gameId}"
    const val DEMO_HUD = "demo_hud/{gameId}/{mode}/{quality}"
    const val CLOUD_WEB = "cloud_web?url={url}&title={title}&region={region}"

    fun iphoneCustomRom(profileName: String) = "iphone_custom_rom?profile=${Uri.encode(profileName)}"
    fun samsungRom(modelName: String) = "samsung_rom?model=${Uri.encode(modelName)}"
    fun details(gameId: String) = "details/$gameId"
    fun demoHud(gameId: String, mode: GamingMode, quality: StreamQuality) =
        "demo_hud/$gameId/${mode.name}/${quality.name}"
    fun cloudWeb(url: String, title: String, region: String) =
        "cloud_web?url=${Uri.encode(url)}&title=${Uri.encode(title)}&region=${Uri.encode(region)}"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomDestinations = listOf(
    NavDestinationItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem(Routes.LIBRARY, "Library", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
    NavDestinationItem(Routes.PREMIUM, "Premium", Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    NavDestinationItem(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    private val viewModel: PlayVerseViewModel by viewModels()
    private val realCloudPcViewModel: RealCloudPcViewModel by viewModels()
    private val cloudPcWorkspaceViewModel: CloudPcWorkspaceViewModel by viewModels()
    private val windows11CloudPcViewModel: Windows11CloudPcViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        // Allow app artwork to fill 100% of the physical screen including camera cutout area
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PlayVerseTheme {
                PlayVerseApp(
                    viewModel = viewModel,
                    realCloudPcViewModel = realCloudPcViewModel,
                    cloudPcWorkspaceViewModel = cloudPcWorkspaceViewModel,
                    windows11CloudPcViewModel = windows11CloudPcViewModel,
                    onToggleImmersive = { immersive -> applyImmersiveMode(immersive) }
                )
            }
        }
    }

    private fun applyImmersiveMode(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Forward real hardware gamepad / keyboard presses to Demo HUD telemetry
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val keyName = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            viewModel.recordHardwareInput("Key/Button: $keyName")
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        val x = ev.getAxisValue(MotionEvent.AXIS_X)
        val y = ev.getAxisValue(MotionEvent.AXIS_Y)
        if (kotlin.math.abs(x) > 0.25f || kotlin.math.abs(y) > 0.25f) {
            viewModel.recordHardwareInput("Analog Stick (${"%.2f".format(x)}, ${"%.2f".format(y)})")
        }
        return super.dispatchGenericMotionEvent(ev)
    }
}

@Composable
private fun PlayVerseApp(
    viewModel: PlayVerseViewModel,
    realCloudPcViewModel: RealCloudPcViewModel,
    cloudPcWorkspaceViewModel: CloudPcWorkspaceViewModel,
    windows11CloudPcViewModel: Windows11CloudPcViewModel,
    onToggleImmersive: (Boolean) -> Unit
) {
    val loadedPrefs by viewModel.loadedPrefs.collectAsStateWithLifecycle()
    val prefs = loadedPrefs ?: run {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    var loadingComplete by rememberSaveable { mutableStateOf(false) }

    if (!prefs.hasSignedIn) {
        LaunchedEffect(Unit) {
            loadingComplete = false
            onToggleImmersive(false)
        }
        WelcomeLoginScreen(
            initialUsername = prefs.username,
            onLoginSuccess = { username, gamerTag, provider, avatarUri ->
                loadingComplete = false
                viewModel.completeLogin(username, gamerTag, provider, avatarUri)
            }
        )
        return
    }

    if (!loadingComplete) {
        LaunchedEffect(Unit) {
            onToggleImmersive(true)
        }
        SplashScreen(
            onFinished = { loadingComplete = true }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val useImmersiveFullScreen =
        currentRoute == Routes.CLOUD_PHONE ||
            currentRoute == Routes.IPHONE_16_CLOUD_OS ||
            currentRoute == Routes.IPHONE_18_CLOUD_VM ||
            currentRoute.startsWith("iphone_custom_rom") ||
            currentRoute.startsWith("samsung_rom") ||
            currentRoute == Routes.CLOUD_PC ||
            currentRoute == Routes.GAMEHUB_DESKTOP ||
            currentRoute == Routes.GAMEHUB_EMULATOR ||
            currentRoute.startsWith("demo_hud") ||
            currentRoute.startsWith("cloud_web")
    LaunchedEffect(useImmersiveFullScreen) {
        onToggleImmersive(useImmersiveFullScreen)
    }

    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val filteredHomeGames by viewModel.filteredHomeGames.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val homeSearchQuery by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val history by viewModel.sessionHistory.collectAsStateWithLifecycle()
    val steamState by viewModel.steamState.collectAsStateWithLifecycle()
    val hostStatus by viewModel.hostStatus.collectAsStateWithLifecycle()
    val networkTestState by viewModel.networkTestState.collectAsStateWithLifecycle()
    val connectedDevices by viewModel.connectedDevices.collectAsStateWithLifecycle()
    val lastInputFeedback by viewModel.lastInputFeedback.collectAsStateWithLifecycle()
    val customServers by viewModel.customServers.collectAsStateWithLifecycle()
    val serverLatencies by viewModel.serverLatencies.collectAsStateWithLifecycle()
    val isPingingServers by viewModel.isPingingServers.collectAsStateWithLifecycle()
    val cloudPcConfig by realCloudPcViewModel.config.collectAsStateWithLifecycle()
    val cloudPcUiState by realCloudPcViewModel.uiState.collectAsStateWithLifecycle()
    val cloudPcBusyId by realCloudPcViewModel.busyInstanceId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var missingAppPrompt by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.MissingAppDialog -> missingAppPrompt = event.appName to event.packageName
                is UiEvent.OpenDemoHud -> {
                    navController.navigate(Routes.demoHud(event.gameId, event.mode, event.quality))
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        realCloudPcViewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    missingAppPrompt?.let { (appName, pkg) ->
        MissingCompanionAppDialog(
            appName = appName,
            packageName = pkg,
            onInstallFromPlayStore = { viewModel.openPlayStore(pkg) },
            onTryDemoMode = {
                val fallbackId = allGames.firstOrNull()?.id ?: "gta_v"
                navController.navigate(Routes.demoHud(fallbackId, GamingMode.DEMO_PREVIEW, prefs.defaultQuality))
            },
            onDismiss = { missingAppPrompt = null }
        )
    }

    var cloudPcFullscreen by remember { mutableStateOf(false) }
    var win11Fullscreen by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute, cloudPcFullscreen, win11Fullscreen) {
        onToggleImmersive(
            (currentRoute == Routes.REAL_CLOUD_PC && cloudPcFullscreen) ||
                (currentRoute == Routes.WINDOWS_11_CLOUD_PC && win11Fullscreen)
        )
    }

    val showChrome = currentRoute in setOf(
        Routes.HOME,
        Routes.LIBRARY,
        Routes.PREMIUM,
        Routes.PROFILE
    ) || (currentRoute == Routes.REAL_CLOUD_PC && !cloudPcFullscreen)

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchGameOnGeForceNow(game: com.example.data.model.GameEntity) {
        val gfnServer = RealCloudServerCatalog.geForceNowForGame(game)
        viewModel.logSession(
            game = game,
            mode = GamingMode.CLOUD_STREAMING,
            quality = prefs.defaultQuality,
            durationSeconds = 60,
            isDemo = false
        )
        navController.navigate(
            Routes.cloudWeb(gfnServer.webUrl, gfnServer.name, gfnServer.region)
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = MaterialTheme.colorScheme.primary
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (showChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Box(modifier = Modifier.padding(vertical = 12.dp)) {
                                PlayVerseEmblem(size = 34.dp)
                            }
                        }
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {

                    composable(Routes.HOME) {
                        HomeScreen(
                            allGames = allGames,
                            filteredGames = filteredHomeGames,
                            selectedCategory = selectedCategory,
                            searchQuery = homeSearchQuery,
                            steamState = steamState,
                            hostStatus = hostStatus,
                            connectedDevices = connectedDevices,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchChange = viewModel::updateHomeSearch,
                            onGameClick = { game -> navController.navigate(Routes.details(game.id)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenCloudPhone = { navController.navigate(Routes.CLOUD_PHONE) },
                            onOpenCloudPc = { navController.navigate(Routes.CLOUD_PC) },
                            onOpenGameHubDesktop = { navController.navigate(Routes.GAMEHUB_DESKTOP) },
                            onOpenNewCloudGaming = { navController.navigate(Routes.GAMEHUB_EMULATOR) },
                            onOpenThreeACloud = { navController.navigate(Routes.THREE_A_CLOUD) },
                            onOpenOpenNow = viewModel::openOpenNowClient,
                            onOpenNvidiaPcHost = { navController.navigate(Routes.NVIDIA_PC_HOST) },
                            onOpenRealCloudPc = { navigateTopLevel(Routes.REAL_CLOUD_PC) },
                            onOpenNewCloudPc = { navController.navigate(Routes.NEW_CLOUD_PC) },
                            onOpenWindows11CloudPc = { navController.navigate(Routes.WINDOWS_11_CLOUD_PC) },
                            onOpenWinlator = { navController.navigate(Routes.WINLATOR_STUDIO) },
                            onOpenCustomRom = { navController.navigate(Routes.CUSTOM_ROM) },
                            onOpenIphone16CloudOs = { navController.navigate(Routes.IPHONE_16_CLOUD_OS) },
                            onOpenIphone18CloudVm = { navController.navigate(Routes.IPHONE_18_CLOUD_VM) },
                            onOpenProfile = { navigateTopLevel(Routes.PROFILE) },
                            onPlayOnGeForceNow = { game -> launchGameOnGeForceNow(game) }
                        )
                    }

                    composable(Routes.CLOUD_PC) {
                        CloudPcScreen(
                            allGames = allGames,
                            prefs = prefs,
                            hostStatus = hostStatus,
                            networkTestState = networkTestState,
                            connectedDevices = connectedDevices,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            onExit = { navController.popBackStack() },
                            gameHubMode = false,
                            onGamepadInput = viewModel::recordHardwareInput,
                            onLaunchOpenNow = viewModel::openOpenNowClient,
                            onOpenThreeACloud = { navController.navigate(Routes.THREE_A_CLOUD) }
                        )
                    }

                    composable(Routes.GAMEHUB_DESKTOP) {
                        CloudPcScreen(
                            allGames = allGames,
                            prefs = prefs,
                            hostStatus = hostStatus,
                            networkTestState = networkTestState,
                            connectedDevices = connectedDevices,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            onExit = { navController.popBackStack() },
                            gameHubMode = true,
                            onGamepadInput = viewModel::recordHardwareInput,
                            onLaunchOpenNow = viewModel::openOpenNowClient,
                            onOpenThreeACloud = { navController.navigate(Routes.THREE_A_CLOUD) }
                        )
                    }

                    composable(Routes.GAMEHUB_EMULATOR) {
                        GameHubEmulatorScreen(
                            allGames = allGames,
                            prefs = prefs,
                            steamState = steamState,
                            customServers = customServers,
                            serverLatencies = serverLatencies,
                            isPingingServers = isPingingServers,
                            onAddCustomServer = viewModel::addCustomServer,
                            onRemoveCustomServer = viewModel::removeCustomServer,
                            onPingServers = viewModel::pingAllServers,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            isGameHubInstalled = viewModel.isGameHubInstalled,
                            onLaunchGameHubApp = viewModel::openGameHubClient,
                            onOpenNvidiaPcHost = { navController.navigate(Routes.NVIDIA_PC_HOST) },
                            onOpenCloudServer = { server ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = server.webUrl,
                                        title = server.name,
                                        region = server.region
                                    )
                                )
                            },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onLaunchOpenNow = viewModel::openOpenNowClient,
                            onOpenThreeACloud = { navController.navigate(Routes.THREE_A_CLOUD) },
                            onLaunchSteamLogin = viewModel::openSteamLoginClient,
                            onGamepadInput = viewModel::recordHardwareInput,
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.THREE_A_CLOUD) {
                        ThreeACloudScreen(
                            allGames = allGames,
                            isThreeAInstalled = viewModel.isThreeAInstalled,
                            isWeChatInstalled = viewModel.isWeChatInstalled,
                            onLaunchThreeAApp = viewModel::openThreeACloudClient,
                            onLaunchWeChat = viewModel::openWeChatApp,
                            onOpenThreeAWeb = { server ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = server.webUrl,
                                        title = server.name,
                                        region = server.region
                                    )
                                )
                            },
                            onOpenOpenNowApp = viewModel::openOpenNowClient,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.NVIDIA_PC_HOST) {
                        NvidiaPcHostScreen(
                            prefs = prefs,
                            hostStatus = hostStatus,
                            isMoonlightInstalled = viewModel.isMoonlightInstalled,
                            isSteamLinkInstalled = viewModel.isSteamLinkInstalled,
                            onSaveAndCheckHost = viewModel::saveAndCheckCloudHost,
                            onRefreshHost = viewModel::checkCloudHost,
                            onAddCustomServer = viewModel::addCustomServer,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.CLOUD_PHONE) {
                        CloudPhoneScreen(
                            allGames = allGames,
                            prefs = prefs,
                            hostStatus = hostStatus,
                            steamState = steamState,
                            networkTestState = networkTestState,
                            connectedDevices = connectedDevices,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onOpenGamepadTest = { game ->
                                navController.navigate(Routes.demoHud(game.id, GamingMode.DEMO_PREVIEW, prefs.defaultQuality))
                            },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            onOpenCloudVmUrl = { url, title ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = url,
                                        title = title,
                                        region = "Cloud Phone VM"
                                    )
                                )
                            },
                            onExit = { navController.popBackStack() },
                            onSwitchToSamsungRom = {
                                navController.navigate(Routes.samsungRom(SamsungDeviceModel.GALAXY_S26_ULTRA.name))
                            }
                        )
                    }

                    composable(Routes.CUSTOM_ROM) {
                        CustomRomHubScreen(
                            onBootIphoneRom = { profile ->
                                navController.navigate(Routes.iphoneCustomRom(profile.name))
                            },
                            onBootSamsungRom = { model ->
                                navController.navigate(Routes.samsungRom(model.name))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.IPHONE_16_CLOUD_OS) {
                        IPhone16CloudOsScreen(
                            allGames = allGames,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onOpenCloudStream = { url, title ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = url,
                                        title = title,
                                        region = "iPhone 16 Cloud OS VM"
                                    )
                                )
                            },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.IPHONE_18_CLOUD_VM) {
                        IPhone18CloudVmScreen(
                            allGames = allGames,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onOpenCloudStream = { url, title ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = url,
                                        title = title,
                                        region = "iPhone 18 Cloud VM"
                                    )
                                )
                            },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.IPHONE_CUSTOM_ROM,
                        arguments = listOf(navArgument("profile") {
                            type = NavType.StringType
                            defaultValue = "IPHONE_16_PRO_MAX"
                        })
                    ) { entry ->
                        val profileName = entry.arguments?.getString("profile") ?: "IPHONE_16_PRO_MAX"
                        CloudPhoneScreen(
                            allGames = allGames,
                            prefs = prefs,
                            hostStatus = hostStatus,
                            steamState = steamState,
                            networkTestState = networkTestState,
                            connectedDevices = connectedDevices,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onOpenGamepadTest = { game ->
                                navController.navigate(Routes.demoHud(game.id, GamingMode.DEMO_PREVIEW, prefs.defaultQuality))
                            },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            onOpenCloudVmUrl = { url, title ->
                                navController.navigate(
                                    Routes.cloudWeb(
                                        url = url,
                                        title = title,
                                        region = "iPhone Custom ROM"
                                    )
                                )
                            },
                            onExit = { navController.popBackStack() },
                            initialProfileName = profileName,
                            onSwitchToSamsungRom = {
                                navController.navigate(Routes.samsungRom(SamsungDeviceModel.GALAXY_S26_ULTRA.name)) {
                                    popUpTo(Routes.CUSTOM_ROM)
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.SAMSUNG_ROM,
                        arguments = listOf(navArgument("model") {
                            type = NavType.StringType
                            defaultValue = SamsungDeviceModel.GALAXY_S26_ULTRA.name
                        })
                    ) { entry ->
                        val modelName = entry.arguments?.getString("model") ?: SamsungDeviceModel.GALAXY_S26_ULTRA.name
                        SamsungOneUiRomScreen(
                            allGames = allGames,
                            networkTestState = networkTestState,
                            initialModelName = modelName,
                            onOpenGameDetails = { game -> navController.navigate(Routes.details(game.id)) },
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onOpenGamepadTest = { game ->
                                navController.navigate(Routes.demoHud(game.id, GamingMode.DEMO_PREVIEW, prefs.defaultQuality))
                            },
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onSwitchToIphoneRom = {
                                navController.navigate(Routes.iphoneCustomRom("IPHONE_16_PRO_MAX")) {
                                    popUpTo(Routes.CUSTOM_ROM)
                                }
                            },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.LIBRARY) {
                        LibraryScreen(
                            allGames = allGames,
                            steamState = steamState,
                            initialSteamId = prefs.steamId64,
                            initialSteamKey = prefs.steamApiKey,
                            onGameClick = { game -> navController.navigate(Routes.details(game.id)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onConnectSteam = viewModel::saveAndSyncSteam,
                            onDisconnectSteam = viewModel::disconnectSteam,
                            onSyncSteam = viewModel::syncSteamLibrary,
                            onExploreHome = { navigateTopLevel(Routes.HOME) },
                            onPlayOnGeForceNow = { game -> launchGameOnGeForceNow(game) }
                        )
                    }

                    composable(Routes.REAL_CLOUD_PC) {
                        RealCloudPcScreen(
                            config = cloudPcConfig,
                            uiState = cloudPcUiState,
                            busyInstanceId = cloudPcBusyId,
                            ownerTag = prefs.gamerTag.ifBlank { prefs.username },
                            steamState = steamState,
                            workspaceViewModel = cloudPcWorkspaceViewModel,
                            onSelectWindowsVersion = realCloudPcViewModel::selectWindowsVersion,
                            onSaveBackendConfig = realCloudPcViewModel::saveBackendConfig,
                            onDisconnectBackend = realCloudPcViewModel::clearBackendConfig,
                            onRefresh = realCloudPcViewModel::refreshInstances,
                            onCreateSession = realCloudPcViewModel::createSession,
                            onPowerAction = realCloudPcViewModel::performPowerAction,
                            onConnectInstance = { instance ->
                                realCloudPcViewModel.connectToInstance(instance) { url, title, region ->
                                    navController.navigate(Routes.cloudWeb(url, title, region))
                                }
                            },
                            onOpenSteamOnInstance = realCloudPcViewModel::launchSteamOnCloudPc,
                            onInstallApp = realCloudPcViewModel::installAppOnInstance,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onOpenNvidiaPcHost = { navController.navigate(Routes.NVIDIA_PC_HOST) },
                            onOpenExternalPortal = realCloudPcViewModel::openExternalUrl,
                            onLaunchGtaVCloud = { navController.navigate(Routes.details("gta_v")) },
                            onFullscreenChanged = { cloudPcFullscreen = it }
                        )
                    }

                    composable(Routes.NEW_CLOUD_PC) {
                        NewCloudPcScreen(
                            config = cloudPcConfig,
                            uiState = cloudPcUiState,
                            busyInstanceId = cloudPcBusyId,
                            ownerTag = prefs.gamerTag.ifBlank { prefs.username },
                            steamState = steamState,
                            workspaceViewModel = cloudPcWorkspaceViewModel,
                            onSelectWindowsVersion = realCloudPcViewModel::selectWindowsVersion,
                            onSaveBackendConfig = realCloudPcViewModel::saveBackendConfig,
                            onDisconnectBackend = realCloudPcViewModel::clearBackendConfig,
                            onRefresh = realCloudPcViewModel::refreshInstances,
                            onCreateSession = realCloudPcViewModel::createSession,
                            onPowerAction = realCloudPcViewModel::performPowerAction,
                            onConnectInstance = { instance ->
                                realCloudPcViewModel.connectToInstance(instance) { url, title, region ->
                                    navController.navigate(Routes.cloudWeb(url, title, region))
                                }
                            },
                            onOpenSteamOnInstance = realCloudPcViewModel::launchSteamOnCloudPc,
                            onInstallApp = realCloudPcViewModel::installAppOnInstance,
                            onLaunchMoonlight = viewModel::openMoonlightClient,
                            onLaunchSteamLink = viewModel::openSteamLinkClient,
                            onOpenNvidiaPcHost = { navController.navigate(Routes.NVIDIA_PC_HOST) },
                            onOpenExternalPortal = realCloudPcViewModel::openExternalUrl,
                            onLaunchGtaVCloud = { navController.navigate(Routes.details("gta_v")) },
                            onFullscreenChanged = { onToggleImmersive(it) },
                            onNavigateBack = {
                                onToggleImmersive(false)
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.WINLATOR_STUDIO) {
                        WinlatorStudioScreen(
                            onOpenRemotePc = { navController.navigate(Routes.NVIDIA_PC_HOST) },
                            onLaunchGtaVCloud = { navController.navigate(Routes.details("gta_v")) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.WINDOWS_11_CLOUD_PC) {
                        Windows11CloudPcScreen(
                            viewModel = windows11CloudPcViewModel,
                            onFullscreenChanged = { win11Fullscreen = it },
                            onBack = {
                                win11Fullscreen = false
                                onToggleImmersive(false)
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.PREMIUM) {
                        PremiumScreen(
                            currentTier = prefs.selectedTier,
                            onSelectTier = viewModel::setMembershipTier
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            prefs = prefs,
                            history = history,
                            steamState = steamState,
                            hostStatus = hostStatus,
                            networkTestState = networkTestState,
                            connectedDevices = connectedDevices,
                            onUpdateProfile = viewModel::updateProfile,
                            onUpdateAvatar = viewModel::updateAvatarUri,
                            onConnectSteam = viewModel::saveAndSyncSteam,
                            onDisconnectSteam = viewModel::disconnectSteam,
                            onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                            onSetDemoMode = viewModel::setDemoMode,
                            onSaveStreamingSettings = viewModel::updateStreamingSettings,
                            onRunSpeedTest = viewModel::runNetworkSpeedTest,
                            onClearHistory = viewModel::clearHistory,
                            onSwitchAccount = {
                                viewModel.signOutAccount {
                                    loadingComplete = false
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.DETAILS,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId")
                        val game = allGames.firstOrNull { it.id == gameId } ?: allGames.firstOrNull()
                        if (game != null) {
                            GameDetailsScreen(
                                game = game,
                                steamOwnedGames = allGames.filter { it.isSteamOwned },
                                prefs = prefs,
                                steamState = steamState,
                                hostStatus = hostStatus,
                                networkTestState = networkTestState,
                                connectedDevices = connectedDevices,
                                isSteamLinkInstalled = viewModel.isSteamLinkInstalled,
                                isMoonlightInstalled = viewModel.isMoonlightInstalled,
                                customServers = customServers,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavorite(game) },
                                onConnectSteam = viewModel::saveAndSyncSteam,
                                onDisconnectSteam = viewModel::disconnectSteam,
                                onSaveCloudHost = viewModel::saveAndCheckCloudHost,
                                onRefreshHost = viewModel::checkCloudHost,
                                onRunSpeedTest = viewModel::runNetworkSpeedTest,
                                onSelectTier = viewModel::setMembershipTier,
                                onStartGame = { mode, quality, forceDemo ->
                                    viewModel.startGameSession(game, mode, quality, forceDemo)
                                },
                                onOpenCloudWeb = { server ->
                                    viewModel.logSession(
                                        game = game,
                                        mode = GamingMode.CLOUD_STREAMING,
                                        quality = prefs.defaultQuality,
                                        durationSeconds = 60,
                                        isDemo = false
                                    )
                                    navController.navigate(
                                        Routes.cloudWeb(server.webUrl, server.name, server.region)
                                    )
                                }
                            )
                        }
                    }

                    composable(
                        route = Routes.DEMO_HUD,
                        arguments = listOf(
                            navArgument("gameId") { type = NavType.StringType },
                            navArgument("mode") { type = NavType.StringType },
                            navArgument("quality") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId")
                        val mode = runCatching {
                            GamingMode.valueOf(entry.arguments?.getString("mode") ?: "DEMO_PREVIEW")
                        }.getOrDefault(GamingMode.DEMO_PREVIEW)
                        val quality = runCatching {
                            StreamQuality.valueOf(entry.arguments?.getString("quality") ?: "FHD_1080")
                        }.getOrDefault(StreamQuality.FHD_1080)
                        val game = allGames.firstOrNull { it.id == gameId } ?: allGames.firstOrNull()
                        if (game != null) {
                            DemoStreamHudScreen(
                                game = game,
                                mode = mode,
                                quality = quality,
                                touchOpacity = prefs.touchControlOpacity,
                                vibrationEnabled = prefs.vibrationEnabled,
                                connectedDevices = connectedDevices,
                                lastInputFeedback = lastInputFeedback,
                                onTouchInput = viewModel::recordHardwareInput,
                                onOpenCloudServer = {
                                    val server = RealCloudServerCatalog.recommendedForGame(game).firstOrNull()
                                    if (server != null) {
                                        navController.navigate(
                                            Routes.cloudWeb(server.webUrl, server.name, server.region)
                                        )
                                    }
                                },
                                onExit = { elapsed ->
                                    viewModel.logSession(game, mode, quality, elapsed, isDemo = true)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }

                    composable(
                        route = Routes.CLOUD_WEB,
                        arguments = listOf(
                            navArgument("url") { type = NavType.StringType; defaultValue = "https://play.geforcenow.com/" },
                            navArgument("title") { type = NavType.StringType; defaultValue = "Cloud Gaming" },
                            navArgument("region") { type = NavType.StringType; defaultValue = "Global" }
                        )
                    ) { entry ->
                        val targetUrl = entry.arguments?.getString("url").orEmpty()
                            .ifBlank { "https://play.geforcenow.com/" }
                        val title = entry.arguments?.getString("title").orEmpty()
                            .ifBlank { "Cloud Gaming" }
                        val region = entry.arguments?.getString("region").orEmpty()
                            .ifBlank { "Global" }
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        CloudWebPlayerScreen(
                            url = targetUrl,
                            serverName = title,
                            serverRegion = region,
                            onOpenExternal = {
                                runCatching {
                                    ctx.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            onOpenOpenNowApp = viewModel::openOpenNowClient,
                            onOpenThreeAApp = viewModel::openThreeACloudClient,
                            onOpenWeChat = viewModel::openWeChatApp,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

private const val APP_CHECK_TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(APP_CHECK_TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(APP_CHECK_TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(APP_CHECK_TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(APP_CHECK_TAG, "RecaptchaAppCheckProviderFactory installed.")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(APP_CHECK_TAG, "Failed to initialize Firebase App Check", e)
    }
}
