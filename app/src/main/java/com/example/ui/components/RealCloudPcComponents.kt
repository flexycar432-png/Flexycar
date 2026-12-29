package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.CloudPcPowerState
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.RemoteProtocol
import com.example.data.cloudpc.WindowsVersion

val RealCloudBlue = Color(0xFF3B82F6)
val RealCloudPurple = Color(0xFF8B5CF6)
val RealCloudCardBg = Color(0xFF0F1021)
val RealCloudBorder = Color(0xFF4F46E5)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudPcInstanceCard(
    instance: RealCloudPcInstance,
    isBusy: Boolean,
    onConnect: () -> Unit,
    onPowerAction: (CloudPcPowerAction) -> Unit,
    onOpenSteam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stateColor = when (instance.state) {
        CloudPcPowerState.RUNNING -> Color(0xFF4ADE80)
        CloudPcPowerState.STOPPED -> Color(0xFF94A3B8)
        CloudPcPowerState.STARTING, CloudPcPowerState.STOPPING, CloudPcPowerState.PROVISIONING -> Color(0xFF38BDF8)
        CloudPcPowerState.ERROR -> Color(0xFFFCA5A5)
        CloudPcPowerState.UNKNOWN -> Color(0xFFFCD34D)
    }

    val hw = instance.hardware
    val cpuRatio = (hw.cpuUsagePercent ?: 0).coerceIn(0, 100) / 100f
    val ramRatio = if (hw.ramTotalGb > 0 && hw.ramUsedGb != null) (hw.ramUsedGb / hw.ramTotalGb).coerceIn(0f, 1f) else 0f
    val ssdRatio = if (hw.storageTotalGb > 0 && hw.storageUsedGb != null) (hw.storageUsedGb / hw.storageTotalGb).coerceIn(0f, 1f) else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RealCloudCardBg,
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(RealCloudBlue.copy(alpha = 0.8f), RealCloudPurple.copy(alpha = 0.8f)))
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("real_cloud_pc_card_${instance.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(RealCloudBlue, RealCloudPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DesktopWindows,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = instance.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${instance.windowsVersion.label} • ${instance.protocol.label} • ${instance.region}",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = stateColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, stateColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(stateColor)
                        )
                        Text(
                            text = instance.state.label,
                            color = stateColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Hardware telemetry rows (real backend data only; shows "—" when not reported)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HardwareMetricRow(
                    icon = Icons.Rounded.Memory,
                    label = "CPU",
                    value = buildString {
                        append(if (hw.cpuCores > 0) "${hw.cpuCores} vCPU" else "—")
                        hw.cpuUsagePercent?.let { append(" • $it% used") }
                    },
                    progress = if (hw.cpuUsagePercent != null) cpuRatio else null,
                    barColor = RealCloudBlue
                )
                HardwareMetricRow(
                    icon = Icons.Rounded.Computer,
                    label = "RAM",
                    value = buildString {
                        if (hw.ramUsedGb != null && hw.ramTotalGb > 0) {
                            append("${"%.1f".format(hw.ramUsedGb)} / ${hw.ramTotalGb} GB")
                        } else if (hw.ramTotalGb > 0) {
                            append("${hw.ramTotalGb} GB")
                        } else {
                            append("—")
                        }
                    },
                    progress = if (hw.ramUsedGb != null && hw.ramTotalGb > 0) ramRatio else null,
                    barColor = RealCloudPurple
                )
                HardwareMetricRow(
                    icon = Icons.Rounded.SportsEsports,
                    label = "GPU",
                    value = buildString {
                        append(hw.gpuModel)
                        if (hw.gpuVramGb != null && hw.gpuVramGb > 0) append(" (${hw.gpuVramGb} GB VRAM)")
                    },
                    progress = null,
                    barColor = Color(0xFF38BDF8)
                )
                HardwareMetricRow(
                    icon = Icons.Rounded.Storage,
                    label = "SSD",
                    value = buildString {
                        if (hw.storageUsedGb != null && hw.storageTotalGb > 0) {
                            append("${"%.0f".format(hw.storageUsedGb)} / ${hw.storageTotalGb} GB")
                        } else if (hw.storageTotalGb > 0) {
                            append("${hw.storageTotalGb} GB")
                        } else {
                            append("—")
                        }
                        if (hw.persistentStorage) append(" • Persistent")
                    },
                    progress = if (hw.storageUsedGb != null && hw.storageTotalGb > 0) ssdRatio else null,
                    barColor = Color(0xFF4ADE80)
                )
            }

            // Feature capability chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (hw.bandwidthMbps > 0) CapabilityBadge("${hw.bandwidthMbps} Mbps")
                if (instance.supportsAudio) CapabilityBadge("Audio")
                if (instance.supportsClipboard) CapabilityBadge("Clipboard")
                if (instance.supportsFileTransfer) CapabilityBadge("File Transfer")
                if (instance.steamInstalled) CapabilityBadge("Steam Ready")
                if (instance.hostAddress.isNotBlank()) CapabilityBadge(instance.hostAddress)
            }

            // Primary action row: Connect & Steam
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onConnect,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RealCloudBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cloud_pc_connect_${instance.id}")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (instance.state == CloudPcPowerState.RUNNING) "Open Cloud PC" else "Reconnect",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenSteam,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RealCloudPurple.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cloud_pc_steam_${instance.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Open Steam on Cloud PC",
                        tint = Color(0xFFC4B5FD),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Steam", color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Power actions row: Start / Stop / Restart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onPowerAction(CloudPcPowerAction.START) },
                    enabled = !isBusy && instance.state != CloudPcPowerState.RUNNING,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cloud_pc_start_${instance.id}")
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start", color = Color(0xFF86EFAC), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onPowerAction(CloudPcPowerAction.STOP) },
                    enabled = !isBusy && instance.state == CloudPcPowerState.RUNNING,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cloud_pc_stop_${instance.id}")
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onPowerAction(CloudPcPowerAction.RESTART) },
                    enabled = !isBusy && instance.state == CloudPcPowerState.RUNNING,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cloud_pc_restart_${instance.id}")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restart", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun HardwareMetricRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    progress: Float?,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = barColor, modifier = Modifier.size(14.dp))
                Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                text = value,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress },
                color = barColor,
                trackColor = Color.White.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun CapabilityBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = RealCloudPurple.copy(alpha = 0.18f),
        border = BorderStroke(0.6.dp, RealCloudBlue.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            color = Color(0xFFE0E7FF),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudPcConfigDialog(
    initialBaseUrl: String,
    initialToken: String,
    initialWindows: WindowsVersion,
    onDismiss: () -> Unit,
    onSave: (baseUrl: String, apiToken: String, preferredWindows: WindowsVersion) -> String?,
    onDisconnect: () -> Unit
) {
    var baseUrl by remember { mutableStateOf(initialBaseUrl) }
    var apiToken by remember { mutableStateOf(initialToken) }
    var selectedWindows by remember { mutableStateOf(initialWindows) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121329),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = RealCloudBlue)
                Text("Real Cloud PC Backend", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Connect your deployed Real Cloud PC backend (included in backend/real-cloud-pc-server). Uses Bearer token auth and HTTPS. Never stores hardcoded cloud keys in the app.",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it; errorMessage = null },
                    label = { Text("Backend URL (https://...)") },
                    placeholder = { Text("https://cloudpc.yourdomain.com") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RealCloudBlue,
                        focusedLabelColor = RealCloudBlue,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("real_cloud_pc_url_input")
                )
                OutlinedTextField(
                    value = apiToken,
                    onValueChange = { apiToken = it },
                    label = { Text("Backend Bearer API Token") },
                    placeholder = { Text("Matches BACKEND_API_TOKEN on server") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RealCloudPurple,
                        focusedLabelColor = RealCloudPurple,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("real_cloud_pc_token_input")
                )
                Text("Preferred Windows OS", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowsVersion.entries.forEach { ver ->
                        FilterChip(
                            selected = selectedWindows == ver,
                            onClick = { selectedWindows = ver },
                            label = { Text(ver.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RealCloudBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (initialBaseUrl.isNotBlank()) {
                    TextButton(onClick = { onDisconnect(); onDismiss() }) {
                        Text("Disconnect", color = Color(0xFFFCA5A5))
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White.copy(alpha = 0.75f)) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = onSave(baseUrl, apiToken, selectedWindows)
                    if (err == null) onDismiss() else errorMessage = err
                },
                colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue, contentColor = Color.White),
                modifier = Modifier.testTag("real_cloud_pc_save_config_btn")
            ) {
                Text("Save & Connect")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCloudPcSessionDialog(
    defaultWindows: WindowsVersion,
    ownerTag: String,
    isCreating: Boolean,
    isBackendConfigured: Boolean = true,
    onOpenConfig: () -> Unit = {},
    onDismiss: () -> Unit,
    onCreate: (CreateCloudPcRequest) -> Unit
) {
    var name by remember { mutableStateOf("My ${defaultWindows.label} Gaming PC") }
    var windowsVersion by remember { mutableStateOf(defaultWindows) }
    var cpuCores by remember { mutableIntStateOf(8) }
    var ramGb by remember { mutableIntStateOf(16) }
    var storageGb by remember { mutableIntStateOf(200) }
    var bandwidthMbps by remember { mutableIntStateOf(30) }
    var gpuTier by remember { mutableStateOf("NVIDIA T4 / RTX") }
    var protocol by remember { mutableStateOf(RemoteProtocol.MOONLIGHT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121329),
        title = {
            Text("New Cloud PC", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isBackendConfigured) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF2B200B),
                        border = BorderStroke(0.9.dp, Color(0xFFF59E0B).copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Connect your real Cloud PC backend first to provision a genuine Windows 10/11 PC with these specs.",
                                color = Color(0xFFFDE68A),
                                fontSize = 11.sp
                            )
                            OutlinedButton(
                                onClick = onOpenConfig,
                                border = BorderStroke(0.8.dp, Color(0xFFF59E0B)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Configure Backend", color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("PC Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RealCloudBlue,
                        focusedLabelColor = RealCloudBlue,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("create_pc_name_input")
                )

                Text("Windows Version", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowsVersion.entries.forEach { ver ->
                        FilterChip(
                            selected = windowsVersion == ver,
                            onClick = { windowsVersion = ver },
                            label = { Text(ver.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("CPU / RAM", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(4 to 16, 8 to 16, 8 to 32, 16 to 64).forEach { (c, r) ->
                        FilterChip(
                            selected = cpuCores == c && ramGb == r,
                            onClick = { cpuCores = c; ramGb = r },
                            label = { Text("${c}C / ${r}GB") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudPurple, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("GPU Profile", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NVIDIA T4 / RTX", "RTX 4070+ Class", "A10G / L4 Cloud GPU").forEach { tier ->
                        FilterChip(
                            selected = gpuTier == tier,
                            onClick = { gpuTier = tier },
                            label = { Text(tier, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("Persistent SSD Storage", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(120, 200, 500, 1000).forEach { gb ->
                        FilterChip(
                            selected = storageGb == gb,
                            onClick = { storageGb = gb },
                            label = { Text("${gb} GB") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudPurple, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("Target Bandwidth", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 30, 50, 100).forEach { mbps ->
                        FilterChip(
                            selected = bandwidthMbps == mbps,
                            onClick = { bandwidthMbps = mbps },
                            label = { Text("$mbps Mbps") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
                        )
                    }
                }

                Text("Remote Protocol", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RemoteProtocol.entries.forEach { p ->
                        FilterChip(
                            selected = protocol == p,
                            onClick = { protocol = p },
                            label = { Text(p.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudPurple, selectedLabelColor = Color.White)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White.copy(alpha = 0.75f)) }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        CreateCloudPcRequest(
                            name = name.trim().ifBlank { "My ${windowsVersion.label} PC" },
                            windowsVersion = windowsVersion,
                            cpuCores = cpuCores,
                            ramGb = ramGb,
                            gpuTier = gpuTier,
                            storageGb = storageGb,
                            bandwidthMbps = bandwidthMbps,
                            protocol = protocol,
                            ownerTag = ownerTag
                        )
                    )
                },
                enabled = !isCreating,
                colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue, contentColor = Color.White),
                modifier = Modifier.testTag("create_pc_submit_btn")
            ) {
                if (isCreating) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Text("Request VM")
                }
            }
        }
    )
}
