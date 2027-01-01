package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcStagedFile
import com.example.data.cloudpc.RealCloudPcInstance

private data class ExplorerFolder(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

private val ThisPcFolders = listOf(
    ExplorerFolder("3d_objects", "3D Objects", Icons.Rounded.ViewInAr, Color(0xFF38BDF8)),
    ExplorerFolder("desktop", "Desktop", Icons.Rounded.DesktopWindows, Color(0xFF60A5FA)),
    ExplorerFolder("documents", "Documents", Icons.Rounded.Description, Color(0xFF94A3B8)),
    ExplorerFolder("downloads", "Downloads", Icons.Rounded.Download, Color(0xFF4ADE80)),
    ExplorerFolder("music", "Music", Icons.Rounded.MusicNote, Color(0xFF3B82F6)),
    ExplorerFolder("pictures", "Pictures", Icons.Rounded.Image, Color(0xFF06B6D4)),
    ExplorerFolder("videos", "Videos", Icons.Rounded.Movie, Color(0xFFA855F7))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThisPcFileExplorerContent(
    stagedFiles: List<CloudPcStagedFile>,
    primaryInstance: RealCloudPcInstance?,
    isDarkMode: Boolean,
    accentColor: Color,
    onPickFile: () -> Unit,
    onRemoveFile: (String) -> Unit,
    onCopyFileName: (String) -> Unit,
    onOpenRemotePc: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenWinlator: () -> Unit = {}
) {
    var activeRibbonTab by remember { mutableStateOf("Computer") }
    var activeLocation by remember { mutableStateOf("This PC") }
    var searchQuery by remember { mutableStateOf("") }

    val bg = if (isDarkMode) Color(0xFF141826) else Color(0xFFF3F6FA)
    val surface = if (isDarkMode) Color(0xFF1B2133) else Color.White
    val border = if (isDarkMode) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D7E2)
    val textPrimary = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    val filteredFiles = remember(stagedFiles, searchQuery) {
        if (searchQuery.isBlank()) stagedFiles
        else stagedFiles.filter { it.displayName.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .testTag("this_pc_explorer_root")
    ) {
        // Ribbon Tabs (File | Computer | View)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surface)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("File", "Computer", "View").forEach { tab ->
                val selected = activeRibbonTab == tab
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (selected) accentColor.copy(alpha = 0.2f) else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { activeRibbonTab = tab }
                        .testTag("explorer_ribbon_${tab.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = tab,
                            color = if (selected) accentColor else textMuted,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Ribbon Action Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDarkMode) Color(0xFF171C2C) else Color(0xFFEAF0F7))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (activeRibbonTab) {
                "File" -> {
                    RibbonAction(Icons.Rounded.Add, "Stage File", accentColor, textPrimary, onPickFile)
                    RibbonAction(Icons.Rounded.FolderOpen, "This PC", Color(0xFFF59E0B), textPrimary) { activeLocation = "This PC" }
                    RibbonAction(Icons.Rounded.Settings, "Open Settings", accentColor, textPrimary, onOpenSettings)
                }
                "View" -> {
                    RibbonAction(Icons.Rounded.Refresh, "Refresh", accentColor, textPrimary) { activeLocation = "This PC" }
                    RibbonAction(Icons.Rounded.Storage, "Disk Info", Color(0xFF4ADE80), textPrimary, onOpenStorage)
                    RibbonAction(Icons.Rounded.Info, "Properties", Color(0xFF94A3B8), textPrimary) { activeLocation = "This PC" }
                }
                else -> {
                    RibbonAction(Icons.Rounded.Info, "Properties", Color(0xFF60A5FA), textPrimary, onOpenStorage)
                    RibbonAction(Icons.Rounded.FolderOpen, "Open", Color(0xFFF59E0B), textPrimary, onPickFile)
                    RibbonAction(Icons.Rounded.DriveFileRenameOutline, "Rename", Color(0xFF94A3B8), textPrimary) {
                        stagedFiles.firstOrNull()?.let { onCopyFileName(it.displayName) }
                    }
                    RibbonAction(Icons.Rounded.SportsEsports, "Winlator", Color(0xFF22C55E), textPrimary, onOpenWinlator)
                    RibbonAction(Icons.Rounded.Cloud, "Connect PC", Color(0xFF38BDF8), textPrimary, onOpenRemotePc)
                    RibbonAction(Icons.Rounded.Settings, "Open Settings", accentColor, textPrimary, onOpenSettings)
                }
            }
        }

        HorizontalDivider(color = border)

        // Address Bar + Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surface)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = { activeLocation = "This PC" }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = textMuted, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { activeLocation = "This PC" }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", tint = textMuted, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { activeLocation = "This PC" }) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up to This PC", tint = textMuted, modifier = Modifier.size(18.dp))
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = bg,
                border = BorderStroke(0.8.dp, border),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Computer, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (activeLocation == "This PC") "This PC" else "This PC › $activeLocation",
                        color = textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Access Strip (Sidebar equivalent for portrait screens)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val navItems = listOf(
                Triple("Quick access", Icons.Rounded.Star, Color(0xFFFBBF24)),
                Triple("OneDrive", Icons.Rounded.Cloud, Color(0xFF38BDF8)),
                Triple("This PC", Icons.Rounded.Computer, accentColor),
                Triple("Desktop", Icons.Rounded.DesktopWindows, Color(0xFF60A5FA)),
                Triple("Documents", Icons.Rounded.Description, Color(0xFF94A3B8)),
                Triple("Downloads", Icons.Rounded.Download, Color(0xFF4ADE80)),
                Triple("Pictures", Icons.Rounded.Image, Color(0xFF06B6D4)),
                Triple("Videos", Icons.Rounded.Movie, Color(0xFFA855F7))
            )
            navItems.forEach { (name, icon, tint) ->
                val selected = activeLocation == name
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) accentColor.copy(alpha = 0.2f) else surface,
                    border = BorderStroke(0.8.dp, if (selected) accentColor else border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { activeLocation = name }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                        Text(name, color = textPrimary, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search $activeLocation...", fontSize = 11.sp, color = textMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = textMuted, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = border,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Folders (7)
            Text("Folders (7)", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ThisPcFolders.forEach { folder ->
                    val selected = activeLocation == folder.label
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accentColor.copy(alpha = 0.16f) else surface,
                        border = BorderStroke(0.8.dp, if (selected) accentColor else border),
                        modifier = Modifier
                            .width(102.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeLocation = folder.label }
                            .testTag("explorer_folder_${folder.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(22.dp))
                            Text(
                                folder.label,
                                color = textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Devices and drives (3)
            Text("Devices and drives (3)", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            val hw = primaryInstance?.hardware
            val usedGb = hw?.storageUsedGb
            val totalGb = hw?.storageTotalGb ?: 0
            val ratio = if (usedGb != null && totalGb > 0) (usedGb / totalGb).coerceIn(0f, 1f) else null

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriveCard(
                    label = "Local Disk (C:)",
                    subtitle = if (totalGb > 0) "${usedGb?.let { "${"%.0f".format(it)} / " } ?: ""}$totalGb GB" else "Connect PC for live size",
                    ratio = ratio,
                    accent = accentColor,
                    surface = surface,
                    border = border,
                    textPrimary = textPrimary,
                    textMuted = textMuted,
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenStorage)
                )
                DriveCard(
                    label = "Cloud Drive (D:)",
                    subtitle = "${stagedFiles.size} staged transfer file(s)",
                    ratio = null,
                    accent = Color(0xFF4ADE80),
                    surface = surface,
                    border = border,
                    textPrimary = textPrimary,
                    textMuted = textMuted,
                    modifier = Modifier.weight(1f).clickable(onClick = onPickFile)
                )
            }
            DriveCard(
                label = "Winlator (Z: Wine Container)",
                subtitle = "Real x86 / Box64 APK launcher & .EXE setup",
                ratio = null,
                accent = Color(0xFF22C55E),
                surface = surface,
                border = border,
                textPrimary = textPrimary,
                textMuted = textMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenWinlator)
                    .testTag("explorer_winlator_drive_card")
            )

            // Details Bar (DESKTOP-PC info from Screenshot 2)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = surface,
                border = BorderStroke(0.8.dp, border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Computer, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(primaryInstance?.name ?: "DESKTOP-CLOUDPC", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (hw != null) "${hw.cpuCores} vCPU • ${hw.ramTotalGb} GB RAM • ${hw.gpuModel}" else "Workgroup: WORKGROUP • Connect backend for live hardware",
                            color = textMuted,
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Real File Transfer Staging List
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Files in $activeLocation", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onPickFile,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                    modifier = Modifier.height(40.dp).testTag("file_explorer_pick_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (filteredFiles.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = surface,
                    border = BorderStroke(0.7.dp, border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No files staged in this view", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Pick any document, video, or code file with Android's zero-permission picker to stage for your remote Windows PC.",
                            color = textMuted,
                            fontSize = 10.sp
                        )
                        if (primaryInstance == null) {
                            OutlinedButton(onClick = onOpenRemotePc, modifier = Modifier.height(42.dp)) {
                                Text("Connect Remote Windows PC", color = accentColor, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                filteredFiles.forEach { file ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = surface,
                        border = BorderStroke(0.7.dp, border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.displayName, color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${file.mimeType} • ${file.addedAtLabel}",
                                    color = textMuted,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onCopyFileName(file.displayName) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy file name", tint = accentColor, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onRemoveFile(file.uriString) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove file", tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun RibbonAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(label, color = textColor, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun DriveCard(
    label: String,
    subtitle: String,
    ratio: Float?,
    accent: Color,
    surface: Color,
    border: Color,
    textPrimary: Color,
    textMuted: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = surface,
        border = BorderStroke(0.8.dp, border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Storage, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Text(label, color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (ratio != null) {
                LinearProgressIndicator(
                    progress = { ratio },
                    color = accent,
                    trackColor = border,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                )
            }
            Text(subtitle, color = textMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
