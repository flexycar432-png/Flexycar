package com.example.ui.screens

import android.content.SharedPreferences

internal enum class CustomRomFamily {
    IPHONE,
    SAMSUNG
}

internal enum class SamsungDeviceModel(
    val shortLabel: String,
    val displayName: String,
    val oneUiVersion: String,
    val androidVersion: String,
    val chipset: String,
    val ramLabel: String,
    val storageLabel: String,
    val displaySpec: String,
    val modelNumber: String,
    val accentHex: Long
) {
    GALAXY_S26_ULTRA(
        shortLabel = "S26 Ultra",
        displayName = "Samsung Galaxy S26 Ultra",
        oneUiVersion = "One UI 8.0",
        androidVersion = "Android 16",
        chipset = "Snapdragon 8 Elite Gen 2",
        ramLabel = "16 GB LPDDR5X",
        storageLabel = "1 TB UFS 4.1",
        displaySpec = "6.9\" QHD+ Dynamic AMOLED 2X • 120Hz",
        modelNumber = "SM-S948B/DS",
        accentHex = 0xFF8B5CF6
    ),
    GALAXY_S23_ULTRA(
        shortLabel = "S23 Ultra",
        displayName = "Samsung Galaxy S23 Ultra",
        oneUiVersion = "One UI 6.1",
        androidVersion = "Android 14",
        chipset = "Snapdragon 8 Gen 2 for Galaxy",
        ramLabel = "12 GB LPDDR5X",
        storageLabel = "512 GB UFS 4.0",
        displaySpec = "6.8\" QHD+ Dynamic AMOLED 2X • 120Hz",
        modelNumber = "SM-S918B/DS",
        accentHex = 0xFF38BDF8
    )
}

internal enum class SamsungWallpaper(val label: String) {
    TITANIUM_VIOLET("Titanium Violet"),
    GALAXY_AURORA("Galaxy Aurora"),
    OBSIDIAN_BLACK("Titanium Black"),
    PHANTOM_EMERALD("Phantom Green")
}

internal data class SamsungRomPrefs(
    val model: SamsungDeviceModel = SamsungDeviceModel.GALAXY_S26_ULTRA,
    val isDark: Boolean = true,
    val wallpaper: SamsungWallpaper = SamsungWallpaper.TITANIUM_VIOLET,
    val wifiEnabled: Boolean = true,
    val selectedWifi: String = "Galaxy-WiFi-7-5G",
    val bluetoothEnabled: Boolean = true,
    val soundMode: String = "Sound", // Sound, Vibrate, Mute
    val autoRotate: Boolean = false,
    val airplaneMode: Boolean = false,
    val eyeComfortShield: Boolean = false,
    val powerSaving: Boolean = false,
    val gameBoosterOn: Boolean = true,
    val locationEnabled: Boolean = true,
    val hotspotEnabled: Boolean = false,
    val assistiveMenuEnabled: Boolean = true,
    val edgePanelEnabled: Boolean = true,
    val motionSmoothness120Hz: Boolean = true,
    val showBatteryPct: Boolean = true,
    val use24HourClock: Boolean = false,
    val ramOptimizedBonusGb: Float = 0f
)

private const val PREF_SAMSUNG_ROM = "samsung_galaxy_custom_rom_v1"

internal fun loadSamsungRomPrefs(sp: SharedPreferences): SamsungRomPrefs {
    val modelName = sp.getString("model", SamsungDeviceModel.GALAXY_S26_ULTRA.name)
    val model = runCatching { SamsungDeviceModel.valueOf(modelName ?: "") }
        .getOrDefault(SamsungDeviceModel.GALAXY_S26_ULTRA)
    val wpName = sp.getString("wallpaper", SamsungWallpaper.TITANIUM_VIOLET.name)
    val wp = runCatching { SamsungWallpaper.valueOf(wpName ?: "") }
        .getOrDefault(SamsungWallpaper.TITANIUM_VIOLET)
    return SamsungRomPrefs(
        model = model,
        isDark = sp.getBoolean("isDark", true),
        wallpaper = wp,
        wifiEnabled = sp.getBoolean("wifiEnabled", true),
        selectedWifi = sp.getString("selectedWifi", "Galaxy-WiFi-7-5G") ?: "Galaxy-WiFi-7-5G",
        bluetoothEnabled = sp.getBoolean("bluetoothEnabled", true),
        soundMode = sp.getString("soundMode", "Sound") ?: "Sound",
        autoRotate = sp.getBoolean("autoRotate", false),
        airplaneMode = sp.getBoolean("airplaneMode", false),
        eyeComfortShield = sp.getBoolean("eyeComfortShield", false),
        powerSaving = sp.getBoolean("powerSaving", false),
        gameBoosterOn = sp.getBoolean("gameBoosterOn", true),
        locationEnabled = sp.getBoolean("locationEnabled", true),
        hotspotEnabled = sp.getBoolean("hotspotEnabled", false),
        assistiveMenuEnabled = sp.getBoolean("assistiveMenuEnabled", true),
        edgePanelEnabled = sp.getBoolean("edgePanelEnabled", true),
        motionSmoothness120Hz = sp.getBoolean("motionSmoothness120Hz", true),
        showBatteryPct = sp.getBoolean("showBatteryPct", true),
        use24HourClock = sp.getBoolean("use24HourClock", false),
        ramOptimizedBonusGb = sp.getFloat("ramOptimizedBonusGb", 0f)
    )
}

internal fun saveSamsungRomPrefs(sp: SharedPreferences, next: SamsungRomPrefs) {
    sp.edit()
        .putString("model", next.model.name)
        .putBoolean("isDark", next.isDark)
        .putString("wallpaper", next.wallpaper.name)
        .putBoolean("wifiEnabled", next.wifiEnabled)
        .putString("selectedWifi", next.selectedWifi)
        .putBoolean("bluetoothEnabled", next.bluetoothEnabled)
        .putString("soundMode", next.soundMode)
        .putBoolean("autoRotate", next.autoRotate)
        .putBoolean("airplaneMode", next.airplaneMode)
        .putBoolean("eyeComfortShield", next.eyeComfortShield)
        .putBoolean("powerSaving", next.powerSaving)
        .putBoolean("gameBoosterOn", next.gameBoosterOn)
        .putBoolean("locationEnabled", next.locationEnabled)
        .putBoolean("hotspotEnabled", next.hotspotEnabled)
        .putBoolean("assistiveMenuEnabled", next.assistiveMenuEnabled)
        .putBoolean("edgePanelEnabled", next.edgePanelEnabled)
        .putBoolean("motionSmoothness120Hz", next.motionSmoothness120Hz)
        .putBoolean("showBatteryPct", next.showBatteryPct)
        .putBoolean("use24HourClock", next.use24HourClock)
        .putFloat("ramOptimizedBonusGb", next.ramOptimizedBonusGb)
        .apply()
}

internal fun samsungRomPrefs(context: android.content.Context): SharedPreferences =
    context.getSharedPreferences(PREF_SAMSUNG_ROM, android.content.Context.MODE_PRIVATE)
