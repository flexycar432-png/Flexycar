package com.example.ui.cloudos

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

internal enum class CloudOsDeviceProfile(
    val displayName: String,
    val shortLabel: String,
    val chipName: String,
    val virtualRam: String,
    val virtualStorage: String,
    val totalStorageGb: Double,
    val iosVersionShort: String,
    val osTag: String,
    val modelCode: String,
    val serialCode: String,
    val displaySpec: String
) {
    IPHONE_15_PRO(
        displayName = "iPhone 15 Pro",
        shortLabel = "iPhone 15",
        chipName = "Apple A17 Pro • 6-Core",
        virtualRam = "8 GB Unified",
        virtualStorage = "256 GB NVMe",
        totalStorageGb = 256.0,
        iosVersionShort = "iOS 17.6",
        osTag = "iOS 17.6",
        modelCode = "A2848 / MTUV3LL/A",
        serialCode = "PV15PRO256A",
        displaySpec = "6.1\" Super Retina XDR • 120Hz"
    ),
    IPHONE_16_PRO_MAX(
        displayName = "iPhone 16 Pro Max",
        shortLabel = "iPhone 16",
        chipName = "Apple A18 Pro • 6-Core",
        virtualRam = "8 GB Unified",
        virtualStorage = "512 GB NVMe",
        totalStorageGb = 512.0,
        iosVersionShort = "iOS 18.4",
        osTag = "iOS 18.4",
        modelCode = "A3084 / MYWX3LL/A",
        serialCode = "PV16PM512B",
        displaySpec = "6.9\" Super Retina XDR • 120Hz"
    ),
    IPHONE_18_PRO_MAX(
        displayName = "iPhone 18 Pro Max",
        shortLabel = "iPhone 18",
        chipName = "Apple A19 Pro • 6-Core",
        virtualRam = "12 GB Unified",
        virtualStorage = "1 TB NVMe",
        totalStorageGb = 1024.0,
        iosVersionShort = "iOS 18.5",
        osTag = "iOS 18.5 • Apple Intelligence",
        modelCode = "A3488 / MYX93LL/A",
        serialCode = "PV18PM1TBC",
        displaySpec = "6.9\" Super Retina XDR • 120Hz"
    )
}

internal enum class CloudOsWallpaper(val label: String) {
    TITANIUM_BLUE("Titanium Blue"),
    DESERT_GOLD("Desert Titanium"),
    AURORA_GLASS("Aurora Glass"),
    OBSIDIAN_PRO("Obsidian Pro")
}

internal enum class CloudOsAppId(val label: String, val iconId: String) {
    PHONE("Phone", "phone"),
    MESSAGES("Messages", "messages"),
    PLAY_STORE("Play Store", "play_store"),
    CAMERA("Camera", "camera"),
    PHOTOS("Photos", "photos"),
    SAFARI("Safari", "safari"),
    ALL_APPS("All Apps", "all_apps"),
    REAL_SETTINGS("System Info", "real_settings"),
    APP_STORE("App Store", "appstore"),
    CALCULATOR("Calculator", "calculator"),
    CALENDAR("Calendar", "calendar"),
    CLOCK("Clock", "clock"),
    NOTES("Notes", "notes"),
    FILES("Files", "files"),
    MUSIC("Music", "music"),
    WEATHER("Weather", "weather"),
    SETTINGS("Settings", "settings"),
    CLOUD_GAMES("Cloud Games", "playverse")
}

internal data class CloudOsSessionInfo(
    val sessionId: String,
    val displayName: String,
    val userId: String
)

internal data class CloudOsSessionPrefs(
    val sessionId: String = "user_alpha",
    val deviceLabel: String = "iPhone 16 Pro Max",
    val romProfile: CloudOsDeviceProfile = CloudOsDeviceProfile.IPHONE_16_PRO_MAX,
    val isDark: Boolean = true,
    val wallpaper: CloudOsWallpaper = CloudOsWallpaper.TITANIUM_BLUE,
    val customWallpaperPath: String? = null,
    val use24HourClock: Boolean = false,
    val assistiveTouchEnabled: Boolean = true,
    val boldText: Boolean = false,
    val iconScale: Float = 1.0f,
    val dynamicIslandEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val cellularMode: String = "5G Auto",
    val hotspotEnabled: Boolean = false,
    val hotspotName: String = "iPhone Cloud Hotspot",
    val focusEnabled: Boolean = false,
    val focusMode: String = "Do Not Disturb",
    val silentMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val ringtoneName: String = "Reflection",
    val trueToneEnabled: Boolean = true,
    val nightShiftEnabled: Boolean = false,
    val lowPowerMode: Boolean = false,
    val showBatteryPct: Boolean = true,
    val cameraFormat: String = "4K at 60 fps",
    val cameraGrid: Boolean = true,
    val screenTimeEnabled: Boolean = true,
    val airDropMode: String = "Contacts Only",
    val region: String = "Nepal",
    val language: String = "English",
    val autoUpdates: Boolean = true,
    val faceIdUnlock: Boolean = true,
    val locationServices: Boolean = true,
    val backendUrl: String = "",
    val backendToken: String = "",
    val activeCloudStreamUrl: String = "",
    val remoteContainerState: String = "local"
)

internal object CloudOsSessionStore {
    private const val INDEX_PREF = "cloud_os_session_index_v1"

    fun listSessions(context: Context): List<CloudOsSessionInfo> {
        val sp = context.getSharedPreferences(INDEX_PREF, Context.MODE_PRIVATE)
        val raw = sp.getString("sessions", null)
        if (raw.isNullOrBlank()) {
            val defaults = listOf(
                CloudOsSessionInfo("user_alpha", "Session 1 • Primary", "user_alpha"),
                CloudOsSessionInfo("user_beta", "Session 2 • Isolated", "user_beta")
            )
            saveSessions(context, defaults)
            return defaults
        }
        return raw.split(";;").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 3) CloudOsSessionInfo(parts[0], parts[1], parts[2]) else null
        }.ifEmpty {
            listOf(CloudOsSessionInfo("user_alpha", "Session 1 • Primary", "user_alpha"))
        }
    }

    fun saveSessions(context: Context, list: List<CloudOsSessionInfo>) {
        val serialized = list.joinToString(";;") { "${it.sessionId}|${it.displayName}|${it.userId}" }
        context.getSharedPreferences(INDEX_PREF, Context.MODE_PRIVATE)
            .edit().putString("sessions", serialized).apply()
    }

    fun activeSessionId(context: Context): String =
        context.getSharedPreferences(INDEX_PREF, Context.MODE_PRIVATE)
            .getString("active_session_id", "user_alpha") ?: "user_alpha"

    fun setActiveSessionId(context: Context, sessionId: String) {
        context.getSharedPreferences(INDEX_PREF, Context.MODE_PRIVATE)
            .edit().putString("active_session_id", sessionId).apply()
    }

    fun sessionRootDir(context: Context, sessionId: String): File =
        File(context.filesDir, "cloud_os_sessions/$sessionId").apply { mkdirs() }

    fun sessionMediaDir(context: Context, sessionId: String): File =
        File(sessionRootDir(context, sessionId), "media").apply { mkdirs() }

    fun prefsForSession(context: Context, sessionId: String): SharedPreferences =
        context.getSharedPreferences("cloud_os_prefs_$sessionId", Context.MODE_PRIVATE)

    fun loadSessionPrefs(context: Context, sessionId: String): CloudOsSessionPrefs {
        val sp = prefsForSession(context, sessionId)
        val wpName = sp.getString("wallpaper", CloudOsWallpaper.TITANIUM_BLUE.name)
        val wp = runCatching { CloudOsWallpaper.valueOf(wpName ?: "") }.getOrDefault(CloudOsWallpaper.TITANIUM_BLUE)
        val profileName = sp.getString("romProfile", CloudOsDeviceProfile.IPHONE_16_PRO_MAX.name)
        val profile = runCatching { CloudOsDeviceProfile.valueOf(profileName ?: "") }
            .getOrDefault(CloudOsDeviceProfile.IPHONE_16_PRO_MAX)
        return CloudOsSessionPrefs(
            sessionId = sessionId,
            deviceLabel = sp.getString("deviceLabel", profile.displayName) ?: profile.displayName,
            romProfile = profile,
            isDark = sp.getBoolean("isDark", true),
            wallpaper = wp,
            customWallpaperPath = sp.getString("customWallpaperPath", null),
            use24HourClock = sp.getBoolean("use24HourClock", false),
            assistiveTouchEnabled = sp.getBoolean("assistiveTouchEnabled", true),
            boldText = sp.getBoolean("boldText", false),
            iconScale = sp.getFloat("iconScale", 1.0f).coerceIn(0.85f, 1.15f),
            dynamicIslandEnabled = sp.getBoolean("dynamicIslandEnabled", true),
            airplaneMode = sp.getBoolean("airplaneMode", false),
            cellularMode = sp.getString("cellularMode", "5G Auto") ?: "5G Auto",
            hotspotEnabled = sp.getBoolean("hotspotEnabled", false),
            hotspotName = sp.getString("hotspotName", "${profile.displayName} Hotspot") ?: "${profile.displayName} Hotspot",
            focusEnabled = sp.getBoolean("focusEnabled", false),
            focusMode = sp.getString("focusMode", "Do Not Disturb") ?: "Do Not Disturb",
            silentMode = sp.getBoolean("silentMode", false),
            hapticsEnabled = sp.getBoolean("hapticsEnabled", true),
            ringtoneName = sp.getString("ringtoneName", "Reflection") ?: "Reflection",
            trueToneEnabled = sp.getBoolean("trueToneEnabled", true),
            nightShiftEnabled = sp.getBoolean("nightShiftEnabled", false),
            lowPowerMode = sp.getBoolean("lowPowerMode", false),
            showBatteryPct = sp.getBoolean("showBatteryPct", true),
            cameraFormat = sp.getString("cameraFormat", "4K at 60 fps") ?: "4K at 60 fps",
            cameraGrid = sp.getBoolean("cameraGrid", true),
            screenTimeEnabled = sp.getBoolean("screenTimeEnabled", true),
            airDropMode = sp.getString("airDropMode", "Contacts Only") ?: "Contacts Only",
            region = sp.getString("region", "Nepal") ?: "Nepal",
            language = sp.getString("language", "English") ?: "English",
            autoUpdates = sp.getBoolean("autoUpdates", true),
            faceIdUnlock = sp.getBoolean("faceIdUnlock", true),
            locationServices = sp.getBoolean("locationServices", true),
            backendUrl = sp.getString("backendUrl", "") ?: "",
            backendToken = sp.getString("backendToken", "") ?: "",
            activeCloudStreamUrl = sp.getString("activeCloudStreamUrl", "") ?: "",
            remoteContainerState = sp.getString("remoteContainerState", "local") ?: "local"
        )
    }

    fun saveSessionPrefs(context: Context, prefs: CloudOsSessionPrefs) {
        prefsForSession(context, prefs.sessionId).edit()
            .putString("deviceLabel", prefs.deviceLabel)
            .putString("romProfile", prefs.romProfile.name)
            .putBoolean("isDark", prefs.isDark)
            .putString("wallpaper", prefs.wallpaper.name)
            .putString("customWallpaperPath", prefs.customWallpaperPath)
            .putBoolean("use24HourClock", prefs.use24HourClock)
            .putBoolean("assistiveTouchEnabled", prefs.assistiveTouchEnabled)
            .putBoolean("boldText", prefs.boldText)
            .putFloat("iconScale", prefs.iconScale)
            .putBoolean("dynamicIslandEnabled", prefs.dynamicIslandEnabled)
            .putBoolean("airplaneMode", prefs.airplaneMode)
            .putString("cellularMode", prefs.cellularMode)
            .putBoolean("hotspotEnabled", prefs.hotspotEnabled)
            .putString("hotspotName", prefs.hotspotName)
            .putBoolean("focusEnabled", prefs.focusEnabled)
            .putString("focusMode", prefs.focusMode)
            .putBoolean("silentMode", prefs.silentMode)
            .putBoolean("hapticsEnabled", prefs.hapticsEnabled)
            .putString("ringtoneName", prefs.ringtoneName)
            .putBoolean("trueToneEnabled", prefs.trueToneEnabled)
            .putBoolean("nightShiftEnabled", prefs.nightShiftEnabled)
            .putBoolean("lowPowerMode", prefs.lowPowerMode)
            .putBoolean("showBatteryPct", prefs.showBatteryPct)
            .putString("cameraFormat", prefs.cameraFormat)
            .putBoolean("cameraGrid", prefs.cameraGrid)
            .putBoolean("screenTimeEnabled", prefs.screenTimeEnabled)
            .putString("airDropMode", prefs.airDropMode)
            .putString("region", prefs.region)
            .putString("language", prefs.language)
            .putBoolean("autoUpdates", prefs.autoUpdates)
            .putBoolean("faceIdUnlock", prefs.faceIdUnlock)
            .putBoolean("locationServices", prefs.locationServices)
            .putString("backendUrl", prefs.backendUrl)
            .putString("backendToken", prefs.backendToken)
            .putString("activeCloudStreamUrl", prefs.activeCloudStreamUrl)
            .putString("remoteContainerState", prefs.remoteContainerState)
            .apply()
    }
}

internal data class RealAndroidHardwareInfo(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val abi: String,
    val totalRamGb: Double,
    val availRamGb: Double,
    val totalStorageGb: Double,
    val availStorageGb: Double,
    val batteryPct: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val batteryVoltageMv: Int,
    val networkSummary: String,
    val bluetoothSummary: String,
    val notificationsEnabled: Boolean,
    val appVersionName: String
)

internal object CloudOsSystemProbe {
    fun read(context: Context): RealAndroidHardwareInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes / (1024.0 * 1024.0 * 1024.0)
        val availStorage = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val cap = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val netLabel = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Connected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Connected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet Connected"
            else -> "Connected"
        }

        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btStatus = runCatching {
            val adapter = btMgr?.adapter
            when {
                adapter == null -> "Unsupported on this virtual device"
                adapter.isEnabled -> "Enabled"
                else -> "Disabled"
            }
        }.getOrDefault("Permission/System Managed")

        val notifEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        val pkgInfo = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()

        return RealAndroidHardwareInfo(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown",
            totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0),
            availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0),
            totalStorageGb = totalStorage,
            availStorageGb = availStorage,
            batteryPct = cap,
            isCharging = charging,
            batteryTempC = tempTenths / 10f,
            batteryVoltageMv = voltage,
            networkSummary = netLabel,
            bluetoothSummary = btStatus,
            notificationsEnabled = notifEnabled,
            appVersionName = pkgInfo?.versionName ?: "2.0"
        )
    }
}

internal object CloudOsBackendClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun checkHealth(baseUrl: String, token: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().trimEnd('/')
            require(clean.startsWith("http://") || clean.startsWith("https://")) {
                "Enter a valid http:// or https:// Cloud OS backend URL."
            }
            val req = Request.Builder()
                .url("$clean/api/cloud-os/health")
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()
            http.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    error("HTTP ${res.code}: $body")
                }
                val json = JSONObject(body)
                "Connected • Image ${json.optString("image", "Redroid AOSP")}"
            }
        }
    }

    suspend fun createOrStartSession(
        baseUrl: String,
        token: String,
        userId: String,
        sessionId: String
    ): Result<Pair<String, String?>> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().trimEnd('/')
            val payload = JSONObject()
                .put("userId", userId)
                .put("sessionId", sessionId)
                .toString()
                .toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url("$clean/api/cloud-os/sessions")
                .addHeader("Authorization", "Bearer $token")
                .post(payload)
                .build()
            http.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("HTTP ${res.code}: $body")
                val json = JSONObject(body)
                val state = json.optString("state", "running")
                val streamUrl = json.optString("streamUrl", "").ifBlank { null }
                state to streamUrl
            }
        }
    }

    suspend fun controlSession(
        baseUrl: String,
        token: String,
        userId: String,
        sessionId: String,
        action: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().trimEnd('/')
            val req = Request.Builder()
                .url("$clean/api/cloud-os/sessions/$userId/$sessionId/$action")
                .addHeader("Authorization", "Bearer $token")
                .post("{}".toRequestBody("application/json".toMediaType()))
                .build()
            http.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("HTTP ${res.code}: $body")
                "$action completed"
            }
        }
    }
}
