package com.example.data.cloudpc

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Real HTTP/HTTPS REST client for the user's Real Cloud PC control backend.
 * Zero mock data: if the backend is unreachable, unconfigured, or returns 401/503,
 * this client surfaces the exact real error message.
 */
class RealCloudPcApi {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    suspend fun fetchInstances(config: RealCloudPcBackendConfig): Result<List<RealCloudPcInstance>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.baseUrl.trimEnd('/')}/api/cloudpc/instances"
                val request = buildBaseRequest(url, config).get().build()
                executeJson(request) { body ->
                    val root = JSONObject(body)
                    val array = root.optJSONArray("instances") ?: JSONArray()
                    buildList {
                        for (i in 0 until array.length()) {
                            val item = array.optJSONObject(i) ?: continue
                            add(parseInstance(item))
                        }
                    }
                }
            }
        }

    suspend fun createInstance(
        config: RealCloudPcBackendConfig,
        req: CreateCloudPcRequest
    ): Result<RealCloudPcInstance> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${config.baseUrl.trimEnd('/')}/api/cloudpc/instances"
            val payload = JSONObject()
                .put("name", req.name)
                .put("windowsVersion", req.windowsVersion.id)
                .put("cpuCores", req.cpuCores)
                .put("ramGb", req.ramGb)
                .put("gpuTier", req.gpuTier)
                .put("storageGb", req.storageGb)
                .put("bandwidthMbps", req.bandwidthMbps)
                .put("protocol", req.protocol.id)
                .put("ownerTag", req.ownerTag)
            val request = buildBaseRequest(url, config)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            executeJson(request) { body ->
                val obj = JSONObject(body)
                parseInstance(obj.optJSONObject("instance") ?: obj)
            }
        }
    }

    suspend fun performPowerAction(
        config: RealCloudPcBackendConfig,
        instanceId: String,
        action: CloudPcPowerAction
    ): Result<RealCloudPcInstance> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${config.baseUrl.trimEnd('/')}/api/cloudpc/instances/$instanceId/${action.pathSegment}"
            val request = buildBaseRequest(url, config)
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            executeJson(request) { body ->
                val obj = JSONObject(body)
                parseInstance(obj.optJSONObject("instance") ?: obj)
            }
        }
    }

    suspend fun requestSession(
        config: RealCloudPcBackendConfig,
        instanceId: String,
        clientDevice: String = "android"
    ): Result<CloudPcSessionTicket> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${config.baseUrl.trimEnd('/')}/api/cloudpc/instances/$instanceId/session"
            val payload = JSONObject().put("clientDevice", clientDevice)
            val request = buildBaseRequest(url, config)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            executeJson(request) { body ->
                val obj = JSONObject(body)
                val ticket = obj.optJSONObject("session") ?: obj
                CloudPcSessionTicket(
                    instanceId = ticket.optString("instanceId", instanceId),
                    protocol = RemoteProtocol.fromRaw(ticket.optString("protocol")),
                    hostAddress = ticket.optString("hostAddress"),
                    port = ticket.optInt("port", 3389),
                    username = ticket.optString("username"),
                    sessionUrl = ticket.optString("sessionUrl"),
                    moonlightUuid = ticket.optString("moonlightUuid"),
                    expiresAtIso = ticket.optString("expiresAt")
                )
            }
        }
    }

    suspend fun requestAppInstall(
        config: RealCloudPcBackendConfig,
        instanceId: String,
        appId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${config.baseUrl.trimEnd('/')}/api/cloudpc/instances/$instanceId/install"
            val payload = JSONObject().put("appId", appId)
            val request = buildBaseRequest(url, config)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            executeJson(request) { body ->
                val obj = JSONObject(body)
                obj.optString("message").ifBlank { "Install queued on remote Windows PC." }
            }
        }
    }

    private fun buildBaseRequest(url: String, config: RealCloudPcBackendConfig): Request.Builder {
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
        if (config.apiToken.isNotBlank()) {
            builder.header("Authorization", "Bearer ${config.apiToken}")
        }
        return builder
    }

    private fun <T> executeJson(request: Request, parser: (String) -> T): T {
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val serverMessage = runCatching {
                    JSONObject(body).optString("error").ifBlank {
                        JSONObject(body).optString("message")
                    }
                }.getOrDefault("")
                val detail = serverMessage.ifBlank { "HTTP ${response.code} ${response.message}".trim() }
                throw IOException(detail)
            }
            return parser(body)
        }
    }

    private fun parseInstance(obj: JSONObject): RealCloudPcInstance {
        val hw = obj.optJSONObject("hardware") ?: JSONObject()
        return RealCloudPcInstance(
            id = obj.optString("id"),
            name = obj.optString("name").ifBlank { "Windows Cloud PC" },
            windowsVersion = WindowsVersion.fromRaw(obj.optString("windowsVersion")),
            state = CloudPcPowerState.fromRaw(obj.optString("state")),
            region = obj.optString("region").ifBlank { "Remote" },
            hostAddress = obj.optString("hostAddress"),
            rdpPort = obj.optInt("rdpPort", 3389),
            sunshinePort = obj.optInt("sunshinePort", 47989),
            username = obj.optString("username"),
            protocol = RemoteProtocol.fromRaw(obj.optString("protocol")),
            sessionWebUrl = obj.optString("sessionUrl"),
            moonlightUuid = obj.optString("moonlightUuid"),
            steamInstalled = obj.optBoolean("steamInstalled", true),
            hardware = CloudPcHardwareSpec(
                cpuCores = hw.optInt("cpuCores", 0),
                cpuUsagePercent = if (hw.has("cpuUsagePercent") && !hw.isNull("cpuUsagePercent")) hw.optInt("cpuUsagePercent") else null,
                ramTotalGb = hw.optInt("ramTotalGb", 0),
                ramUsedGb = if (hw.has("ramUsedGb") && !hw.isNull("ramUsedGb")) hw.optDouble("ramUsedGb").toFloat() else null,
                gpuModel = hw.optString("gpuModel").ifBlank { "Unknown GPU" },
                gpuVramGb = if (hw.has("gpuVramGb") && !hw.isNull("gpuVramGb")) hw.optInt("gpuVramGb") else null,
                storageTotalGb = hw.optInt("storageTotalGb", 0),
                storageUsedGb = if (hw.has("storageUsedGb") && !hw.isNull("storageUsedGb")) hw.optDouble("storageUsedGb").toFloat() else null,
                persistentStorage = hw.optBoolean("persistentStorage", true),
                bandwidthMbps = hw.optInt("bandwidthMbps", 0),
                internetSpeedMbps = if (hw.has("internetSpeedMbps") && !hw.isNull("internetSpeedMbps")) hw.optDouble("internetSpeedMbps").toFloat() else null,
                streamFps = if (hw.has("streamFps") && !hw.isNull("streamFps")) hw.optInt("streamFps") else null,
                streamResolution = if (hw.has("streamResolution") && !hw.isNull("streamResolution")) hw.optString("streamResolution").ifBlank { null } else null,
                latencyMs = if (hw.has("latencyMs") && !hw.isNull("latencyMs")) hw.optInt("latencyMs") else null
            ),
            supportsClipboard = obj.optBoolean("supportsClipboard", true),
            supportsFileTransfer = obj.optBoolean("supportsFileTransfer", true),
            supportsAudio = obj.optBoolean("supportsAudio", true),
            lastUpdatedLabel = obj.optString("updatedAt"),
            agentOnline = obj.optBoolean("agentOnline", false),
            installedApps = buildList {
                val arr = obj.optJSONArray("installedApps")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i).trim()
                        if (id.isNotEmpty()) add(id)
                    }
                }
            }
        )
    }
}
