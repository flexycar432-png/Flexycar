package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MembershipTier
import com.example.data.model.StreamQuality
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playVerseDataStore: DataStore<Preferences> by preferencesDataStore(name = "play_verse_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val USERNAME = stringPreferencesKey("username")
        val GAMER_TAG = stringPreferencesKey("gamer_tag")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val STEAM_ID_64 = stringPreferencesKey("steam_id_64")
        val STEAM_API_KEY = stringPreferencesKey("steam_api_key")
        val CLOUD_HOST_URL = stringPreferencesKey("cloud_host_url")
        val CLOUD_HOST_NAME = stringPreferencesKey("cloud_host_name")
        val CLOUD_HOST_UUID = stringPreferencesKey("cloud_host_uuid")
        val DEMO_MODE = booleanPreferencesKey("demo_mode")
        val TIER = stringPreferencesKey("membership_tier")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val BITRATE_MBPS = intPreferencesKey("bitrate_mbps")
        val TOUCH_OPACITY = floatPreferencesKey("touch_opacity")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HAS_SIGNED_IN = booleanPreferencesKey("pv_session_verified_v3")
        val AUTH_PROVIDER = stringPreferencesKey("auth_provider")
    }

    val userPreferences: Flow<UserPreferences> = context.playVerseDataStore.data.map { p ->
        val provider = p[Keys.AUTH_PROVIDER] ?: ""
        UserPreferences(
            username = p[Keys.USERNAME] ?: "",
            gamerTag = p[Keys.GAMER_TAG] ?: "",
            avatarUri = p[Keys.AVATAR_URI] ?: "",
            hasSignedIn = (p[Keys.HAS_SIGNED_IN] == true) && provider.isNotBlank(),
            authProvider = provider,
            steamId64 = p[Keys.STEAM_ID_64] ?: "",
            steamApiKey = p[Keys.STEAM_API_KEY] ?: "",
            cloudHostUrl = p[Keys.CLOUD_HOST_URL] ?: "",
            cloudHostName = p[Keys.CLOUD_HOST_NAME] ?: "",
            cloudHostUuid = p[Keys.CLOUD_HOST_UUID] ?: "",
            demoModeEnabled = p[Keys.DEMO_MODE] ?: true,
            selectedTier = runCatching { MembershipTier.valueOf(p[Keys.TIER] ?: "FREE") }.getOrDefault(MembershipTier.FREE),
            defaultQuality = runCatching { StreamQuality.valueOf(p[Keys.DEFAULT_QUALITY] ?: "FHD_1080") }.getOrDefault(StreamQuality.FHD_1080),
            targetFps = p[Keys.TARGET_FPS] ?: 60,
            bitrateMbps = p[Keys.BITRATE_MBPS] ?: 25,
            touchControlOpacity = p[Keys.TOUCH_OPACITY] ?: 0.85f,
            vibrationEnabled = p[Keys.VIBRATION_ENABLED] ?: true
        )
    }

    suspend fun updateProfile(username: String, gamerTag: String) {
        context.playVerseDataStore.edit { p ->
            p[Keys.USERNAME] = username.trim().ifBlank { "GuestGamer" }
            p[Keys.GAMER_TAG] = gamerTag.trim().ifBlank { "#PVGUEST" }
        }
    }

    suspend fun updateAvatarUri(uri: String) {
        context.playVerseDataStore.edit { p -> p[Keys.AVATAR_URI] = uri }
    }

    suspend fun completeSignIn(
        username: String,
        gamerTag: String,
        provider: String,
        avatarUri: String = ""
    ) {
        context.playVerseDataStore.edit { p ->
            p[Keys.HAS_SIGNED_IN] = true
            p[Keys.AUTH_PROVIDER] = provider
            p[Keys.USERNAME] = username.trim().ifBlank { "GuestGamer" }
            p[Keys.GAMER_TAG] = gamerTag.trim().ifBlank { "#PVGUEST" }
            if (avatarUri.isNotBlank()) {
                p[Keys.AVATAR_URI] = avatarUri
            }
        }
    }

    suspend fun clearSignIn() {
        context.playVerseDataStore.edit { p ->
            p[Keys.HAS_SIGNED_IN] = false
            p[Keys.AUTH_PROVIDER] = ""
            p[Keys.USERNAME] = ""
            p[Keys.GAMER_TAG] = ""
            p[Keys.AVATAR_URI] = ""
        }
    }

    suspend fun updateSteamCredentials(steamId64: String, apiKey: String) {
        context.playVerseDataStore.edit { p ->
            p[Keys.STEAM_ID_64] = steamId64.trim()
            p[Keys.STEAM_API_KEY] = apiKey.trim()
        }
    }

    suspend fun clearSteamCredentials() {
        context.playVerseDataStore.edit { p ->
            p[Keys.STEAM_ID_64] = ""
            p[Keys.STEAM_API_KEY] = ""
        }
    }

    suspend fun updateCloudHost(url: String, hostName: String, hostUuid: String) {
        context.playVerseDataStore.edit { p ->
            p[Keys.CLOUD_HOST_URL] = url.trim()
            p[Keys.CLOUD_HOST_NAME] = hostName.trim()
            p[Keys.CLOUD_HOST_UUID] = hostUuid.trim()
            if (url.isNotBlank()) {
                p[Keys.DEMO_MODE] = false
            }
        }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.playVerseDataStore.edit { p -> p[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setTier(tier: MembershipTier) {
        context.playVerseDataStore.edit { p -> p[Keys.TIER] = tier.name }
    }

    suspend fun updateStreamingSettings(
        quality: StreamQuality,
        fps: Int,
        bitrateMbps: Int,
        touchOpacity: Float,
        vibrationEnabled: Boolean
    ) {
        context.playVerseDataStore.edit { p ->
            p[Keys.DEFAULT_QUALITY] = quality.name
            p[Keys.TARGET_FPS] = fps
            p[Keys.BITRATE_MBPS] = bitrateMbps
            p[Keys.TOUCH_OPACITY] = touchOpacity.coerceIn(0.3f, 1f)
            p[Keys.VIBRATION_ENABLED] = vibrationEnabled
        }
    }
}
