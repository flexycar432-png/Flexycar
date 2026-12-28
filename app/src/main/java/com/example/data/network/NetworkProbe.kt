package com.example.data.network

import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestMetrics
import com.example.data.model.StreamQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToLong

class NetworkProbe {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    /**
     * Checks a real user-configured Sunshine/Moonlight or custom HTTP(S) host endpoint.
     * Never fakes a response: reports Offline with the exact reason if unreachable.
     */
    suspend fun checkCloudHost(rawUrl: String, fallbackName: String): HostStatusState =
        withContext(Dispatchers.IO) {
            val normalized = rawUrl.trim()
            if (normalized.isEmpty()) return@withContext HostStatusState.DemoOnly

            val targetUrl = if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
                normalized
            } else {
                "http://$normalized"
            }

            val startNs = System.nanoTime()
            try {
                val request = Request.Builder()
                    .url(targetUrl)
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    val rttMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                    val bodySnippet = response.body?.string()?.take(200).orEmpty()
                    val parsedName = Regex("<hostname>(.*?)</hostname>")
                        .find(bodySnippet)?.groupValues?.getOrNull(1)
                        ?.takeIf { it.isNotBlank() }
                        ?: fallbackName.ifBlank { "Cloud Host" }

                    if (response.isSuccessful || response.code in 401..403) {
                        HostStatusState.Online(
                            hostName = parsedName,
                            latencyMs = rttMs,
                            details = "HTTP ${response.code} • ${rttMs}ms RTT"
                        )
                    } else {
                        HostStatusState.Offline("Host returned HTTP ${response.code}")
                    }
                }
            } catch (e: IllegalArgumentException) {
                HostStatusState.Offline("Invalid host URL format")
            } catch (e: IOException) {
                HostStatusState.Offline(e.localizedMessage ?: "Host unreachable on network")
            }
        }

    /**
     * Measures real HTTP/HTTPS round-trip latency (ms) to a cloud server URL.
     * Uses HEAD first, falling back to GET if HEAD is rejected (405/403).
     * Returns null when the server is unreachable or invalid — never fakes a ping number.
     */
    suspend fun pingServerLatencyMs(rawUrl: String): Int? = withContext(Dispatchers.IO) {
        val targetUrl = rawUrl.trim()
        if (targetUrl.isEmpty()) return@withContext null

        val pingClient = client.newBuilder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .build()

        suspend fun probeWithMethod(useHead: Boolean): Int? {
            val startNs = System.nanoTime()
            val reqBuilder = Request.Builder().url(targetUrl)
            val request = if (useHead) reqBuilder.head().build() else reqBuilder.get().build()
            return try {
                pingClient.newCall(request).execute().use { response ->
                    val rttMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                    if (useHead && (response.code == 405 || response.code == 501)) {
                        null
                    } else if (response.code in 200..499) {
                        rttMs
                    } else {
                        null
                    }
                }
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: IOException) {
                null
            }
        }

        probeWithMethod(useHead = true) ?: probeWithMethod(useHead = false)
    }

    /**
     * Measures real HTTPS latency (3 samples), jitter, and bounded download throughput.
     */
    suspend fun runSpeedTest(
        onProgress: (progress: Float, phase: String) -> Unit
    ): Result<NetworkTestMetrics> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.15f, "Measuring latency & jitter...")
            val pingEndpoints = listOf(
                "https://www.google.com/generate_204",
                "https://www.cloudflare.com/cdn-cgi/trace"
            )
            val samples = mutableListOf<Long>()
            for (i in 0 until 4) {
                val url = pingEndpoints[i % pingEndpoints.size]
                val t0 = System.nanoTime()
                val req = Request.Builder().url(url).head().build()
                try {
                    client.newCall(req).execute().use { resp ->
                        if (resp.code in 200..399) {
                            samples.add(((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L))
                        }
                    }
                } catch (_: IOException) {
                    // Try GET fallback for servers rejecting HEAD
                    val getReq = Request.Builder().url(pingEndpoints[0]).get().build()
                    client.newCall(getReq).execute().use {
                        samples.add(((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L))
                    }
                }
                onProgress(0.20f + (i + 1) * 0.12f, "Ping sample ${i + 1}/4...")
            }

            if (samples.isEmpty()) {
                return@withContext Result.failure(IOException("No internet response received"))
            }

            val avgPing = samples.average().roundToLong().coerceAtLeast(1L)
            val jitter = if (samples.size > 1) {
                samples.zipWithNext { a, b -> abs(a - b) }.average().roundToLong()
            } else 0L

            onProgress(0.72f, "Testing download throughput...")
            val speedUrl = "https://speed.cloudflare.com/__down?bytes=2000000"
            val downloadReq = Request.Builder().url(speedUrl).get().build()
            val dlStartNs = System.nanoTime()
            var totalBytes = 0L
            client.newCall(downloadReq).execute().use { response ->
                val body = response.body ?: throw IOException("Empty speed-test payload")
                val buffer = ByteArray(16 * 1024)
                body.byteStream().use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        totalBytes += read
                        val elapsedSec = ((System.nanoTime() - dlStartNs) / 1_000_000_000.0)
                        if (elapsedSec >= 4.0) break
                    }
                }
            }

            val elapsedSec = ((System.nanoTime() - dlStartNs) / 1_000_000_000.0).coerceAtLeast(0.05)
            val mbps = ((totalBytes * 8.0) / 1_000_000.0 / elapsedSec).toFloat().coerceAtLeast(0.5f)
            onProgress(1.0f, "Complete")

            val (recommended, verdict) = when {
                mbps >= 45f && avgPing <= 45L -> StreamQuality.UHD_4K to "Ready for 4K Ultra streaming"
                mbps >= 20f && avgPing <= 70L -> StreamQuality.FHD_1080 to "Optimal for 1080p 60 FPS"
                mbps >= 10f -> StreamQuality.HD_720 to "Recommended: 720p for smooth playback"
                else -> StreamQuality.HD_720 to "Low bandwidth detected — expect buffering"
            }

            Result.success(
                NetworkTestMetrics(
                    pingMs = avgPing,
                    jitterMs = jitter,
                    downloadMbps = mbps,
                    recommendedQuality = recommended,
                    verdict = verdict,
                    testedAtMillis = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
