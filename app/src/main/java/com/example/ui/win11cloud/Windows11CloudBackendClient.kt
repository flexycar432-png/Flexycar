package com.example.ui.win11cloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

internal class Windows11CloudBackendClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun baseUrl(config: Win11CloudConfig): String {
        val clean = config.gatewayUrl.trim().trimEnd('/')
        require(isValidHttpUrl(clean)) { "Enter a valid http:// or https:// gateway URL." }
        return clean
    }

    private fun authBuilder(url: String, token: String): Request.Builder {
        val builder = Request.Builder().url(url)
        if (token.isNotBlank()) {
            builder.addHeader("Authorization", "Bearer ${token.trim()}")
        }
        return builder
    }

    private fun parseTelemetry(json: JSONObject?): Win11Telemetry? {
        if (json == null) return null
        val toolsJson = json.optJSONObject("tools")
        return Win11Telemetry(
            osName = json.optString("osName", "Windows 11"),
            cpuCores = if (json.has("cpuCores") && !json.isNull("cpuCores")) json.optInt("cpuCores") else null,
            ramTotalGb = if (json.has("ramTotalGb") && !json.isNull("ramTotalGb")) json.optDouble("ramTotalGb") else null,
            diskFreeGb = if (json.has("diskFreeGb") && !json.isNull("diskFreeGb")) json.optDouble("diskFreeGb") else null,
            nlaEnabled = if (json.has("nlaEnabled") && !json.isNull("nlaEnabled")) json.optBoolean("nlaEnabled") else null,
            tailscaleIp = json.optString("tailscaleIp", "").ifBlank { null },
            tools = Win11DevToolsStatus(
                python = toolsJson?.optBoolean("python", false) ?: false,
                vscode = toolsJson?.optBoolean("vscode", false) ?: false,
                node = toolsJson?.optBoolean("node", false) ?: false,
                git = toolsJson?.optBoolean("git", false) ?: false,
                ffmpeg = toolsJson?.optBoolean("ffmpeg", false) ?: false
            ),
            reportedAt = json.optString("reportedAt", "").ifBlank { null }
        )
    }

    private fun mapStatus(raw: String): Win11ConnectionStatus = when (raw.lowercase()) {
        "online" -> Win11ConnectionStatus.ONLINE
        "connecting" -> Win11ConnectionStatus.CONNECTING
        "setup_required" -> Win11ConnectionStatus.SETUP_REQUIRED
        else -> Win11ConnectionStatus.OFFLINE
    }

    suspend fun checkHealth(config: Win11CloudConfig): Result<Win11HealthResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authBuilder("${baseUrl(config)}/api/win11/health", config.apiToken).get().build()
            http.newCall(req).execute().use { res ->
                val rawBody = res.body?.string().orEmpty()
                val json = runCatching { JSONObject(rawBody) }.getOrNull()
                if (res.code == 503) {
                    return@runCatching Win11HealthResponse(
                        status = Win11ConnectionStatus.SETUP_REQUIRED,
                        message = json?.optString("message").orEmpty()
                            .ifBlank { "Gateway setup required. Configure WIN11_API_TOKEN and WIN11_TAILSCALE_HOST." }
                    )
                }
                if (res.code == 401) {
                    error("Unauthorized (HTTP 401). Verify your Gateway API Bearer Token.")
                }
                if (!res.isSuccessful) {
                    error("Gateway error HTTP ${res.code}: ${json?.optString("message") ?: rawBody.take(160)}")
                }
                val parsed = json ?: error("Invalid JSON response from gateway.")
                val stream = parsed.optString("streamUrl", "").takeIf { isValidHttpUrl(it) }
                Win11HealthResponse(
                    status = mapStatus(parsed.optString("status", "offline")),
                    message = parsed.optString("message", "Status checked."),
                    latencyMs = if (parsed.has("latencyMs") && !parsed.isNull("latencyMs")) parsed.optInt("latencyMs") else null,
                    streamUrl = stream,
                    tailscaleHost = parsed.optString("tailscaleHost", "").ifBlank { null },
                    rdpPort = if (parsed.has("rdpPort") && !parsed.isNull("rdpPort")) parsed.optInt("rdpPort") else null,
                    activeSessionId = parsed.optString("activeSessionId", "").ifBlank { null },
                    telemetry = parseTelemetry(parsed.optJSONObject("telemetry"))
                )
            }
        }
    }

    suspend fun connectSession(config: Win11CloudConfig): Result<Win11ConnectResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authBuilder("${baseUrl(config)}/api/win11/session/connect", config.apiToken)
                .post("{}".toRequestBody("application/json".toMediaType()))
                .build()
            http.newCall(req).execute().use { res ->
                val rawBody = res.body?.string().orEmpty()
                val json = runCatching { JSONObject(rawBody) }.getOrNull()
                if (res.code == 503) {
                    return@runCatching Win11ConnectResponse(
                        status = Win11ConnectionStatus.SETUP_REQUIRED,
                        message = json?.optString("message").orEmpty().ifBlank { "Gateway setup required." }
                    )
                }
                if (res.code == 401) error("Unauthorized (HTTP 401). Check your API Bearer Token.")
                if (!res.isSuccessful) {
                    return@runCatching Win11ConnectResponse(
                        status = Win11ConnectionStatus.OFFLINE,
                        message = json?.optString("message").orEmpty()
                            .ifBlank { "Connection failed (HTTP ${res.code})." }
                    )
                }
                val parsed = json ?: error("Invalid JSON response from gateway.")
                val stream = parsed.optString("streamUrl", "").takeIf { isValidHttpUrl(it) }
                Win11ConnectResponse(
                    status = mapStatus(parsed.optString("status", "online")),
                    message = parsed.optString("message", "Connected to persistent Windows VM."),
                    sessionId = parsed.optString("sessionId", "").ifBlank { null },
                    latencyMs = if (parsed.has("latencyMs") && !parsed.isNull("latencyMs")) parsed.optInt("latencyMs") else null,
                    streamUrl = stream,
                    tailscaleHost = parsed.optString("tailscaleHost", "").ifBlank { null },
                    rdpPort = if (parsed.has("rdpPort") && !parsed.isNull("rdpPort")) parsed.optInt("rdpPort") else null,
                    telemetry = parseTelemetry(parsed.optJSONObject("telemetry"))
                )
            }
        }
    }

    suspend fun disconnectSession(config: Win11CloudConfig): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authBuilder("${baseUrl(config)}/api/win11/session/disconnect", config.apiToken)
                .post("{}".toRequestBody("application/json".toMediaType()))
                .build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("HTTP ${res.code}")
                "Disconnected from Windows VM."
            }
        }
    }

    suspend fun listFiles(config: Win11CloudConfig): Result<List<Win11RemoteFile>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authBuilder("${baseUrl(config)}/api/win11/files", config.apiToken).get().build()
            http.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("HTTP ${res.code}: $raw")
                val arr = JSONObject(raw).optJSONArray("files") ?: return@runCatching emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            Win11RemoteFile(
                                name = obj.getString("name"),
                                sizeBytes = obj.optLong("sizeBytes", 0L),
                                modifiedAt = obj.optString("modifiedAt", "")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun uploadFile(
        config: Win11CloudConfig,
        fileName: String,
        bytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._\\- ()]"), "_").take(140)
            require(safeName.isNotBlank()) { "Invalid file name." }
            val body = bytes.toRequestBody("application/octet-stream".toMediaType())
            val req = authBuilder("${baseUrl(config)}/api/win11/files/upload", config.apiToken)
                .addHeader("X-File-Name", safeName)
                .post(body)
                .build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("Upload failed (HTTP ${res.code}).")
                "Uploaded $safeName (${bytes.size / 1024} KB)"
            }
        }
    }

    suspend fun downloadFile(
        config: Win11CloudConfig,
        remoteName: String,
        destDir: File
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destDir.mkdirs()
            val encoded = java.net.URLEncoder.encode(remoteName, "UTF-8").replace("+", "%20")
            val req = authBuilder("${baseUrl(config)}/api/win11/files/$encoded", config.apiToken).get().build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("Download failed (HTTP ${res.code}).")
                val safeLocal = File(destDir, File(remoteName).name)
                res.body?.byteStream()?.use { input ->
                    safeLocal.outputStream().use { out -> input.copyTo(out) }
                } ?: error("Empty download response.")
                safeLocal
            }
        }
    }

    suspend fun pullClipboard(config: Win11CloudConfig): Result<Pair<String, String?>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authBuilder("${baseUrl(config)}/api/win11/clipboard", config.apiToken).get().build()
            http.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("HTTP ${res.code}")
                val json = JSONObject(raw)
                json.optString("text", "") to json.optString("updatedAt", "").ifBlank { null }
            }
        }
    }

    suspend fun pushClipboard(config: Win11CloudConfig, text: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().put("text", text).toString()
                .toRequestBody("application/json".toMediaType())
            val req = authBuilder("${baseUrl(config)}/api/win11/clipboard", config.apiToken)
                .post(payload)
                .build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("HTTP ${res.code}")
                "Clipboard pushed to Windows VM relay."
            }
        }
    }
}
