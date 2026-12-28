package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcPowerAction
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.RealCloudPcBackendConfig
import com.example.data.cloudpc.RealCloudPcInstance
import com.example.data.cloudpc.WindowsVersion
import com.example.data.model.SteamConnectionState
import com.example.ui.RealCloudPcUiState
import com.example.ui.components.CloudPcConfigDialog
import com.example.ui.components.CloudPcInstanceCard
import com.example.ui.components.CreateCloudPcSessionDialog
import com.example.ui.components.RealCloudBlue
import com.example.ui.components.RealCloudCardBg
import com.example.ui.components.RealCloudPurple

private val RealCloudBg = Color(0xFF070712)

/**
 * Independent REAL CLOUD PC dashboard inside Play Verse.
 * Connects strictly to genuine remote Windows 10/11 VMs or physical PCs via a real
 * backend control API and real streaming protocols (Microsoft RDP, Moonlight/Sunshine,
 * NICE DCV, Parsec, Steam Link). Never displays a fake simulated Windows desktop.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RealCloudPcScreen(
    config: RealCloudPcBackendConfig,
    uiState: RealCloudPcUiState,
    busyInstanceId: String?,
    ownerTag: String,
    steamState: SteamConnectionState,
    onSelectWindowsVersion: (WindowsVersion) -> Unit,
    onSaveBackendConfig: (baseUrl: String, apiToken: String, preferredWindows: WindowsVersion) -> String?,
    onDisconnectBackend: () -> Unit,
    onRefresh: () -> Unit,
    onCreateSession: (CreateCloudPcRequest, (Boolean) -> Unit) -> Unit,
    onPowerAction: (RealCloudPcInstance, CloudPcPowerAction) -> Unit,
    onConnectInstance: (RealCloudPcInstance) -> Unit,
    onOpenSteamOnInstance: (RealCloudPcInstance) -> Unit,
    onLaunchMoonlight: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onOpenNvidiaPcHost: () -> Unit,
    onOpenExternalPortal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfigDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showConfigDialog) {
        CloudPcConfigDialog(
            initialBaseUrl = config.baseUrl,
            initialToken = config.apiToken,
            initialWindows = config.preferredWindows,
            onDismiss = { showConfigDialog = false },
            onSave = onSaveBackendConfig,
            onDisconnect = onDisconnectBackend
        )
    }

    if (showCreateDialog) {
        CreateCloudPcSessionDialog(
            defaultWindows = config.preferredWindows,
            ownerTag = ownerTag,
            isCreating = busyInstanceId == "creating",
            onDismiss = { showCreateDialog = false },
            onCreate = { req ->
                onCreateSession(req) { success ->
                    if (success) showCreateDialog = false
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0A1E), RealCloudBg, Color(0xFF0A0716))
                )
            )
            .testTag("real_cloud_pc_root"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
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
                            contentDescription = "Real Cloud PC",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REAL CLOUD PC",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Genuine Windows 10/11 Remote Desktop & Steam",
                            color = Color(0xFFA5B4FC),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("real_cloud_pc_refresh_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh PCs", tint = Color(0xFF93C5FD))
                    }
                    IconButton(
                        onClick = { showConfigDialog = true },
                        modifier = Modifier.testTag("real_cloud_pc_settings_btn")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Configure backend", tint = Color(0xFFC4B5FD))
                    }
                }
            }

            // Windows 10 / Windows 11 OS selector + Create Session button
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RealCloudCardBg,
                    border = BorderStroke(1.dp, RealCloudBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Operating System Target",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (uiState) {
                                    is RealCloudPcUiState.Ready -> "BACKEND CONNECTED"
                                    is RealCloudPcUiState.Loading -> "SYNCING..."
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WindowsVersion.entries.forEach { ver ->
                                val selected = config.preferredWindows == ver
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) RealCloudBlue.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        1.1.dp,
                                        if (selected) RealCloudBlue else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectWindowsVersion(ver) }
                                        .testTag("select_os_${ver.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Computer,
                                            contentDescription = null,
                                            tint = if (selected) Color(0xFF93C5FD) else Color.White.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = ver.label,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (config.isConfigured) showCreateDialog = true else showConfigDialog = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RealCloudPurple,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("real_cloud_pc_primary_action_btn")
                            ) {
                                Icon(
                                    imageVector = if (config.isConfigured) Icons.Rounded.Add else Icons.Rounded.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (config.isConfigured) "New PC Session" else "Configure Backend",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenNvidiaPcHost,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RealCloudBlue.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("real_cloud_pc_own_pc_btn")
                            ) {
                                Text("Use Own PC", color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Main State Content (Honest — ZERO fake running Windows PCs)
            when (uiState) {
                RealCloudPcUiState.NotConfigured -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = RealCloudCardBg,
                            border = BorderStroke(1.2.dp, Color(0xFFF59E0B).copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = Color(0xFFFCD34D),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "No Cloud PC Infrastructure Connected",
                                        color = Color(0xFFFDE68A),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "Play Verse will not show a fake Windows desktop. To provision and control genuine Windows 10/11 Cloud PCs here, deploy the included backend (`backend/real-cloud-pc-server`) and provide:",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                                RequirementLine("Cloud GPU provider credentials (e.g. AWS EC2 `g4dn.xlarge`, Azure NV, or Proxmox VFIO)")
                                RequirementLine("Properly licensed Windows 10/11 Pro or Windows Server GPU AMI/ISO")
                                RequirementLine("Persistent SSD volume for installed software, Steam games & user files")
                                RequirementLine("Encrypted backend HTTPS URL + `BACKEND_API_TOKEN`")
                                RequirementLine("Remote protocol client: Microsoft RDP (`rdp://`), Moonlight/Sunshine, NICE DCV, or Parsec")
                                Button(
                                    onClick = { showConfigDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_backend_config_btn")
                                ) {
                                    Text("Enter Backend URL & Token", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                RealCloudPcUiState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RealCloudCardBg,
                            border = BorderStroke(0.9.dp, RealCloudBlue.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = RealCloudBlue, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                                Text("Contacting Real Cloud PC backend...", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }

                is RealCloudPcUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1F1016),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5))
                                    Text("Backend Connection Error", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Text(uiState.message, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = onRefresh, modifier = Modifier.height(48.dp)) {
                                        Text("Retry", color = Color.White)
                                    }
                                    OutlinedButton(onClick = { showConfigDialog = true }, modifier = Modifier.height(48.dp)) {
                                        Text("Edit Config", color = Color(0xFF93C5FD))
                                    }
                                }
                            }
                        }
                    }
                    items(uiState.cachedInstances, key = { it.id }) { pc ->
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
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = RealCloudCardBg,
                                border = BorderStroke(0.9.dp, RealCloudPurple.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.DesktopWindows, contentDescription = null, tint = RealCloudPurple, modifier = Modifier.size(30.dp))
                                    Text("No Windows PCs registered yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "Tap 'New PC Session' to request a real ${config.preferredWindows.label} instance from your backend.",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.instances, key = { it.id }) { pc ->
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

            // Steam Integration Status Card (reuses existing Play Verse Steam connection)
            item {
                val steamConnected = steamState is SteamConnectionState.Connected
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RealCloudCardBg,
                    border = BorderStroke(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Steam Cloud Integration", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (steamConnected) {
                                    "Linked (${steamState.ownedCount} games) — open Steam inside your remote Windows PC to play your library."
                                } else {
                                    "Sign into your own Steam account inside the remote Windows desktop or sync in Library."
                                },
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onLaunchSteamLink,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.7f)),
                            modifier = Modifier.height(48.dp).testTag("real_cloud_pc_steam_link_btn")
                        ) {
                            Text("Steam Link", color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Real Direct Remote Protocols & Managed Cloud PC Providers
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RealCloudCardBg,
                    border = BorderStroke(0.9.dp, RealCloudPurple.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Real Remote Protocols & Cloud PCs", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DirectPortalChip("Moonlight (Sunshine)") { onLaunchMoonlight() }
                            DirectPortalChip("NVIDIA PC Host") { onOpenNvidiaPcHost() }
                            DirectPortalChip("Parsec") { onOpenExternalPortal("https://parsec.app") }
                            DirectPortalChip("Shadow PC") { onOpenExternalPortal("https://shadow.tech") }
                            DirectPortalChip("airgpu") { onOpenExternalPortal("https://airgpu.com") }
                            DirectPortalChip("AWS NICE DCV") { onOpenExternalPortal("https://aws.amazon.com/hpc/dcv/") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Supports live screen, keyboard, mouse, touch, fullscreen, audio, clipboard & file transfer via the native remote client. Always secure endpoints with HTTPS, auth tokens, and Tailscale/VPN.",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequirementLine(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = RealCloudBlue,
            modifier = Modifier.padding(top = 2.dp).size(14.dp)
        )
        Text(text, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun DirectPortalChip(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.55f)),
        modifier = Modifier.height(48.dp)
    ) {
        Icon(Icons.Rounded.Launch, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
