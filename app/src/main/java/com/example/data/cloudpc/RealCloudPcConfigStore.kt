package com.example.data.cloudpc

import android.content.Context
import com.example.data.launch.RealCloudServerCatalog

/**
 * Persists user-provided Real Cloud PC backend connection settings locally on-device.
 * Never ships hardcoded credentials, API keys, or fake backend URLs.
 */
class RealCloudPcConfigStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): RealCloudPcBackendConfig {
        val rawUrl = prefs.getString(KEY_BASE_URL, "").orEmpty()
        val token = prefs.getString(KEY_API_TOKEN, "").orEmpty()
        val winRaw = prefs.getString(KEY_WIN_VERSION, WindowsVersion.WINDOWS_11.id)
        return RealCloudPcBackendConfig(
            baseUrl = rawUrl,
            apiToken = token,
            preferredWindows = WindowsVersion.fromRaw(winRaw)
        )
    }

    fun save(baseUrl: String, apiToken: String, preferredWindows: WindowsVersion): RealCloudPcBackendConfig? {
        val trimmedUrl = baseUrl.trim().trimEnd('/')
        val normalizedUrl = if (trimmedUrl.isEmpty()) {
            ""
        } else {
            RealCloudServerCatalog.normalizeAndValidateServerUrl(trimmedUrl)?.trimEnd('/')
                ?: return null
        }
        val cleanToken = apiToken.trim()
        prefs.edit()
            .putString(KEY_BASE_URL, normalizedUrl)
            .putString(KEY_API_TOKEN, cleanToken)
            .putString(KEY_WIN_VERSION, preferredWindows.id)
            .apply()
        return RealCloudPcBackendConfig(
            baseUrl = normalizedUrl,
            apiToken = cleanToken,
            preferredWindows = preferredWindows
        )
    }

    fun savePreferredWindows(version: WindowsVersion) {
        prefs.edit().putString(KEY_WIN_VERSION, version.id).apply()
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_BASE_URL)
            .remove(KEY_API_TOKEN)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "playverse_real_cloud_pc_config"
        const val KEY_BASE_URL = "backend_base_url"
        const val KEY_API_TOKEN = "backend_api_token"
        const val KEY_WIN_VERSION = "preferred_windows_version"
    }
}
