package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Display
import java.io.File

internal data class DeviceHardwareStats(
    val deviceName: String,
    val androidVersion: String,
    val kernelVersion: String,
    val cpuCores: Int,
    val cpuAbi: String,
    val socHardware: String,
    val cpuFreqMhz: String?,
    val ramUsedGb: Double,
    val ramTotalGb: Double,
    val ramRatio: Float,
    val storageUsedGb: Double,
    val storageTotalGb: Double,
    val storageRatio: Float,
    val batteryPct: Int,
    val displaySummary: String
) {
    val cpuSummary: String
        get() = buildString {
            append("$socHardware • $cpuCores cores ($cpuAbi)")
            if (!cpuFreqMhz.isNullOrBlank()) append(" • $cpuFreqMhz")
        }

    val ramSummary: String
        get() = "%.1f GB used / %.1f GB (%.0f%%)".format(ramUsedGb, ramTotalGb, ramRatio * 100f)

    val storageSummary: String
        get() = "%.1f GB used / %.1f GB (%.0f%%)".format(storageUsedGb, storageTotalGb, storageRatio * 100f)
}

internal fun collectDeviceHardwareStats(context: Context): DeviceHardwareStats {
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "arm64" }
    val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL != Build.UNKNOWN) {
        Build.SOC_MODEL
    } else {
        Build.HARDWARE.ifBlank { Build.BOARD }
    }
    val freqMhz = runCatching {
        val raw = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq").readText().trim().toLongOrNull()
        raw?.let { "${it / 1000} MHz" }
    }.getOrNull()

    val (ramUsed, ramTotal, ramRatio) = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val total = (mi.totalMem / 1_073_741_824.0).coerceAtLeast(0.1)
        val used = ((mi.totalMem - mi.availMem) / 1_073_741_824.0).coerceIn(0.0, total)
        Triple(used, total, (used / total).toFloat().coerceIn(0f, 1f))
    }.getOrDefault(Triple(0.0, 1.0, 0f))

    val (stUsed, stTotal, stRatio) = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = (stat.totalBytes / 1_073_741_824.0).coerceAtLeast(1.0)
        val used = ((stat.totalBytes - stat.availableBytes) / 1_073_741_824.0).coerceIn(0.0, total)
        Triple(used, total, (used / total).toFloat().coerceIn(0f, 1f))
    }.getOrDefault(Triple(0.0, 1.0, 0f))

    val batteryPct = runCatching {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }.getOrDefault(100)

    val dm = context.getSystemService(DisplayManager::class.java)
    val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
    val mode = display?.mode
    val displayStr = if (mode != null) {
        "${mode.physicalWidth}×${mode.physicalHeight} @ ${mode.refreshRate.toInt()}Hz"
    } else {
        val m = context.resources.displayMetrics
        "${m.widthPixels}×${m.heightPixels}"
    }

    return DeviceHardwareStats(
        deviceName = "${Build.MANUFACTURER} ${Build.MODEL}",
        androidVersion = "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
        kernelVersion = System.getProperty("os.version").orEmpty().ifBlank { "Linux" },
        cpuCores = cores,
        cpuAbi = abi,
        socHardware = soc,
        cpuFreqMhz = freqMhz,
        ramUsedGb = ramUsed,
        ramTotalGb = ramTotal,
        ramRatio = ramRatio,
        storageUsedGb = stUsed,
        storageTotalGb = stTotal,
        storageRatio = stRatio,
        batteryPct = batteryPct,
        displaySummary = displayStr
    )
}
