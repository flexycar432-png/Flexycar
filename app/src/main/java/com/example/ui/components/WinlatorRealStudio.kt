package com.example.ui.components

import android.content.Context
import android.net.Uri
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WinlatorRealStudioContent(
    isDarkMode: Boolean,
    accentColor: Color,
    onOpenExternalUrl: (String) -> Unit,
    onOpenRemotePc: () -> Unit,
    onCopyConfig: (String, String) -> Unit,
    onLaunchGtaVCloud: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val sp = remember(context) { context.getSharedPreferences("playverse_winlator_real_v1", Context.MODE_PRIVATE) }

    var scanTick by remember { mutableIntStateOf(0) }
    val installedWinlators = remember(context, scanTick) { detectInstalledWinlator(context) }
    var selectedPackage by remember(installedWinlators) {
        mutableStateOf(
            installedWinlators.firstOrNull { it.packageName == sp.getString("selected_pkg", "") }?.packageName
                ?: installedWinlators.firstOrNull()?.packageName
                ?: ""
        )
    }

    val readiness = remember(context, scanTick) { readDeviceReadiness(context) }

    var containerName by remember { mutableStateOf(sp.getString("container_name", "GTA V • Box64") ?: "GTA V • Box64") }
    var screenSize by remember { mutableStateOf(sp.getString("screen_size", "1280x720") ?: "1280x720") }
    var gpuDriver by remember { mutableStateOf(sp.getString("gpu_driver", "Turnip (Adreno)") ?: "Turnip (Adreno)") }
    var dxWrapper by remember { mutableStateOf(sp.getString("dx_wrapper", "DXVK 2.4") ?: "DXVK 2.4") }
    var box64Preset by remember { mutableStateOf(sp.getString("box64_preset", "Performance") ?: "Performance") }
    var vramLimit by remember { mutableStateOf(sp.getString("vram_limit", "4096 MB") ?: "4096 MB") }
    var dxvkHud by remember { mutableStateOf(sp.getBoolean("dxvk_hud", true)) }

    var exeHistory by remember { mutableStateOf(loadSavedExeHistory(sp)) }
    var activeExeId by remember { mutableStateOf(sp.getString("active_exe_id", "") ?: "") }
    val selectedExe = remember(exeHistory, activeExeId) {
        exeHistory.firstOrNull { it.id == activeExeId } ?: exeHistory.firstOrNull()
    }
    var launchArgs by remember(selectedExe?.id) {
        mutableStateOf(selectedExe?.launchArgs ?: sp.getString("launch_args", "-scOfflineOnly").orEmpty())
    }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun persistContainer() {
        sp.edit()
            .putString("selected_pkg", selectedPackage)
            .putString("container_name", containerName)
            .putString("screen_size", screenSize)
            .putString("gpu_driver", gpuDriver)
            .putString("dx_wrapper", dxWrapper)
            .putString("box64_preset", box64Preset)
            .putString("vram_limit", vramLimit)
            .putBoolean("dxvk_hud", dxvkHud)
            .putString("launch_args", launchArgs)
            .apply()
    }

    fun addPickedRecords(records: List<WinlatorExeRecord>) {
        if (records.isEmpty()) return
        val merged = (records + exeHistory)
            .distinctBy { it.id }
            .take(15)
        exeHistory = merged
        val target = records.firstOrNull { it.isGtaVBinary } ?: records.first()
        activeExeId = target.id
        sp.edit().putString("active_exe_id", target.id).apply()
        saveExeHistory(sp, merged)
        statusMessage = if (target.isGtaVBinary) {
            "Detected ${target.displayName} (${target.peArch}) — Ready for GTA V container!"
        } else {
            "Loaded ${target.displayName} (${target.peArch})"
        }
    }

    val exePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val rec = inspectExeUri(context, uri)
            addPickedRecords(listOf(rec))
        }
    }

    val folderScanner = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri: Uri? ->
        if (treeUri != null) {
            val found = scanFolderForExes(context, treeUri)
            if (found.isEmpty()) {
                statusMessage = "No .EXE files found in selected folder. Pick your GTA V / PC game folder."
            } else {
                addPickedRecords(found)
                statusMessage = "Found ${found.size} Windows .EXE file(s) in folder."
            }
        }
    }

    fun buildConfigSummary(exe: WinlatorExeRecord?): String {
        val envHud = if (dxvkHud) "DXVK_HUD=fps" else "DXVK_HUD=0"
        val exeLabel = exe?.displayName ?: "GTA5.exe"
        return "Winlator [$containerName] | $screenSize | $gpuDriver | $dxWrapper | VRAM $vramLimit | Box64 $box64Preset | $envHud | EXE: $exeLabel ${launchArgs.trim()}".trim()
    }

    fun applyGtaVPreset() {
        containerName = "GTA V • Box64"
        screenSize = if (readiness.totalRamGb >= 7.5) "1280x720" else "960x544"
        gpuDriver = "Turnip (Adreno)"
        dxWrapper = "DXVK 2.4"
        box64Preset = "Performance"
        vramLimit = if (readiness.totalRamGb >= 7.5) "4096 MB" else "2048 MB"
        dxvkHud = true
        if (launchArgs.isBlank()) launchArgs = "-scOfflineOnly"
        persistContainer()
        val summary = buildConfigSummary(selectedExe)
        onCopyConfig("GTA V Winlator Container", summary)
        statusMessage = "GTA V Winlator preset applied ($screenSize, $dxWrapper, $vramLimit VRAM)."
    }

    fun runSelectedExeInWinlator(targetExe: WinlatorExeRecord?) {
        persistContainer()
        val summary = buildConfigSummary(targetExe)
        onCopyConfig("Winlator Launch Config", summary)
        val pkg = selectedPackage.ifBlank { installedWinlators.firstOrNull()?.packageName.orEmpty() }
        if (pkg.isNotBlank()) {
            val opened = launchRealWinlator(context, pkg, targetExe)
            if (opened) {
                statusMessage = "Launched ${targetExe?.displayName ?: "Winlator"} in $pkg (config copied)."
            }
        } else {
            statusMessage = "Winlator APK not installed yet — tap 'Get Winlator APK' or play GTA V via Cloud PC."
            Toast.makeText(context, "Install Winlator APK or use Cloud PC GTA V", Toast.LENGTH_SHORT).show()
        }
    }

    val bg = if (isDarkMode) Color(0xFF0B101D) else Color(0xFFF3F6FA)
    val cardBg = if (isDarkMode) Color(0xFF141C2E) else Color.White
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
        // 1. Real Winlator Detection + Multi-Fork Selector
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            border = BorderStroke(
                1.dp,
                if (installedWinlators.isNotEmpty()) Color(0xFF22C55E).copy(alpha = 0.6f) else accentColor.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (installedWinlators.isNotEmpty()) Icons.Rounded.CheckCircle else Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = if (installedWinlators.isNotEmpty()) Color(0xFF22C55E) else accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = if (installedWinlators.isNotEmpty()) "Real Winlator Engine Active" else "Real Winlator x86/x64 Runner",
                                color = textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (installedWinlators.isNotEmpty()) {
                                    val activeApp = installedWinlators.firstOrNull { it.packageName == selectedPackage } ?: installedWinlators.first()
                                    "${activeApp.label} (${activeApp.packageName})"
                                } else {
                                    "Install Winlator APK to execute local PC .exe files, or play GTA V via Cloud PC"
                                },
                                color = textMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                    IconButton(onClick = { scanTick += 1 }, modifier = Modifier.testTag("winlator_rescan_btn")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan Winlator APKs", tint = accentColor)
                    }
                }

                if (installedWinlators.isNotEmpty()) {
                    if (installedWinlators.size > 1) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            installedWinlators.forEach { app ->
                                FilterChip(
                                    selected = selectedPackage == app.packageName,
                                    onClick = { selectedPackage = app.packageName },
                                    label = { Text(app.label, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF16A34A),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { runSelectedExeInWinlator(selectedExe) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("winlator_launch_real_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (selectedExe != null) {
                                "Run ${selectedExe.displayName} in Real Winlator"
                            } else {
                                "Launch Real ${installedWinlators.firstOrNull { it.packageName == selectedPackage }?.label ?: "Winlator"}"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onOpenExternalUrl("https://github.com/brunodev85/winlator/releases") },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier.height(48.dp).testTag("winlator_download_official_btn")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Get Winlator APK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onOpenExternalUrl("https://github.com/MrPhrygian/Winlator-Frost/releases") },
                            modifier = Modifier.height(48.dp).testTag("winlator_download_frost_btn")
                        ) {
                            Text("Winlator Frost", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenRemotePc,
                            modifier = Modifier.height(48.dp).testTag("winlator_open_rdp_btn")
                        ) {
                            Text("Cloud PC RDP", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Dedicated GTA V (GTA5.exe) Container & Cloud Bridge Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDarkMode) Color(0xFF0E1B16) else Color(0xFFECFDF5),
            border = BorderStroke(1.2.dp, Color(0xFF22C55E).copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            if (isDarkMode) listOf(Color(0xFF0E231A), Color(0xFF131D2E))
                            else listOf(Color(0xFFECFDF5), Color(0xFFF0F9FF))
                        )
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GTA V (GTA5.exe) Winlator Setup",
                            color = if (isDarkMode) Color(0xFF86EFAC) else Color(0xFF065F46),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = readiness.readinessSummary,
                            color = textMuted,
                            fontSize = 10.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (readiness.gtaVReady) Color(0xFF16A34A).copy(alpha = 0.22f) else Color(0xFFF59E0B).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (readiness.gtaVReady) "64-BIT READY" else "CLOUD BEST",
                            color = if (readiness.gtaVReady) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "1. Pick your local PC GTA V folder or GTA5.exe (PE x64) below.\n2. Apply GTA V Box64 + Turnip + DXVK 2.4 preset.\n3. Launch directly in Winlator — or play GTA V instantly on Cloud PC.",
                    color = textMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { applyGtaVPreset() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("winlator_apply_gtav_preset_btn")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("GTA V Preset", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (onLaunchGtaVCloud != null) {
                        OutlinedButton(
                            onClick = onLaunchGtaVCloud,
                            border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("winlator_play_gtav_cloud_btn")
                        ) {
                            Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GTA V Cloud PC", color = Color(0xFF38BDF8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Hardware Memory & Storage Telemetry
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("Host Device Wine / Box64 Telemetry", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "ABI: ${readiness.primaryAbi} • RAM: ${"%.1f".format(Locale.US, readiness.availRamGb)}/${"%.1f".format(Locale.US, readiness.totalRamGb)} GB free • Disk: ${"%.1f".format(Locale.US, readiness.freeStorageGb)} GB free",
                    color = textMuted,
                    fontSize = 10.sp
                )
            }
        }

        // 4. Real Windows .EXE Picker + Folder Scanner + PE Binary Verifier
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Windows .EXE & Game Folder Runner (SAF)", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Pick GTA5.exe, PlayGTAV.exe, setup.exe, or scan your PC game folder. Verifies genuine PE x86/x64 headers without storage permissions.",
                    color = textMuted,
                    fontSize = 10.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { exePicker.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("winlator_pick_exe_btn")
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pick .EXE", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { folderScanner.launch(null) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("winlator_scan_folder_btn")
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Scan Folder", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (selectedExe != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedExe.isValidPe) Color(0xFF16A34A).copy(alpha = 0.14f) else Color(0xFFF59E0B).copy(alpha = 0.14f),
                        border = BorderStroke(
                            0.8.dp,
                            if (selectedExe.isValidPe) Color(0xFF22C55E).copy(alpha = 0.5f) else Color(0xFFF59E0B).copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedExe.displayName,
                                    color = textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selectedExe.isValidPe) Color(0xFF22C55E).copy(alpha = 0.22f) else Color(0xFFF59E0B).copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (selectedExe.isValidPe) "VALID PE" else "CHECK FILE",
                                        color = if (selectedExe.isValidPe) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${selectedExe.peArch} • ${formatExeSize(selectedExe.sizeBytes)}",
                                color = textMuted,
                                fontSize = 10.sp
                            )
                            OutlinedTextField(
                                value = launchArgs,
                                onValueChange = { launchArgs = it },
                                label = { Text("Launch Arguments (e.g. -scOfflineOnly -verify)", fontSize = 10.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    focusedTextColor = textPrimary,
                                    unfocusedTextColor = textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (exeHistory.isNotEmpty()) {
                    Text("Detected / Recent .EXE Binaries", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        exeHistory.forEach { rec ->
                            val isSelected = rec.id == selectedExe?.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentColor.copy(alpha = 0.14f) else bg,
                                border = BorderStroke(0.8.dp, if (isSelected) accentColor else border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        activeExeId = rec.id
                                        sp.edit().putString("active_exe_id", rec.id).apply()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.displayName,
                                            color = textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${rec.peArch} • ${formatExeSize(rec.sizeBytes)}",
                                            color = textMuted,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(
                                            onClick = { runSelectedExeInWinlator(rec) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Run", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(
                                            onClick = {
                                                val updated = exeHistory.filterNot { it.id == rec.id }
                                                exeHistory = updated
                                                saveExeHistory(sp, updated)
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove ${rec.displayName}", tint = textMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Winlator Container Tuning (Wine / Box64 / DXVK / VRAM)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.8.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Container Settings (Wine / Box64 / DXVK)", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = containerName,
                    onValueChange = { containerName = it },
                    label = { Text("Container Name", fontSize = 10.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Screen Size", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("854x480", "960x544", "1280x720", "1920x1080").forEach { res ->
                        FilterChip(
                            selected = screenSize == res,
                            onClick = { screenSize = res },
                            label = { Text(res, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("Graphics Driver & VRAM", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Turnip (Adreno)", "Vortek (Mali/All)", "VirGL").forEach { drv ->
                        FilterChip(
                            selected = gpuDriver == drv,
                            onClick = { gpuDriver = drv },
                            label = { Text(drv, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                    listOf("2048 MB", "4096 MB", "8192 MB").forEach { vram ->
                        FilterChip(
                            selected = vramLimit == vram,
                            onClick = { vramLimit = vram },
                            label = { Text("VRAM $vram", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0EA5E9), selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("DX Wrapper & Box64 Preset", color = textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DXVK 2.4", "DXVK 1.10.3", "VKD3D", "WineD3D").forEach { dx ->
                        FilterChip(
                            selected = dxWrapper == dx,
                            onClick = { dxWrapper = dx },
                            label = { Text(dx, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor, selectedLabelColor = Color.White)
                        )
                    }
                    listOf("Performance", "Stability", "Compatibility").forEach { p ->
                        FilterChip(
                            selected = box64Preset == p,
                            onClick = { box64Preset = p },
                            label = { Text("Box64: $p", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF10B981), selectedLabelColor = Color.White)
                        )
                    }
                    FilterChip(
                        selected = dxvkHud,
                        onClick = { dxvkHud = !dxvkHud },
                        label = { Text(if (dxvkHud) "FPS HUD: ON" else "FPS HUD: OFF", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8B5CF6), selectedLabelColor = Color.White)
                    )
                }

                statusMessage?.let { msg ->
                    Text(msg, color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }

                HorizontalDivider(color = border)
                Button(
                    onClick = {
                        runSelectedExeInWinlator(selectedExe)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("winlator_save_and_launch_btn")
                ) {
                    Text(
                        if (installedWinlators.isNotEmpty()) "Save Container & Open Real Winlator" else "Save Container & Copy Specs",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
