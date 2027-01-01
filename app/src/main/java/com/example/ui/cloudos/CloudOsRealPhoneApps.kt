package com.example.ui.cloudos

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

internal data class RealInstalledApp(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?
)

private fun drawableToBitmap(drawable: Drawable, sizePx: Int = 128): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

internal suspend fun loadRealInstalledApps(context: Context): List<RealInstalledApp> = withContext(Dispatchers.IO) {
    runCatching {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(intent, 0)
        resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val bmp = runCatching { drawableToBitmap(info.loadIcon(pm)).asImageBitmap() }.getOrNull()
                RealInstalledApp(label = label, packageName = pkg, icon = bmp)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }.getOrDefault(emptyList())
}

internal fun launchRealApp(context: Context, packageName: String): Boolean {
    if (packageName == context.packageName) return false
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrElse {
        Toast.makeText(context, "Could not open app", Toast.LENGTH_SHORT).show()
        false
    }
}

internal fun launchRealDialer(context: Context) {
    val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { Toast.makeText(context, "No Phone app found", Toast.LENGTH_SHORT).show() }
}

internal fun launchRealMessages(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { Toast.makeText(context, "No Messages app found", Toast.LENGTH_SHORT).show() }
}

internal fun launchPlayStore(context: Context) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage("com.android.vending")?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (launchIntent != null && runCatching { context.startActivity(launchIntent); true }.getOrDefault(false)) {
        return
    }
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=cloud+gaming")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(marketIntent); true }.getOrDefault(false)) {
        return
    }
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(webIntent) }
        .onFailure { Toast.makeText(context, "Play Store unavailable on this device", Toast.LENGTH_SHORT).show() }
}

internal fun openAndroidSystemSettings(context: Context, action: String) {
    val primary = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val launched = runCatching { context.startActivity(primary); true }.getOrDefault(false)
    if (!launched) {
        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(fallback) }
            .onFailure { Toast.makeText(context, "Settings unavailable", Toast.LENGTH_SHORT).show() }
    }
}

@Composable
internal fun RealPhoneAppLibraryContent(
    isDark: Boolean,
    builtInApps: List<CloudOsAppId>,
    onOpenBuiltInApp: (CloudOsAppId) -> Unit,
    onExitToHome: () -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var refreshTick by remember { mutableIntStateOf(0) }
    var installedApps by remember { mutableStateOf<List<RealInstalledApp>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(refreshTick) {
        loading = true
        installedApps = loadRealInstalledApps(context)
        loading = false
    }

    val filtered = remember(installedApps, search) {
        val q = search.trim()
        if (q.isEmpty()) installedApps
        else installedApps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    val bg = if (isDark) Color(0xFF050507) else Color(0xFFF2F2F7)
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val fieldBg = if (isDark) Color(0xFF1A1C22) else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("cloudos_real_all_apps")
    ) {
        // Search Bar + Refresh
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search all apps (${installedApps.size})...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search apps", tint = sub) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = fieldBg,
                    unfocusedContainerColor = fieldBg,
                    focusedBorderColor = Color(0xFF0A84FF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = fg,
                    unfocusedTextColor = fg
                ),
                modifier = Modifier.weight(1f).testTag("cloudos_all_apps_search")
            )
            IconButton(
                onClick = { refreshTick += 1 },
                modifier = Modifier.testTag("cloudos_all_apps_refresh")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh installed apps", tint = Color(0xFF0A84FF))
            }
        }

        // Built-in ROM apps strip
        Text(
            text = "Built-in ROM & System Shortcuts",
            color = sub,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(builtInApps) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenBuiltInApp(app) }
                        .padding(vertical = 4.dp)
                ) {
                    CloudOsAppTile(
                        app = app,
                        iconScale = 0.88f,
                        boldText = false,
                        showLabel = false,
                        onClick = { onOpenBuiltInApp(app) }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = app.label,
                        color = fg,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        HorizontalDivider(
            color = if (isDark) Color(0xFF23252C) else Color(0xFFD1D1D6),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (loading) "Loading real installed apps..." else "All Installed Apps (${filtered.size})",
                color = sub,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tap any app to open real app",
                color = Color(0xFF0A84FF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (app.packageName == context.packageName) {
                                onExitToHome()
                            } else {
                                launchRealApp(context, app.packageName)
                            }
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("real_app_item_${app.packageName}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF1E2028) else Color.White,
                        modifier = Modifier.size(52.dp)
                    ) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = Color(0xFF0A84FF))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = app.label,
                        color = fg,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private data class RealSystemSettingRow(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val action: String
)

@Composable
internal fun RealPhoneSettingsListContent(
    hw: RealAndroidHardwareInfo,
    isDark: Boolean,
    romProfile: CloudOsDeviceProfile,
    onSelectRomProfile: (CloudOsDeviceProfile) -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenIosSettings: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var showAboutPhone by remember { mutableStateOf(false) }

    val usedStorageGb = (hw.totalStorageGb - hw.availStorageGb).coerceAtLeast(0.0)
    val usedPct = if (hw.totalStorageGb > 0.0) ((usedStorageGb / hw.totalStorageGb) * 100).toInt().coerceIn(0, 100) else 0

    val bg = if (isDark) Color(0xFF101114) else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1A1C21) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)

    if (showAboutPhone) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .testTag("cloudos_about_phone_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showAboutPhone = false }, modifier = Modifier.testTag("about_phone_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Settings", tint = fg)
                    }
                    Text("About phone", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = card,
                    border = BorderStroke(1.dp, Color(0xFF0A84FF).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF0A84FF).copy(alpha = 0.18f), modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.PhoneIphone, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(28.dp))
                                }
                            }
                            Column {
                                Text(romProfile.displayName, color = fg, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text(romProfile.osTag, color = Color(0xFF0A84FF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Text("Select Active Custom ROM Profile (15 / 16 / 18)", color = sub, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            CloudOsDeviceProfile.entries.forEach { profile ->
                                val selected = profile == romProfile
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) Color(0xFF0A84FF) else Color.Gray.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onSelectRomProfile(profile) }
                                        .testTag("about_switch_${profile.name.lowercase(Locale.US)}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = profile.shortLabel,
                                            color = if (selected) Color.White else fg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = sub.copy(alpha = 0.2f))
                        AboutSpecRow("Device Name", romProfile.displayName, fg, sub)
                        AboutSpecRow("Model Number", romProfile.modelCode, fg, sub)
                        AboutSpecRow("ROM Chip Profile", romProfile.chipName, fg, sub)
                        AboutSpecRow("ROM Memory / Storage", "${romProfile.virtualRam} • ${romProfile.virtualStorage}", fg, sub)
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Real Host Android Hardware & Network", color = Color(0xFF30D158), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        AboutSpecRow("Host Android OS", "Android ${hw.androidVersion} (SDK ${hw.sdkInt})", fg, sub)
                        AboutSpecRow("Host Device", "${hw.manufacturer} ${hw.model}", fg, sub)
                        AboutSpecRow("CPU Architecture", hw.abi, fg, sub)
                        AboutSpecRow("Live Network", hw.networkSummary, fg, sub)
                        AboutSpecRow("Live RAM", "${String.format(Locale.US, "%.2f", hw.availRamGb)} / ${String.format(Locale.US, "%.2f", hw.totalRamGb)} GB", fg, sub)
                        AboutSpecRow("Live Storage", "${String.format(Locale.US, "%.2f", hw.availStorageGb)} / ${String.format(Locale.US, "%.2f", hw.totalStorageGb)} GB", fg, sub)
                        AboutSpecRow("Battery", "${hw.batteryPct}%${if (hw.isCharging) " (Charging)" else ""}", fg, sub)

                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { openAndroidSystemSettings(context, Settings.ACTION_DEVICE_INFO_SETTINGS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Native Android About Phone", color = Color(0xFF0A84FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    val rows = remember(hw, usedPct, romProfile) {
        listOf(
            RealSystemSettingRow("About phone", "${romProfile.displayName} • ${romProfile.osTag}", Icons.Rounded.Info, "ABOUT_PHONE"),
            RealSystemSettingRow("Network & internet", "${hw.networkSummary} • Wi-Fi, hotspot", Icons.Rounded.Wifi, Settings.ACTION_WIRELESS_SETTINGS),
            RealSystemSettingRow("Connected devices", "${hw.bluetoothSummary} • Bluetooth, pairing", Icons.Rounded.BluetoothConnected, Settings.ACTION_BLUETOOTH_SETTINGS),
            RealSystemSettingRow("Apps", "Installed apps, defaults & permissions", Icons.Rounded.Apps, Settings.ACTION_APPLICATION_SETTINGS),
            RealSystemSettingRow("Notifications", if (hw.notificationsEnabled) "Allowed • History & conversations" else "Disabled • Tap to enable", Icons.Rounded.Notifications, Settings.ACTION_APP_NOTIFICATION_SETTINGS),
            RealSystemSettingRow("Battery", "${hw.batteryPct}%${if (hw.isCharging) " • Charging" else ""} • ${String.format(Locale.US, "%.1f°C", hw.batteryTempC)}", Icons.Rounded.BatteryFull, Settings.ACTION_BATTERY_SAVER_SETTINGS),
            RealSystemSettingRow("Storage", "$usedPct% used • ${String.format(Locale.US, "%.2f", hw.availStorageGb)} GB free", Icons.Rounded.Storage, Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
            RealSystemSettingRow("Sound & vibration", "Volume, haptics, Do Not Disturb", Icons.AutoMirrored.Rounded.VolumeUp, Settings.ACTION_SOUND_SETTINGS),
            RealSystemSettingRow("Display & touch", "Dark theme, font size, brightness", Icons.Rounded.Brightness6, Settings.ACTION_DISPLAY_SETTINGS),
            RealSystemSettingRow("Wallpaper & style", "Colors, themed icons, display", Icons.Rounded.Wallpaper, Settings.ACTION_DISPLAY_SETTINGS),
            RealSystemSettingRow("Accessibility", "Display, interaction, audio", Icons.Rounded.AccessibilityNew, Settings.ACTION_ACCESSIBILITY_SETTINGS),
            RealSystemSettingRow("Security & privacy", "App security, device lock, permissions", Icons.Rounded.Security, Settings.ACTION_SECURITY_SETTINGS),
            RealSystemSettingRow("Location", "GPS & location access services", Icons.Rounded.LocationOn, Settings.ACTION_LOCATION_SOURCE_SETTINGS),
            RealSystemSettingRow("System", "Languages, gestures, time, backup", Icons.Rounded.Settings, Settings.ACTION_SETTINGS)
        )
    }

    val filtered = remember(rows, query) {
        val q = query.trim()
        if (q.isEmpty()) rows
        else rows.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("cloudos_real_settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Settings", color = fg, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${romProfile.displayName} • ${hw.networkSummary}",
                        color = sub,
                        fontSize = 11.sp
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1E293B),
                    border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.5f)),
                    modifier = Modifier.size(44.dp).clickable { showAboutPhone = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Person, contentDescription = "Open About Phone", tint = Color(0xFF93C5FD))
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search settings", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search settings", tint = sub) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = card,
                    unfocusedContainerColor = card,
                    focusedBorderColor = Color(0xFF0A84FF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = fg,
                    unfocusedTextColor = fg
                ),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A84FF).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color(0xFF0A84FF).copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenIosSettings)
                        .testTag("open_ios_style_settings_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(18.dp))
                        Text("ROM Theme", color = fg, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF01875F).copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color(0xFF01875F).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenPlayStore)
                        .testTag("settings_open_play_store_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shop, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                        Text("Play Store", color = fg, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }

        items(filtered, key = { it.title }) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        if (row.action == "ABOUT_PHONE") {
                            showAboutPhone = true
                        } else {
                            openAndroidSystemSettings(context, row.action)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .testTag("real_setting_${row.title.lowercase(Locale.US).replace(" ", "_")}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = row.icon,
                    contentDescription = row.title,
                    tint = if (row.action == "ABOUT_PHONE") Color(0xFF0A84FF) else fg.copy(alpha = 0.9f),
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.title, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(row.subtitle, color = sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(
                    imageVector = if (row.action == "ABOUT_PHONE") Icons.AutoMirrored.Rounded.KeyboardArrowRight else Icons.Rounded.OpenInNew,
                    contentDescription = "Open ${row.title}",
                    tint = sub,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutSpecRow(label: String, value: String, fg: Color, sub: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = sub, fontSize = 12.sp)
        Text(value, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun RealPhoneSideControlRail(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenAllApps: () -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF0F172A).copy(alpha = 0.72f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            modifier = Modifier.size(48.dp)
        ) {
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.testTag("cloudos_side_rail_toggle")
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft,
                    contentDescription = if (expanded) "Collapse phone buttons" else "Expand phone buttons",
                    tint = Color.White
                )
            }
        }

        AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFE5E7EB).copy(alpha = 0.90f),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rail_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1F2937))
                    }
                    IconButton(onClick = onHome, modifier = Modifier.testTag("rail_home_btn")) {
                        Icon(Icons.Rounded.Home, contentDescription = "Home", tint = Color(0xFF1F2937))
                    }
                    IconButton(onClick = onOpenAllApps, modifier = Modifier.testTag("rail_all_apps_btn")) {
                        Icon(Icons.Rounded.Apps, contentDescription = "All Installed Apps", tint = Color(0xFF1F2937))
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                            }
                        },
                        modifier = Modifier.testTag("rail_vol_up_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume Up", tint = Color(0xFF1F2937))
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                            }
                        },
                        modifier = Modifier.testTag("rail_vol_down_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = "Volume Down", tint = Color(0xFF1F2937))
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI)
                            }
                        },
                        modifier = Modifier.testTag("rail_mute_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeMute, contentDescription = "Mute", tint = Color(0xFF1F2937))
                    }
                    IconButton(onClick = onLock, modifier = Modifier.testTag("rail_lock_btn")) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Lock Screen", tint = Color(0xFF1F2937))
                    }
                }
            }
        }
    }
}
