package com.example.ui.screens

import android.content.SharedPreferences

internal object IosDemoSpecs {
    const val IOS_VERSION = "18.4 (Demo)"
    const val MODEL_NAME = "iPhone 18 Pro"
    const val MODEL_NUMBER = "MYX93LL/A"
    const val SERIAL_NUMBER = "PV18PRO9DEMO"
    const val CHIP_NAME = "Apple A19 Pro • 6-Core"
    const val RAM_LABEL = "12 GB Unified"
    const val STORAGE_TOTAL_GB = 512.0
    const val DISPLAY_SPEC = "6.3\" Super Retina XDR • 120Hz"
    const val CARRIER_NAME = "Play Verse 5G (Demo)"
    const val BATTERY_HEALTH_PCT = 100
    const val BASE_IOS_SYSTEM_GB = 22.4
    const val BASE_MEDIA_GB = 46.2
    const val BASE_GAMES_GB = 61.2

    fun totalUsedGb(cacheGb: Float): Double =
        (BASE_IOS_SYSTEM_GB + BASE_MEDIA_GB + BASE_GAMES_GB + cacheGb).coerceIn(1.0, STORAGE_TOTAL_GB)

    fun availableGb(cacheGb: Float): Double =
        (STORAGE_TOTAL_GB - totalUsedGb(cacheGb)).coerceAtLeast(0.0)
}

internal enum class CloudPhoneProfile(
    val shortLabel: String,
    val displayName: String,
    val osLabel: String,
    val specLine: String,
    val accentHex: Long,
    val showDynamicIsland: Boolean
) {
    IPHONE_15_PRO_MAX(
        shortLabel = "iPhone 15 Pro Max",
        displayName = "iPhone 15 Pro Max",
        osLabel = "iOS 18.4 (ROM)",
        specLine = "A17 Pro • 8 GB RAM • 512 GB",
        accentHex = 0xFF60A5FA,
        showDynamicIsland = true
    ),
    IPHONE_16_PRO_MAX(
        shortLabel = "iPhone 16 Pro Max",
        displayName = "iPhone 16 Pro Max",
        osLabel = "iOS 18.4 (ROM)",
        specLine = "A18 Pro • 8 GB RAM • 1 TB",
        accentHex = 0xFFE09F67,
        showDynamicIsland = true
    ),
    IPHONE_18_PRO(
        shortLabel = "iPhone 18 Pro",
        displayName = "iPhone 18 Pro",
        osLabel = "iOS 18.4 (Style)",
        specLine = "A19 Pro • 12 GB RAM • 512 GB",
        accentHex = 0xFFFF9F0A,
        showDynamicIsland = true
    ),
    ANDROID_17(
        shortLabel = "Android 17",
        displayName = "Android 17 Cloud VM",
        osLabel = "Android 17 (Preview)",
        specLine = "Cloud VM • 16 GB RAM • 512 GB",
        accentHex = 0xFF38BDF8,
        showDynamicIsland = false
    ),
    ANDROID_15(
        shortLabel = "Android 15",
        displayName = "Android 15 Gaming VM",
        osLabel = "Android 15 (Gaming)",
        specLine = "Cloud VM • 12 GB RAM • 256 GB",
        accentHex = 0xFF4ADE80,
        showDynamicIsland = false
    )
}

internal data class RealCloudPhoneVm(
    val id: String,
    val name: String,
    val subtitle: String,
    val webUrl: String,
    val packageName: String? = null
)

internal object RealCloudPhoneVmCatalog {
    val providers = listOf(
        RealCloudPhoneVm(
            "virtual_master",
            "Virtual Master (Play Store App)",
            "Real on-device Android VM • Multiple Android OS instances",
            "https://virtualmaster.app/",
            packageName = "com.clone.android.dual.space"
        ),
        RealCloudPhoneVm("vmos", "VMOS Cloud", "Real remote Android cloud phone VM", "https://www.vmoscloud.com/"),
        RealCloudPhoneVm("redfinger", "Redfinger", "24/7 cloud Android gaming phone", "https://www.cloudemulator.net/"),
        RealCloudPhoneVm("ldcloud", "LDCloud", "Virtual Android phone for gaming", "https://www.ldcloud.net/"),
        RealCloudPhoneVm("ugphone", "UgPhone", "Remote cloud phone with multi-OS", "https://www.ugphone.com/")
    )
}

internal enum class IosSettingsPage(val title: String) {
    ROOT("Settings"),
    GENERAL("General"),
    ABOUT("About"),
    SOFTWARE_UPDATE("Software Update"),
    STORAGE("iPhone Storage"),
    AIRDROP("AirDrop"),
    DATE_TIME("Date & Time"),
    LANGUAGE_REGION("Language & Region"),
    DISPLAY("Display & Brightness"),
    WALLPAPER("Wallpaper"),
    SOUNDS("Sounds & Haptics"),
    FOCUS("Focus"),
    NOTIFICATIONS("Notifications"),
    SCREEN_TIME("Screen Time"),
    WIFI("Wi-Fi"),
    BLUETOOTH("Bluetooth"),
    CELLULAR("Cellular"),
    HOTSPOT("Personal Hotspot"),
    BATTERY("Battery"),
    CAMERA("Camera"),
    PRIVACY("Privacy & Security"),
    CLOUD_GAMES("Cloud Gaming"),
    CONTROL_CENTER("Control Center"),
    ACCESSIBILITY("Accessibility")
}

internal data class IosDemoPrefs(
    val deviceName: String = "iPhone 18 Pro",
    val isDark: Boolean = true,
    val wallpaper: IPhoneWallpaper = IPhoneWallpaper.DESERT_TITANIUM,
    val airplaneMode: Boolean = false,
    val wifiEnabled: Boolean = true,
    val selectedWifi: String = "PlayVerse-5G-Ultra",
    val bluetoothEnabled: Boolean = true,
    val cellularEnabled: Boolean = true,
    val cellularMode: String = "5G Auto",
    val hotspotEnabled: Boolean = false,
    val hotspotName: String = "iPhone 18 Pro Hotspot",
    val notificationsEnabled: Boolean = true,
    val notificationPreview: String = "Always",
    val focusEnabled: Boolean = false,
    val focusMode: String = "Do Not Disturb",
    val silentMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val ringtoneName: String = "Reflection",
    val lowPowerMode: Boolean = false,
    val showBatteryPct: Boolean = true,
    val trueToneEnabled: Boolean = true,
    val nightShiftEnabled: Boolean = false,
    val alwaysOnDisplay: Boolean = true,
    val autoLockOption: String = "2 Minutes",
    val use24HourClock: Boolean = false,
    val region: String = "Nepal",
    val language: String = "English",
    val dynamicIslandEnabled: Boolean = true,
    val airDropMode: String = "Contacts Only",
    val iconScale: Float = 1.0f,
    val boldText: Boolean = false,
    val cameraFormat: String = "4K at 60 fps",
    val cameraGrid: Boolean = true,
    val locationServices: Boolean = true,
    val faceIdUnlock: Boolean = true,
    val autoUpdates: Boolean = true,
    val screenTimeEnabled: Boolean = true,
    val demoCacheGb: Float = 18.6f,
    val orientationLocked: Boolean = false,
    val showCcInStatusBar: Boolean = true,
    val swipeDownCcEnabled: Boolean = true,
    val showFlashlightInCc: Boolean = true,
    val showMediaInCc: Boolean = true,
    val assistiveTouchEnabled: Boolean = true,
    val activeProfile: CloudPhoneProfile = CloudPhoneProfile.IPHONE_16_PRO_MAX
)

internal fun loadIosDemoPrefs(sp: SharedPreferences): IosDemoPrefs {
    val wpName = sp.getString("wallpaper", IPhoneWallpaper.DESERT_TITANIUM.name)
    val wp = runCatching { IPhoneWallpaper.valueOf(wpName ?: "") }.getOrDefault(IPhoneWallpaper.DESERT_TITANIUM)
    val profName = sp.getString("activeProfile", CloudPhoneProfile.IPHONE_18_PRO.name)
    val prof = runCatching { CloudPhoneProfile.valueOf(profName ?: "") }.getOrDefault(CloudPhoneProfile.IPHONE_18_PRO)
    return IosDemoPrefs(
        deviceName = sp.getString("deviceName", "iPhone 18 Pro") ?: "iPhone 18 Pro",
        isDark = sp.getBoolean("isDark", true),
        wallpaper = wp,
        airplaneMode = sp.getBoolean("airplaneMode", false),
        wifiEnabled = sp.getBoolean("wifiEnabled", true),
        selectedWifi = sp.getString("selectedWifi", "PlayVerse-5G-Ultra") ?: "PlayVerse-5G-Ultra",
        bluetoothEnabled = sp.getBoolean("bluetoothEnabled", true),
        cellularEnabled = sp.getBoolean("cellularEnabled", true),
        cellularMode = sp.getString("cellularMode", "5G Auto") ?: "5G Auto",
        hotspotEnabled = sp.getBoolean("hotspotEnabled", false),
        hotspotName = sp.getString("hotspotName", "iPhone 18 Pro Hotspot") ?: "iPhone 18 Pro Hotspot",
        notificationsEnabled = sp.getBoolean("notificationsEnabled", true),
        notificationPreview = sp.getString("notificationPreview", "Always") ?: "Always",
        focusEnabled = sp.getBoolean("focusEnabled", false),
        focusMode = sp.getString("focusMode", "Do Not Disturb") ?: "Do Not Disturb",
        silentMode = sp.getBoolean("silentMode", false),
        hapticsEnabled = sp.getBoolean("hapticsEnabled", true),
        ringtoneName = sp.getString("ringtoneName", "Reflection") ?: "Reflection",
        lowPowerMode = sp.getBoolean("lowPowerMode", false),
        showBatteryPct = sp.getBoolean("showBatteryPct", true),
        trueToneEnabled = sp.getBoolean("trueToneEnabled", true),
        nightShiftEnabled = sp.getBoolean("nightShiftEnabled", false),
        alwaysOnDisplay = sp.getBoolean("alwaysOnDisplay", true),
        autoLockOption = sp.getString("autoLockOption", "2 Minutes") ?: "2 Minutes",
        use24HourClock = sp.getBoolean("use24h", false),
        region = sp.getString("region", "Nepal") ?: "Nepal",
        language = sp.getString("language", "English") ?: "English",
        dynamicIslandEnabled = sp.getBoolean("island", true),
        airDropMode = sp.getString("airDropMode", "Contacts Only") ?: "Contacts Only",
        iconScale = sp.getFloat("iconScale", 1.0f).coerceIn(0.84f, 1.16f),
        boldText = sp.getBoolean("boldText", false),
        cameraFormat = sp.getString("cameraFormat", "4K at 60 fps") ?: "4K at 60 fps",
        cameraGrid = sp.getBoolean("cameraGrid", true),
        locationServices = sp.getBoolean("locationServices", true),
        faceIdUnlock = sp.getBoolean("faceIdUnlock", true),
        autoUpdates = sp.getBoolean("autoUpdates", true),
        screenTimeEnabled = sp.getBoolean("screenTimeEnabled", true),
        demoCacheGb = sp.getFloat("demoCacheGb", 18.6f).coerceIn(0f, 30f),
        orientationLocked = sp.getBoolean("orientationLocked", false),
        showCcInStatusBar = sp.getBoolean("showCcInStatusBar", true),
        swipeDownCcEnabled = sp.getBoolean("swipeDownCcEnabled", true),
        showFlashlightInCc = sp.getBoolean("showFlashlightInCc", true),
        showMediaInCc = sp.getBoolean("showMediaInCc", true),
        assistiveTouchEnabled = sp.getBoolean("assistiveTouchEnabled", true),
        activeProfile = prof
    )
}

internal fun saveIosDemoPrefs(sp: SharedPreferences, next: IosDemoPrefs) {
    sp.edit()
        .putString("deviceName", next.deviceName)
        .putBoolean("isDark", next.isDark)
        .putString("wallpaper", next.wallpaper.name)
        .putBoolean("airplaneMode", next.airplaneMode)
        .putBoolean("wifiEnabled", next.wifiEnabled)
        .putString("selectedWifi", next.selectedWifi)
        .putBoolean("bluetoothEnabled", next.bluetoothEnabled)
        .putBoolean("cellularEnabled", next.cellularEnabled)
        .putString("cellularMode", next.cellularMode)
        .putBoolean("hotspotEnabled", next.hotspotEnabled)
        .putString("hotspotName", next.hotspotName)
        .putBoolean("notificationsEnabled", next.notificationsEnabled)
        .putString("notificationPreview", next.notificationPreview)
        .putBoolean("focusEnabled", next.focusEnabled)
        .putString("focusMode", next.focusMode)
        .putBoolean("silentMode", next.silentMode)
        .putBoolean("hapticsEnabled", next.hapticsEnabled)
        .putString("ringtoneName", next.ringtoneName)
        .putBoolean("lowPowerMode", next.lowPowerMode)
        .putBoolean("showBatteryPct", next.showBatteryPct)
        .putBoolean("trueToneEnabled", next.trueToneEnabled)
        .putBoolean("nightShiftEnabled", next.nightShiftEnabled)
        .putBoolean("alwaysOnDisplay", next.alwaysOnDisplay)
        .putString("autoLockOption", next.autoLockOption)
        .putBoolean("use24h", next.use24HourClock)
        .putString("region", next.region)
        .putString("language", next.language)
        .putBoolean("island", next.dynamicIslandEnabled)
        .putString("airDropMode", next.airDropMode)
        .putFloat("iconScale", next.iconScale)
        .putBoolean("boldText", next.boldText)
        .putString("cameraFormat", next.cameraFormat)
        .putBoolean("cameraGrid", next.cameraGrid)
        .putBoolean("locationServices", next.locationServices)
        .putBoolean("faceIdUnlock", next.faceIdUnlock)
        .putBoolean("autoUpdates", next.autoUpdates)
        .putBoolean("screenTimeEnabled", next.screenTimeEnabled)
        .putFloat("demoCacheGb", next.demoCacheGb)
        .putBoolean("orientationLocked", next.orientationLocked)
        .putBoolean("showCcInStatusBar", next.showCcInStatusBar)
        .putBoolean("swipeDownCcEnabled", next.swipeDownCcEnabled)
        .putBoolean("showFlashlightInCc", next.showFlashlightInCc)
        .putBoolean("showMediaInCc", next.showMediaInCc)
        .putBoolean("assistiveTouchEnabled", next.assistiveTouchEnabled)
        .putString("activeProfile", next.activeProfile.name)
        .apply()
}
