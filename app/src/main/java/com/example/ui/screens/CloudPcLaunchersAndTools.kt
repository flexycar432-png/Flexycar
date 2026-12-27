package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import kotlin.math.roundToInt

private data class CpItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconId: String,
    val onOpen: () -> Unit
)

/**
 * Classic Windows 10/11 Control Panel with Category & Large Icons view,
 * search bar, and working Windows shortcut triggers for touch & keyboard users.
 */
@Composable
internal fun ControlPanelApp(
    palette: WinPalette,
    onOpenSettingsSection: (SettingsSection) -> Unit,
    onOpenWindow: (DesktopWindow) -> Unit,
    onOpenRunDialog: () -> Unit,
    onShowDesktopToggle: () -> Unit,
    onRefreshDesktop: () -> Unit
) {
    var categoryView by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }

    val items = remember {
        listOf(
            CpItem("cp_sys", "System and Security", "RTX 5060 Demo, Windows Update, Power", "pc_this_pc") { onOpenSettingsSection(SettingsSection.SYSTEM) },
            CpItem("cp_net", "Network and Internet", "Wi-Fi status, ping & speed test", "pc_edge") { onOpenSettingsSection(SettingsSection.NETWORK) },
            CpItem("cp_hw", "Hardware and Sound", "Volume, gamepads, mouse & keyboard", "pc_task") { onOpenSettingsSection(SettingsSection.DEVICES) },
            CpItem("cp_prog", "Programs & Features", "Installed apps, .EXE Runner, Stores", "pc_ms_store") { onOpenWindow(DesktopWindow.EXE_RUNNER) },
            CpItem("cp_acc", "User Accounts", "Play Verse profile, Win RDP host", "pc_rdp") { onOpenSettingsSection(SettingsSection.ACCOUNTS) },
            CpItem("cp_look", "Appearance & Personalize", "Theme, wallpaper & desktop icons", "pc_paint") { onOpenSettingsSection(SettingsSection.PERSONALIZATION) },
            CpItem("cp_time", "Clock and Region", "Date, time zone & language", "pc_calc") { onOpenSettingsSection(SettingsSection.TIME_LANGUAGE) },
            CpItem("cp_ease", "Ease of Access", "Mouse pointer style, size & touch ring", "pc_settings") { onOpenSettingsSection(SettingsSection.ACCESSIBILITY) },
            CpItem("cp_reg", "Registry Editor", "Browse & edit regedit policy keys", "pc_regedit") { onOpenWindow(DesktopWindow.REGISTRY_EDITOR) },
            CpItem("cp_cmd", "Command Prompt (CMD)", "Windows Terminal shell commands", "pc_terminal") { onOpenWindow(DesktopWindow.TERMINAL) },
            CpItem("cp_task", "Task Manager", "GPU/CPU/RAM telemetry & speed test", "pc_task") { onOpenWindow(DesktopWindow.TASK_MANAGER) },
            CpItem("cp_run", "Run Dialog (Win+R)", "Launch cmd, regedit, control, calc...", "pc_terminal") { onOpenRunDialog() }
        )
    }
    val filtered = remember(items, search) {
        if (search.isBlank()) items else items.filter { it.title.contains(search, true) || it.subtitle.contains(search, true) }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Breadcrumb + View Mode + Search
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Control Panel > All Control Panel Items",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = palette.surfaceAlt,
                    border = BorderStroke(0.6.dp, palette.border),
                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).clickable { categoryView = !categoryView }
                ) {
                    Text(
                        if (categoryView) "View: Category" else "View: Icons",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search Control Panel", fontSize = 10.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(15.dp)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().height(46.dp)
        )

        if (categoryView) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Adjust your computer's settings", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                filtered.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.card,
                                border = BorderStroke(0.7.dp, palette.border),
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { item.onOpen() }
                            ) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PcAppIcon(item.iconId, size = 26.dp)
                                    Column {
                                        Text(item.title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.subtitle, fontSize = 8.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Live Working Windows Shortcuts Bar (works with keyboard AND tap!)
                HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 4.dp))
                Text("Working Windows Shortcuts (Keyboard + One-Tap)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShortcutChip("Win+R  Run", palette) { onOpenRunDialog() }
                    ShortcutChip("Win+E  Explorer", palette) { onOpenWindow(DesktopWindow.THIS_PC) }
                    ShortcutChip("Win+I  Settings", palette) { onOpenSettingsSection(SettingsSection.SYSTEM) }
                    ShortcutChip("Win+D  Desktop", palette) { onShowDesktopToggle() }
                    ShortcutChip("Ctrl+Shift+Esc", palette) { onOpenWindow(DesktopWindow.TASK_MANAGER) }
                    ShortcutChip("F5  Refresh", palette) { onRefreshDesktop() }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 108.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { "cpicon_${it.id}" }) { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.card,
                        border = BorderStroke(0.6.dp, palette.border),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { item.onOpen() }
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PcAppIcon(item.iconId, size = 26.dp)
                            Text(item.title, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutChip(label: String, palette: WinPalette, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = palette.surfaceAlt,
        border = BorderStroke(0.7.dp, palette.accent.copy(alpha = 0.45f)),
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick)
    ) {
        Text(label, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = palette.accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
    }
}

internal data class StoreTab(val label: String, val url: String)

/**
 * Real HTTPS store launcher inside Cloud PC for Epic Games Launcher,
 * Ubisoft Store, and Xbox Store / Cloud Gaming.
 * Sign-in/purchases stay directly inside official HTTPS websites.
 */
@Composable
internal fun RealStoreLauncherApp(
    context: Context,
    palette: WinPalette,
    brandTitle: String,
    brandColor: Color,
    tabs: List<StoreTab>,
    onOpenExternal: (String) -> Unit
) {
    var activeTabIdx by remember(brandTitle) { mutableStateOf(0) }
    val activeTab = tabs.getOrElse(activeTabIdx) { tabs.first() }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (palette.isDark) Color(0xFF14181F) else brandColor.copy(alpha = 0.10f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(brandTitle, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = brandColor, modifier = Modifier.padding(end = 6.dp))
                tabs.forEachIndexed { idx, tab ->
                    val sel = idx == activeTabIdx
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (sel) brandColor else palette.card,
                        border = BorderStroke(0.6.dp, if (sel) brandColor else palette.border),
                        modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { activeTabIdx = idx }
                    ) {
                        Text(tab.label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = if (sel) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            IconButton(onClick = { onOpenExternal(activeTab.url) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.OpenInBrowser, contentDescription = "Open in browser", tint = brandColor, modifier = Modifier.size(16.dp))
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key(activeTab.url) {
                InAppWebBrowser(initialUrl = activeTab.url, isDark = palette.isDark, brandAccent = brandColor)
            }
        }
    }
}

private data class BsAppTile(
    val id: String,
    val name: String,
    val pkg: String?,
    val subtitle: String,
    val badgeColor: Color
)

/**
 * BlueStacks 5 App Player built into Cloud PC for playing Free Fire (FF)
 * with customizable, persistent Keyboard Key Mapping!
 */
@Composable
internal fun BlueStacksApp(
    context: Context,
    palette: WinPalette,
    keyBindings: List<KeyMapBinding>,
    lastPressedKey: String?,
    onSaveKeyBindings: (List<KeyMapBinding>) -> Unit,
    onToggleMaximize: () -> Unit,
    onOpenStore: (String) -> Unit
) {
    val apps = remember {
        listOf(
            BsAppTile("ff", "Free Fire", "com.dts.freefireth", "Key-mapped Shooter", Color(0xFFFF6D00)),
            BsAppTile("ffmax", "Free Fire MAX", "com.dts.freefiremax", "Ultra HD + Keymap", Color(0xFFD50000)),
            BsAppTile("pubg", "PUBG Mobile", "com.tencent.ig", "Battle Royale", Color(0xFFF9A825)),
            BsAppTile("codm", "COD Mobile", "com.activision.callofduty.shooter", "FPS Keymap", Color(0xFF00ACC1)),
            BsAppTile("play", "Play Store", "com.android.vending", "Install Android Games", Color(0xFF2E7D32))
        )
    }

    var activeGame by remember { mutableStateOf<BsAppTile?>(null) }
    var showOverlay by remember { mutableStateOf(true) }
    var editMode by remember { mutableStateOf(false) }
    var fpsTarget by remember { mutableStateOf(90) }
    var editingBinding by remember { mutableStateOf<KeyMapBinding?>(null) }
    var keyDraft by remember { mutableStateOf("") }
    var lastTriggeredAction by remember { mutableStateOf("Press WASD / Space / R / G / F or tap any key bubble!") }

    Row(modifier = Modifier.fillMaxSize()) {
        // Main BlueStacks Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Brush.verticalGradient(listOf(Color(0xFF10203A), Color(0xFF1B3358), Color(0xFF0E1729))))
        ) {
            if (activeGame == null) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("BlueStacks 5 App Player", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Android 11 Profile • $fpsTarget FPS • Free Fire Key Mapping Ready", fontSize = 9.sp, color = Color(0xFF90CAF9))
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFF2196F3).copy(alpha = 0.25f), border = BorderStroke(0.8.dp, Color(0xFF64B5F6))) {
                            Text("FF KEYMAP READY", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF90CAF9), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(apps, key = { "bs_${it.id}" }) { app ->
                            val installed = app.pkg != null && LaunchBridge.isPackageInstalled(context, app.pkg)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(0.9.dp, if (installed) Color(0xFF66BB6A) else Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (app.id == "play") onOpenStore("https://play.google.com/store/apps/details?id=com.dts.freefiremax")
                                        else activeGame = app
                                    }
                                    .testTag("bluestacks_app_${app.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = app.badgeColor, modifier = Modifier.size(38.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.SportsEsports, contentDescription = app.name, tint = Color.White, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Text(app.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (installed) "Installed • Ready" else app.subtitle,
                                        fontSize = 8.sp,
                                        color = if (installed) Color(0xFF81C784) else Color(0xFFBBDEFB),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "Honest Note: To run real Free Fire on your phone, tap Free Fire to launch the installed Android app or open Google Play, while using the built-in BlueStacks key mapping profile below.",
                        fontSize = 8.sp,
                        color = Color(0xFF90CAF9)
                    )
                }
            } else {
                val game = activeGame!!
                val isRealInstalled = game.pkg != null && LaunchBridge.isPackageInstalled(context, game.pkg)
                // Active Key-Mapping Viewport
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF1A252F), Color(0xFF2C3E50), Color(0xFF141A21))))
                ) {
                    val vpW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    val vpH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                    // Top Status Strip inside active game viewport
                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(6.dp), color = Color.Black.copy(alpha = 0.65f)) {
                                Text(
                                    "${game.name} • $fpsTarget FPS • ${if (editMode) "EDIT KEYS" else "PLAY KEYMAP"}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (editMode) Color(0xFFFFCA28) else Color(0xFF66BB6A),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(lastTriggeredAction, fontSize = 8.sp, color = Color(0xFFE3F2FD), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                onClick = {
                                    if (isRealInstalled && game.pkg != null) {
                                        runCatching {
                                            context.packageManager.getLaunchIntentForPackage(game.pkg)
                                                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                ?.let { context.startActivity(it) }
                                        }
                                    } else if (game.pkg != null) {
                                        LaunchBridge.openPlayStore(context, game.pkg)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(if (isRealInstalled) "Launch Real App" else "Get on Play Store", fontSize = 8.sp, color = Color.White)
                            }
                        }
                    }

                    // Center Aim Crosshair
                    Box(modifier = Modifier.align(Alignment.Center).size(14.dp)) {
                        Box(modifier = Modifier.align(Alignment.Center).fillMaxWidth().height(1.5.dp).background(Color(0xFF00E676)))
                        Box(modifier = Modifier.align(Alignment.Center).fillMaxHeight().width(1.5.dp).background(Color(0xFF00E676)))
                    }

                    // Interactive Key Mapping Bubbles (supports physical keyboard highlights & rebinding!)
                    if (showOverlay) {
                        keyBindings.forEach { bind ->
                            val isActiveKey = lastPressedKey != null && bind.keyLabel.contains(lastPressedKey, ignoreCase = true)
                            val ox = (vpW * bind.xNorm - 36f).coerceIn(4f, (vpW - 76f).coerceAtLeast(4f))
                            val oy = (vpH * bind.yNorm - 28f).coerceIn(32f, (vpH - 48f).coerceAtLeast(32f))
                            Surface(
                                shape = if (bind.actionId == "move") CircleShape else RoundedCornerShape(8.dp),
                                color = when {
                                    isActiveKey -> Color(0xFF00E676).copy(alpha = 0.72f)
                                    editMode -> Color(0xFFFFCA28).copy(alpha = 0.34f)
                                    else -> Color.Black.copy(alpha = 0.58f)
                                },
                                border = BorderStroke(
                                    width = if (isActiveKey || editMode) 1.6.dp else 1.dp,
                                    color = if (isActiveKey) Color(0xFF00E676) else if (editMode) Color(0xFFFFCA28) else Color.White.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .offset { IntOffset(ox.roundToInt(), oy.roundToInt()) }
                                    .clip(if (bind.actionId == "move") CircleShape else RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (editMode) {
                                            editingBinding = bind
                                            keyDraft = bind.keyLabel
                                        } else {
                                            lastTriggeredAction = "Triggered: ${bind.label} [${bind.keyLabel}]"
                                        }
                                    }
                                    .padding(1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = if (bind.actionId == "move") 14.dp else 8.dp, vertical = if (bind.actionId == "move") 10.dp else 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(bind.keyLabel, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = FontFamily.Monospace)
                                    Text(bind.label, fontSize = 7.sp, color = Color(0xFFBBDEFB))
                                }
                            }
                        }
                    }

                    // Bottom bar hint
                    Text(
                        if (editMode) "Tap any key bubble to rebind it for Free Fire, then save." else "Connect a Bluetooth/USB keyboard or tap bubbles to test your Free Fire layout.",
                        fontSize = 8.sp,
                        color = Color(0xFFB0BEC5),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp)
                    )
                }
            }
        }

        // Right BlueStacks Vertical Sidebar Controls
        Column(
            modifier = Modifier
                .width(38.dp)
                .fillMaxHeight()
                .background(Color(0xFF0C1524))
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onToggleMaximize, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.Fullscreen, contentDescription = "Fullscreen", tint = Color.White, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { showOverlay = !showOverlay }, modifier = Modifier.size(30.dp)) {
                Icon(if (showOverlay) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, contentDescription = "Toggle key overlay", tint = if (showOverlay) Color(0xFF64B5F6) else Color.Gray, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = {
                if (activeGame == null) activeGame = apps.first()
                editMode = !editMode
            }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.Keyboard, contentDescription = "Edit key mapping", tint = if (editMode) Color(0xFFFFCA28) else Color.White, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { fpsTarget = if (fpsTarget == 90) 60 else 90 }, modifier = Modifier.size(30.dp)) {
                Text("${fpsTarget}", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF66BB6A))
            }
            IconButton(onClick = { onSaveKeyBindings(defaultFreeFireKeyMap); lastTriggeredAction = "Reset FF keymap to defaults" }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset keymap", tint = Color(0xFF90CAF9), modifier = Modifier.size(15.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { activeGame = null; editMode = false }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Home, contentDescription = "BlueStacks Home", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }

    // Rebind Key Dialog
    editingBinding?.let { bind ->
        AlertDialog(
            onDismissRequest = { editingBinding = null },
            containerColor = palette.card,
            title = { Text("Rebind Key — ${bind.label}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose or type a keyboard key for Free Fire '${bind.label}':", fontSize = 10.sp, color = palette.textSecondary)
                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it.take(10) },
                        label = { Text("Key Label (e.g. Q, E, G, Space, Shift)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Q", "E", "G", "R", "F", "C", "Z", "X", "Space", "Shift", "Tab", "4").forEach { k ->
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = palette.surfaceAlt,
                                border = BorderStroke(0.6.dp, palette.border),
                                modifier = Modifier.clip(RoundedCornerShape(5.dp)).clickable { keyDraft = k }
                            ) {
                                Text(k, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = keyDraft.trim().ifEmpty { bind.keyLabel }
                        onSaveKeyBindings(keyBindings.map { if (it.actionId == bind.actionId) it.copy(keyLabel = cleaned) else it })
                        lastTriggeredAction = "Bound ${bind.label} → [$cleaned]"
                        editingBinding = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Save Key", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { editingBinding = null }) { Text("Cancel") }
            }
        )
    }
}
