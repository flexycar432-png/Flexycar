package com.example.data.cloudpc

enum class WindowsVersion(val id: String, val label: String) {
    WINDOWS_11("windows_11", "Windows 11"),
    WINDOWS_10("windows_10", "Windows 10");

    companion object {
        fun fromRaw(raw: String?): WindowsVersion {
            val v = raw?.lowercase().orEmpty()
            return if (v.contains("10")) WINDOWS_10 else WINDOWS_11
        }
    }
}

enum class RemoteProtocol(val id: String, val label: String) {
    RDP("rdp", "Microsoft RDP"),
    MOONLIGHT("moonlight", "Moonlight / Sunshine"),
    NICE_DCV("nice_dcv", "NICE DCV"),
    PARSEC("parsec", "Parsec");

    companion object {
        fun fromRaw(raw: String?): RemoteProtocol = when (raw?.lowercase()) {
            "moonlight", "sunshine" -> MOONLIGHT
            "nice_dcv", "dcv" -> NICE_DCV
            "parsec" -> PARSEC
            else -> RDP
        }
    }
}

enum class CloudPcPowerState(val label: String) {
    RUNNING("RUNNING"),
    STOPPED("STOPPED"),
    STARTING("STARTING"),
    STOPPING("STOPPING"),
    PROVISIONING("PROVISIONING"),
    ERROR("ERROR"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromRaw(raw: String?): CloudPcPowerState = when (raw?.lowercase()) {
            "running", "online" -> RUNNING
            "stopped", "offline", "deallocated" -> STOPPED
            "starting", "pending", "rebooting" -> STARTING
            "stopping", "shutting-down" -> STOPPING
            "provisioning", "creating" -> PROVISIONING
            "error", "failed" -> ERROR
            else -> UNKNOWN
        }
    }
}

enum class CloudPcPowerAction(val pathSegment: String, val label: String) {
    START("start", "Start"),
    STOP("stop", "Stop"),
    RESTART("restart", "Restart")
}

data class CloudPcHardwareSpec(
    val cpuCores: Int,
    val cpuUsagePercent: Int?,
    val ramTotalGb: Int,
    val ramUsedGb: Float?,
    val gpuModel: String,
    val gpuVramGb: Int?,
    val storageTotalGb: Int,
    val storageUsedGb: Float?,
    val persistentStorage: Boolean,
    val bandwidthMbps: Int,
    val internetSpeedMbps: Float? = null,
    val streamFps: Int? = null,
    val streamResolution: String? = null,
    val latencyMs: Int? = null
)

data class RealCloudPcInstance(
    val id: String,
    val name: String,
    val windowsVersion: WindowsVersion,
    val state: CloudPcPowerState,
    val region: String,
    val hostAddress: String,
    val rdpPort: Int = 3389,
    val sunshinePort: Int = 47989,
    val username: String = "",
    val protocol: RemoteProtocol = RemoteProtocol.RDP,
    val sessionWebUrl: String = "",
    val moonlightUuid: String = "",
    val steamInstalled: Boolean = true,
    val hardware: CloudPcHardwareSpec,
    val supportsClipboard: Boolean = true,
    val supportsFileTransfer: Boolean = true,
    val supportsAudio: Boolean = true,
    val lastUpdatedLabel: String = "",
    val agentOnline: Boolean = false,
    val installedApps: List<String> = emptyList()
)

data class CloudPcSessionTicket(
    val instanceId: String,
    val protocol: RemoteProtocol,
    val hostAddress: String,
    val port: Int,
    val username: String,
    val sessionUrl: String,
    val moonlightUuid: String,
    val expiresAtIso: String
)

data class CreateCloudPcRequest(
    val name: String,
    val windowsVersion: WindowsVersion,
    val cpuCores: Int,
    val ramGb: Int,
    val gpuTier: String,
    val storageGb: Int,
    val bandwidthMbps: Int,
    val protocol: RemoteProtocol,
    val ownerTag: String
)

data class RealCloudPcBackendConfig(
    val baseUrl: String = "",
    val apiToken: String = "",
    val preferredWindows: WindowsVersion = WindowsVersion.WINDOWS_11
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank()
}
