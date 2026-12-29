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
    onLaunchApp: (CloudPcAppItem) -> Unit,
    onPowerAction: (CloudPcSidebarItem) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) CloudPcAppCatalog.allApps
        else CloudPcAppCatalog.allApps.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.label.contains(query, ignoreCase = true)
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PanelBg,
        border = BorderStroke(1.dp, RealCloudBlue.copy(alpha = 0.5f)),
        tonalElevation = 8.dp,
        modifier = modifier
            .width(340.dp)
            .testTag("cloud_pc_start_menu")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search apps, Steam, VS Code, files...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RealCloudBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("start_menu_search_input")
            )

            Text(
                text = if (isBackendConnected) "Pinned — executes on remote Windows PC" else "Pinned — configure backend to execute on remote Windows",
                color = if (isBackendConnected) Color(0xFF93C5FD) else Color(0xFFFCD34D),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    filtered.forEach { app ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier
                                .width(98.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLaunchApp(app) }
                                .testTag("start_app_${app.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(app.icon, contentDescription = app.name, tint = app.accent, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    app.name,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = ownerTag.ifBlank { "Cloud PC User" },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = { onPowerAction(CloudPcSidebarItem.START_PC); onClose() }) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Start PC", tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onPowerAction(CloudPcSidebarItem.RESTART); onClose() }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Restart PC", tint = Color(0xFFFCD34D), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onPowerAction(CloudPcSidebarItem.SHUT_DOWN); onClose() }) {
                        Icon(Icons.Rounded.Stop, contentDescription = "Shut down PC", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onOpenSettings(); onClose() }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color(0xFFC4B5FD), modifier = Modifier.size(18.dp))
                    }
                }
            }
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PanelBg,
        border = BorderStroke(1.dp, RealCloudPurple.copy(alpha = 0.55f)),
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

            // Real detected hardware input devices
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DeviceStatusChip(Icons.Rounded.Keyboard, "Keyboard", inputDevices.hasExternalKeyboard)
                DeviceStatusChip(Icons.Rounded.Mouse, "Mouse", inputDevices.hasMouse)
                DeviceStatusChip(Icons.Rounded.Gamepad, "Gamepad", inputDevices.hasGamepad)
            }

            // Quick toggles
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickToggleTile(
                    icon = Icons.Rounded.Fullscreen,
                    label = "Fullscreen",
                    active = settings.fullscreenMode,
                    onClick = { onUpdateSettings { it.copy(fullscreenMode = !it.fullscreenMode) } },
                    modifier = Modifier.weight(1f)
                )
                QuickToggleTile(
                    icon = Icons.Rounded.Mouse,
                    label = "Touch Pad",
                    active = settings.touchMouseEnabled,
                    onClick = { onUpdateSettings { it.copy(touchMouseEnabled = !it.touchMouseEnabled) } },
                    modifier = Modifier.weight(1f)
                )
                QuickToggleTile(
                    icon = Icons.Rounded.Keyboard,
                    label = "Keyboard",
                    active = settings.virtualKeyboardEnabled,
                    onClick = { onUpdateSettings { it.copy(virtualKeyboardEnabled = !it.virtualKeyboardEnabled) } },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .verticalScroll(rememberScrollState()),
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
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onOpenWindow: (CloudPcWindowType) -> Unit,
    onToggleSplitScreen: () -> Unit,
    onConfigureBackend: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151733)
    ) {
        DropdownMenuItem(text = { Text("Refresh PCs", color = Color.White) }, onClick = { onRefresh(); onDismiss() })
        DropdownMenuItem(text = { Text("Open Remote Windows PC", color = Color.White) }, onClick = { onOpenWindow(CloudPcWindowType.REMOTE_DESKTOP); onDismiss() })
        DropdownMenuItem(text = { Text("Open File Explorer", color = Color.White) }, onClick = { onOpenWindow(CloudPcWindowType.FILE_EXPLORER); onDismiss() })
        DropdownMenuItem(text = { Text("Open My Apps", color = Color.White) }, onClick = { onOpenWindow(CloudPcWindowType.APPS_LAUNCHER); onDismiss() })
        DropdownMenuItem(text = { Text("Toggle Split-Screen", color = Color.White) }, onClick = { onToggleSplitScreen(); onDismiss() })
        DropdownMenuItem(text = { Text("Performance", color = Color.White) }, onClick = { onOpenWindow(CloudPcWindowType.PERFORMANCE); onDismiss() })
        DropdownMenuItem(text = { Text("Display & Input Settings", color = Color.White) }, onClick = { onOpenWindow(CloudPcWindowType.SETTINGS); onDismiss() })
        DropdownMenuItem(text = { Text("Configure Backend URL", color = Color(0xFF93C5FD)) }, onClick = { onConfigureBackend(); onDismiss() })
    }
}

private fun formatClockNow(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
