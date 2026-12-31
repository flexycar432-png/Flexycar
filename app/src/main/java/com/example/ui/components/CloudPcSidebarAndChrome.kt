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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcAppCatalog
import com.example.data.cloudpc.CloudPcAppItem
import com.example.data.cloudpc.CloudPcDisplaySettings
import com.example.data.cloudpc.CloudPcInputDeviceStatus
import com.example.data.cloudpc.CloudPcNotification
import com.example.data.cloudpc.CloudPcSidebarItem
import com.example.data.cloudpc.CloudPcWindowState
import com.example.data.cloudpc.CloudPcWindowType
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SidebarBg = Color(0xFF0A0B18)
private val TaskbarBg = Color(0xEE0B0D1E)
private val PanelBg = Color(0xF5111329)

@Composable
fun CloudPcSidebar(
    selectedItem: CloudPcSidebarItem,
    expanded: Boolean,
    isConnected: Boolean,
    onSelect: (CloudPcSidebarItem) -> Unit,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val width = if (expanded) 168.dp else 60.dp
    Surface(
        color = SidebarBg,
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.09f)),
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .testTag("cloud_pc_sidebar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Brand / collapse header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 8.dp)
                    .testTag("sidebar_toggle_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (expanded) Arrangement.spacedBy(8.dp) else Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(RealCloudBlue, RealCloudPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Computer, contentDescription = "Toggle sidebar", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                if (expanded) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CLOUD PC", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        Text(
                            text = if (isConnected) "Backend linked" else "Setup required",
                            color = if (isConnected) Color(0xFF4ADE80) else Color(0xFFFCD34D),
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 2.dp))

            CloudPcSidebarItem.entries.forEach { item ->
                val isSelected = selectedItem == item
                val tint = sidebarAccent(item, isSelected)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) RealCloudBlue.copy(alpha = 0.22f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(item) }
                        .testTag("sidebar_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (expanded) 10.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (expanded) Arrangement.spacedBy(10.dp) else Arrangement.Center
                    ) {
                        Icon(
                            imageVector = sidebarIcon(item),
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                        if (expanded) {
                            Text(
                                text = item.label,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sidebarIcon(item: CloudPcSidebarItem): ImageVector = when (item) {
    CloudPcSidebarItem.CLOUD_PC -> Icons.Rounded.Computer
    CloudPcSidebarItem.NEW_CLOUD_PC -> Icons.Rounded.AddCircle
    CloudPcSidebarItem.START_PC -> Icons.Rounded.PowerSettingsNew
    CloudPcSidebarItem.SHUT_DOWN -> Icons.Rounded.Stop
    CloudPcSidebarItem.RESTART -> Icons.Rounded.RestartAlt
    CloudPcSidebarItem.RECONNECT -> Icons.Rounded.Refresh
    CloudPcSidebarItem.MY_FILES -> Icons.Rounded.Folder
    CloudPcSidebarItem.MY_APPS -> Icons.Rounded.Apps
    CloudPcSidebarItem.SETTINGS -> Icons.Rounded.Settings
    CloudPcSidebarItem.PERFORMANCE -> Icons.Rounded.Memory
    CloudPcSidebarItem.STORAGE -> Icons.Rounded.Storage
}

private fun sidebarAccent(item: CloudPcSidebarItem, selected: Boolean): Color {
    if (selected) return Color(0xFF93C5FD)
    return when (item) {
        CloudPcSidebarItem.NEW_CLOUD_PC -> Color(0xFFC084FC)
        CloudPcSidebarItem.START_PC -> Color(0xFF4ADE80)
        CloudPcSidebarItem.SHUT_DOWN -> Color(0xFFFCA5A5)
        CloudPcSidebarItem.RESTART -> Color(0xFFFCD34D)
        CloudPcSidebarItem.RECONNECT -> Color(0xFF38BDF8)
        else -> Color.White.copy(alpha = 0.72f)
    }
}

@Composable
fun WindowsTaskbar(
    windows: List<CloudPcWindowState>,
    startMenuOpen: Boolean,
    splitScreenActive: Boolean,
    touchMouseEnabled: Boolean,
    virtualKeyboardEnabled: Boolean,
    notificationCount: Int,
    onToggleStartMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleSplitScreen: () -> Unit,
    onClickWindowPill: (CloudPcWindowType) -> Unit,
    onToggleTouchMouse: () -> Unit,
    onToggleVirtualKeyboard: () -> Unit,
    onToggleNotificationCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topVisibleType = windows.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }?.type
    var currentTime by remember { mutableStateOf(formatClockNow()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatClockNow()
            delay(30_000L)
        }
    }

    Surface(
        color = TaskbarBg,
        border = BorderStroke(0.6.dp, RealCloudBlue.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("cloud_pc_taskbar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Start Button
            IconButton(
                onClick = onToggleStartMenu,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (startMenuOpen) RealCloudBlue.copy(alpha = 0.35f) else Color.Transparent)
                    .testTag("taskbar_start_btn")
            ) {
                WindowsEmblem(modifier = Modifier.size(18.dp))
            }

            // Search button
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("taskbar_search_btn")
            ) {
                Icon(Icons.Rounded.Search, contentDescription = "Search apps", tint = Color(0xFFCBD5E1), modifier = Modifier.size(19.dp))
            }

            // Split screen toggle
            IconButton(
                onClick = onToggleSplitScreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (splitScreenActive) RealCloudPurple.copy(alpha = 0.35f) else Color.Transparent)
                    .testTag("taskbar_split_btn")
            ) {
                Icon(
                    Icons.Rounded.ViewColumn,
                    contentDescription = "Toggle split screen",
                    tint = if (splitScreenActive) Color(0xFFE9D5FF) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(19.dp)
                )
            }

            // Scrollable active window pills
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                windows.forEach { win ->
                    val isActive = win.type == topVisibleType && !win.isMinimized
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) RealCloudBlue.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(
                            0.8.dp,
                            if (isActive) RealCloudBlue else Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClickWindowPill(win.type) }
                            .testTag("taskbar_win_${win.type.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                win.type.icon,
                                contentDescription = win.type.title,
                                tint = if (win.isMinimized) Color.White.copy(alpha = 0.5f) else Color(win.type.accentHex),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                win.type.shortTitle,
                                color = if (isActive) Color.White else Color.White.copy(alpha = 0.72f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Touch mouse toggle
            IconButton(
                onClick = onToggleTouchMouse,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (touchMouseEnabled) RealCloudBlue.copy(alpha = 0.3f) else Color.Transparent)
                    .testTag("taskbar_mouse_btn")
            ) {
                Icon(
                    Icons.Rounded.Mouse,
                    contentDescription = "Toggle touch mouse",
                    tint = if (touchMouseEnabled) Color(0xFF93C5FD) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Virtual keyboard toggle
            IconButton(
                onClick = onToggleVirtualKeyboard,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (virtualKeyboardEnabled) RealCloudPurple.copy(alpha = 0.35f) else Color.Transparent)
                    .testTag("taskbar_keyboard_btn")
            ) {
                Icon(
                    Icons.Rounded.Keyboard,
                    contentDescription = "Toggle virtual keyboard",
                    tint = if (virtualKeyboardEnabled) Color(0xFFE9D5FF) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Notifications + Clock
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onToggleNotificationCenter,
                    modifier = Modifier.testTag("taskbar_notifications_btn")
                ) {
                    Icon(
                        Icons.Rounded.Notifications,
                        contentDescription = "Notification center",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (notificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(RealCloudPurple)
                    )
                }
            }

            Text(
                text = currentTime,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
    }
}

@Composable
private fun WindowsEmblem(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(RealCloudBlue, RoundedCornerShape(1.dp)))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF60A5FA), RoundedCornerShape(1.dp)))
        }
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF818CF8), RoundedCornerShape(1.dp)))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(RealCloudPurple, RoundedCornerShape(1.dp)))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WindowsStartMenu(
    ownerTag: String,
    isBackendConnected: Boolean,
    accentColor: Color = RealCloudBlue,
    onLaunchApp: (CloudPcAppItem) -> Unit,
    onPowerAction: (CloudPcSidebarItem) -> Unit,
    onOpenFiles: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val list = if (query.isBlank()) CloudPcAppCatalog.allApps
        else CloudPcAppCatalog.allApps.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.label.contains(query, ignoreCase = true)
        }
        list.sortedBy { it.name }
    }
    val dayName = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()) }
    val dayNum = remember { SimpleDateFormat("d", Locale.getDefault()).format(Date()) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xF6141927),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        tonalElevation = 10.dp,
        modifier = modifier
            .width(348.dp)
            .testTag("cloud_pc_start_menu")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Left Vertical Icon Rail (Screenshot 4)
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (ownerTag.firstOrNull() ?: 'U').uppercase(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { onOpenFiles(); onClose() }) {
                            Icon(Icons.Rounded.Folder, contentDescription = "Documents & Files", tint = Color(0xFFCBD5E1), modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = { onOpenSettings(); onClose() }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color(0xFFCBD5E1), modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onPowerAction(CloudPcSidebarItem.SHUT_DOWN); onClose() }) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Power", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Middle Alphabetical App List (Screenshot 4)
                Column(
                    modifier = Modifier
                        .width(126.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("Most used", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    filtered.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("start_app_${app.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(app.icon, contentDescription = app.name, tint = app.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = app.name,
                                color = Color.White,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Right "Life at a glance" Live Tiles Grid (Screenshot 4)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Life at a glance", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        LiveTileBox(
                            title = dayName,
                            bigText = dayNum,
                            color = accentColor,
                            modifier = Modifier.weight(1f).height(64.dp),
                            onClick = { onOpenSettings(); onClose() }
                        )
                        LiveTileBox(
                            title = "Explorer",
                            bigText = "PC",
                            color = Color(0xFF0078D4),
                            modifier = Modifier.weight(1f).height(64.dp),
                            onClick = { onOpenFiles(); onClose() }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        val edgeApp = CloudPcAppCatalog.allApps.firstOrNull { it.id == "edge" }
                        val steamApp = CloudPcAppCatalog.allApps.firstOrNull { it.id == "steam" }
                        LiveTileBox(
                            title = "Edge",
                            bigText = "e",
                            color = Color(0xFF0EA5E9),
                            modifier = Modifier.weight(1f).height(58.dp),
                            onClick = { edgeApp?.let(onLaunchApp) }
                        )
                        LiveTileBox(
                            title = "Steam",
                            bigText = "S",
                            color = Color(0xFF1E3A8A),
                            modifier = Modifier.weight(1f).height(58.dp),
                            onClick = { steamApp?.let(onLaunchApp) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        val codeApp = CloudPcAppCatalog.allApps.firstOrNull { it.id == "vscode" }
                        val mediaApp = CloudPcAppCatalog.allApps.firstOrNull { it.id == "media_player" }
                        LiveTileBox(
                            title = "VS Code",
                            bigText = "</>",
                            color = Color(0xFF2563EB),
                            modifier = Modifier.weight(1f).height(58.dp),
                            onClick = { codeApp?.let(onLaunchApp) }
                        )
                        LiveTileBox(
                            title = "Media",
                            bigText = "▶",
                            color = Color(0xFF7E22CE),
                            modifier = Modifier.weight(1f).height(58.dp),
                            onClick = { mediaApp?.let(onLaunchApp) }
                        )
                    }
                    Text(
                        text = if (isBackendConnected) "Remote PC linked" else "Configure backend to execute",
                        color = if (isBackendConnected) Color(0xFF4ADE80) else Color(0xFFFCD34D),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Bottom Search Bar inside Start Menu
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Type here to search...", fontSize = 11.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("start_menu_search_input")
            )
        }
    }
}

@Composable
private fun LiveTileBox(
    title: String,
    bigText: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color,
        modifier = modifier.clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(6.dp)) {
            Text(bigText, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Light, modifier = Modifier.align(Alignment.Center))
            Text(title, color = Color.White.copy(alpha = 0.9f), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.BottomStart))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudPcNotificationCenter(
    notifications: List<CloudPcNotification>,
    settings: CloudPcDisplaySettings,
    inputDevices: CloudPcInputDeviceStatus,
    onUpdateSettings: ((CloudPcDisplaySettings) -> CloudPcDisplaySettings) -> Unit,
    onClearNotifications: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(settings.accentColorHex)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PanelBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        tonalElevation = 8.dp,
        modifier = modifier
            .width(310.dp)
            .testTag("cloud_pc_notification_center")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Notification Center", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row {
                    if (notifications.isNotEmpty()) {
                        IconButton(onClick = onClearNotifications) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear notifications", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close notifications", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DeviceStatusChip(Icons.Rounded.Keyboard, "Keyboard", inputDevices.hasExternalKeyboard)
                DeviceStatusChip(Icons.Rounded.Mouse, "Mouse", inputDevices.hasMouse)
                DeviceStatusChip(Icons.Rounded.Gamepad, "Gamepad", inputDevices.hasGamepad)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickToggleTile(Icons.Rounded.Fullscreen, "Fullscreen", settings.fullscreenMode, { onUpdateSettings { it.copy(fullscreenMode = !it.fullscreenMode) } }, Modifier.weight(1f))
                QuickToggleTile(Icons.Rounded.Mouse, "Touch Pad", settings.touchMouseEnabled, { onUpdateSettings { it.copy(touchMouseEnabled = !it.touchMouseEnabled) } }, Modifier.weight(1f))
                QuickToggleTile(Icons.Rounded.Keyboard, "Keyboard", settings.virtualKeyboardEnabled, { onUpdateSettings { it.copy(virtualKeyboardEnabled = !it.virtualKeyboardEnabled) } }, Modifier.weight(1f))
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            Column(
                modifier = Modifier.fillMaxWidth().height(160.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (notifications.isEmpty()) {
                    Text(
                        "No recent events. Backend responses, latency probes, and clipboard actions appear here.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                } else {
                    notifications.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (n.isWarning) Color(0xFF2B131C) else Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(n.title, color = if (n.isWarning) Color(0xFFFCA5A5) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(n.timestampLabel, color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
                                }
                                Text(n.detail, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceStatusChip(icon: ImageVector, label: String, connected: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (connected) Color(0xFF14532D).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(0.7.dp, if (connected) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (connected) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.5f), modifier = Modifier.size(13.dp))
            Text(
                "$label: ${if (connected) "Ready" else "None"}",
                color = if (connected) Color(0xFFDCFCE7) else Color.White.copy(alpha = 0.6f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickToggleTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) RealCloudBlue.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(0.8.dp, if (active) RealCloudBlue else Color.White.copy(alpha = 0.14f)),
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = label, tint = if (active) Color(0xFF93C5FD) else Color.White.copy(alpha = 0.72f), modifier = Modifier.size(17.dp))
            Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun DesktopContextMenu(
    expanded: Boolean,
    currentIconSize: com.example.data.cloudpc.DesktopIconSize = com.example.data.cloudpc.DesktopIconSize.MEDIUM,
    showIcons: Boolean = true,
    onDismiss: () -> Unit,
    onCycleIconSize: () -> Unit = {},
    onToggleShowIcons: () -> Unit = {},
    onCycleSort: () -> Unit = {},
    onRefresh: () -> Unit,
    onPaste: () -> Unit = {},
    onNewFile: () -> Unit = {},
    onOpenWindow: (CloudPcWindowType) -> Unit,
    onOpenDisplaySettings: () -> Unit = {},
    onOpenPersonalize: () -> Unit = {},
    onToggleSplitScreen: () -> Unit,
    onConfigureBackend: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFF3F6FA)
    ) {
        DropdownMenuItem(text = { Text("View: ${currentIconSize.label}  ›", color = Color(0xFF0F172A)) }, onClick = { onCycleIconSize(); onDismiss() })
        DropdownMenuItem(text = { Text(if (showIcons) "Hide desktop icons" else "Show desktop icons", color = Color(0xFF0F172A)) }, onClick = { onToggleShowIcons(); onDismiss() })
        DropdownMenuItem(text = { Text("Sort by  ›", color = Color(0xFF0F172A)) }, onClick = { onCycleSort(); onDismiss() })
        DropdownMenuItem(text = { Text("Refresh", color = Color(0xFF0F172A)) }, onClick = { onRefresh(); onDismiss() })
        HorizontalDivider(color = Color(0xFFCBD5E1))
        DropdownMenuItem(text = { Text("Paste", color = Color(0xFF0F172A)) }, onClick = { onPaste(); onDismiss() })
        DropdownMenuItem(text = { Text("Open in VS Code", color = Color(0xFF0F172A)) }, onClick = { onOpenWindow(CloudPcWindowType.CODING_DEV); onDismiss() })
        DropdownMenuItem(text = { Text("Graphics Settings", color = Color(0xFF0F172A)) }, onClick = { onOpenWindow(CloudPcWindowType.GAMING_HUB); onDismiss() })
        DropdownMenuItem(text = { Text("New  ›  Stage File / Folder", color = Color(0xFF0F172A)) }, onClick = { onNewFile(); onDismiss() })
        DropdownMenuItem(text = { Text("Toggle Split-Screen", color = Color(0xFF0F172A)) }, onClick = { onToggleSplitScreen(); onDismiss() })
        HorizontalDivider(color = Color(0xFFCBD5E1))
        DropdownMenuItem(text = { Text("Display settings", color = Color(0xFF0067C0), fontWeight = FontWeight.SemiBold) }, onClick = { onOpenDisplaySettings(); onDismiss() })
        DropdownMenuItem(text = { Text("Personalize", color = Color(0xFF0067C0), fontWeight = FontWeight.SemiBold) }, onClick = { onOpenPersonalize(); onDismiss() })
        DropdownMenuItem(text = { Text("Configure Backend URL", color = Color(0xFF475569)) }, onClick = { onConfigureBackend(); onDismiss() })
    }
}

private fun formatClockNow(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
