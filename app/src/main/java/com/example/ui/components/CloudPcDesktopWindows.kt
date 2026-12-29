package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcAppCatalog
import com.example.data.cloudpc.CloudPcAppCategory
import com.example.data.cloudpc.CloudPcAppItem
import com.example.data.cloudpc.CloudPcInputDeviceStatus
import com.example.data.cloudpc.CloudPcStagedFile
import com.example.data.cloudpc.CloudPcWindowState
import com.example.data.cloudpc.CloudPcWindowType
import com.example.data.cloudpc.WindowDisplayMode

private val WindowSurfaceColor = Color(0xF50F1125)
private val WindowHeaderBg = Color(0xFF161936)

@Composable
fun CloudPcWindowFrame(
    window: CloudPcWindowState,
    isFocused: Boolean,
    allowDragAndResize: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onSplitSnap: () -> Unit,
    onClose: () -> Unit,
    onMove: (dxDp: Float, dyDp: Float) -> Unit,
    onResize: (dwDp: Float, dhDp: Float) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val accent = Color(window.type.accentHex)
    val borderBrush = if (isFocused) {
        Brush.linearGradient(listOf(RealCloudBlue, RealCloudPurple))
    } else {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.12f)))
    }
    val shape = if (window.displayMode == WindowDisplayMode.MAXIMIZED) RoundedCornerShape(0.dp) else RoundedCornerShape(14.dp)

    Surface(
        shape = shape,
        color = WindowSurfaceColor,
        border = BorderStroke(if (isFocused) 1.2.dp else 0.8.dp, borderBrush),
        tonalElevation = if (isFocused) 8.dp else 2.dp,
        modifier = modifier
            .clickable(onClick = onFocus)
            .testTag("window_frame_${window.type.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Windows 11-style Title Bar (draggable in floating mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(WindowHeaderBg)
                        .then(
                            if (allowDragAndResize && window.displayMode == WindowDisplayMode.NORMAL) {
                                Modifier.pointerInput(window.type) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        onFocus()
                                        with(density) {
                                            onMove(dragAmount.x.toDp().value, dragAmount.y.toDp().value)
                                        }
                                    }
                                }
                            } else Modifier
                        )
                        .padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(window.type.icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = window.type.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (allowDragAndResize) {
                        IconButton(onClick = onSplitSnap, modifier = Modifier.testTag("win_split_${window.type.id}")) {
                            Icon(Icons.Rounded.ViewColumn, contentDescription = "Split screen", tint = Color(0xFFA5B4FC), modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(onClick = onMinimize, modifier = Modifier.testTag("win_min_${window.type.id}")) {
                        Icon(Icons.Rounded.Minimize, contentDescription = "Minimize", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onToggleMaximize, modifier = Modifier.testTag("win_max_${window.type.id}")) {
                        Icon(
                            if (window.displayMode == WindowDisplayMode.MAXIMIZED) Icons.Rounded.FilterNone else Icons.Rounded.OpenInFull,
                            contentDescription = if (window.displayMode == WindowDisplayMode.MAXIMIZED) "Restore" else "Maximize",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("win_close_${window.type.id}")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close window", tint = Color(0xFFFCA5A5), modifier = Modifier.size(17.dp))
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
            }

            // Bottom-right resize grip in floating mode
            if (allowDragAndResize && window.displayMode == WindowDisplayMode.NORMAL) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .pointerInput(window.type) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onFocus()
                                with(density) {
                                    onResize(dragAmount.x.toDp().value, dragAmount.y.toDp().value)
                                }
                            }
                        }
                        .padding(5.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(RealCloudPurple.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun FileExplorerWindowContent(
    stagedFiles: List<CloudPcStagedFile>,
    hasConnectedPc: Boolean,
    onPickFile: () -> Unit,
    onRemoveFile: (String) -> Unit,
    onCopyFileName: (String) -> Unit,
    onOpenRemotePc: () -> Unit
) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text("This PC › Cloud Storage & Transfer", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (hasConnectedPc) "Stage files for your remote Windows PC session" else "Connect a real Windows PC to transfer files remotely",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
            Button(
                onClick = onPickFile,
                colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue, contentColor = Color.White),
                modifier = Modifier.height(48.dp).testTag("file_explorer_pick_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Select File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (stagedFiles.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.04f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(28.dp))
                    Text("No files staged yet", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Use Android's zero-permission picker to stage documents, media, or code files for transfer through Microsoft RDP or NICE DCV.",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 11.sp
                    )
                    if (!hasConnectedPc) {
                        OutlinedButton(onClick = onOpenRemotePc, modifier = Modifier.height(48.dp)) {
                            Text("Configure Remote Windows PC", color = Color(0xFF93C5FD), fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            stagedFiles.forEach { file ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.displayName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${formatFileSize(file.sizeBytes)} • ${file.mimeType} • ${file.addedAtLabel}",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onCopyFileName(file.displayName) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy file name", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onRemoveFile(file.uriString) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove staged file", tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppsLauncherWindowContent(
    hasConnectedPc: Boolean,
    agentOnline: Boolean = false,
    installedApps: List<String> = emptyList(),
    onLaunchApp: (CloudPcAppItem) -> Unit,
    onInstallApp: (CloudPcAppItem) -> Unit = {},
    onCopyCommand: (label: String, command: String) -> Unit
) {
    val installableIds = remember {
        setOf("chrome", "edge", "vscode", "visual_studio", "steam", "vlc", "git", "nodejs", "python", "ffmpeg", "gimp", "audacity", "davinci_resolve")
    }
    var selectedCategory by remember { mutableStateOf<CloudPcAppCategory?>(null) }
    val apps = remember(selectedCategory) {
        if (selectedCategory == null) CloudPcAppCatalog.allApps
        else CloudPcAppCatalog.allApps.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = when {
                agentOnline -> "Windows Host Agent online — live installed software detected. Tap Install for allow-listed winget packages."
                hasConnectedPc -> "Launch apps on your real remote Windows PC or copy the command to run inside your session."
                else -> "Real Windows software requires a connected remote Windows 10/11 PC. Web apps & Steam Link open directly; Windows apps open your PC setup."
            },
            color = when {
                agentOnline -> Color(0xFF86EFAC)
                hasConnectedPc -> Color(0xFF93C5FD)
                else -> Color(0xFFFCD34D)
            },
            fontSize = 11.sp
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudBlue, selectedLabelColor = Color.White)
            )
            CloudPcAppCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RealCloudPurple, selectedLabelColor = Color.White)
                )
            }
        }

        apps.forEach { app ->
            val isInstalledOnHost = installedApps.contains(app.id)
            val canRemoteInstall = agentOnline && !isInstalledOnHost && app.id in installableIds
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = BorderStroke(
                    0.8.dp,
                    if (isInstalledOnHost) Color(0xFF4ADE80).copy(alpha = 0.7f) else app.accent.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onLaunchApp(app) }
                    .testTag("apps_item_${app.id}")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(app.accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(app.icon, contentDescription = app.name, tint = app.accent, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(app.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (isInstalledOnHost) {
                                Text(
                                    "INSTALLED",
                                    color = Color(0xFF4ADE80),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text(app.subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    }
                    if (canRemoteInstall) {
                        OutlinedButton(
                            onClick = { onInstallApp(app) },
                            border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.65f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Install", color = Color(0xFF86EFAC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (app.windowsCommand.isNotBlank()) {
                        IconButton(onClick = { onCopyCommand(app.name, app.windowsCommand) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Windows launch command", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                        }
                    }
                    Icon(Icons.Rounded.Launch, contentDescription = "Launch ${app.name}", tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamingHubWindowContent(
    steamSummary: String,
    inputDevices: CloudPcInputDeviceStatus,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onOpenNvidiaPcHost: () -> Unit,
    onCopyCommand: (label: String, command: String) -> Unit
) {
    val games = remember {
        CloudPcAppCatalog.allApps.filter { it.category == CloudPcAppCategory.GAMING }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = RealCloudBlue.copy(alpha = 0.14f),
            border = BorderStroke(0.9.dp, RealCloudBlue.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Real GPU PC Gaming & Steam", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(steamSummary, color = Color(0xFFBAE6FD), fontSize = 11.sp)
                Text(
                    "Controller: ${if (inputDevices.hasGamepad) "Bluetooth Gamepad Connected" else "No gamepad detected"} • Mouse: ${if (inputDevices.hasMouse) "Connected" else "Touch"}",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 10.sp
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onLaunchSteamLink, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)), modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Steam Link", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onLaunchMoonlight, colors = ButtonDefaults.buttonColors(containerColor = RealCloudPurple), modifier = Modifier.height(48.dp)) {
                        Text("Moonlight", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenNvidiaPcHost, modifier = Modifier.height(48.dp)) {
                        Text("NVIDIA PC Host", color = Color(0xFF93C5FD), fontSize = 11.sp)
                    }
                }
            }
        }
        games.forEach { game ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = BorderStroke(0.8.dp, game.accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(game.icon, contentDescription = game.name, tint = game.accent, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(game.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(game.subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { onCopyCommand(game.name, game.windowsCommand) }, modifier = Modifier.height(48.dp)) {
                        Text("Copy URI", color = Color(0xFF93C5FD), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CodingDevWindowContent(
    hasConnectedPc: Boolean,
    onCopyCommand: (label: String, command: String) -> Unit,
    onOpenRemotePc: () -> Unit
) {
    val devCmds = listOf(
        "Install VS Code" to "winget install Microsoft.VisualStudioCode",
        "Install Git" to "winget install Git.Git",
        "Install Node.js LTS" to "winget install OpenJS.NodeJS.LTS",
        "Install Python 3" to "winget install Python.Python.3.12",
        "Open Windows Terminal" to "start wt"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Code, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
            Text("Windows Coding & Dev Environment", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            if (hasConnectedPc) "Copy any command below and run it inside PowerShell/Windows Terminal on your connected remote Windows PC."
            else "Connect a real Windows 10/11 PC to install and run VS Code, Visual Studio, Terminal, web servers, and app SDKs.",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp
        )
        devCmds.forEach { (label, cmd) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0A0F1D),
                border = BorderStroke(0.7.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(cmd, color = Color(0xFF6EE7B7), fontSize = 10.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onCopyCommand(label, cmd) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        if (!hasConnectedPc) {
            Button(onClick = onOpenRemotePc, colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Connect Real Windows PC", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MediaStudioWindowContent(
    hasConnectedPc: Boolean,
    onLaunchUrl: (String) -> Unit,
    onCopyCommand: (label: String, command: String) -> Unit,
    onPickFile: () -> Unit
) {
    val mediaCmds = listOf(
        "Install DaVinci Resolve / Video Editor" to "winget install BlackmagicDesign.DaVinciResolve",
        "Install VLC Media Player" to "winget install VideoLAN.VLC",
        "Install Audacity (Audio Editing)" to "winget install Audacity.Audacity",
        "Install FFmpeg (File Conversion)" to "winget install Gyan.FFmpeg",
        "Install GIMP (Image Editing)" to "winget install GIMP.GIMP"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Movie, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(22.dp))
            Text("Video, Audio & Image Studio", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            if (hasConnectedPc) "Run GPU-accelerated editing and conversion directly on your remote Windows PC."
            else "Real video/image editing runs on your connected GPU Windows PC. YouTube opens live now.",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onLaunchUrl("https://www.youtube.com") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Open YouTube", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = onPickFile, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Stage Media File", color = Color(0xFFF9A8D4), fontSize = 11.sp)
            }
        }
        mediaCmds.forEach { (label, cmd) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.04f),
                border = BorderStroke(0.7.dp, Color(0xFFEC4899).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(cmd, color = Color(0xFFF9A8D4), fontSize = 9.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onCopyCommand(label, cmd) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long?): String {
    if (bytes == null || bytes < 0) return "Unknown size"
    return when {
        bytes >= 1_048_576L -> "${"%.1f".format(bytes / 1_048_576.0)} MB"
        bytes >= 1024L -> "${"%.1f".format(bytes / 1024.0)} KB"
        else -> "$bytes B"
    }
}
