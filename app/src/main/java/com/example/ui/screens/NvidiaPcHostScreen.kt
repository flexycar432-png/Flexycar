package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import com.example.data.model.HostStatusState
import com.example.data.model.UserPreferences

private val NvidiaGreen = Color(0xFF76B900)
private val NvidiaBg = Color(0xFF060908)
private val NvidiaCard = Color(0xFF101714)

private const val CMD_POWERSHELL_SETUP = """winget install -e --id LizardByte.Sunshine
winget install -e --id Tailscale.Tailscale
New-NetFirewallRule -DisplayName "Sunshine TCP" -Direction Inbound -Action Allow -Protocol TCP -LocalPort 47984,47989,47990,48010 -Profile Private
New-NetFirewallRule -DisplayName "Sunshine UDP" -Direction Inbound -Action Allow -Protocol UDP -LocalPort 47998-48000,48002,48010 -Profile Private
powercfg /setactive 8c5e7fda-e8bf-4a96-9a85-a6e23a8c635c"""

private const val CMD_ENABLE_RDP = """Set-ItemProperty -Path 'HKLM:\System\CurrentControlSet\Control\Terminal Server' -name "fDenyTSConnections" -value 0
Enable-NetFirewallRule -DisplayGroup "Remote Desktop"
Set-ItemProperty -Path 'HKLM:\System\CurrentControlSet\Control\Terminal Server\WinStations\RDP-Tcp' -name "UserAuthentication" -value 1"""

private const val CMD_CHECK_IPS = """ipconfig | findstr IPv4
tailscale ip -4"""

private const val CMD_VERIFY_HOST = """nvidia-smi
Get-NetTCPConnection -LocalPort 47989 -State Listen"""

/**
 * Dedicated real Windows 10/11 NVIDIA Gaming PC Host option inside Play Verse.
 * Connects ONLY to the user's real Windows PC running Sunshine/NVENC, Moonlight,
 * Steam Link, Tailscale, and optional Windows Pro RDP — zero fake desktop UI.
 */
@Composable
fun NvidiaPcHostScreen(
    prefs: UserPreferences,
    hostStatus: HostStatusState,
    isMoonlightInstalled: Boolean,
    isSteamLinkInstalled: Boolean,
    onSaveAndCheckHost: (url: String, hostName: String, hostUuid: String) -> Unit,
    onRefreshHost: () -> Unit,
    onAddCustomServer: (name: String, region: String, url: String) -> String?,
    onLaunchMoonlight: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val initialHost = remember(prefs.cloudHostUrl) {
        runCatching {
            val trimmed = prefs.cloudHostUrl.trim()
            if (trimmed.isEmpty()) "" else {
                val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "http://$trimmed"
                Uri.parse(withScheme).host.orEmpty()
            }
        }.getOrDefault("")
    }

    var hostAddress by remember { mutableStateOf(initialHost) }
    var hostName by remember { mutableStateOf(prefs.cloudHostName.ifBlank { "My Windows Gaming PC" }) }
    var hostUuid by remember { mutableStateOf(prefs.cloudHostUuid) }
    var rdpUsername by remember { mutableStateOf("") }
    var checkDriver by remember { mutableStateOf(false) }
    var checkTailscale by remember { mutableStateOf(false) }
    var checkMoonlightPaired by remember { mutableStateOf(false) }

    val isRdpInstalled = remember { LaunchBridge.isPackageInstalled(context, LaunchBridge.RDP_PACKAGE) }
    val isHostOnline = hostStatus is HostStatusState.Online

    fun copyCommand(label: String, command: String) {
        clipboard.setText(AnnotatedString(command))
        Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
    }

    fun normalizedSunshineUrl(): String {
        val clean = hostAddress.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
            .substringBefore(":")
        return if (clean.isBlank()) "" else "http://$clean:47989/serverinfo"
    }

    fun cleanHostOnly(): String = hostAddress.trim()
        .removePrefix("http://")
        .removePrefix("https://")
        .substringBefore("/")
        .substringBefore(":")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NvidiaBg)
            .testTag("nvidia_pc_host_root"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("nvidia_pc_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NvidiaGreen.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, NvidiaGreen),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Computer,
                                contentDescription = null,
                                tint = NvidiaGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NVIDIA Gaming PC Host",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Real Windows 10/11 • NVENC • Sunshine + Moonlight + RDP",
                            color = NvidiaGreen.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRefreshHost,
                        modifier = Modifier.testTag("nvidia_pc_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Probe host status",
                            tint = NvidiaGreen
                        )
                    }
                }
            }

            // Honest Live Connection Status Card
            item {
                val (statusTitle, statusDetail, accent) = when (hostStatus) {
                    is HostStatusState.Online -> Triple(
                        "HOST ONLINE • ${hostStatus.latencyMs}ms RTT",
                        "${hostStatus.hostName} • ${hostStatus.details}",
                        Color(0xFF4ADE80)
                    )
                    is HostStatusState.Checking -> Triple(
                        "CHECKING WINDOWS PC...",
                        "Probing Sunshine server endpoint on port 47989",
                        Color(0xFF38BDF8)
                    )
                    is HostStatusState.Offline -> Triple(
                        "HOST UNREACHABLE",
                        hostStatus.reason,
                        Color(0xFFFCA5A5)
                    )
                    HostStatusState.DemoOnly -> Triple(
                        "NOT CONNECTED YET",
                        "Install Sunshine + Tailscale on your real Windows PC, then enter its IP below to probe live.",
                        Color(0xFFFCD34D)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NvidiaCard,
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isHostOnline) Icons.Rounded.CheckCircle else Icons.Rounded.NetworkCheck,
                            contentDescription = statusTitle,
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = statusTitle,
                                color = accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = statusDetail,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // Real Host Connection Form
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NvidiaCard,
                    border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Connect Your Real Windows PC",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    hostAddress = "192.168.1.50"
                                    hostName = "My Gaming PC (LAN)"
                                },
                                border = BorderStroke(0.9.dp, NvidiaGreen.copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("LAN Template", color = NvidiaGreen, fontSize = 11.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    hostAddress = "100.64.0.1"
                                    hostName = "My Gaming PC (Tailscale)"
                                },
                                border = BorderStroke(0.9.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Tailscale Template", color = Color(0xFF7DD3FC), fontSize = 11.sp, maxLines = 1)
                            }
                        }

                        OutlinedTextField(
                            value = hostAddress,
                            onValueChange = { hostAddress = it },
                            label = { Text("PC LAN IP or Tailscale IP") },
                            placeholder = { Text("e.g. 192.168.1.50 or 100.x.y.z") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NvidiaGreen,
                                focusedLabelColor = NvidiaGreen,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("nvidia_pc_ip_input")
                        )

                        OutlinedTextField(
                            value = hostName,
                            onValueChange = { hostName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NvidiaGreen,
                                focusedLabelColor = NvidiaGreen,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("nvidia_pc_name_input")
                        )

                        OutlinedTextField(
                            value = hostUuid,
                            onValueChange = { hostUuid = it },
                            label = { Text("Moonlight Host UUID (optional)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NvidiaGreen,
                                focusedLabelColor = NvidiaGreen,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = rdpUsername,
                            onValueChange = { rdpUsername = it },
                            label = { Text("Windows Username (optional, for RDP)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF38BDF8),
                                focusedLabelColor = Color(0xFF38BDF8),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val url = normalizedSunshineUrl()
                                    if (url.isEmpty()) {
                                        Toast.makeText(context, "Enter your Windows PC IP address first", Toast.LENGTH_SHORT).show()
                                    } else {
                                        onSaveAndCheckHost(url, hostName.trim(), hostUuid.trim())
                                        onAddCustomServer(
                                            hostName.trim().ifBlank { "NVIDIA Gaming PC" },
                                            "My PC • Sunshine/NVENC",
                                            url
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NvidiaGreen, contentColor = Color.Black),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("nvidia_pc_save_probe_btn")
                            ) {
                                Icon(Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save & Test PC", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // One-Tap Real Launch Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Direct Real Clients",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onLaunchMoonlight,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("nvidia_pc_launch_moonlight_btn")
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Moonlight", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                Text(if (isMoonlightInstalled) "Installed" else "Install", fontSize = 9.sp, color = Color(0xFFBBF7D0))
                            }
                        }
                        Button(
                            onClick = {
                                val ip = cleanHostOnly()
                                when (val res = LaunchBridge.launchRdpConnection(context, ip, 3389, rdpUsername)) {
                                    is LaunchBridge.LaunchResult.Launched -> Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                                    is LaunchBridge.LaunchResult.MissingApp -> LaunchBridge.openPlayStore(context, res.packageName)
                                    is LaunchBridge.LaunchResult.Error -> Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C4A6E), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("nvidia_pc_launch_rdp_btn")
                        ) {
                            Icon(Icons.Rounded.DesktopWindows, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("RDP Desktop", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                Text(if (isRdpInstalled) "Windows Pro" else "Get App", fontSize = 9.sp, color = Color(0xFFBAE6FD))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onLaunchSteamLink,
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("nvidia_pc_launch_steamlink_btn")
                        ) {
                            Text(
                                text = if (isSteamLinkInstalled) "Steam Link Ready" else "Get Steam Link",
                                color = Color(0xFF7DD3FC),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val ip = cleanHostOnly()
                                if (ip.isBlank()) {
                                    Toast.makeText(context, "Enter your Windows PC IP first", Toast.LENGTH_SHORT).show()
                                } else {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://$ip:47990"))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, NvidiaGreen.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("nvidia_pc_open_sunshine_btn")
                        ) {
                            Icon(Icons.Rounded.Launch, contentDescription = null, tint = NvidiaGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sunshine UI", color = NvidiaGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            // NVIDIA NVENC Low-Latency Tuning Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NvidiaCard,
                    border = BorderStroke(0.9.dp, NvidiaGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = NvidiaGreen, modifier = Modifier.size(18.dp))
                            Text("NVIDIA NVENC Low-Latency Settings", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        SettingSummaryRow("Sunshine Encoder", "NVIDIA NVENC • Preset P1/P2 • Ultra Low Latency")
                        SettingSummaryRow("Two-Pass / Codec", "Two-Pass Disabled • HEVC (H.265) ON")
                        SettingSummaryRow("Windows GPU", "HAGS ON • High Performance • Power: Max Perf")
                        SettingSummaryRow("5 GHz Wi-Fi", "1080p • 60 FPS • 25–35 Mbps")
                        SettingSummaryRow("Mobile Data (Tailscale)", "720p/1080p • 60 FPS • 10–15 Mbps")
                    }
                }
            }

            // Copyable PowerShell Setup Commands
            item {
                CommandCopyCard(
                    title = "1. Install Sunshine, Tailscale & Firewall (PowerShell Admin)",
                    command = CMD_POWERSHELL_SETUP,
                    onCopy = { copyCommand("PowerShell setup commands", CMD_POWERSHELL_SETUP) }
                )
            }
            item {
                CommandCopyCard(
                    title = "2. Check NVIDIA GPU & Sunshine Port",
                    command = CMD_VERIFY_HOST,
                    onCopy = { copyCommand("verification commands", CMD_VERIFY_HOST) }
                )
            }
            item {
                CommandCopyCard(
                    title = "3. Find Your LAN & Tailscale IP",
                    command = CMD_CHECK_IPS,
                    onCopy = { copyCommand("IP lookup commands", CMD_CHECK_IPS) }
                )
            }
            item {
                CommandCopyCard(
                    title = "4. Enable Native RDP (Windows 10/11 Pro Only)",
                    command = CMD_ENABLE_RDP,
                    onCopy = { copyCommand("RDP setup commands", CMD_ENABLE_RDP) }
                )
            }

            // Verification Checklist
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NvidiaCard,
                    border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = NvidiaGreen, modifier = Modifier.size(18.dp))
                            Text("Verification Checklist", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        ChecklistRow("NVIDIA Game Ready driver updated & nvidia-smi works", checkDriver) { checkDriver = it }
                        ChecklistRow("Tailscale signed in on Windows PC & Android phone", checkTailscale) { checkTailscale = it }
                        ChecklistRow("Moonlight paired once using 4-digit PIN on port 47990", checkMoonlightPaired) { checkMoonlightPaired = it }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isHostOnline) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.padding(horizontal = 12.dp).size(20.dp)
                            )
                            Text(
                                text = if (isHostOnline) "Live Sunshine probe passed (Verified!)" else "Run 'Save & Test PC' above to verify live host",
                                color = if (isHostOnline) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Honest platform note
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0D1412),
                    border = BorderStroke(0.8.dp, NvidiaGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = NvidiaGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Play Verse never simulates a fake Windows PC or claims software is installed without probing your real host. Everything runs at $0/mo on your own licensed Windows PC; never expose raw port 3389 directly to the public internet—use Tailscale.",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, modifier = Modifier.weight(0.42f))
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.58f))
    }
}

@Composable
private fun CommandCopyCard(
    title: String,
    command: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NvidiaCard,
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("copy_cmd_${title.take(2).trim()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy $title",
                        tint = NvidiaGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF050807),
                border = BorderStroke(0.6.dp, NvidiaGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onCopy)
            ) {
                Text(
                    text = command,
                    color = Color(0xFFBBF7D0),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = NvidiaGreen,
                checkmarkColor = Color.Black,
                uncheckedColor = Color.White.copy(alpha = 0.5f)
            )
        )
        Text(
            text = label,
            color = if (checked) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
