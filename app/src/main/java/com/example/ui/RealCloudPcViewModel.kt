package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.RealCloudPcApi
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.RealCloudPcConfigStore
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.RemoteProtocol
import com.example.data.cloudpc.WindowsVersion
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServerCatalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RealCloudPcUiState {
    data object NotConfigured : RealCloudPcUiState
    data object Loading : RealCloudPcUiState
    data class Ready(val instances: List<RealCloudPcInstance>) : RealCloudPcUiState
    data class Error(val message: String, val cachedInstances: List<RealCloudPcInstance> = emptyList()) : RealCloudPcUiState
}

class RealCloudPcViewModel(application: Application) : AndroidViewModel(application) {
    private val configStore = RealCloudPcConfigStore(application)
    private val api = RealCloudPcApi()

    private val _config = MutableStateFlow(configStore.load())
    val config: StateFlow<RealCloudPcBackendConfig> = _config.asStateFlow()

    private val _uiState = MutableStateFlow<RealCloudPcUiState>(
        if (_config.value.isConfigured) RealCloudPcUiState.Loading else RealCloudPcUiState.NotConfigured
    )
    val uiState: StateFlow<RealCloudPcUiState> = _uiState.asStateFlow()

    private val _busyInstanceId = MutableStateFlow<String?>(null)
    val busyInstanceId: StateFlow<String?> = _busyInstanceId.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var lastKnownInstances: List<RealCloudPcInstance> = emptyList()

    init {
        if (_config.value.isConfigured) {
            refreshInstances()
        }
    }

    fun selectWindowsVersion(version: WindowsVersion) {
        configStore.savePreferredWindows(version)
        _config.value = _config.value.copy(preferredWindows = version)
    }

    fun saveBackendConfig(baseUrl: String, apiToken: String, preferredWindows: WindowsVersion): String? {
        if (baseUrl.isBlank()) {
            return "Enter your backend HTTPS/HTTP URL (e.g. https://cloudpc.yourdomain.com)."
        }
        val saved = configStore.save(baseUrl, apiToken, preferredWindows)
            ?: return "Invalid URL. Enter a valid http:// or https:// backend URL."
        _config.value = saved
        refreshInstances()
        return null
    }

    fun clearBackendConfig() {
        configStore.clear()
        lastKnownInstances = emptyList()
        _config.value = RealCloudPcBackendConfig(preferredWindows = _config.value.preferredWindows)
        _uiState.value = RealCloudPcUiState.NotConfigured
        _messages.tryEmit("Cloud PC backend disconnected")
    }

    fun refreshInstances() {
        val currentConfig = _config.value
        if (!currentConfig.isConfigured) {
            _uiState.value = RealCloudPcUiState.NotConfigured
            return
        }
        viewModelScope.launch {
            _uiState.value = RealCloudPcUiState.Loading
            api.fetchInstances(currentConfig)
                .onSuccess { list ->
                    lastKnownInstances = list
                    _uiState.value = RealCloudPcUiState.Ready(list)
                }
                .onFailure { err ->
                    _uiState.value = RealCloudPcUiState.Error(
                        message = err.localizedMessage ?: "Failed to reach Cloud PC backend",
                        cachedInstances = lastKnownInstances
                    )
                }
        }
    }

    fun createSession(request: CreateCloudPcRequest, onDone: (Boolean) -> Unit) {
        val currentConfig = _config.value
        if (!currentConfig.isConfigured) {
            _messages.tryEmit("Configure your real Cloud PC backend first")
            onDone(false)
            return
        }
        viewModelScope.launch {
            _busyInstanceId.value = "creating"
            api.createInstance(currentConfig, request)
                .onSuccess { created ->
                    lastKnownInstances = listOf(created) + lastKnownInstances.filterNot { it.id == created.id }
                    _uiState.value = RealCloudPcUiState.Ready(lastKnownInstances)
                    _messages.tryEmit("Created ${created.windowsVersion.label} session: ${created.name}")
                    onDone(true)
                }
                .onFailure { err ->
                    _messages.tryEmit("Provision failed: ${err.localizedMessage ?: "backend error"}")
                    onDone(false)
                }
            _busyInstanceId.value = null
        }
    }

    fun performPowerAction(instance: RealCloudPcInstance, action: CloudPcPowerAction) {
        val currentConfig = _config.value
        if (!currentConfig.isConfigured) return
        viewModelScope.launch {
            _busyInstanceId.value = instance.id
            api.performPowerAction(currentConfig, instance.id, action)
                .onSuccess { updated ->
                    lastKnownInstances = lastKnownInstances.map { if (it.id == updated.id) updated else it }
                    _uiState.value = RealCloudPcUiState.Ready(lastKnownInstances)
                    _messages.tryEmit("${action.label} sent to ${updated.name} (${updated.state.label})")
                }
                .onFailure { err ->
                    _messages.tryEmit("${action.label} failed: ${err.localizedMessage ?: "unknown error"}")
                }
            _busyInstanceId.value = null
        }
    }

    fun installAppOnInstance(
        instance: RealCloudPcInstance,
        appId: String,
        appLabel: String,
        onResult: (String) -> Unit
    ) {
        val currentConfig = _config.value
        if (!currentConfig.isConfigured) {
            onResult("Configure your Cloud PC backend to queue remote installs.")
            return
        }
        viewModelScope.launch {
            api.requestAppInstall(currentConfig, instance.id, appId)
                .onSuccess { msg ->
                    _messages.tryEmit(msg)
                    onResult(msg)
                }
                .onFailure { err ->
                    val msg = err.localizedMessage ?: "Could not queue $appLabel install"
                    _messages.tryEmit(msg)
                    onResult(msg)
                }
        }
    }

    /**
     * Connects the user to the genuine remote Windows 10/11 desktop using the real protocol
     * (Microsoft RDP, Moonlight/Sunshine, NICE DCV web/app, or Parsec).
     */
    fun connectToInstance(
        instance: RealCloudPcInstance,
        onOpenWebSession: (url: String, title: String, region: String) -> Unit
    ) {
        val ctx = getApplication<Application>()
        val currentConfig = _config.value
        if (!currentConfig.isConfigured) {
            dispatchDirectLaunch(ctx, instance.protocol, instance.hostAddress, instance.rdpPort, instance.username, instance.moonlightUuid, instance.name, instance.region, instance.sessionWebUrl, onOpenWebSession)
            return
        }
        viewModelScope.launch {
            _busyInstanceId.value = instance.id
            val ticketResult = api.requestSession(currentConfig, instance.id)
            _busyInstanceId.value = null
            ticketResult
                .onSuccess { ticket ->
                    dispatchDirectLaunch(
                        ctx = ctx,
                        protocol = ticket.protocol,
                        hostAddress = ticket.hostAddress.ifBlank { instance.hostAddress },
                        port = ticket.port.takeIf { it > 0 } ?: instance.rdpPort,
                        username = ticket.username.ifBlank { instance.username },
                        moonlightUuid = ticket.moonlightUuid.ifBlank { instance.moonlightUuid },
                        name = instance.name,
                        region = instance.region,
                        sessionUrl = ticket.sessionUrl.ifBlank { instance.sessionWebUrl },
                        onOpenWebSession = onOpenWebSession
                    )
                }
                .onFailure { err ->
                    if (instance.hostAddress.isNotBlank() || instance.sessionWebUrl.isNotBlank()) {
                        _messages.tryEmit("Using instance endpoint (${err.localizedMessage})")
                        dispatchDirectLaunch(
                            ctx = ctx,
                            protocol = instance.protocol,
                            hostAddress = instance.hostAddress,
                            port = instance.rdpPort,
                            username = instance.username,
                            moonlightUuid = instance.moonlightUuid,
                            name = instance.name,
                            region = instance.region,
                            sessionUrl = instance.sessionWebUrl,
                            onOpenWebSession = onOpenWebSession
                        )
                    } else {
                        _messages.tryEmit("Connect failed: ${err.localizedMessage ?: "No endpoint returned"}")
                    }
                }
        }
    }

    fun launchSteamOnCloudPc(instance: RealCloudPcInstance) {
        val ctx = getApplication<Application>()
        val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Steam Big Picture", "steam://open/bigpicture"))
        when (val res = LaunchBridge.launchSteamLink(ctx, null, "${instance.name} (Steam)")) {
            is LaunchBridge.LaunchResult.Launched -> _messages.tryEmit(res.message)
            is LaunchBridge.LaunchResult.MissingApp -> {
                _messages.tryEmit("Steam Link not installed — copied steam://open/bigpicture for your remote PC")
                LaunchBridge.openPlayStore(ctx, res.packageName)
            }
            is LaunchBridge.LaunchResult.Error -> _messages.tryEmit(res.message)
        }
    }

    private fun dispatchDirectLaunch(
        ctx: Context,
        protocol: RemoteProtocol,
        hostAddress: String,
        port: Int,
        username: String,
        moonlightUuid: String,
        name: String,
        region: String,
        sessionUrl: String,
        onOpenWebSession: (url: String, title: String, region: String) -> Unit
    ) {
        when (protocol) {
            RemoteProtocol.RDP -> {
                when (val res = LaunchBridge.launchRdpConnection(ctx, hostAddress, port, username)) {
                    is LaunchBridge.LaunchResult.Launched -> _messages.tryEmit(res.message)
                    is LaunchBridge.LaunchResult.MissingApp -> {
                        _messages.tryEmit("Install Microsoft Windows App (RDP) to control your real Windows desktop")
                        LaunchBridge.openPlayStore(ctx, res.packageName)
                    }
                    is LaunchBridge.LaunchResult.Error -> _messages.tryEmit(res.message)
                }
            }
            RemoteProtocol.MOONLIGHT -> {
                when (val res = LaunchBridge.launchMoonlight(ctx, hostAddress.ifBlank { name }, moonlightUuid, "Desktop")) {
                    is LaunchBridge.LaunchResult.Launched -> _messages.tryEmit(res.message)
                    is LaunchBridge.LaunchResult.MissingApp -> {
                        _messages.tryEmit("Install Moonlight to stream your Windows PC with low latency")
                        LaunchBridge.openPlayStore(ctx, res.packageName)
                    }
                    is LaunchBridge.LaunchResult.Error -> _messages.tryEmit(res.message)
                }
            }
            RemoteProtocol.NICE_DCV, RemoteProtocol.PARSEC -> {
                val validUrl = RealCloudServerCatalog.normalizeAndValidateServerUrl(
                    sessionUrl.ifBlank {
                        if (protocol == RemoteProtocol.PARSEC) "https://parsec.app" else ""
                    }
                )
                if (validUrl != null) {
                    onOpenWebSession(validUrl, "$name (${protocol.label})", region)
                } else if (protocol == RemoteProtocol.NICE_DCV && hostAddress.isNotBlank()) {
                    onOpenWebSession("https://$hostAddress:$port", "$name (NICE DCV)", region)
                } else {
                    _messages.tryEmit("Backend did not provide a valid ${protocol.label} session URL")
                }
            }
        }
    }

    fun openExternalUrl(url: String) {
        val ctx = getApplication<Application>()
        val valid = RealCloudServerCatalog.normalizeAndValidateServerUrl(url) ?: return
        runCatching {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(valid)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
