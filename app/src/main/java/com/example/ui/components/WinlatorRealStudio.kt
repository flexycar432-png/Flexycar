package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val WinlatorKnownPackages = listOf(
    "com.winlator" to "Winlator (Official)",
    "com.winlator.cmod" to "Winlator Cmod",
    "com.winlator.frost" to "Winlator Frost",
    "com.winlator.mod" to "Winlator Mod",
    "com.winlator.glibc" to "Winlator Glibc",
    "com.winlator.aml" to "Winlator Amod"
)

private data class InstalledWinlatorApp(
    val packageName: String,
    val label: String
)

private fun detectInstalledWinlator(context: Context): List<InstalledWinlatorApp> {
    val pm = context.packageManager
    return WinlatorKnownPackages.mapNotNull { (pkg, fallbackLabel) ->
        val launchable = pm.getLaunchIntentForPackage(pkg) != null
        if (!launchable) null
        else {
            val appLabel = runCatching {
                val info = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(info).toString()
            }.getOrDefault(fallbackLabel)
            InstalledWinlatorApp(pkg, appLabel)
        }
    }
}

private fun launchWinlatorPackage(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (intent != null) {
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Could not start $packageName", Toast.LENGTH_SHORT).show() }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WinlatorRealStudioContent(
    isDarkMode: Boolean,
    accentColor: Color,
    onOpenExternalUrl: (String) -> Unit,
    onOpenRemotePc: () -> Unit,
    onCopyConfig: (String, String) -> Unit
) {
    val context = LocalContext.current
    val sp = remember(context) { context.getSharedPreferences("playverse_winlator_real_v1", Context.MODE_PRIVATE) }

    var scanTick by remember { mutableIntStateOf(0) }
    val installedWinlators = remember(context, scanTick) { detectInstalledWinlator(context) }

    var containerName by remember { mutableStateOf(sp.getString("container_name", "Windows 10 • Box64") ?: "Windows 10 • Box64") }
    var screenSize by remember { mutableStateOf(sp.getString("screen_size", "1280x720") ?: "1280x720") }
    var gpuDriver by remember { mutableStateOf(sp.getString("gpu_driver", "Turnip (Adreno)") ?: "Turnip (Adreno)") }
    var dxWrapper by remember { mutableStateOf(sp.getString("dx_wrapper", "DXVK 2.4") ?: "DXVK 2.4") }
    var box64Preset by remember { mutableStateOf(sp.getString("box64_preset", "Performance") ?: "Performance") }
    var pickedExeName by remember { mutableStateOf(sp.getString("picked_exe_name", "") ?: "") }
    var pickedExeSizeKb by remember { mutableStateOf(sp.getLong("picked_exe_kb", 0L)) }

    val exePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            var name = uri.lastPathSegment ?: "program.exe"
            var sizeKb = 0L
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) name = c.getString(nameIdx) ?: name
                        if (sizeIdx >= 0) sizeKb = (c.getLong(sizeIdx) / 1024L).coerceAtLeast(1L)
                    }
                }
            }
            pickedExeName = name
            pickedExeSizeKb = sizeKb
            sp.edit()
                .putString("picked_exe_name", name)
                .putLong("picked_exe_kb", sizeKb)
                .apply()
        }
    }

    val hostMem = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val gb = 1024.0 * 1024.0 * 1024.0
        (mi.availMem / gb) to (mi.totalMem / gb)
    }
    val freeStorageGb = remember {
        runCatching {
            val s = StatFs(Environment.getDataDirectory().path)
            s.availableBytes / (1024.0 * 1024.0 * 1024.0)
        }.getOrDefault(0.0)
    }

    val bg = if (isDarkMode) Color(0xFF0E1320) else Color(0xFFF3F6FA)
    val cardBg = if (isDarkMode) Color(0xFF171E30) else Color.White
    val border = if (isDarkMode) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D7E2)
    val textPrimary = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("winlator_real_studio_root"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Real Winlator Detection Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            border = BorderStroke(
                1.dp,
                if (installedWinlators.isNotEmpty()) Color(0xFF22C55E).copy(alpha = 0.5f) else accentColor.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (installedWinlators.isNotEmpty()) Icons.Rounded.CheckCircle else Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = if (installedWinlators.isNotEmpty()) Color(0xFF22C55E) else accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = if (installedWinlators.isNotEmpty()) "Real Winlator Detected" else "Winlator Container Studio",
                                color = textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (installedWinlators.isNotEmpty()) {
                                    "${installedWinlators.first().label} (${installedWinlators.first().packageName})"
                                } else {
                                    "Install official Winlator APK to run x86 Windows .exe directly on phone"
                                },
                                color = textMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                    IconButton(onClick = { scanTick += 1 }, modifier = Modifier.testTag("winlator_rescan_btn")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan Winlator", tint = accentColor)
                    }
                }

                if (installedWinlators.isNotEmpty()) {
                    installedWinlators.forEach { app ->
                        Button(
                            onClick = { launchWinlatorPackage(context, app.packageName) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("winlator_launch_real_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("Launch Real ${app.label}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onOpenExternalUrl("https://github.com/brunodev85/winlator/releases") },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("winlator_download_official_btn")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Get Winlator APK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenRemotePc,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Cloud PC RDP", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Honest Android Hardware Readiness Check
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("Host Device Wine / Box64 Readiness", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "ABI: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"} • RAM: ${"%.1f".format(Locale.US, hostMem.first)}/${"%.1f".format(Locale.US, hostMem.second)} GB free • Disk: ${"%.1f".format(Locale.US, freeStorageGb)} GB free",
                    color = textMuted,
                    fontSize = 10.sp
                )
            }
        }

        // Windows .EXE / Game Setup Picker
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Windows .EXE / Game Installer", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (pickedExeName.isNotBlank()) {
                    Text(
                        "Selected: $pickedExeName (${pickedExeSizeKb} KB)",
                        color = Color(0xFF4ADE80),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        "Pick any setup.exe or game executable from Downloads to prepare your Winlator container.",
                        color = textMuted,
                        fontSize = 10.sp
                    )
                }
                OutlinedButton(
                    onClick = { exePicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("winlator_pick_exe_btn")
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Browse .EXE / Installer", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Winlator Container Preset Config (Saved locally)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Container Settings (Wine / Box64)", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = containerName,
                    onValueChange = { containerName = it },
                    label = { Text("Container Name", fontSize = 10.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor, focusedTextColor = textPrimary, unfocusedTextColor = textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Screen Size", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("854x480", "1280x720", "1920x1080").forEach { res ->
                        FilterChip(
                            selected = screenSize == res,
                            onClick = { screenSize = res },
                            label = { Text(res, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("Graphics Driver", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Turnip (Adreno)", "VirGL", "Vortek").forEach { drv ->
                        FilterChip(
                            selected = gpuDriver == drv,
                            onClick = { gpuDriver = drv },
                            label = { Text(drv, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("DX Wrapper & Box64", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DXVK 2.4", "WineD3D", "VKD3D").forEach { dx ->
                        FilterChip(
                            selected = dxWrapper == dx,
                            onClick = { dxWrapper = dx },
                            label = { Text(dx, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                    listOf("Performance", "Compatibility").forEach { p ->
                        FilterChip(
                            selected = box64Preset == p,
                            onClick = { box64Preset = p },
                            label = { Text("Box64: $p", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF10B981), selectedLabelColor = Color.White)
                        )
                    }
                }

                HorizontalDivider(color = border)
                Button(
                    onClick = {
                        sp.edit()
                            .putString("container_name", containerName)
                            .putString("screen_size", screenSize)
                            .putString("gpu_driver", gpuDriver)
                            .putString("dx_wrapper", dxWrapper)
                            .putString("box64_preset", box64Preset)
                            .apply()
                        val summary = "Winlator Profile [$containerName]: $screenSize | $gpuDriver | $dxWrapper | Box64 $box64Preset | Exe: ${pickedExeName.ifBlank { "None" }}"
                        onCopyConfig("Winlator Container Profile", summary)
                        if (installedWinlators.isNotEmpty()) {
                            launchWinlatorPackage(context, installedWinlators.first().packageName)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("winlator_save_and_launch_btn")
                ) {
                    Text(
                        if (installedWinlators.isNotEmpty()) "Save Profile & Open Real Winlator" else "Save Profile & Copy Specs",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
