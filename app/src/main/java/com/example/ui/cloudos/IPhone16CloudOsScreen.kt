package com.example.ui.cloudos

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.screens.AssistiveTouchOverlay
import com.example.ui.screens.IPhoneCalculatorApp
import com.example.ui.screens.IPhoneNotesApp
import com.example.ui.screens.InAppWebBrowser
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class HomeGridItem {
    data class App(val app: CloudOsAppId) : HomeGridItem()
    data class Folder(val folder: CloudOsFolder) : HomeGridItem()
}

@Composable
internal fun IPhone16CloudOsScreen(
    allGames: List<GameEntity>,
    onOpenGameDetails: (GameEntity) -> Unit,
    onOpenCloudStream: (url: String, title: String) -> Unit,
    onExit: () -> Unit,
    initialProfile: CloudOsDeviceProfile? = null
) {
    val context = LocalContext.current
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    var sessions by remember { mutableStateOf(CloudOsSessionStore.listSessions(context)) }
    var activeSessionId by remember { mutableStateOf(CloudOsSessionStore.activeSessionId(context)) }
    var prefs by remember(activeSessionId) {
        mutableStateOf(CloudOsSessionStore.loadSessionPrefs(context, activeSessionId))
    }

    LaunchedEffect(initialProfile, activeSessionId) {
        if (initialProfile != null && prefs.romProfile != initialProfile) {
            val next = prefs.copy(romProfile = initialProfile, deviceLabel = initialProfile.displayName)
            prefs = next
            CloudOsSessionStore.saveSessionPrefs(context, next)
        }
    }

    val sessionRootDir = remember(activeSessionId) {
        CloudOsSessionStore.sessionRootDir(context, activeSessionId)
    }
    val sessionMediaDir = remember(activeSessionId) {
        CloudOsSessionStore.sessionMediaDir(context, activeSessionId)
    }

    var probeTick by remember { mutableIntStateOf(0) }
    val hw = remember(context, probeTick) { CloudOsSystemProbe.read(context) }

    var isLocked by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<CloudOsAppId?>(null) }
    var photoToOpen by remember { mutableStateOf<File?>(null) }
    var dynamicIslandExpanded by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showSwitcher by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showSessionsDialog by remember { mutableStateOf(false) }
    var activeFolder by remember { mutableStateOf<CloudOsFolder?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    var spotlightQuery by remember { mutableStateOf("") }
    var nowClock by remember { mutableStateOf("") }
    var nowDateLabel by remember { mutableStateOf("") }

    val recentApps = remember { mutableStateListOf<CloudOsAppId>() }

    LaunchedEffect(prefs.use24HourClock) {
        while (true) {
            val now = Date()
            val fmt = if (prefs.use24HourClock) "HH:mm" else "h:mm"
            nowClock = SimpleDateFormat(fmt, Locale.getDefault()).format(now)
            nowDateLabel = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
            delay(5000)
        }
    }

    fun updatePrefs(next: CloudOsSessionPrefs) {
        prefs = next
        CloudOsSessionStore.saveSessionPrefs(context, next)
    }

    fun openApp(app: CloudOsAppId, selectedFile: File? = null) {
        if (app == CloudOsAppId.PHONE) {
            launchRealDialer(context)
            return
        }
        if (app == CloudOsAppId.MESSAGES) {
            launchRealMessages(context)
            return
        }
        if (app == CloudOsAppId.PLAY_STORE) {
            launchPlayStore(context)
            return
        }
        isLocked = false
        photoToOpen = selectedFile
        activeApp = app
        recentApps.remove(app)
        recentApps.add(0, app)
        if (recentApps.size > 6) recentApps.removeAt(recentApps.lastIndex)
        showControlCenter = false
        showNotifications = false
        showSwitcher = false
        showSpotlight = false
        activeFolder = null
    }

    fun toggleTorch() {
        val next = !torchOn
        if (toggleDeviceTorch(context, next)) {
            torchOn = next
        }
    }

    BackHandler {
        when {
            showControlCenter -> showControlCenter = false
            showNotifications -> showNotifications = false
            showSwitcher -> showSwitcher = false
            activeFolder != null -> activeFolder = null
            showSpotlight -> showSpotlight = false
            activeApp != null -> activeApp = null
            !isLocked -> onExit()
            else -> onExit()
        }
    }

    val homeGridItems = remember {
        listOf(
            HomeGridItem.App(CloudOsAppId.APP_STORE),
            HomeGridItem.App(CloudOsAppId.PLAY_STORE),
            HomeGridItem.App(CloudOsAppId.SETTINGS),
            HomeGridItem.App(CloudOsAppId.CLOUD_GAMES),
            HomeGridItem.App(CloudOsAppId.SAFARI),
            HomeGridItem.App(CloudOsAppId.CAMERA),
            HomeGridItem.App(CloudOsAppId.PHOTOS),
            HomeGridItem.App(CloudOsAppId.ALL_APPS),
            HomeGridItem.App(CloudOsAppId.CALENDAR),
            HomeGridItem.App(CloudOsAppId.WEATHER),
            HomeGridItem.App(CloudOsAppId.MUSIC),
            HomeGridItem.Folder(
                CloudOsFolder(
                    id = "utilities",
                    title = "Utilities",
                    apps = listOf(CloudOsAppId.NOTES, CloudOsAppId.CALCULATOR, CloudOsAppId.CLOCK, CloudOsAppId.FILES)
                )
            )
        )
    }

    val builtInLibraryApps = remember {
        listOf(
            CloudOsAppId.SETTINGS,
            CloudOsAppId.APP_STORE,
            CloudOsAppId.PLAY_STORE,
            CloudOsAppId.CLOUD_GAMES,
            CloudOsAppId.SAFARI,
            CloudOsAppId.CAMERA,
            CloudOsAppId.PHOTOS,
            CloudOsAppId.NOTES,
            CloudOsAppId.CALCULATOR,
            CloudOsAppId.CALENDAR,
            CloudOsAppId.CLOCK,
            CloudOsAppId.FILES,
            CloudOsAppId.MUSIC,
            CloudOsAppId.WEATHER,
            CloudOsAppId.REAL_SETTINGS
        )
    }

    val dockApps = remember {
        listOf(CloudOsAppId.PHONE, CloudOsAppId.MESSAGES, CloudOsAppId.SAFARI, CloudOsAppId.CLOUD_GAMES)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("iphone_16_cloud_os_root")
    ) {
        CloudOsWallpaperBackground(prefs = prefs)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Status Bar + Dynamic Island
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExit, modifier = Modifier.testTag("cloudos_exit_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit Cloud OS", tint = Color.White)
                    }
                    Text(
                        text = nowClock.ifBlank { "12:00" },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                CloudOsDynamicIsland(
                    expanded = dynamicIslandExpanded,
                    activeApp = activeApp,
                    hw = hw,
                    prefs = prefs,
                    onToggle = { dynamicIslandExpanded = !dynamicIslandExpanded },
                    onOpenSessions = {
                        dynamicIslandExpanded = false
                        showSessionsDialog = true
                    },
                    onOpenStream = {
                        dynamicIslandExpanded = false
                        onOpenCloudStream(prefs.activeCloudStreamUrl, prefs.deviceLabel)
                    }
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = { showNotifications = true }, modifier = Modifier.testTag("cloudos_notifications_btn")) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = Color.White)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                probeTick += 1
                                showControlCenter = true
                            }
                            .testTag("cloudos_control_center_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = "Control Panel Wi-Fi",
                                tint = if (hw.networkSummary.contains("Connected", ignoreCase = true)) Color(0xFF30D158) else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Text("${hw.batteryPct}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.Tune, contentDescription = "Control Panel", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Main Content: Active App Window OR Home Screen Grid
            val openedApp = activeApp
            if (openedApp != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (prefs.isDark) Color(0xFF0A0A0C) else Color(0xFFF2F2F7),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF16161A))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = openedApp.label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                            Row {
                                IconButton(onClick = { showSwitcher = true }) {
                                    Icon(Icons.Rounded.Cloud, contentDescription = "App Switcher", tint = Color(0xFF0A84FF))
                                }
                                IconButton(
                                    onClick = { activeApp = null },
                                    modifier = Modifier.testTag("cloudos_close_app_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close App", tint = Color.White)
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (openedApp) {
                                CloudOsAppId.PHONE -> { /* Launched externally */ }
                                CloudOsAppId.MESSAGES -> { /* Launched externally */ }
                                CloudOsAppId.PLAY_STORE -> { /* Launched externally */ }
                                CloudOsAppId.ALL_APPS -> RealPhoneAppLibraryContent(
                                    isDark = prefs.isDark,
                                    builtInApps = builtInLibraryApps,
                                    onOpenBuiltInApp = { openApp(it) },
                                    onExitToHome = { activeApp = null }
                                )
                                CloudOsAppId.REAL_SETTINGS -> RealPhoneSettingsListContent(
                                    hw = hw,
                                    isDark = prefs.isDark,
                                    romProfile = prefs.romProfile,
                                    onSelectRomProfile = { prof ->
                                        updatePrefs(prefs.copy(romProfile = prof, deviceLabel = prof.displayName))
                                    },
                                    onOpenPlayStore = { launchPlayStore(context) },
                                    onOpenIosSettings = { openApp(CloudOsAppId.SETTINGS) }
                                )
                                CloudOsAppId.CAMERA -> CloudOsCameraApp(
                                    mediaDir = sessionMediaDir,
                                    onOpenPhotos = { file -> openApp(CloudOsAppId.PHOTOS, file) }
                                )
                                CloudOsAppId.PHOTOS -> CloudOsPhotosApp(
                                    mediaDir = sessionMediaDir,
                                    initialFile = photoToOpen,
                                    isDark = prefs.isDark,
                                    onOpenCamera = { openApp(CloudOsAppId.CAMERA) }
                                )
                                CloudOsAppId.SAFARI -> InAppWebBrowser(
                                    initialUrl = "https://www.google.com",
                                    isDark = prefs.isDark,
                                    brandAccent = Color(0xFF0A84FF)
                                )
                                CloudOsAppId.APP_STORE -> CloudOsAppCatalogApp(
                                    isDark = prefs.isDark,
                                    onOpenCloudGames = { openApp(CloudOsAppId.CLOUD_GAMES) },
                                    onOpenPlayStore = { launchPlayStore(context) }
                                )
                                CloudOsAppId.CALCULATOR -> IPhoneCalculatorApp()
                                CloudOsAppId.CALENDAR -> CloudOsCalendarApp(sessionId = activeSessionId, isDark = prefs.isDark)
                                CloudOsAppId.CLOCK -> CloudOsClockApp(isDark = prefs.isDark)
                                CloudOsAppId.NOTES -> IPhoneNotesApp(isDark = prefs.isDark)
                                CloudOsAppId.FILES -> CloudOsFilesApp(sessionRootDir = sessionRootDir, isDark = prefs.isDark)
                                CloudOsAppId.MUSIC -> CloudOsMusicApp(isDark = prefs.isDark)
                                CloudOsAppId.WEATHER -> CloudOsWeatherApp()
                                CloudOsAppId.SETTINGS -> CloudOsSettingsApp(
                                    prefs = prefs,
                                    gamesCount = allGames.size,
                                    sessionRootDir = sessionRootDir,
                                    onUpdatePrefs = { updatePrefs(it) },
                                    onClearSessionMedia = {
                                        sessionRootDir.listFiles()?.forEach { it.deleteRecursively() }
                                        sessionMediaDir.mkdirs()
                                    },
                                    onOpenSessionsDialog = { showSessionsDialog = true },
                                    onOpenGames = { openApp(CloudOsAppId.CLOUD_GAMES) },
                                    onOpenAppStore = { openApp(CloudOsAppId.APP_STORE) },
                                    onOpenPlayStore = { launchPlayStore(context) }
                                )
                                CloudOsAppId.CLOUD_GAMES -> CloudOsGamesCatalog(
                                    games = allGames,
                                    isDark = prefs.isDark,
                                    onOpenGame = onOpenGameDetails,
                                    onOpenAppStore = { openApp(CloudOsAppId.APP_STORE) },
                                    onOpenPlayStore = { launchPlayStore(context) }
                                )
                            }
                        }
                    }
                }
            } else {
                // Home Screen Date Header + Active Model Switcher (iPhone 15 / 16 / 18)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nowDateLabel.ifBlank { "Today" },
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${prefs.romProfile.displayName} • ${hw.networkSummary} • ${hw.batteryPct}%",
                                color = Color.White.copy(alpha = 0.84f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showSessionsDialog = true }
                                .testTag("cloudos_session_pill")
                        ) {
                            Text(
                                text = "VM / Sessions",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        CloudOsDeviceProfile.entries.forEach { prof ->
                            val selected = prof == prefs.romProfile
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) Color(0xFF0A84FF) else Color.Black.copy(alpha = 0.42f),
                                border = BorderStroke(1.dp, if (selected) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        updatePrefs(prefs.copy(romProfile = prof, deviceLabel = prof.displayName))
                                    }
                                    .testTag("home_switch_${prof.name.lowercase(Locale.US)}")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = prof.shortLabel,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (showSpotlight) {
                    OutlinedTextField(
                        value = spotlightQuery,
                        onValueChange = { spotlightQuery = it },
                        placeholder = { Text("Search apps (Camera, Safari, Files...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                val filteredApps = remember(spotlightQuery, showSpotlight) {
                    val q = spotlightQuery.trim()
                    if (!showSpotlight || q.isEmpty()) null
                    else CloudOsAppId.entries.filter { it.label.contains(q, ignoreCase = true) }
                }

                if (filteredApps != null) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredApps) { app ->
                            CloudOsAppTile(app = app, iconScale = prefs.iconScale, boldText = prefs.boldText) {
                                openApp(app)
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(homeGridItems) { entry ->
                            when (entry) {
                                is HomeGridItem.App -> CloudOsAppTile(
                                    app = entry.app,
                                    iconScale = prefs.iconScale,
                                    boldText = prefs.boldText
                                ) { openApp(entry.app) }

                                is HomeGridItem.Folder -> CloudOsFolderTile(
                                    folder = entry.folder,
                                    iconScale = prefs.iconScale,
                                    boldText = prefs.boldText
                                ) { activeFolder = entry.folder }
                            }
                        }
                    }
                }

                // Bottom Pill Search Bar (opens All Installed Apps library)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.44f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { openApp(CloudOsAppId.ALL_APPS) }
                        .testTag("cloudos_search_all_apps_pill")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search all apps", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search All Installed Apps",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Translucent iPhone 16 Dock (Phone, Messages, Safari, All Apps)
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            CloudOsAppTile(
                                app = app,
                                iconScale = prefs.iconScale,
                                boldText = prefs.boldText,
                                showLabel = false
                            ) { openApp(app) }
                        }
                    }
                }
            }

            // Bottom Home Gesture Indicator Bar (Tap = Home / Switcher)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            if (activeApp != null) activeApp = null else showSwitcher = true
                        }
                        .testTag("cloudos_home_indicator"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(116.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                    )
                }
            }
        }

        // Overlays
        AnimatedVisibility(visible = isLocked, enter = fadeIn(), exit = fadeOut()) {
            CloudOsLockScreenOverlay(
                prefs = prefs,
                hw = hw,
                torchOn = torchOn,
                onToggleTorch = { toggleTorch() },
                onOpenCamera = { openApp(CloudOsAppId.CAMERA) },
                onUnlock = {
                    isLocked = false
                    probeTick += 1
                }
            )
        }

        activeFolder?.let { folder ->
            CloudOsFolderModalOverlay(
                folder = folder,
                onSelectApp = { openApp(it) },
                onDismiss = { activeFolder = null }
            )
        }

        if (showControlCenter) {
            CloudOsControlCenterOverlay(
                prefs = prefs,
                hw = hw,
                torchOn = torchOn,
                onToggleTorch = { toggleTorch() },
                onRefreshHardware = { probeTick += 1 },
                onUpdatePrefs = { updatePrefs(it) },
                onOpenSettings = { openApp(CloudOsAppId.SETTINGS) },
                onOpenPlayStore = { launchPlayStore(context) },
                onOpenSessions = { showSessionsDialog = true },
                onDismiss = { showControlCenter = false }
            )
        }

        if (showNotifications) {
            CloudOsNotificationCenterOverlay(
                prefs = prefs,
                hw = hw,
                onOpenSettings = { openApp(CloudOsAppId.SETTINGS) },
                onDismiss = { showNotifications = false }
            )
        }

        if (showSwitcher) {
            CloudOsAppSwitcherOverlay(
                recentApps = recentApps,
                onSelectApp = { openApp(it) },
                onCloseApp = {
                    recentApps.remove(it)
                    if (activeApp == it) activeApp = null
                },
                onDismiss = { showSwitcher = false }
            )
        }

        if (showSessionsDialog) {
            CloudOsSessionManagerDialog(
                sessions = sessions,
                activePrefs = prefs,
                onSwitchSession = { id ->
                    activeSessionId = id
                    CloudOsSessionStore.setActiveSessionId(context, id)
                    activeApp = null
                    showSessionsDialog = false
                },
                onCreateSession = { label ->
                    val newId = "user_${System.currentTimeMillis() % 100000}"
                    val updated = sessions + CloudOsSessionInfo(newId, label, newId)
                    sessions = updated
                    CloudOsSessionStore.saveSessions(context, updated)
                    activeSessionId = newId
                    CloudOsSessionStore.setActiveSessionId(context, newId)
                    activeApp = null
                },
                onUpdatePrefs = { updatePrefs(it) },
                onOpenCloudStream = onOpenCloudStream,
                onDismiss = { showSessionsDialog = false }
            )
        }

        if (!isLocked) {
            RealPhoneSideControlRail(
                onBack = {
                    when {
                        showControlCenter -> showControlCenter = false
                        showNotifications -> showNotifications = false
                        showSwitcher -> showSwitcher = false
                        activeFolder != null -> activeFolder = null
                        activeApp != null -> activeApp = null
                        else -> onExit()
                    }
                },
                onHome = {
                    activeApp = null
                    activeFolder = null
                    showControlCenter = false
                    showNotifications = false
                    showSwitcher = false
                },
                onOpenAllApps = { openApp(CloudOsAppId.ALL_APPS) },
                onLock = { activeApp = null; isLocked = true },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
            )
        }

        if (!isLocked) {
            AssistiveTouchOverlay(
                enabled = prefs.assistiveTouchEnabled,
                title = "AssistiveTouch",
                accentColor = Color(0xFF0A84FF),
                switchRomLabel = "All Installed Apps",
                onHome = { activeApp = null },
                onControlMenu = { showControlCenter = true },
                onSwitcher = { showSwitcher = true },
                onScreenshot = { triggerHapticPulse(context) },
                onLockScreen = { activeApp = null; isLocked = true },
                onVolumeUp = { runCatching { audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI) } },
                onVolumeDown = { runCatching { audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI) } },
                onSwitchRom = { openApp(CloudOsAppId.ALL_APPS) },
                onExitRom = onExit
            )
        }
    }
}

private data class QuickMobileGameEntry(
    val title: String,
    val pkg: String,
    val tag: String
)

@Composable
private fun CloudOsGamesCatalog(
    games: List<GameEntity>,
    isDark: Boolean,
    onOpenGame: (GameEntity) -> Unit,
    onOpenAppStore: () -> Unit,
    onOpenPlayStore: () -> Unit
) {
    val context = LocalContext.current
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val quickMobileGames = remember {
        listOf(
            QuickMobileGameEntry("Free Fire MAX", "com.dts.freefiremax", "Ultra HD"),
            QuickMobileGameEntry("Free Fire", "com.dts.freefireth", "Battle Royale"),
            QuickMobileGameEntry("PUBG MOBILE", "com.tencent.ig", "100-Player"),
            QuickMobileGameEntry("BGMI", "com.pubg.imobile", "India"),
            QuickMobileGameEntry("COD Mobile", "com.activision.callofduty.shooter", "FPS"),
            QuickMobileGameEntry("Roblox", "com.roblox.client", "Multiplayer")
        )
    }

    val categories = remember { listOf("All", "Action", "Racing", "Open World", "Sports", "Adventure") }
    val filteredGames = remember(games, query, selectedCategory) {
        val q = query.trim()
        games.filter { g ->
            val catOk = selectedCategory == "All" || g.categoryEnum.label.equals(selectedCategory, ignoreCase = true)
            val qOk = q.isEmpty() || g.title.contains(q, ignoreCase = true) || g.publisher.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("ios_cloud_games_catalog"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFF30D158))
                    Text("Cloud & Mobile Games", color = fg, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onOpenAppStore, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Store", color = Color(0xFF0A84FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search games (${games.size} titles)...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = sub) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = card,
                    unfocusedContainerColor = card,
                    focusedBorderColor = Color(0xFF0A84FF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = fg,
                    unfocusedTextColor = fg
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Quick Mobile Battle Royale Launcher (Free Fire, PUBG, BGMI, CODM, Roblox)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FREE FIRE & MOBILE ARENA", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Play Store",
                        color = Color(0xFF30D158),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenPlayStore).padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickMobileGames) { mg ->
                        val intent = remember(mg.pkg) { context.packageManager.getLaunchIntentForPackage(mg.pkg) }
                        val installed = intent != null
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = card,
                            border = BorderStroke(1.dp, if (installed) Color(0xFF30D158) else Color(0xFF0A84FF).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .width(138.dp)
                                .heightIn(min = 72.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (intent != null) {
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        runCatching { context.startActivity(intent) }
                                    } else {
                                        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${mg.pkg}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        if (!runCatching { context.startActivity(market); true }.getOrDefault(false)) {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${mg.pkg}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                            }
                                        }
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(mg.title, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(mg.tag, color = sub, fontSize = 10.sp, maxLines = 1)
                                Text(
                                    text = if (installed) "OPEN" else "GET IN PLAY STORE",
                                    color = if (installed) Color(0xFF30D158) else Color(0xFF0A84FF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val active = cat == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) Color(0xFF0A84FF) else card,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedCategory = cat }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(cat, color = if (active) Color.White else fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        items(filteredGames, key = { it.id }) { game ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = card,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onOpenGame(game) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayVerseArtworkImage(
                        drawableRes = game.drawableRes,
                        contentDescription = game.title,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                        imageUrl = game.steamCoverUrl
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(game.title, color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${game.categoryEnum.label} • ${game.platformEnum.label}", color = sub, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { onOpenGame(game) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Play", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
