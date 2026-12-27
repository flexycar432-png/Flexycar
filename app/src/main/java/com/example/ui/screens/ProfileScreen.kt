package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.HostStatusState
import com.example.data.model.NetworkTestState
import com.example.data.model.SessionHistoryEntity
import com.example.data.model.SteamConnectionState
import com.example.data.model.StreamQuality
import com.example.data.model.UserPreferences
import com.example.ui.components.ApkGuideDialog
import com.example.ui.components.CloudHostSetupDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SteamSetupDialog
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    prefs: UserPreferences,
    history: List<SessionHistoryEntity>,
    steamState: SteamConnectionState,
    hostStatus: HostStatusState,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onUpdateProfile: (username: String, gamerTag: String) -> Unit,
    onUpdateAvatar: (uri: String) -> Unit,
    onConnectSteam: (steamId: String, apiKey: String) -> Unit,
    onDisconnectSteam: () -> Unit,
    onSaveCloudHost: (url: String, name: String, uuid: String) -> Unit,
    onSetDemoMode: (Boolean) -> Unit,
    onSaveStreamingSettings: (StreamQuality, Int, Int, Float, Boolean) -> Unit,
    onRunSpeedTest: () -> Unit,
    onClearHistory: () -> Unit,
    onSwitchAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    var showEditProfile by remember { mutableStateOf(false) }
    var showSteamDialog by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }
    var showApkGuide by remember { mutableStateOf(false) }
    var showAccountLogin by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onUpdateAvatar(uri.toString())
        }
    }

    var localQuality by remember(prefs.defaultQuality) { mutableStateOf(prefs.defaultQuality) }
    var localFps by remember(prefs.targetFps) { mutableIntStateOf(prefs.targetFps) }
    var localBitrate by remember(prefs.bitrateMbps) { mutableFloatStateOf(prefs.bitrateMbps.toFloat()) }
    var localOpacity by remember(prefs.touchControlOpacity) { mutableFloatStateOf(prefs.touchControlOpacity) }
    var localVibration by remember(prefs.vibrationEnabled) { mutableStateOf(prefs.vibrationEnabled) }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(prefs.username) }
        var tagInput by remember { mutableStateOf(prefs.gamerTag) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Edit Gamer Profile", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        label = { Text("Gamer Tag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } },
            confirmButton = {
                Button(
                    onClick = { onUpdateProfile(nameInput, tagInput); showEditProfile = false },
                    colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier.testTag("profile_save_btn")
                ) {
                    Text("Save")
                }
            }
        )
    }

    if (showSteamDialog) {
        SteamSetupDialog(
            initialSteamId = prefs.steamId64,
            initialApiKey = prefs.steamApiKey,
            isConnected = steamState is SteamConnectionState.Connected,
            onDismiss = { showSteamDialog = false },
            onConnect = onConnectSteam,
            onDisconnect = onDisconnectSteam
        )
    }

    if (showHostDialog) {
        CloudHostSetupDialog(
            initialUrl = prefs.cloudHostUrl,
            initialName = prefs.cloudHostName,
            initialUuid = prefs.cloudHostUuid,
            onDismiss = { showHostDialog = false },
            onSaveAndCheck = onSaveCloudHost
        )
    }

    if (showApkGuide) {
        ApkGuideDialog(onDismiss = { showApkGuide = false })
    }

    if (showAccountLogin) {
        AccountSignInDialog(
            currentName = prefs.username,
            onContinueAsGuest = { guestName ->
                onUpdateProfile(guestName, prefs.gamerTag.ifBlank { "#GUEST" })
                showAccountLogin = false
            },
            onDismiss = { showAccountLogin = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(2.dp, primary, CircleShape)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (prefs.avatarUri.isNotBlank()) {
                            AsyncImage(
                                model = prefs.avatarUri,
                                contentDescription = "Gamer profile picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = "Gamer profile picture", tint = primary, modifier = Modifier.size(38.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = "Pick photo", tint = primary, modifier = Modifier.size(12.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(prefs.username, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(prefs.gamerTag, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusPill(
                            text = "${prefs.selectedTier.label.uppercase()} TIER",
                            dotColor = if (prefs.selectedTier.name == "FREE") MaterialTheme.colorScheme.onSurfaceVariant else primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            textColor = if (prefs.selectedTier.name == "FREE") MaterialTheme.colorScheme.onSurface else primary
                        )
                    }

                    IconButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("profile_edit_btn")) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = primary)
                    }
                }
            }
        }

        // Account & Integration Settings
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = primary)
                        Text("Account & Host Settings", style = MaterialTheme.typography.titleMedium)
                    }

                    // Multi-provider Sign In / Switch Account row
                    val providerText = prefs.authProvider.ifBlank { "Guest" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAccountLogin = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = primary),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("profile_signin_btn")
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Account ($providerText)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onSwitchAccount,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("profile_switch_account_btn")
                        ) {
                            Text("Sign Out", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primary)
                        }
                    }

                    // Steam Account row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Computer, contentDescription = null, tint = SteamCyan)
                            Column {
                                Text("Steam Account", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    when (steamState) {
                                        is SteamConnectionState.Connected -> "${steamState.personaName} (${steamState.ownedCount} games)"
                                        is SteamConnectionState.Syncing -> "Syncing..."
                                        else -> "Not connected"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showSteamDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SteamCyan),
                            modifier = Modifier.testTag("profile_steam_setup_btn")
                        ) {
                            Text("SETUP", color = SteamCyan, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    // Cloud Host row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = primary)
                            Column {
                                Text("Cloud GPU / Sunshine Host", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    when (hostStatus) {
                                        is HostStatusState.Online -> "${hostStatus.hostName} (${hostStatus.latencyMs}ms)"
                                        is HostStatusState.Offline -> hostStatus.reason
                                        else -> "No live host — Demo Mode"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showHostDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, primary),
                            modifier = Modifier.testTag("profile_host_setup_btn")
                        ) {
                            Text("CONFIG", color = primary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    // Demo Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Demo Mode Fallback", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Use local touch/controller HUD when no live host is connected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.demoModeEnabled,
                            onCheckedChange = onSetDemoMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = DemoAmber)
                        )
                    }
                }
            }
        }

        // Network Test Panel
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Speed, contentDescription = null, tint = primary)
                            Text("Network Speed Test", style = MaterialTheme.typography.titleMedium)
                        }
                        Button(
                            onClick = onRunSpeedTest,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.testTag("profile_speed_test_btn")
                        ) {
                            Text(
                                if (networkTestState is NetworkTestState.Running) "RUNNING..." else "START TEST",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                            )
                        }
                    }

                    when (networkTestState) {
                        is NetworkTestState.Running -> {
                            LinearProgressIndicator(
                                progress = { networkTestState.progress },
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                                color = primary
                            )
                            Text(networkTestState.phase, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        is NetworkTestState.Completed -> {
                            val m = networkTestState.metrics
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricTile("PING", "${m.pingMs} ms", primary, Modifier.weight(1f))
                                MetricTile("JITTER", "${m.jitterMs} ms", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                                MetricTile("DOWN", "${"%.1f".format(m.downloadMbps)} Mbps", OnlineGreen, Modifier.weight(1f))
                            }
                            Text(m.verdict, style = MaterialTheme.typography.bodySmall, color = OnlineGreen)
                        }
                        is NetworkTestState.Failed -> {
                            Text(networkTestState.reason, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                        NetworkTestState.Idle -> {
                            Text(
                                "Measures real HTTPS latency, jitter, and download throughput to recommend 720p, 1080p, or 4K.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Streaming Settings Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = primary)
                        Text("Streaming & Controls", style = MaterialTheme.typography.titleMedium)
                    }

                    Text("Default Resolution", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StreamQuality.entries.forEach { q ->
                            FilterChip(
                                selected = localQuality == q,
                                onClick = {
                                    localQuality = q
                                    localBitrate = q.defaultBitrateMbps.toFloat()
                                },
                                label = { Text(q.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Text("Target Frame Rate", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 120).forEach { fps ->
                            FilterChip(
                                selected = localFps == fps,
                                onClick = { localFps = fps },
                                label = { Text("$fps FPS") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Text("Bitrate: ${localBitrate.toInt()} Mbps", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = localBitrate,
                        onValueChange = { localBitrate = it },
                        valueRange = 5f..80f,
                        colors = SliderDefaults.colors(thumbColor = primary, activeTrackColor = primary)
                    )

                    Text("Touch Controls Opacity: ${(localOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = localOpacity,
                        onValueChange = { localOpacity = it },
                        valueRange = 0.3f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = primary, activeTrackColor = primary)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Controller / Touch Vibration", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = localVibration,
                            onCheckedChange = { localVibration = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = primary)
                        )
                    }

                    Button(
                        onClick = {
                            onSaveStreamingSettings(localQuality, localFps, localBitrate.toInt(), localOpacity, localVibration)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.fillMaxWidth().testTag("save_stream_settings_btn")
                    ) {
                        Text("SAVE STREAMING SETTINGS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // APK Generation & Installation Guide Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showApkGuide = true }
                    .testTag("apk_guide_card"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = primary, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("APK Generation & Install Guide", style = MaterialTheme.typography.titleMedium, color = primary)
                        Text("Step-by-step instructions to build and install the Android APK.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Gaming History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = primary)
                    Text("Gaming History", style = MaterialTheme.typography.titleMedium)
                }
                if (history.isNotEmpty()) {
                    IconButton(onClick = onClearHistory, modifier = Modifier.testTag("clear_history_btn")) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear history", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        "No sessions logged yet. Launch any game via Steam Play, Cloud Streaming, or Demo Mode to see your history here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(history, key = { it.id }) { session ->
                val dateStr = remember(session.timestamp) {
                    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(session.timestamp))
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.gameTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${session.mode} • ${session.qualityLabel} • $dateStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (session.isDemo) "DEMO" else "LIVE",
                            dotColor = if (session.isDemo) DemoAmber else OnlineGreen,
                            containerColor = if (session.isDemo) DemoAmberBg else MaterialTheme.colorScheme.secondaryContainer,
                            textColor = if (session.isDemo) DemoAmber else OnlineGreen
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }
    }
}

@Composable
private fun MetricTile(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
        }
    }
}
