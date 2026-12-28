package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.input.ControllerMonitor
import com.example.data.launch.CustomServerStore
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServer
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.PlayVerseRepository
import com.example.data.local.PreferencesManager
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameCategory
import com.example.data.model.GameEntity
import com.example.data.model.GamingMode
import com.example.data.model.HostStatusState
import com.example.data.model.MembershipTier
import com.example.data.model.NetworkTestState
import com.example.data.model.SessionHistoryEntity
import com.example.data.model.SteamConnectionState
import com.example.data.model.StreamQuality
import com.example.data.model.UserPreferences
import com.example.data.network.NetworkProbe
import com.example.data.network.SteamWebApiClient
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiEvent {
    data class ShowMessage(val text: String, val isError: Boolean = false) : UiEvent
    data class MissingAppDialog(val appName: String, val packageName: String) : UiEvent
    data class OpenDemoHud(val gameId: String, val mode: GamingMode, val quality: StreamQuality) : UiEvent
}

class PlayVerseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = PlayVerseRepository(db.gameDao())
    private val prefsManager = PreferencesManager(application)
    private val networkProbe = NetworkProbe()
    private val customServerStore = CustomServerStore(application)
    val controllerMonitor = ControllerMonitor(application)

    val allGames: StateFlow<List<GameEntity>> = repository.allGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sessionHistory: StateFlow<List<SessionHistoryEntity>> = repository.sessionHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _loadedPrefs = MutableStateFlow<UserPreferences?>(null)
    val loadedPrefs: StateFlow<UserPreferences?> = _loadedPrefs.asStateFlow()

    val userPreferences: StateFlow<UserPreferences> = prefsManager.userPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val connectedDevices: StateFlow<ConnectedInputDevices> = controllerMonitor.connectedDevices

    private val _selectedCategory = MutableStateFlow(GameCategory.ALL)
    val selectedCategory: StateFlow<GameCategory> = _selectedCategory.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _steamState = MutableStateFlow<SteamConnectionState>(SteamConnectionState.Disconnected)
    val steamState: StateFlow<SteamConnectionState> = _steamState.asStateFlow()

    private val _hostStatus = MutableStateFlow<HostStatusState>(HostStatusState.DemoOnly)
    val hostStatus: StateFlow<HostStatusState> = _hostStatus.asStateFlow()

    private val _networkTestState = MutableStateFlow<NetworkTestState>(NetworkTestState.Idle)
    val networkTestState: StateFlow<NetworkTestState> = _networkTestState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _lastInputFeedback = MutableStateFlow("Ready — press any gamepad, key, or touch button")
    val lastInputFeedback: StateFlow<String> = _lastInputFeedback.asStateFlow()

    private val _customServers = MutableStateFlow(customServerStore.loadServers())
    val customServers: StateFlow<List<RealCloudServer>> = _customServers.asStateFlow()

    // Maps server id -> real measured HTTP RTT in ms (> 0), or -1 if probed and unreachable.
    private val _serverLatencies = MutableStateFlow<Map<String, Int>>(emptyMap())
    val serverLatencies: StateFlow<Map<String, Int>> = _serverLatencies.asStateFlow()

    private val _isPingingServers = MutableStateFlow(false)
    val isPingingServers: StateFlow<Boolean> = _isPingingServers.asStateFlow()

    val isSteamLinkInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.STEAM_LINK_PACKAGE)

    val isMoonlightInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.MOONLIGHT_PACKAGE)

    val isOpenNowInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.OPEN_NOW_PACKAGE)

    val isThreeAInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.THREE_A_PACKAGE)

    val isWeChatInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.WECHAT_PACKAGE)

    val isGameHubInstalled: Boolean
        get() = LaunchBridge.isPackageInstalled(getApplication(), LaunchBridge.GAMEHUB_PACKAGE)

    val filteredHomeGames: StateFlow<List<GameEntity>> = combine(
        allGames,
        _selectedCategory,
        _homeSearchQuery
    ) { games, category, query ->
        val q = query.trim().lowercase()
        games.filter { game ->
            val matchCategory = category == GameCategory.ALL || game.categoryEnum == category
            val matchQuery = q.isEmpty() ||
                game.title.lowercase().contains(q) ||
                game.subtitle.lowercase().contains(q) ||
                game.categoryEnum.label.lowercase().contains(q)
            matchCategory && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        controllerMonitor.start()
        viewModelScope.launch {
            prefsManager.userPreferences.collect { prefs ->
                _loadedPrefs.value = prefs
            }
        }
        viewModelScope.launch {
            val prefs = prefsManager.userPreferences.first()
            repository.ensureSeeded()
            if (prefs.cloudHostUrl.isNotBlank()) {
                checkCloudHost()
            }
            if (prefs.steamId64.isNotBlank() && prefs.steamApiKey.isNotBlank()) {
                syncSteamLibrary()
            }
        }
    }

    override fun onCleared() {
        controllerMonitor.stop()
        super.onCleared()
    }

    fun selectCategory(category: GameCategory) {
        _selectedCategory.value = category
    }

    fun updateHomeSearch(query: String) {
        _homeSearchQuery.value = query
    }

    fun toggleFavorite(game: GameEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(game.id, game.isFavorite)
            val msg = if (!game.isFavorite) "Added ${game.title} to Favorites" else "Removed from Favorites"
            _events.tryEmit(UiEvent.ShowMessage(msg))
        }
    }

    fun updateProfile(username: String, gamerTag: String) {
        viewModelScope.launch {
            prefsManager.updateProfile(username, gamerTag)
            _events.tryEmit(UiEvent.ShowMessage("Profile saved"))
        }
    }

    fun updateAvatarUri(uri: String) {
        viewModelScope.launch {
            prefsManager.updateAvatarUri(uri)
            _events.tryEmit(UiEvent.ShowMessage("Profile picture updated"))
        }
    }

    fun completeLogin(
        username: String,
        gamerTag: String,
        provider: String,
        avatarUri: String = ""
    ) {
        viewModelScope.launch {
            prefsManager.completeSignIn(username, gamerTag, provider, avatarUri)
            _events.tryEmit(UiEvent.ShowMessage("Welcome, $username! ($provider)"))
        }
    }

    fun signOutAccount(onSignedOut: () -> Unit = {}) {
        val app = getApplication<Application>()
        viewModelScope.launch {
            withContext(NonCancellable) {
                prefsManager.clearSignIn()
                runCatching { Firebase.auth.signOut() }
                runCatching {
                    kotlinx.coroutines.withTimeoutOrNull(1_500L) {
                        CredentialManager.create(app).clearCredentialState(ClearCredentialStateRequest())
                    }
                }
            }
            onSignedOut()
        }
    }

    fun setMembershipTier(tier: MembershipTier) {
        viewModelScope.launch {
            prefsManager.setTier(tier)
            _events.tryEmit(UiEvent.ShowMessage("Previewing ${tier.label} tier (demo — no charge)"))
        }
    }

    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setDemoMode(enabled)
            if (enabled) {
                _hostStatus.value = HostStatusState.DemoOnly
            } else {
                checkCloudHost()
            }
        }
    }

    fun updateStreamingSettings(
        quality: StreamQuality,
        fps: Int,
        bitrateMbps: Int,
        touchOpacity: Float,
        vibrationEnabled: Boolean
    ) {
        viewModelScope.launch {
            prefsManager.updateStreamingSettings(quality, fps, bitrateMbps, touchOpacity, vibrationEnabled)
            _events.tryEmit(UiEvent.ShowMessage("Streaming settings updated"))
        }
    }

    fun saveAndSyncSteam(steamId64: String, apiKey: String) {
        val cleanId = steamId64.trim()
        val cleanKey = apiKey.trim()
        if (cleanId.length < 10 || cleanKey.isEmpty()) {
            _steamState.value = SteamConnectionState.Error("Enter both your SteamID64 and Steam Web API Key.")
            return
        }
        viewModelScope.launch {
            prefsManager.updateSteamCredentials(cleanId, cleanKey)
            syncSteamLibrary()
        }
    }

    fun disconnectSteam() {
        viewModelScope.launch {
            prefsManager.clearSteamCredentials()
            _steamState.value = SteamConnectionState.Disconnected
            _events.tryEmit(UiEvent.ShowMessage("Steam account disconnected"))
        }
    }

    fun syncSteamLibrary() {
        viewModelScope.launch {
            val prefs = prefsManager.userPreferences.first()
            if (prefs.steamId64.isBlank() || prefs.steamApiKey.isBlank()) {
                _steamState.value = SteamConnectionState.Disconnected
                return@launch
            }
            _steamState.value = SteamConnectionState.Syncing
            try {
                val summaryEnv = SteamWebApiClient.service.getPlayerSummaries(
                    apiKey = prefs.steamApiKey,
                    steamIds = prefs.steamId64
                )
                val player = summaryEnv.response?.players?.firstOrNull()
                val gamesEnv = SteamWebApiClient.service.getOwnedGames(
                    apiKey = prefs.steamApiKey,
                    steamId = prefs.steamId64
                )
                val ownedGames = gamesEnv.response?.games.orEmpty()
                val topOwned = ownedGames.sortedByDescending { it.playtimeForever ?: 0 }.take(25)
                topOwned.forEach { steamGame ->
                    val name = steamGame.name?.takeIf { it.isNotBlank() } ?: "Steam App #${steamGame.appId}"
                    repository.markSteamOwned(
                        appId = steamGame.appId,
                        title = name,
                        playtimeMinutes = steamGame.playtimeForever ?: 0
                    )
                }
                _steamState.value = SteamConnectionState.Connected(
                    personaName = player?.personaName ?: "Steam Gamer",
                    steamId = prefs.steamId64,
                    avatarUrl = player?.avatarFull.orEmpty(),
                    ownedCount = gamesEnv.response?.gameCount ?: ownedGames.size,
                    compatibleCount = topOwned.size
                )
                _events.tryEmit(UiEvent.ShowMessage("Synced ${ownedGames.size} Steam games"))
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to reach Steam Web API. Verify key and public game details."
                _steamState.value = SteamConnectionState.Error(msg)
                _events.tryEmit(UiEvent.ShowMessage("Steam sync failed", isError = true))
            }
        }
    }

    fun saveAndCheckCloudHost(url: String, hostName: String, hostUuid: String) {
        viewModelScope.launch {
            prefsManager.updateCloudHost(url, hostName, hostUuid)
            checkCloudHost()
        }
    }

    fun checkCloudHost() {
        viewModelScope.launch {
            val prefs = prefsManager.userPreferences.first()
            if (prefs.cloudHostUrl.isBlank()) {
                _hostStatus.value = HostStatusState.DemoOnly
                return@launch
            }
            _hostStatus.value = HostStatusState.Checking
            _hostStatus.value = networkProbe.checkCloudHost(prefs.cloudHostUrl, prefs.cloudHostName)
        }
    }

    fun runNetworkSpeedTest() {
        if (_networkTestState.value is NetworkTestState.Running) return
        viewModelScope.launch {
            _networkTestState.value = NetworkTestState.Running(0.08f, "Starting real probe...")
            val result = networkProbe.runSpeedTest { progress, phase ->
                _networkTestState.value = NetworkTestState.Running(progress, phase)
            }
            result.onSuccess { metrics ->
                _networkTestState.value = NetworkTestState.Completed(metrics)
            }.onFailure { err ->
                _networkTestState.value = NetworkTestState.Failed(
                    err.localizedMessage ?: "Unable to complete speed test (check internet connection)."
                )
            }
        }
    }

    fun addCustomServer(name: String, region: String, rawUrl: String): String? {
        val created = RealCloudServerCatalog.createCustomServer(
            name = name,
            region = region,
            rawUrl = rawUrl
        ) ?: return "Enter a valid http:// or https:// server URL."

        val updated = listOf(created) + _customServers.value
        _customServers.value = updated
        customServerStore.saveServers(updated)
        _events.tryEmit(UiEvent.ShowMessage("Added server: ${created.name}"))

        viewModelScope.launch {
            val rtt = networkProbe.pingServerLatencyMs(created.webUrl) ?: -1
            _serverLatencies.value = _serverLatencies.value + (created.id to rtt)
        }
        return null
    }

    fun removeCustomServer(id: String) {
        val current = _customServers.value
        val target = current.firstOrNull { it.id == id } ?: return
        val updated = current.filterNot { it.id == id }
        _customServers.value = updated
        customServerStore.saveServers(updated)
        _serverLatencies.value = _serverLatencies.value - id
        _events.tryEmit(UiEvent.ShowMessage("Removed server: ${target.name}"))
    }

    fun pingAllServers() {
        if (_isPingingServers.value) return
        viewModelScope.launch {
            _isPingingServers.value = true
            try {
                val allServers = _customServers.value + RealCloudServerCatalog.servers
                val results = allServers.map { server ->
                    async {
                        val rtt = networkProbe.pingServerLatencyMs(server.webUrl) ?: -1
                        server.id to rtt
                    }
                }.awaitAll()
                _serverLatencies.value = _serverLatencies.value + results.toMap()
                val reachable = results.count { it.second > 0 }
                _events.tryEmit(
                    UiEvent.ShowMessage("Server ping complete: $reachable/${results.size} reachable")
                )
            } finally {
                _isPingingServers.value = false
            }
        }
    }

    fun startGameSession(
        game: GameEntity,
        mode: GamingMode,
        quality: StreamQuality,
        forceDemo: Boolean = false
    ) {
        val ctx = getApplication<Application>()
        val prefs = userPreferences.value

        if (forceDemo) {
            _events.tryEmit(UiEvent.OpenDemoHud(game.id, mode, quality))
            return
        }

        when (mode) {
            GamingMode.STEAM_PLAY -> {
                val res = LaunchBridge.launchSteamLink(ctx, game.steamAppId, game.title)
                handleLaunchResult(game, mode, quality, res)
            }
            GamingMode.CLOUD_STREAMING -> {
                if (prefs.cloudHostUrl.isBlank() || prefs.demoModeEnabled) {
                    _events.tryEmit(UiEvent.OpenDemoHud(game.id, mode, quality))
                } else {
                    val res = LaunchBridge.launchMoonlight(
                        ctx,
                        prefs.cloudHostName.ifBlank { prefs.cloudHostUrl },
                        prefs.cloudHostUuid,
                        game.sunshineAppName ?: game.title
                    )
                    handleLaunchResult(game, mode, quality, res)
                }
            }
            GamingMode.ANDROID_NATIVE -> {
                val pkg = game.androidPackage
                if (pkg.isNullOrBlank()) {
                    _events.tryEmit(UiEvent.OpenDemoHud(game.id, mode, quality))
                } else {
                    val res = LaunchBridge.launchAndroidGame(ctx, pkg, game.title)
                    handleLaunchResult(game, mode, quality, res)
                }
            }
            GamingMode.DEMO_PREVIEW -> {
                _events.tryEmit(UiEvent.OpenDemoHud(game.id, mode, quality))
            }
        }
    }

    private fun handleLaunchResult(
        game: GameEntity,
        mode: GamingMode,
        quality: StreamQuality,
        res: LaunchBridge.LaunchResult
    ) {
        when (res) {
            is LaunchBridge.LaunchResult.Launched -> {
                _events.tryEmit(UiEvent.ShowMessage(res.message))
                logSession(game, mode, quality, durationSeconds = 120, isDemo = false)
            }
            is LaunchBridge.LaunchResult.MissingApp -> {
                _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            }
            is LaunchBridge.LaunchResult.Error -> {
                _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
            }
        }
    }

    fun openPlayStore(packageName: String) {
        LaunchBridge.openPlayStore(getApplication(), packageName)
    }

    fun openSteamLinkClient() {
        val res = LaunchBridge.launchSteamLink(getApplication(), null, "Steam Big Picture")
        when (res) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openMoonlightClient() {
        val prefs = userPreferences.value
        val res = LaunchBridge.launchMoonlight(
            getApplication(),
            prefs.cloudHostName.ifBlank { prefs.cloudHostUrl },
            prefs.cloudHostUuid,
            null
        )
        when (res) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openOpenNowClient() {
        when (val res = LaunchBridge.launchOpenNow(getApplication())) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openThreeACloudClient() {
        when (val res = LaunchBridge.launchThreeACloud(getApplication())) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.ShowMessage("3A Cloud Gaming (3A云游) is not installed. Use 3A Web Portal inside the app or install com.sayx.sagame.", isError = true))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openWeChatApp() {
        when (val res = LaunchBridge.launchWeChat(getApplication())) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openGameHubClient() {
        when (val res = LaunchBridge.launchGameHubApp(getApplication())) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun openSteamLoginClient() {
        when (val res = LaunchBridge.openSteamLogin(getApplication())) {
            is LaunchBridge.LaunchResult.Launched -> _events.tryEmit(UiEvent.ShowMessage(res.message))
            is LaunchBridge.LaunchResult.MissingApp -> _events.tryEmit(UiEvent.MissingAppDialog(res.appName, res.packageName))
            is LaunchBridge.LaunchResult.Error -> _events.tryEmit(UiEvent.ShowMessage(res.message, isError = true))
        }
    }

    fun logSession(
        game: GameEntity,
        mode: GamingMode,
        quality: StreamQuality,
        durationSeconds: Int,
        isDemo: Boolean
    ) {
        viewModelScope.launch {
            repository.logSession(
                gameId = game.id,
                gameTitle = game.title,
                mode = mode.label,
                qualityLabel = quality.label,
                durationSeconds = durationSeconds,
                isDemo = isDemo
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _events.tryEmit(UiEvent.ShowMessage("Gaming history cleared"))
        }
    }

    fun recordHardwareInput(label: String) {
        _lastInputFeedback.value = label
    }
}
