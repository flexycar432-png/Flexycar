package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcDisplaySettings
import com.example.data.cloudpc.CloudPcInputDeviceStatus
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.WindowsVersion
import com.example.data.model.NetworkTestMetrics
import com.example.ui.RealCloudPcUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemoteDesktopWindowContent(
    config: RealCloudPcBackendConfig,
    uiState: RealCloudPcUiState,
    busyInstanceId: String?,
    onSelectWindowsVersion: (WindowsVersion) -> Unit,
    onOpenConfigDialog: () -> Unit,
    onOpenCreateDialog: () -> Unit,
    onRefresh: () -> Unit,
    onPowerAction: (RealCloudPcInstance, CloudPcPowerAction) -> Unit,
    onConnectInstance: (RealCloudPcInstance) -> Unit,
    onOpenSteamOnInstance: (RealCloudPcInstance) -> Unit,
    onOpenNvidiaPcHost: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onOpenExternalPortal: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // OS Selector + Actions
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF131630),
            border = BorderStroke(0.9.dp, RealCloudBlue.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Remote Windows Target", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = when (uiState) {
                            is RealCloudPcUiState.Ready -> "BACKEND READY"
                            is RealCloudPcUiState.Loading -> "CHECKING..."
                            is RealCloudPcUiState.Error -> "BACKEND ERROR"
                            RealCloudPcUiState.NotConfigured -> "SETUP REQUIRED"
                        },
                        color = when (uiState) {
                            is RealCloudPcUiState.Ready -> Color(0xFF4ADE80)
                            is RealCloudPcUiState.Loading -> Color(0xFF38BDF8)
                            is RealCloudPcUiState.Error -> Color(0xFFFCA5A5)
                            RealCloudPcUiState.NotConfigured -> Color(0xFFFCD34D)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowsVersion.entries.forEach { ver ->
                        FilterChip(
                            selected = config.preferredWindows == ver,
                            onClick = { onSelectWindowsVersion(ver) },
                            label = { Text(ver.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RealCloudBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("select_os_${ver.id}")
                        )
                    }
                    Button(
                        onClick = onOpenCreateDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = RealCloudPurple, contentColor = Color.White),
                        modifier = Modifier.height(48.dp).testTag("real_cloud_pc_primary_action_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Cloud PC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenNvidiaPcHost, modifier = Modifier.height(48.dp).testTag("real_cloud_pc_own_pc_btn")) {
                        Text("Use Own PC", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Honest State Area
        when (uiState) {
            RealCloudPcUiState.NotConfigured -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF13152A),
                    border = BorderStroke(1.1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(22.dp))
                            Text("Remote Windows Infrastructure Not Configured", color = Color(0xFFFDE68A), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(
                            "This workspace never pretends a Windows PC is connected. To execute real software (Chrome, VS Code, Office, Photoshop, Video Editing, Steam, GTA V, Forza Horizon, Minecraft), connect a genuine Windows 10/11 machine:",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        SetupCheckItem("Deploy backend/real-cloud-pc-server on an HTTPS server with BACKEND_API_TOKEN")
                        SetupCheckItem("Connect either your own licensed Windows 10/11 PC (Tailscale/LAN) or AWS EC2 GPU Windows AMI")
                        SetupCheckItem("Attach persistent SSD storage for installed apps, games, and user files")
                        SetupCheckItem("Install a real remote streaming client: Microsoft RDP, Moonlight/Sunshine, NICE DCV, Parsec, or Steam Link")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onOpenConfigDialog,
                                colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("open_backend_config_btn")
                            ) { Text("Enter Backend URL & Token", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = onOpenNvidiaPcHost,
                                modifier = Modifier.height(48.dp)
                            ) { Text("Own PC Guide", color = Color(0xFFC4B5FD), fontSize = 11.sp) }
                        }
                    }
                }
            }

            RealCloudPcUiState.Loading -> {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = RealCloudBlue, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                    Text("Contacting real Cloud PC backend...", color = Color.White, fontSize = 12.sp)
                }
            }

            is RealCloudPcUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF211018),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5))
                            Text("Backend Connection Error", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(uiState.message, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onRefresh, modifier = Modifier.height(48.dp)) { Text("Retry", color = Color.White) }
                            OutlinedButton(onClick = onOpenConfigDialog, modifier = Modifier.height(48.dp)) { Text("Edit Config", color = Color(0xFF93C5FD)) }
                        }
                    }
                }
                uiState.cachedInstances.forEach { pc ->
                    CloudPcInstanceCard(
                        instance = pc,
                        isBusy = busyInstanceId == pc.id,
                        onConnect = { onConnectInstance(pc) },
                        onPowerAction = { action -> onPowerAction(pc, action) },
                        onOpenSteam = { onOpenSteamOnInstance(pc) }
                    )
                }
            }

            is RealCloudPcUiState.Ready -> {
                if (uiState.instances.isEmpty()) {
                    Text(
                        "Backend is connected, but no Windows PCs are registered yet. Tap 'New PC Session' or add hosts in backend hosts.json.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                } else {
                    uiState.instances.forEach { pc ->
                        CloudPcInstanceCard(
                            instance = pc,
                            isBusy = busyInstanceId == pc.id,
                            onConnect = { onConnectInstance(pc) },
                            onPowerAction = { action -> onPowerAction(pc, action) },
                            onOpenSteam = { onOpenSteamOnInstance(pc) }
                        )
                    }
                }
            }
        }

        // Direct Protocol Portals
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProtocolChip("Moonlight") { onLaunchMoonlight() }
            ProtocolChip("Steam Link") { onLaunchSteamLink() }
            ProtocolChip("Parsec") { onOpenExternalPortal("https://parsec.app") }
            ProtocolChip("Shadow PC") { onOpenExternalPortal("https://shadow.tech") }
            ProtocolChip("airgpu") { onOpenExternalPortal("https://airgpu.com") }
            ProtocolChip("NICE DCV") { onOpenExternalPortal("https://aws.amazon.com/hpc/dcv/") }
        }
    }
}

@Composable
fun PerformanceWindowContent(
    uiState: RealCloudPcUiState,
    primaryInstance: RealCloudPcInstance?,
    backendLatencyMs: Int?,
    speedMetrics: NetworkTestMetrics?,
    speedStatus: String?,
    isProbing: Boolean,
    displaySettings: CloudPcDisplaySettings,
    onRunDiagnostics: () -> Unit
) {
    val hw = primaryInstance?.hardware
    val connectionText = when {
        uiState is RealCloudPcUiState.Ready && primaryInstance != null -> "${primaryInstance.state.label} (${primaryInstance.name})"
        uiState is RealCloudPcUiState.Ready -> "Backend connected • No PC registered"
        uiState is RealCloudPcUiState.Error -> "Backend error"
        uiState is RealCloudPcUiState.Loading -> "Checking backend..."
        else -> "Not configured"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF06B6D4))
                Text("Real Performance & Telemetry", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onRunDiagnostics,
                enabled = !isProbing,
                colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue),
                modifier = Modifier.height(48.dp).testTag("perf_run_test_btn")
            ) {
                if (isProbing) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
                else {
                    Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Test Speed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            speedStatus ?: "Values show \"—\" whenever not reported by your real Windows backend or measured locally.",
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 10.sp
        )

        MetricTile("Connection Status", connectionText, if (primaryInstance != null) Color(0xFF4ADE80) else Color(0xFFFCD34D))
        MetricTile(
            "CPU",
            hw?.let { "${if (it.cpuCores > 0) "${it.cpuCores} vCPU" else "—"}${it.cpuUsagePercent?.let { u -> " • $u% used" } ?: ""}" } ?: "—",
            RealCloudBlue
        )
        MetricTile(
            "RAM",
            hw?.let {
                when {
                    it.ramUsedGb != null && it.ramTotalGb > 0 -> "${"%.1f".format(it.ramUsedGb)} / ${it.ramTotalGb} GB"
                    it.ramTotalGb > 0 -> "${it.ramTotalGb} GB"
                    else -> "—"
                }
            } ?: "—",
            RealCloudPurple
        )
        MetricTile(
            "GPU",
            hw?.let { "${it.gpuModel}${it.gpuVramGb?.let { v -> " (${v} GB VRAM)" } ?: ""}" } ?: "—",
            Color(0xFF38BDF8)
        )
        MetricTile(
            "Storage",
            hw?.let {
                when {
                    it.storageUsedGb != null && it.storageTotalGb > 0 -> "${"%.0f".format(it.storageUsedGb)} / ${it.storageTotalGb} GB"
                    it.storageTotalGb > 0 -> "${it.storageTotalGb} GB"
                    else -> "—"
                }
            } ?: "—",
            Color(0xFF4ADE80)
        )
        MetricTile(
            "Internet Speed (Measured)",
            speedMetrics?.let { "${"%.1f".format(it.downloadMbps)} Mbps down • ${it.pingMs} ms ping" }
                ?: hw?.internetSpeedMbps?.let { "${"%.1f".format(it)} Mbps (host)" }
                ?: "—",
            Color(0xFF22D3EE)
        )
        MetricTile(
            "Latency",
            backendLatencyMs?.let { "$it ms (backend RTT)" }
                ?: hw?.latencyMs?.let { "$it ms (host)" }
                ?: speedMetrics?.let { "${it.pingMs} ms (internet)" }
                ?: "—",
            Color(0xFFFBBF24)
        )
        MetricTile(
            "Streaming Resolution & FPS",
            "${hw?.streamResolution ?: "— (target ${displaySettings.targetResolution})"} • ${hw?.streamFps?.let { "$it FPS" } ?: "— (target ${displaySettings.targetFps} FPS)"}",
            Color(0xFFC4B5FD)
        )
    }
}

@Composable
fun StorageWindowContent(
    primaryInstance: RealCloudPcInstance?,
    stagedCount: Int,
    onPickFile: () -> Unit,
    onOpenFilesWindow: () -> Unit,
    onOpenConfigDialog: () -> Unit
) {
    val hw = primaryInstance?.hardware
    val used = hw?.storageUsedGb
    val total = hw?.storageTotalGb ?: 0
    val ratio = if (used != null && total > 0) (used / total).coerceIn(0f, 1f) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color(0xFF4ADE80))
            Text("Persistent Cloud Storage", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (total > 0) "${used?.let { "${"%.0f".format(it)} / " } ?: ""}$total GB${if (hw?.persistentStorage == true) " • Persistent SSD" else ""}"
                    else "No cloud storage volume reported yet",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                if (ratio != null) {
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = Color(0xFF4ADE80),
                        trackColor = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                    )
                }
                Text(
                    "Files, installed apps, Steam games, and settings persist across sessions on your attached EBS/NVMe volume when configured in backend/real-cloud-pc-server.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            }
        }
        Text("Local files staged for transfer: $stagedCount", color = Color(0xFF93C5FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onPickFile, colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue), modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Stage File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onOpenFilesWindow, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Open File Explorer", color = Color.White, fontSize = 11.sp)
            }
        }
        if (primaryInstance == null) {
            OutlinedButton(onClick = onOpenConfigDialog, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Configure Backend Storage", color = Color(0xFF93C5FD), fontSize = 11.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsWindowContent(
    config: RealCloudPcBackendConfig,
    settings: CloudPcDisplaySettings,
    inputDevices: CloudPcInputDeviceStatus,
    onSelectWindowsVersion: (WindowsVersion) -> Unit,
    onUpdateSettings: ((CloudPcDisplaySettings) -> CloudPcDisplaySettings) -> Unit,
    onOpenConfigDialog: () -> Unit,
    onRefreshInputDevices: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Cloud PC & Android Input Settings", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        // Backend button
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Remote Backend", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(config.baseUrl.ifBlank { "Not configured" }, color = Color(0xFF93C5FD), fontSize = 10.sp)
                }
                Button(onClick = onOpenConfigDialog, colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue), modifier = Modifier.height(48.dp)) {
                    Text("Configure", fontSize = 11.sp)
                }
            }
        }

        // OS target
        Text("Default Windows Version", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WindowsVersion.entries.forEach { ver ->
                FilterChip(
                    selected = config.preferredWindows == ver,
                    onClick = { onSelectWindowsVersion(ver) },
                    label = { Text(ver.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
                )
            }
        }

        // Responsive desktop scaling
        Text("Desktop Scaling: ${settings.desktopScalePercent}%", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = settings.desktopScalePercent.toFloat(),
            onValueChange = { v -> onUpdateSettings { it.copy(desktopScalePercent = v.toInt().coerceIn(75, 125)) } },
            valueRange = 75f..125f,
            steps = 9,
            colors = SliderDefaults.colors(thumbColor = RealCloudPurple, activeTrackColor = RealCloudBlue)
        )

        // Streaming target
        Text("Target Streaming Resolution", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("1280x720", "1920x1080", "2560x1440").forEach { res ->
                FilterChip(
                    selected = settings.targetResolution == res,
                    onClick = { onUpdateSettings { it.copy(targetResolution = res) } },
                    label = { Text(res, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudPurple, selectedLabelColor = Color.White)
                )
            }
        }
        Text("Target FPS", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(30, 60, 120).forEach { fps ->
                FilterChip(
                    selected = settings.targetFps == fps,
                    onClick = { onUpdateSettings { it.copy(targetFps = fps) } },
                    label = { Text("$fps FPS", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
                )
            }
        }

        ToggleRow("Touch Mouse Trackpad", settings.touchMouseEnabled) { v -> onUpdateSettings { it.copy(touchMouseEnabled = v) } }
        ToggleRow("Virtual Keyboard Bar", settings.virtualKeyboardEnabled) { v -> onUpdateSettings { it.copy(virtualKeyboardEnabled = v) } }
        ToggleRow("Fullscreen Desktop Mode", settings.fullscreenMode) { v -> onUpdateSettings { it.copy(fullscreenMode = v) } }
        ToggleRow("Show Desktop Icons", settings.showDesktopIcons) { v -> onUpdateSettings { it.copy(showDesktopIcons = v) } }
        ToggleRow("Clipboard Sync Helper", settings.clipboardSyncEnabled) { v -> onUpdateSettings { it.copy(clipboardSyncEnabled = v) } }

        // Connected input devices
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.04f),
            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Detected Android Input Devices", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = onRefreshInputDevices, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan devices", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan", fontSize = 10.sp)
                    }
                }
                Text("External Keyboard: ${if (inputDevices.hasExternalKeyboard) "Connected" else "None"}", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                Text("Bluetooth/USB Mouse: ${if (inputDevices.hasMouse) "Connected" else "None"}", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                Text("Bluetooth Gamepad: ${if (inputDevices.hasGamepad) "Connected" else "None"}", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                if (inputDevices.deviceNames.isNotEmpty()) {
                    Text("Devices: ${inputDevices.deviceNames.joinToString()}", color = Color(0xFF93C5FD), fontSize = 10.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(15.dp))
            Text("Use HTTPS, Bearer tokens, and Tailscale/VPN rather than exposing RDP port 3389 publicly.", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White, fontSize = 12.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = RealCloudBlue, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.04f),
        border = BorderStroke(0.7.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
            Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SetupCheckItem(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = RealCloudBlue, modifier = Modifier.padding(top = 2.dp).size(14.dp))
        Text(text, color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun ProtocolChip(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.55f)),
        modifier = Modifier.height(48.dp)
    ) {
        Icon(Icons.Rounded.Launch, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
