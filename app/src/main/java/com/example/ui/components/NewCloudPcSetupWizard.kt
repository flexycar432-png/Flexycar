package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CreateCloudPcRequest
import com.example.data.cloudpc.RemoteProtocol
import com.example.data.cloudpc.WindowsVersion
import kotlinx.coroutines.delay

enum class NewCloudPcSetupStep {
    WELCOME,
    OS_SELECT,
    RESOLUTION,
    HARDWARE,
    STORAGE,
    REGION,
    REVIEW_CREATE,
    CONNECTING,
    STARTING_WINDOWS
}

data class NewCloudPcSetupSpec(
    val pcName: String,
    val windowsVersion: WindowsVersion,
    val resolution: String,
    val cpuCores: Int,
    val ramGb: Int,
    val gpuTier: String,
    val storageGb: Int,
    val regionLabel: String,
    val regionCode: String,
    val protocol: RemoteProtocol = RemoteProtocol.MOONLIGHT
) {
    fun toCreateRequest(ownerTag: String): CreateCloudPcRequest = CreateCloudPcRequest(
        name = pcName.ifBlank { "My ${windowsVersion.label} Cloud PC" },
        windowsVersion = windowsVersion,
        cpuCores = cpuCores,
        ramGb = ramGb,
        gpuTier = gpuTier,
        storageGb = storageGb,
        bandwidthMbps = if (resolution == "2560x1440") 50 else if (resolution == "1920x1080") 30 else 15,
        protocol = protocol,
        ownerTag = ownerTag
    )
}

private data class HardwarePreset(val title: String, val cpu: Int, val ram: Int, val gpu: String, val note: String)
private data class RegionChoice(val code: String, val label: String, val note: String)

private val hardwarePresets = listOf(
    HardwarePreset("Balanced Desktop", 4, 16, "Standard Virtual GPU", "Browsing, Office, coding & light apps"),
    HardwarePreset("Gaming & Creator RTX", 8, 32, "NVIDIA T4 / RTX Class", "Steam, GTA V, Forza Horizon & video editing"),
    HardwarePreset("Pro Studio GPU", 16, 64, "A10G / L4 Cloud GPU", "Heavy 4K editing, Visual Studio & AAA gaming")
)

private val regionChoices = listOf(
    RegionChoice("ap-south-1", "Mumbai (India)", "Lowest latency for South Asia / Nepal"),
    RegionChoice("ap-southeast-1", "Singapore", "Fast Asia-Pacific routing"),
    RegionChoice("eu-central-1", "Frankfurt (Europe)", "Central EU datacenter"),
    RegionChoice("us-east-1", "N. Virginia (USA)", "Broadest GPU availability")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewCloudPcSetupWizard(
    defaultWindows: WindowsVersion,
    ownerTag: String,
    isBackendConfigured: Boolean,
    onExit: () -> Unit,
    onOpenBackendConfig: () -> Unit,
    onAttemptCreateRealPc: (NewCloudPcSetupSpec, (Boolean, String?) -> Unit) -> Unit,
    onEnterDesktop: (NewCloudPcSetupSpec, realConnected: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(NewCloudPcSetupStep.WELCOME) }
    var windowsVersion by remember { mutableStateOf(defaultWindows) }
    var resolution by remember { mutableStateOf("1920x1080") }
    var selectedPresetIdx by remember { mutableIntStateOf(1) }
    var storageGb by remember { mutableIntStateOf(250) }
    var selectedRegion by remember { mutableStateOf(regionChoices.first()) }
    var pcName by remember { mutableStateOf("My ${defaultWindows.label} PC") }
    var connectError by remember { mutableStateOf<String?>(null) }
    var realConnected by remember { mutableStateOf(false) }

    val preset = hardwarePresets[selectedPresetIdx]
    val spec = NewCloudPcSetupSpec(
        pcName = pcName.trim(),
        windowsVersion = windowsVersion,
        resolution = resolution,
        cpuCores = preset.cpu,
        ramGb = preset.ram,
        gpuTier = preset.gpu,
        storageGb = storageGb,
        regionLabel = selectedRegion.label,
        regionCode = selectedRegion.code
    )

    // Automatically run real backend check on CONNECTING step
    LaunchedEffect(step) {
        if (step == NewCloudPcSetupStep.CONNECTING) {
            connectError = null
            if (isBackendConfigured) {
                onAttemptCreateRealPc(spec) { ok, err ->
                    if (ok) {
                        realConnected = true
                        step = NewCloudPcSetupStep.STARTING_WINDOWS
                    } else {
                        realConnected = false
                        connectError = err ?: "Could not reach remote Windows infrastructure."
                    }
                }
            } else {
                delay(900L)
                realConnected = false
                connectError = "Remote Windows backend is not configured yet. Connect your HTTPS backend to launch a live Windows PC, or continue to the interactive setup preview."
            }
        } else if (step == NewCloudPcSetupStep.STARTING_WINDOWS) {
            delay(1800L)
            onEnterDesktop(spec, realConnected)
        }
    }

    val interactiveSteps = listOf(
        NewCloudPcSetupStep.WELCOME,
        NewCloudPcSetupStep.OS_SELECT,
        NewCloudPcSetupStep.RESOLUTION,
        NewCloudPcSetupStep.HARDWARE,
        NewCloudPcSetupStep.STORAGE,
        NewCloudPcSetupStep.REGION,
        NewCloudPcSetupStep.REVIEW_CREATE
    )
    val stepIndex = interactiveSteps.indexOf(step)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1433), Color(0xFF0B0E24), Color(0xFF1A1038))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x553B82F6), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.25f),
                        radius = size.maxDimension * 0.65f
                    ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(size.width * 0.25f, size.height * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x448B5CF6), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.78f),
                        radius = size.maxDimension * 0.6f
                    ),
                    radius = size.maxDimension * 0.6f,
                    center = Offset(size.width * 0.8f, size.height * 0.78f)
                )
            }
            .statusBarsPadding()
            .testTag("new_cloud_pc_setup_wizard"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xE810142D),
            border = BorderStroke(1.dp, RealCloudBlue.copy(alpha = 0.45f)),
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row with back/exit
                if (step != NewCloudPcSetupStep.STARTING_WINDOWS) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = {
                            if (stepIndex > 0) step = interactiveSteps[stepIndex - 1]
                            else if (step == NewCloudPcSetupStep.CONNECTING) step = NewCloudPcSetupStep.REVIEW_CREATE
                            else onExit()
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        if (stepIndex >= 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                interactiveSteps.forEachIndexed { idx, _ ->
                                    Box(
                                        modifier = Modifier
                                            .height(5.dp)
                                            .width(if (idx == stepIndex) 20.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(if (idx <= stepIndex) RealCloudBlue else Color.White.copy(alpha = 0.18f))
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onOpenBackendConfig) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Configure backend", tint = Color(0xFFC4B5FD))
                        }
                    }
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "oobe_step"
                ) { currentStep ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (currentStep) {
                            NewCloudPcSetupStep.WELCOME -> {
                                Win11LogoMark(modifier = Modifier.size(64.dp))
                                Text("Welcome to New Cloud PC", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                Text(
                                    "Let's configure your personal Windows 11/10 cloud computer for gaming, coding, browsing, video editing, and daily PC tasks.",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    if (isBackendConfigured) "Remote backend configured — ready to provision." else "Remote backend not connected yet — you can complete setup preview or configure your backend anytime.",
                                    color = if (isBackendConfigured) Color(0xFF86EFAC) else Color(0xFFFCD34D),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { step = NewCloudPcSetupStep.OS_SELECT },
                                    colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("oobe_get_started_btn")
                                ) {
                                    Text("Get Started", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            NewCloudPcSetupStep.OS_SELECT -> {
                                Icon(Icons.Rounded.Computer, contentDescription = null, tint = RealCloudBlue, modifier = Modifier.size(36.dp))
                                Text("Choose your Windows OS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                WindowsVersion.entries.forEach { ver ->
                                    SelectOptionCard(
                                        title = ver.label,
                                        subtitle = if (ver == WindowsVersion.WINDOWS_11) "Modern desktop, centered Start, best for cloud apps & gaming" else "Classic layout for legacy Windows software compatibility",
                                        selected = windowsVersion == ver,
                                        onClick = { windowsVersion = ver; pcName = "My ${ver.label} PC" }
                                    )
                                }
                                NextStepButton("Continue") { step = NewCloudPcSetupStep.RESOLUTION }
                            }

                            NewCloudPcSetupStep.RESOLUTION -> {
                                Icon(Icons.Rounded.DisplaySettings, contentDescription = null, tint = RealCloudPurple, modifier = Modifier.size(36.dp))
                                Text("Display Resolution", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                listOf(
                                    "1280x720" to "HD — Lowest bandwidth (15 Mbps)",
                                    "1920x1080" to "Full HD — Crisp gaming & coding (30 Mbps)",
                                    "2560x1440" to "QHD — Best for large screens & editing (50 Mbps)"
                                ).forEach { (res, note) ->
                                    SelectOptionCard(
                                        title = res,
                                        subtitle = note,
                                        selected = resolution == res,
                                        onClick = { resolution = res }
                                    )
                                }
                                NextStepButton("Continue") { step = NewCloudPcSetupStep.HARDWARE }
                            }

                            NewCloudPcSetupStep.HARDWARE -> {
                                Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(36.dp))
                                Text("Choose PC Configuration", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                hardwarePresets.forEachIndexed { idx, p ->
                                    SelectOptionCard(
                                        title = "${p.title} • ${p.cpu} vCPU / ${p.ram} GB RAM",
                                        subtitle = "${p.gpu} — ${p.note}",
                                        selected = selectedPresetIdx == idx,
                                        onClick = { selectedPresetIdx = idx }
                                    )
                                }
                                NextStepButton("Continue") { step = NewCloudPcSetupStep.STORAGE }
                            }

                            NewCloudPcSetupStep.STORAGE -> {
                                Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(36.dp))
                                Text("Persistent SSD Storage", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Your files, installed apps, and Steam games persist across sessions.", color = Color(0xFFCBD5E1), fontSize = 12.sp, textAlign = TextAlign.Center)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(120, 250, 500, 1000).forEach { gb ->
                                        val selected = storageGb == gb
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) RealCloudBlue.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(1.dp, if (selected) RealCloudBlue else Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .width(110.dp)
                                                .height(54.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { storageGb = gb }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("$gb GB SSD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                                NextStepButton("Continue") { step = NewCloudPcSetupStep.REGION }
                            }

                            NewCloudPcSetupStep.REGION -> {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(36.dp))
                                Text("Select Cloud Region", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                regionChoices.forEach { r ->
                                    SelectOptionCard(
                                        title = r.label,
                                        subtitle = "${r.code} — ${r.note}",
                                        selected = selectedRegion.code == r.code,
                                        onClick = { selectedRegion = r }
                                    )
                                }
                                NextStepButton("Review Configuration") { step = NewCloudPcSetupStep.REVIEW_CREATE }
                            }

                            NewCloudPcSetupStep.REVIEW_CREATE -> {
                                Text("Ready to Create Cloud PC", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = pcName,
                                    onValueChange = { pcName = it },
                                    label = { Text("Cloud PC Name") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RealCloudBlue,
                                        focusedLabelColor = RealCloudBlue,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(0.8.dp, RealCloudPurple.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        SummaryLine("OS", spec.windowsVersion.label)
                                        SummaryLine("Display", spec.resolution)
                                        SummaryLine("Compute", "${spec.cpuCores} vCPU • ${spec.ramGb} GB RAM")
                                        SummaryLine("GPU", spec.gpuTier)
                                        SummaryLine("Storage", "${spec.storageGb} GB Persistent SSD")
                                        SummaryLine("Region", "${spec.regionLabel} (${spec.regionCode})")
                                        SummaryLine("Owner", ownerTag.ifBlank { "Cloud PC User" })
                                    }
                                }
                                Button(
                                    onClick = { step = NewCloudPcSetupStep.CONNECTING },
                                    colors = ButtonDefaults.buttonColors(containerColor = RealCloudPurple),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("oobe_create_cloud_pc_btn")
                                ) {
                                    Text("Create Cloud PC", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                            }

                            NewCloudPcSetupStep.CONNECTING -> {
                                Win11LogoMark(modifier = Modifier.size(56.dp))
                                if (connectError == null) {
                                    CircularProgressIndicator(color = RealCloudBlue, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
                                    Text("Connecting to remote Windows PC...", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("Verifying real cloud infrastructure in ${selectedRegion.label}", color = Color(0xFF93C5FD), fontSize = 12.sp, textAlign = TextAlign.Center)
                                } else {
                                    Text("Remote PC Not Connected", color = Color(0xFFFDE68A), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(connectError.orEmpty(), color = Color(0xFFE2E8F0), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    Button(
                                        onClick = onOpenBackendConfig,
                                        colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Configure Real Backend", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { step = NewCloudPcSetupStep.STARTING_WINDOWS },
                                        border = BorderStroke(1.dp, RealCloudPurple.copy(alpha = 0.8f)),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("oobe_enter_preview_btn")
                                    ) {
                                        Text("Open Setup Preview Desktop", color = Color(0xFFE9D5FF), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            NewCloudPcSetupStep.STARTING_WINDOWS -> {
                                Spacer(modifier = Modifier.height(16.dp))
                                Win11LogoMark(modifier = Modifier.size(72.dp))
                                Text(
                                    text = "Starting ${windowsVersion.label}...",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                                Text(
                                    text = if (realConnected) "Remote desktop handshake complete" else "Loading interactive desktop preview (not connected to remote host)",
                                    color = Color(0xFF93C5FD),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Win11LogoMark(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFF38BDF8), RoundedCornerShape(3.dp)))
            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFF3B82F6), RoundedCornerShape(3.dp)))
        }
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFF6366F1), RoundedCornerShape(3.dp)))
            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFF8B5CF6), RoundedCornerShape(3.dp)))
        }
    }
}

@Composable
private fun SelectOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RealCloudBlue.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(if (selected) 1.4.dp else 0.8.dp, if (selected) RealCloudBlue else Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp)
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(alpha = 0.62f), fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun NextStepButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
