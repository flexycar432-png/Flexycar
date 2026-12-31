package com.example.ui.win11cloud

import android.content.Context

enum class Win11ConnectionStatus(val label: String) {
    SETUP_REQUIRED("Setup Required"),
    OFFLINE("Offline"),
    CONNECTING("Connecting"),
    ONLINE("Online")
}

data class Win11CloudConfig(
    val gatewayUrl: String = "",
    val apiToken: String = "",
    val streamUrl: String = "",
    val tailscaleHost: String = "",
    val rdpPort: Int = 3389
) {
    val hasGateway: Boolean get() = isValidHttpUrl(gatewayUrl)
    val hasDirectStream: Boolean get() = isValidHttpUrl(streamUrl)
    val hasTailscaleHost: Boolean get() = tailscaleHost.isNotBlank()
    val isConfigured: Boolean get() = hasGateway || hasDirectStream || hasTailscaleHost
}

data class Win11DevToolsStatus(
    val python: Boolean = false,
    val vscode: Boolean = false,
    val node: Boolean = false,
    val git: Boolean = false,
    val ffmpeg: Boolean = false
)

data class Win11Telemetry(
    val osName: String = "Windows 11",
    val cpuCores: Int? = null,
    val ramTotalGb: Double? = null,
    val diskFreeGb: Double? = null,
    val nlaEnabled: Boolean? = null,
    val tailscaleIp: String? = null,
    val tools: Win11DevToolsStatus = Win11DevToolsStatus(),
    val reportedAt: String? = null
)

data class Win11RemoteFile(
    val name: String,
    val sizeBytes: Long,
    val modifiedAt: String
)

data class Win11HealthResponse(
    val status: Win11ConnectionStatus,
    val message: String,
    val latencyMs: Int? = null,
    val streamUrl: String? = null,
    val tailscaleHost: String? = null,
    val rdpPort: Int? = null,
    val activeSessionId: String? = null,
    val telemetry: Win11Telemetry? = null
)

data class Win11ConnectResponse(
    val status: Win11ConnectionStatus,
    val message: String,
    val sessionId: String? = null,
    val latencyMs: Int? = null,
    val streamUrl: String? = null,
    val tailscaleHost: String? = null,
    val rdpPort: Int? = null,
    val telemetry: Win11Telemetry? = null
)

data class Win11CloudUiState(
    val config: Win11CloudConfig = Win11CloudConfig(),
    val status: Win11ConnectionStatus = Win11ConnectionStatus.SETUP_REQUIRED,
    val statusMessage: String = "Configure your authorized persistent Windows 10/11 VM gateway, Tailscale host, or HTML5 remote desktop stream URL.",
    val latencyMs: Int? = null,
    val activeSessionId: String? = null,
    val activeStreamUrl: String? = null,
    val telemetry: Win11Telemetry? = null,
    val files: List<Win11RemoteFile> = emptyList(),
    val remoteClipboard: String = "",
    val clipboardUpdatedAt: String? = null,
    val isBusy: Boolean = false
)

internal fun isValidHttpUrl(raw: String): Boolean {
    val clean = raw.trim()
    if (clean.isEmpty()) return false
    return (clean.startsWith("https://", ignoreCase = true) ||
        clean.startsWith("http://", ignoreCase = true)) &&
        clean.length > 8 &&
        !clean.contains(" ")
}

internal class Win11CloudConfigStore(context: Context) {
    private val prefs = context.getSharedPreferences("win11_cloud_pc_prefs_v1", Context.MODE_PRIVATE)

    // Passwords are NEVER stored by this application.
    fun load(): Win11CloudConfig {
        return Win11CloudConfig(
            gatewayUrl = prefs.getString("gateway_url", "") ?: "",
            apiToken = prefs.getString("api_token", "") ?: "",
            streamUrl = prefs.getString("stream_url", "") ?: "",
            tailscaleHost = prefs.getString("tailscale_host", "") ?: "",
            rdpPort = prefs.getInt("rdp_port", 3389).coerceIn(1, 65535)
        )
    }

    fun save(config: Win11CloudConfig): Win11CloudConfig {
        val sanitized = config.copy(
            gatewayUrl = config.gatewayUrl.trim().trimEnd('/'),
            apiToken = config.apiToken.trim(),
            streamUrl = config.streamUrl.trim(),
            tailscaleHost = config.tailscaleHost.trim(),
            rdpPort = config.rdpPort.coerceIn(1, 65535)
        )
        prefs.edit()
            .putString("gateway_url", sanitized.gatewayUrl)
            .putString("api_token", sanitized.apiToken)
            .putString("stream_url", sanitized.streamUrl)
            .putString("tailscale_host", sanitized.tailscaleHost)
            .putInt("rdp_port", sanitized.rdpPort)
            .apply()
        return sanitized
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
