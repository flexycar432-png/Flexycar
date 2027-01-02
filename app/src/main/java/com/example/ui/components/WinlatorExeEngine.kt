package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal val WinlatorKnownPackages = listOf(
    "com.winlator" to "Winlator (Official)",
    "com.winlator.cmod" to "Winlator Cmod",
    "com.winlator.frost" to "Winlator Frost",
    "com.winlator.mod" to "Winlator Mod",
    "com.winlator.glibc" to "Winlator Glibc",
    "com.winlator.aml" to "Winlator Amod"
)

internal data class InstalledWinlatorApp(
    val packageName: String,
    val label: String
)

internal data class WinlatorExeRecord(
    val id: String,
    val displayName: String,
    val uriString: String,
    val sizeBytes: Long,
    val peArch: String,
    val isValidPe: Boolean,
    val isGtaVBinary: Boolean,
    val launchArgs: String = ""
)

internal data class DeviceReadinessInfo(
    val primaryAbi: String,
    val isArm64: Boolean,
    val availRamGb: Double,
    val totalRamGb: Double,
    val freeStorageGb: Double,
    val gtaVReady: Boolean,
    val readinessSummary: String
)

internal fun detectInstalledWinlator(context: Context): List<InstalledWinlatorApp> {
    val pm = context.packageManager
    return WinlatorKnownPackages.mapNotNull { (pkg, fallbackLabel) ->
        val launchable = pm.getLaunchIntentForPackage(pkg) != null
        if (!launchable) {
            null
        } else {
            val appLabel = runCatching {
                val info = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(info).toString()
            }.getOrDefault(fallbackLabel)
            InstalledWinlatorApp(pkg, appLabel)
        }
    }
}

internal fun readDeviceReadiness(context: Context): DeviceReadinessInfo {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo()
    am.getMemoryInfo(mi)
    val gb = 1024.0 * 1024.0 * 1024.0
    val availRam = mi.availMem / gb
    val totalRam = mi.totalMem / gb
    val freeStorage = runCatching {
        val s = StatFs(Environment.getDataDirectory().path)
        s.availableBytes / gb
    }.getOrDefault(0.0)
    val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
    val isArm64 = Build.SUPPORTED_ABIS.any { it.contains("arm64", ignoreCase = true) }
    val gtaReady = isArm64 && totalRam >= 6.0
    val summary = when {
        !isArm64 -> "32-bit ABI detected — use Cloud PC for GTA V"
        totalRam >= 7.5 -> "64-bit ARM64 • ${"%.1f".format(Locale.US, totalRam)} GB RAM • Ready for GTA V (720p Box64)"
        totalRam >= 5.5 -> "64-bit ARM64 • ${"%.1f".format(Locale.US, totalRam)} GB RAM • Use 960x544 + Low preset"
        else -> "${"%.1f".format(Locale.US, totalRam)} GB RAM • Recommended: Play GTA V on Cloud PC"
    }
    return DeviceReadinessInfo(
        primaryAbi = primaryAbi,
        isArm64 = isArm64,
        availRamGb = availRam,
        totalRamGb = totalRam,
        freeStorageGb = freeStorage,
        gtaVReady = gtaReady,
        readinessSummary = summary
    )
}

internal fun formatExeSize(bytes: Long): String {
    if (bytes <= 0L) return "Unknown size"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }
}

internal fun inspectExeUri(
    context: Context,
    uri: Uri,
    knownName: String? = null,
    knownSize: Long = -1L
): WinlatorExeRecord {
    runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    var name = knownName ?: (uri.lastPathSegment?.substringAfterLast('/') ?: "program.exe")
    var sizeBytes = knownSize
    if (knownName == null || knownSize < 0L) {
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (knownName == null && nameIdx >= 0) {
                        name = c.getString(nameIdx) ?: name
                    }
                    if (knownSize < 0L && sizeIdx >= 0 && !c.isNull(sizeIdx)) {
                        sizeBytes = c.getLong(sizeIdx)
                    }
                }
            }
        }
    }

    val (validPe, peArch) = inspectPeHeader(context, uri)
    val lower = name.lowercase(Locale.US)
    val isGtaV = lower == "gta5.exe" || lower == "playgtav.exe" || lower == "gtavlauncher.exe" || lower.contains("gtav")
    val defaultArgs = if (isGtaV) "-scOfflineOnly" else ""

    return WinlatorExeRecord(
        id = uri.toString(),
        displayName = name,
        uriString = uri.toString(),
        sizeBytes = sizeBytes.coerceAtLeast(0L),
        peArch = peArch,
        isValidPe = validPe,
        isGtaVBinary = isGtaV,
        launchArgs = defaultArgs
    )
}

private fun inspectPeHeader(context: Context, uri: Uri): Pair<Boolean, String> {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val buf = ByteArray(4096)
            var totalRead = 0
            while (totalRead < buf.size) {
                val r = stream.read(buf, totalRead, buf.size - totalRead)
                if (r <= 0) break
                totalRead += r
            }
            if (totalRead < 64) {
                return@use false to "Too small for Windows .EXE"
            }
            // DOS header 'M' 'Z'
            if (buf[0].toInt() != 0x4D || buf[1].toInt() != 0x5A) {
                return@use false to "Not a DOS/PE binary (missing MZ)"
            }
            val peOffset = ((buf[0x3C].toInt() and 0xFF)) or
                ((buf[0x3D].toInt() and 0xFF) shl 8) or
                ((buf[0x3E].toInt() and 0xFF) shl 16) or
                ((buf[0x3F].toInt() and 0xFF) shl 24)
            if (peOffset < 0 || peOffset + 6 >= totalRead) {
                return@use true to "MZ Executable (PE header beyond 4 KB)"
            }
            if (buf[peOffset].toInt() != 0x50 || buf[peOffset + 1].toInt() != 0x45 ||
                buf[peOffset + 2].toInt() != 0x00 || buf[peOffset + 3].toInt() != 0x00
            ) {
                return@use false to "DOS binary (no PE\\0\\0 header)"
            }
            val machine = (buf[peOffset + 4].toInt() and 0xFF) or
                ((buf[peOffset + 5].toInt() and 0xFF) shl 8)
            val arch = when (machine) {
                0x8664 -> "PE x64 (64-bit • Box64)"
                0x014C -> "PE x86 (32-bit • Box86)"
                0xAA64 -> "PE ARM64 (Windows ARM)"
                else -> "PE Binary (0x${machine.toString(16)})"
            }
            true to arch
        } ?: (false to "Unreadable URI")
    }.getOrDefault(false to "Could not inspect binary")
}

internal fun scanFolderForExes(context: Context, treeUri: Uri): List<WinlatorExeRecord> {
    runCatching {
        context.contentResolver.takePersistableUriPermission(
            treeUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
    val results = mutableListOf<WinlatorExeRecord>()
    val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return results
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
    val projection = arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        DocumentsContract.Document.COLUMN_SIZE,
        DocumentsContract.Document.COLUMN_MIME_TYPE
    )
    runCatching {
        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            while (cursor.moveToNext() && results.size < 25) {
                val childId = if (idCol >= 0) cursor.getString(idCol) else continue
                val childName = if (nameCol >= 0) cursor.getString(nameCol) ?: "" else ""
                val childSize = if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol) else -1L
                if (childName.endsWith(".exe", ignoreCase = true) ||
                    childName.endsWith(".msi", ignoreCase = true) ||
                    childName.endsWith(".bat", ignoreCase = true)
                ) {
                    val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                    results += inspectExeUri(context, fileUri, knownName = childName, knownSize = childSize)
                }
            }
        }
    }
    return results.sortedWith(
        compareByDescending<WinlatorExeRecord> { it.isGtaVBinary }
            .thenBy { it.displayName.lowercase(Locale.US) }
    )
}

internal fun loadSavedExeHistory(sp: SharedPreferences): List<WinlatorExeRecord> {
    val raw = sp.getString("exe_history_json", null).orEmpty()
    if (raw.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    WinlatorExeRecord(
                        id = obj.optString("id"),
                        displayName = obj.optString("displayName"),
                        uriString = obj.optString("uriString"),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        peArch = obj.optString("peArch", "PE Binary"),
                        isValidPe = obj.optBoolean("isValidPe", true),
                        isGtaVBinary = obj.optBoolean("isGtaVBinary", false),
                        launchArgs = obj.optString("launchArgs", "")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

internal fun saveExeHistory(sp: SharedPreferences, items: List<WinlatorExeRecord>) {
    val arr = JSONArray()
    items.take(15).forEach { rec ->
        arr.put(
            JSONObject().apply {
                put("id", rec.id)
                put("displayName", rec.displayName)
                put("uriString", rec.uriString)
                put("sizeBytes", rec.sizeBytes)
                put("peArch", rec.peArch)
                put("isValidPe", rec.isValidPe)
                put("isGtaVBinary", rec.isGtaVBinary)
                put("launchArgs", rec.launchArgs)
            }
        )
    }
    sp.edit().putString("exe_history_json", arr.toString()).apply()
}

internal fun launchRealWinlator(
    context: Context,
    packageName: String,
    selectedExe: WinlatorExeRecord?
): Boolean {
    val pm = context.packageManager
    // First attempt handing off the selected .EXE URI directly if the installed Winlator fork supports ACTION_VIEW
    if (selectedExe != null && selectedExe.uriString.isNotBlank()) {
        val uri = runCatching { Uri.parse(selectedExe.uriString) }.getOrNull()
        if (uri != null) {
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/x-msdownload")
                setPackage(packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (viewIntent.resolveActivity(pm) != null) {
                val launched = runCatching { context.startActivity(viewIntent) }.isSuccess
                if (launched) return true
            }
        }
    }

    val launchIntent = pm.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (launchIntent != null) {
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrElse {
            Toast.makeText(context, "Could not start $packageName", Toast.LENGTH_SHORT).show()
            false
        }
    }
    return false
}
