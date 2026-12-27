package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity

/**
 * Windows 11 24H2/25H2 Start Menu combining:
 * - Rounded top Search bar
 * - Pinned apps grid with Show all / All apps > toggle
 * - Recommended recent items & GTA V quick launch
 * - Category cards (Productivity, Games, Utilities & Tools, Creative)
 * - Alphabetical All Apps view with More / ⋮ context menu (Pin to Start, Pin to Taskbar, App settings)
 * - Bottom user profile bar with Folder, Settings, Close All & Power/Exit PC
 */
@Composable
internal fun Windows11StartMenu(
    palette: WinPalette,
    userName: String,
    systemIcons: List<DesktopSystemIcon>,
    pinnedStartIds: List<String>,
    pinnedTaskbarWindows: List<DesktopWindow>,
    recentFiles: List<DesktopUserItem>,
    featuredGames: List<GameEntity>,
    openWindowCount: Int,
    recycleCount: Int,
    onTogglePinStart: (String) -> Unit,
    onTogglePinTaskbar: (DesktopWindow) -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenFile: (DesktopUserItem) -> Unit,
    onLaunchGame: (GameEntity) -> Unit,
    onOpenFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseAllWindows: () -> Unit,
    onExitPc: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }
    var menuForAppId by remember { mutableStateOf<String?>(null) }

    val pinnedApps = remember(systemIcons, pinnedStartIds) {
        val byId = systemIcons.associateBy { it.id }
        pinnedStartIds.mapNotNull { byId[it] }.ifEmpty { systemIcons }
    }
    val filteredApps = remember(systemIcons, query) {
        if (query.isBlank()) systemIcons.sortedBy { it.label.lowercase() }
        else systemIcons.filter { it.label.contains(query, true) }.sortedBy { it.label.lowercase() }
    }
    val groupedByCategory = remember(systemIcons) {
        systemIcons.groupBy { it.category }
    }

    Surface(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(0.84f)
            .heightIn(max = 315.dp)
            .padding(bottom = 6.dp)
            .testTag("win11_start_menu"),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Search Bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search for apps, settings, and documents", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(16.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .height(48.dp)
            )

            // Body Content
            if (showAllApps || query.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (query.isNotBlank()) "Search results (${filteredApps.size})" else "All apps",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    if (showAllApps && query.isBlank()) {
                        TextButton(onClick = { showAllApps = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Back", fontSize = 10.sp)
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(filteredApps, key = { "allapp_${it.id}" }) { app ->
                        val isPinnedStart = app.id in pinnedStartIds
                        val isPinnedBar = app.window != null && app.window in pinnedTaskbarWindows
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { app.onOpen() }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    PcAppIcon(app.iconId, size = 22.dp, hasTrash = recycleCount > 0)
                                    Column {
                                        Text(app.label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                        Text(app.category, fontSize = 9.sp, color = palette.textSecondary)
                                    }
                                }
                                IconButton(
                                    onClick = { menuForAppId = app.id },
                                    modifier = Modifier.size(34.dp).testTag("start_app_more_${app.id}")
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = menuForAppId == app.id,
                                onDismissRequest = { menuForAppId = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isPinnedStart) "Unpin from Start" else "Pin to Start", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    onClick = { onTogglePinStart(app.id); menuForAppId = null }
                                )
                                if (app.window != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (isPinnedBar) "Unpin from taskbar" else "Pin to taskbar", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { onTogglePinTaskbar(app.window); menuForAppId = null }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("App settings", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    onClick = { menuForAppId = null; onOpenAppSettings() }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pinned Section
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pinned", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = palette.card,
                            border = BorderStroke(0.6.dp, palette.border),
                            modifier = Modifier.clip(RoundedCornerShape(5.dp)).clickable { showAllApps = true }.testTag("start_show_all_btn")
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("All apps", fontSize = 9.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                    pinnedApps.take(15).chunked(5).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            rowItems.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { item.onOpen() }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    PcAppIcon(item.iconId, size = 24.dp, hasTrash = recycleCount > 0)
                                    Text(item.label, fontSize = 9.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                }
                            }
                            repeat(5 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }

                    // Recommended Section
                    Text("Recommended", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        featuredGames.firstOrNull()?.let { gta ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.card,
                                border = BorderStroke(0.6.dp, palette.border),
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { onLaunchGame(gta) }
                            ) {
                                Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    PcAppIcon("pc_gtav", size = 22.dp)
                                    Column {
                                        Text(gta.title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Play in Cloud PC", fontSize = 8.sp, color = WinSuccessGreen)
                                    }
                                }
                            }
                        }
                        recentFiles.firstOrNull()?.let { doc ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.card,
                                border = BorderStroke(0.6.dp, palette.border),
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { onOpenFile(doc) }
                            ) {
                                Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    PcAppIcon(if (doc.type == UserItemType.FOLDER) "pc_folder" else "pc_notepad", size = 22.dp)
                                    Column {
                                        Text(doc.name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Recent • ${doc.createdAt}", fontSize = 8.sp, color = palette.textSecondary)
                                    }
                                }
                            }
                        }
                    }

                    // 24H2/25H2 Category Cards
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Games", "Productivity", "Utilities & Tools").forEach { cat ->
                            val catApps = groupedByCategory[cat].orEmpty().take(4)
                            if (catApps.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.surfaceAlt,
                                    border = BorderStroke(0.6.dp, palette.border),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { showAllApps = true }
                                ) {
                                    Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            catApps.take(2).forEach { PcAppIcon(it.iconId, size = 16.dp) }
                                        }
                                        Text(cat, fontSize = 8.sp, fontWeight = FontWeight.Medium, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // Bottom Footer Bar
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceAlt)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(shape = CircleShape, color = palette.accent.copy(alpha = 0.18f), modifier = Modifier.size(26.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(userName, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (openWindowCount > 0) {
                        TextButton(onClick = onCloseAllWindows) {
                            Text("Close All ($openWindowCount)", fontSize = 9.sp, color = palette.accent)
                        }
                    }
                    IconButton(onClick = onOpenFolder, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Folder, contentDescription = "File Explorer", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onExitPc, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit Cloud PC", tint = WinDangerRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
