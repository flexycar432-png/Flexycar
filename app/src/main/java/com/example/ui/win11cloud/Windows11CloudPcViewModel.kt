package com.example.ui.win11cloud

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class Windows11CloudPcViewModel(application: Application) : AndroidViewModel(application) {
    private val store = Win11CloudConfigStore(application)
    private val client = Windows11CloudBackendClient()
    private val downloadsDir = File(application.filesDir, "win11_downloads").apply { mkdirs() }

    private val _uiState = MutableStateFlow(
        run {
            val loaded = store.load()
            Win11CloudUiState(
                config = loaded,
                status = if (loaded.isConfigured) Win11ConnectionStatus.OFFLINE else Win11ConnectionStatus.SETUP_REQUIRED,
                statusMessage = if (loaded.isConfigured) {
                    "Configured. Tap Connect to verify and open your persistent Windows VM."
                } else {
                    "Setup required: configure your authorized persistent Windows 10/11 VM gateway, Tailscale host, or HTTPS HTML5 remote desktop stream URL."
                }
            )
        }
    )
    val uiState: StateFlow<Win11CloudUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun saveConfig(
        gatewayUrl: String,
        apiToken: String,
        streamUrl: String,
        tailscaleHost: String,
        rdpPortText: String
    ): String? {
        if (gatewayUrl.isNotBlank() && !isValidHttpUrl(gatewayUrl)) {
            return "Gateway URL must start with http:// or https://"
        }
        if (streamUrl.isNotBlank() && !isValidHttpUrl(streamUrl)) {
            return "Stream URL must start with http:// or https://"
        }
        val port = rdpPortText.trim().toIntOrNull() ?: 3389
        if (port !in 1..65535) {
            return "RDP port must be between 1 and 65535."
        }
        val saved = store.save(
            Win11CloudConfig(
                gatewayUrl = gatewayUrl,
                apiToken = apiToken,
                streamUrl = streamUrl,
                tailscaleHost = tailscaleHost,
                rdpPort = port
            )
        )
        _uiState.update {
            it.copy(
                config = saved,
                status = if (saved.isConfigured) Win11ConnectionStatus.OFFLINE else Win11ConnectionStatus.SETUP_REQUIRED,
                statusMessage = if (saved.isConfigured) {
                    "Configuration saved. Tap Connect to reach your Windows VM."
                } else {
                    "Setup required: enter a Gateway URL, Stream URL, or Tailscale host."
                },
                activeStreamUrl = null,
                activeSessionId = null
            )
        }
        _messages.tryEmit("Windows 11 Cloud PC configuration saved.")
        if (saved.hasGateway) refreshStatus()
        return null
    }

    fun clearConfig() {
        store.clear()
        _uiState.value = Win11CloudUiState()
        _messages.tryEmit("Configuration cleared.")
    }

    fun refreshStatus() {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) {
            _uiState.update {
                it.copy(
                    status = if (cfg.isConfigured) Win11ConnectionStatus.OFFLINE else Win11ConnectionStatus.SETUP_REQUIRED,
                    statusMessage = if (cfg.hasDirectStream) {
                        "Direct HTML5 stream configured (no status gateway set)."
                    } else if (cfg.hasTailscaleHost) {
                        "Tailscale host configured (${cfg.tailscaleHost}:${cfg.rdpPort}). Tap Connect to open Windows App RDP or add a Gateway URL."
                    } else {
                        "Setup required: configure your persistent Windows VM backend first."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, status = Win11ConnectionStatus.CONNECTING, statusMessage = "Checking gateway health...") }
            client.checkHealth(cfg)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            status = res.status,
                            statusMessage = res.message,
                            latencyMs = res.latencyMs,
                            activeSessionId = res.activeSessionId ?: it.activeSessionId,
                            telemetry = res.telemetry ?: it.telemetry,
                            config = if (res.tailscaleHost != null && it.config.tailscaleHost.isBlank()) {
                                it.config.copy(tailscaleHost = res.tailscaleHost, rdpPort = res.rdpPort ?: it.config.rdpPort)
                            } else it.config
                        )
                    }
                    if (res.status == Win11ConnectionStatus.ONLINE) refreshFiles()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            status = Win11ConnectionStatus.OFFLINE,
                            statusMessage = err.localizedMessage ?: "Cannot reach gateway backend.",
                            latencyMs = null
                        )
                    }
                }
        }
    }

    fun connect() {
        val cfg = _uiState.value.config
        if (!cfg.isConfigured) {
            _uiState.update {
                it.copy(
                    status = Win11ConnectionStatus.SETUP_REQUIRED,
                    statusMessage = "Setup required: configure your Gateway URL, HTTPS stream URL, or Tailscale host first."
                )
            }
            _messages.tryEmit("Setup required before connecting.")
            return
        }

        if (cfg.hasGateway) {
            viewModelScope.launch {
                _uiState.update { it.copy(isBusy = true, status = Win11ConnectionStatus.CONNECTING, statusMessage = "Connecting to persistent Windows VM...") }
                client.connectSession(cfg)
                    .onSuccess { res ->
                        val resolvedStream = res.streamUrl ?: cfg.streamUrl.takeIf { isValidHttpUrl(it) }
                        _uiState.update {
                            it.copy(
                                isBusy = false,
                                status = res.status,
                                statusMessage = res.message,
                                latencyMs = res.latencyMs,
                                activeSessionId = res.sessionId,
                                activeStreamUrl = if (res.status == Win11ConnectionStatus.ONLINE) resolvedStream else null,
                                telemetry = res.telemetry ?: it.telemetry
                            )
                        }
                        _messages.tryEmit(res.message)
                        if (res.status == Win11ConnectionStatus.ONLINE) {
                            refreshFiles()
                            pullClipboard()
                        }
                    }
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(
                                isBusy = false,
                                status = Win11ConnectionStatus.OFFLINE,
                                statusMessage = err.localizedMessage ?: "Connection failed.",
                                activeStreamUrl = null
                            )
                        }
                        _messages.tryEmit(err.localizedMessage ?: "Connection failed.")
                    }
            }
        } else if (cfg.hasDirectStream) {
            _uiState.update {
                it.copy(
                    status = Win11ConnectionStatus.ONLINE,
                    activeStreamUrl = cfg.streamUrl,
                    statusMessage = "Opening configured remote desktop stream URL."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    status = Win11ConnectionStatus.OFFLINE,
                    statusMessage = "Tailscale host (${cfg.tailscaleHost}:${cfg.rdpPort}) ready. Tap 'Open Windows App (RDP)' to connect natively with NLA."
                )
            }
            openNativeRdpClient()
        }
    }

    fun disconnect() {
        val cfg = _uiState.value.config
        _uiState.update {
            it.copy(
                activeStreamUrl = null,
                activeSessionId = null,
                status = if (cfg.isConfigured) Win11ConnectionStatus.OFFLINE else Win11ConnectionStatus.SETUP_REQUIRED,
                statusMessage = if (cfg.isConfigured) "Disconnected from Windows VM." else "Setup required.",
                latencyMs = null
            )
        }
        if (cfg.hasGateway) {
            viewModelScope.launch {
                client.disconnectSession(cfg)
            }
        }
        _messages.tryEmit("Disconnected.")
    }

    fun refreshFiles() {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) return
        viewModelScope.launch {
            client.listFiles(cfg)
                .onSuccess { list -> _uiState.update { it.copy(files = list) } }
                .onFailure { err -> _messages.tryEmit("Files unavailable: ${err.localizedMessage}") }
        }
    }

    fun uploadDocument(context: Context, uri: Uri) {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) {
            _messages.tryEmit("Configure a Gateway URL to upload files.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val name = queryFileName(context, uri) ?: "upload_${System.currentTimeMillis()}.bin"
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes == null) {
                _uiState.update { it.copy(isBusy = false) }
                _messages.tryEmit("Unable to read selected file.")
                return@launch
            }
            if (bytes.size > 50 * 1024 * 1024) {
                _uiState.update { it.copy(isBusy = false) }
                _messages.tryEmit("File exceeds 50 MB limit.")
                return@launch
            }
            client.uploadFile(cfg, name, bytes)
                .onSuccess { msg ->
                    _messages.tryEmit(msg)
                    refreshFiles()
                }
                .onFailure { err -> _messages.tryEmit(err.localizedMessage ?: "Upload failed.") }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun downloadAndShareFile(context: Context, remoteName: String) {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            client.downloadFile(cfg, remoteName, downloadsDir)
                .onSuccess { file ->
                    _messages.tryEmit("Downloaded ${file.name}")
                    runCatching {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "*/*"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            Intent.createChooser(intent, "Open / Save ${file.name}")
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
                .onFailure { err -> _messages.tryEmit(err.localizedMessage ?: "Download failed.") }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun pushAndroidClipboard(context: Context) {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) {
            _messages.tryEmit("Configure a Gateway URL to sync clipboard.")
            return
        }
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        if (text.isEmpty()) {
            _messages.tryEmit("Android clipboard is empty.")
            return
        }
        viewModelScope.launch {
            client.pushClipboard(cfg, text)
                .onSuccess { msg ->
                    _uiState.update { it.copy(remoteClipboard = text) }
                    _messages.tryEmit(msg)
                }
                .onFailure { err -> _messages.tryEmit(err.localizedMessage ?: "Clipboard push failed.") }
        }
    }

    fun pullClipboard(copyToAndroid: Boolean = false, context: Context? = null) {
        val cfg = _uiState.value.config
        if (!cfg.hasGateway) return
        viewModelScope.launch {
            client.pullClipboard(cfg)
                .onSuccess { (text, updatedAt) ->
                    _uiState.update { it.copy(remoteClipboard = text, clipboardUpdatedAt = updatedAt) }
                    if (copyToAndroid && context != null && text.isNotEmpty()) {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Windows 11 Cloud PC", text))
                        _messages.tryEmit("Copied remote clipboard to Android.")
                    }
                }
                .onFailure { err -> _messages.tryEmit("Clipboard sync failed: ${err.localizedMessage}") }
        }
    }

    fun openNativeRdpClient() {
        val cfg = _uiState.value.config
        val ctx = getApplication<Application>()
        if (cfg.tailscaleHost.isBlank()) {
            _messages.tryEmit("Enter your Tailscale Windows VM host/IP in Backend Setup first.")
            return
        }
        val address = "${cfg.tailscaleHost}:${cfg.rdpPort}"
        val rdpUri = Uri.parse("rdp://full%20address=s:$address&audiomode=i:0&enablecredsspsupport=i:1")
        val rdpIntent = Intent(Intent.ACTION_VIEW, rdpUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val launched = runCatching { ctx.startActivity(rdpIntent) }.isSuccess
        if (!launched) {
            val fallback = ctx.packageManager.getLaunchIntentForPackage("com.microsoft.rdc.androidx")
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { ctx.startActivity(fallback) }
                _messages.tryEmit("Opened Windows App. Connect to $address over Tailscale (NLA enabled).")
            } else {
                val playIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.microsoft.rdc.androidx")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { ctx.startActivity(playIntent) }
                _messages.tryEmit("Install Microsoft Windows App (RDP) to connect to $address over Tailscale.")
            }
        }
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }
}
