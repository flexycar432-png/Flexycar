package com.example.ui.win11cloud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

private val CardBg = Color(0xFF0B1628)
private val CardBorder = Color(0xFF1E3554)
private val Azure = Color(0xFF00A4EF)
private val Muted = Color(0xFF9BB2CE)
private val OkGreen = Color(0xFF34D399)
private val WarnAmber = Color(0xFFFBBF24)

@Composable
internal fun Win11WorkspaceToolsTab(
    state: Win11CloudUiState,
    onRefreshStatus: () -> Unit
) {
    val telemetry = state.telemetry
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Real Host Telemetry Card
        Win11Card(title = "Windows VM Telemetry", icon = Icons.Rounded.Memory) {
            if (telemetry == null) {
                Text(
                    text = "No live telemetry received yet. Connect your Windows VM host agent (tailscale-win11-setup.ps1) to report real OS, CPU, RAM, storage, NLA, and tool status.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            } else {
                InfoRow("Operating System", telemetry.osName)
                InfoRow("CPU Cores", telemetry.cpuCores?.toString() ?: "Not reported")
                InfoRow("Total Memory", telemetry.ramTotalGb?.let { "${"%.1f".format(Locale.US, it)} GB" } ?: "Not reported")
                InfoRow("Free Disk", telemetry.diskFreeGb?.let { "${"%.1f".format(Locale.US, it)} GB" } ?: "Not reported")
                InfoRow("Tailscale IP", telemetry.tailscaleIp ?: "Not reported")
                InfoRow(
                    "RDP NLA Protection",
                    when (telemetry.nlaEnabled) {
                        true -> "Enabled"
                        false -> "Disabled (Enable NLA!)"
                        null -> "Not reported"
                    },
                    valueColor = when (telemetry.nlaEnabled) {
                        true -> OkGreen
                        false -> Color(0xFFF87171)
                        null -> Muted
                    }
                )
                telemetry.reportedAt?.let {
                    InfoRow("Last Reported", it)
                }
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onRefreshStatus,
                enabled = !state.isBusy,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.testTag("win11_refresh_telemetry_btn")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Azure, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Refresh Status", color = Color.White)
            }
        }

        // Development Tools, Editing & Gaming Capabilities (honestly reported)
        Win11Card(title = "Dev Tools, Editing & Gaming", icon = Icons.Rounded.Code) {
            val tools = telemetry?.tools
            val hasReport = telemetry != null
            ToolStatusRow(Icons.Rounded.Terminal, "Python Development", if (!hasReport) null else tools?.python == true)
            ToolStatusRow(Icons.Rounded.Code, "VS Code", if (!hasReport) null else tools?.vscode == true)
            ToolStatusRow(Icons.Rounded.Language, "Node / HTML / CSS / JS", if (!hasReport) null else tools?.node == true)
            ToolStatusRow(Icons.Rounded.Storage, "Terminal & Git CLI", if (!hasReport) null else tools?.git == true)
            ToolStatusRow(Icons.Rounded.Videocam, "Video Editing (FFmpeg)", if (!hasReport) null else tools?.ffmpeg == true)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Azure, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lightweight Gaming & Desktop Apps", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text(
                        "Depends on your Windows VM CPU/GPU allocation",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted
                    )
                }
            }
        }
    }
}

@Composable
internal fun Win11FilesClipboardTab(
    state: Win11CloudUiState,
    onUploadClick: () -> Unit,
    onRefreshFiles: () -> Unit,
    onDownloadFile: (String) -> Unit,
    onPushClipboard: () -> Unit,
    onPullClipboard: () -> Unit,
    onCopyRemoteClipboard: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // File Upload & Download
        Win11Card(title = "Persistent VM Files", icon = Icons.Rounded.FolderOpen) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onUploadClick,
                    enabled = !state.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Azure),
                    modifier = Modifier.testTag("win11_upload_file_btn")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload File")
                }
                OutlinedButton(
                    onClick = onRefreshFiles,
                    enabled = !state.isBusy,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.testTag("win11_refresh_files_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Azure, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Refresh", color = Color.White)
                }
            }

            if (!state.config.hasGateway) {
                Text(
                    text = "Configure your authenticated Gateway URL in the Setup tab to upload and download files (up to 50 MB each).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            } else if (state.files.isEmpty()) {
                Text(
                    text = "No files found in the gateway shared folder yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            } else {
                state.files.forEachIndexed { idx, file ->
                    if (idx > 0) HorizontalDivider(color = CardBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatBytes(file.sizeBytes)} • ${file.modifiedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onDownloadFile(file.name) },
                            modifier = Modifier.testTag("win11_download_file_$idx")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Download ${file.name}",
                                tint = Azure
                            )
                        }
                    }
                }
            }
        }

        // Clipboard Relay
        Win11Card(title = "Clipboard Sync", icon = Icons.Rounded.ContentPaste) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPushClipboard,
                    enabled = state.config.hasGateway && !state.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Azure),
                    modifier = Modifier.testTag("win11_clipboard_push_btn")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Send")
                }
                OutlinedButton(
                    onClick = onPullClipboard,
                    enabled = state.config.hasGateway && !state.isBusy,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.testTag("win11_clipboard_pull_btn")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = Azure, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pull", color = Color.White)
                }
                OutlinedButton(
                    onClick = onCopyRemoteClipboard,
                    enabled = state.remoteClipboard.isNotEmpty(),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.testTag("win11_clipboard_copy_btn")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OkGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", color = Color.White)
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF07111F),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Text(
                    text = state.remoteClipboard.ifBlank { "Remote clipboard is empty." },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.remoteClipboard.isBlank()) Muted else Color.White,
                    modifier = Modifier.padding(12.dp),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun Win11SetupSecurityTab(
    state: Win11CloudUiState,
    onSaveConfig: (gatewayUrl: String, apiToken: String, streamUrl: String, tailscaleHost: String, rdpPort: String) -> String?,
    onClearConfig: () -> Unit,
    onOpenWindowsAppRdp: () -> Unit
) {
    var gatewayUrl by remember(state.config.gatewayUrl) { mutableStateOf(state.config.gatewayUrl) }
    var apiToken by remember(state.config.apiToken) { mutableStateOf(state.config.apiToken) }
    var streamUrl by remember(state.config.streamUrl) { mutableStateOf(state.config.streamUrl) }
    var tailscaleHost by remember(state.config.tailscaleHost) { mutableStateOf(state.config.tailscaleHost) }
    var rdpPort by remember(state.config.rdpPort) { mutableStateOf(state.config.rdpPort.toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Azure,
        unfocusedBorderColor = CardBorder,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Azure,
        unfocusedLabelColor = Muted,
        cursorColor = Azure
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Win11Card(title = "Backend & Tailscale Setup", icon = Icons.Rounded.Security) {
            Text(
                text = "Windows passwords are never stored by this app. Authenticate inside your HTTPS gateway or Microsoft Windows App.",
                style = MaterialTheme.typography.bodySmall,
                color = OkGreen
            )
            OutlinedTextField(
                value = gatewayUrl,
                onValueChange = { gatewayUrl = it; errorText = null },
                label = { Text("Gateway Backend URL (HTTPS recommended)") },
                placeholder = { Text("https://win11-gateway.your-tailnet.ts.net") },
                singleLine = true,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().testTag("win11_gateway_url_input")
            )
            OutlinedTextField(
                value = apiToken,
                onValueChange = { apiToken = it; errorText = null },
                label = { Text("API Bearer Token (WIN11_API_TOKEN)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("win11_api_token_input")
            )
            OutlinedTextField(
                value = streamUrl,
                onValueChange = { streamUrl = it; errorText = null },
                label = { Text("Optional HTML5 Stream URL (Guacamole / noVNC)") },
                placeholder = { Text("https://guac.your-tailnet.ts.net/guacamole") },
                singleLine = true,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().testTag("win11_stream_url_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tailscaleHost,
                    onValueChange = { tailscaleHost = it; errorText = null },
                    label = { Text("Tailscale Host / IP") },
                    placeholder = { Text("100.x.y.z") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f).testTag("win11_tailscale_host_input")
                )
                OutlinedTextField(
                    value = rdpPort,
                    onValueChange = { rdpPort = it.filter(Char::isDigit).take(5); errorText = null },
                    label = { Text("RDP Port") },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(110.dp).testTag("win11_rdp_port_input")
                )
            }

            errorText?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF87171))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        errorText = onSaveConfig(gatewayUrl, apiToken, streamUrl, tailscaleHost, rdpPort)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Azure),
                    modifier = Modifier.testTag("win11_save_config_btn")
                ) {
                    Text("Save Configuration")
                }
                OutlinedButton(
                    onClick = onClearConfig,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.testTag("win11_clear_config_btn")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear", color = Color(0xFFF87171))
                }
            }

            OutlinedButton(
                onClick = onOpenWindowsAppRdp,
                border = BorderStroke(1.dp, Azure.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().testTag("win11_setup_open_rdp_btn")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Azure, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open Microsoft Windows App (Native RDP)", color = Color.White)
            }
        }

        // GitHub Actions Workflow Review & Security Safeguards
        Win11Card(title = "Workflow Review & Security", icon = Icons.Rounded.WarningAmber) {
            BulletText("GitHub-hosted windows-latest runners are temporary and wiped after each job — they cannot act as a persistent Windows 11 Cloud PC.")
            BulletText("Use the included windows11-tailscale-rdp.yml workflow with a self-hosted persistent Windows VM ([self-hosted, windows, x64]) instead.")
            BulletText("Store TAILSCALE_AUTHKEY and gateway tokens only in GitHub Secrets / server environment variables — never hardcode passwords.")
            BulletText("Keep Network Level Authentication (NLA) enabled and restrict TCP 3389 strictly to the Tailscale subnet (100.64.0.0/10).")
            BulletText("Do not expose RDP publicly or run unverified downloaded batch scripts on your VM.")
        }
    }
}

@Composable
private fun Win11Card(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardBg,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = Azure, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Muted)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = valueColor)
    }
}

@Composable
private fun ToolStatusRow(icon: ImageVector, label: String, installed: Boolean?) {
    val (badgeText, badgeColor) = when (installed) {
        true -> "Detected" to OkGreen
        false -> "Not Detected" to WarnAmber
        null -> "Offline" to Muted
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Azure, modifier = Modifier.size(20.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (installed == true) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OkGreen, modifier = Modifier.size(14.dp))
            }
            Text(text = badgeText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = badgeColor)
        }
    }
}

@Composable
private fun BulletText(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "•", style = MaterialTheme.typography.bodySmall, color = Azure)
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "${"%.1f".format(Locale.US, kb)} KB"
    val mb = kb / 1024.0
    return "${"%.1f".format(Locale.US, mb)} MB"
}
