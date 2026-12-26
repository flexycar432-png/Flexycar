package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.NetworkTestState
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan

internal fun openExternalUrl(context: Context, url: String, preferChrome: Boolean = false) {
    val cleanUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    val uri = Uri.parse(cleanUrl)
    if (preferChrome && LaunchBridge.isPackageInstalled(context, "com.android.chrome")) {
        val chromeIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.android.chrome")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(chromeIntent) }.isSuccess) return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

@Composable
internal fun ThisPcApp(
    context: Context,
    userItems: List<DesktopUserItem>,
    gamesCount: Int,
    onOpenItem: (DesktopUserItem) -> Unit,
    onOpenGames: () -> Unit,
    onOpenRecycleBin: () -> Unit,
    onDeleteItem: (DesktopUserItem) -> Unit
) {
    val storageStats = remember {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalGb = (stat.totalBytes / 1_073_741_824.0).coerceAtLeast(1.0)
            val freeGb = (stat.availableBytes / 1_073_741_824.0).coerceAtLeast(0.0)
            Triple(totalGb - freeGb, totalGb, ((totalGb - freeGb) / totalGb).toFloat().coerceIn(0f, 1f))
        }.getOrDefault(Triple(0.0, 0.0, 0f))
    }
    val ramInfo = remember(context) {
        runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            val totalGb = mi.totalMem / 1_073_741_824.0
            val availGb = mi.availMem / 1_073_741_824.0
            "%.1f GB free / %.1f GB RAM".format(availGb, totalGb)
        }.getOrDefault("Android Device RAM")
    }
    val activeItems = remember(userItems) { userItems.filter { !it.inRecycleBin } }
    val binCount = remember(userItems) { userItems.count { it.inRecycleBin } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Devices and drives (${Build.MODEL})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.07f),
                    border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(18.dp))
                            Text("Local Disk (C:)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                        LinearProgressIndicator(
                            progress = { storageStats.third },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (storageStats.third > 0.85f) ErrorCrimson else SteamCyan,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                        Text(
                            "${"%.1f".format(storageStats.first)} GB used of ${"%.1f".format(storageStats.second)} GB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f).clickable { onOpenGames() },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.07f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Games Drive (D:)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                        Text("$gamesCount installed titles in library", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        Text(ramInfo, style = MaterialTheme.typography.labelSmall, color = OnlineGreen)
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Desktop Files & Folders (${activeItems.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                OutlinedButton(onClick = onOpenRecycleBin) {
                    Text("Recycle Bin ($binCount)", style = MaterialTheme.typography.labelSmall, color = DemoAmber)
                }
            }
        }
        items(activeItems, key = { "pcfile_${it.id}" }) { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenItem(item) },
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.06f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(
                            if (item.type == UserItemType.FOLDER) Icons.Outlined.Folder else Icons.Outlined.Description,
                            contentDescription = null,
                            tint = if (item.type == UserItemType.FOLDER) DemoAmber else SteamCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(item.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.createdAt, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Move to Recycle Bin", tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun RecycleBinApp(
    trashedItems: List<DesktopUserItem>,
    onRestore: (DesktopUserItem) -> Unit,
    onDeleteForever: (DesktopUserItem) -> Unit,
    onEmptyAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${trashedItems.size} item(s) in Recycle Bin",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Button(
                onClick = onEmptyAll,
                enabled = trashedItems.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson, contentColor = Color.White)
            ) {
                Text("Empty Bin", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (trashedItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Recycle Bin is empty.\nDelete any desktop file or folder to send it here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(trashedItems, key = { "trash_${it.id}" }) { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.06f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(
                                    if (item.type == UserItemType.FOLDER) Icons.Outlined.Folder else Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(item.name, style = MaterialTheme.typography.bodySmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row {
                                IconButton(onClick = { onRestore(item) }) {
                                    Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore", tint = OnlineGreen, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteForever(item) }) {
                                    Icon(Icons.Rounded.DeleteForever, contentDescription = "Delete permanently", tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class StoreEntry(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val url: String? = null,
    val packageName: String? = null,
    val actionLabel: String = "GET"
)

@Composable
internal fun MicrosoftStoreApp(context: Context) {
    val entries = remember {
        listOf(
            StoreEntry("Microsoft 365 (Word, Excel, PPT)", "Official Microsoft web & Android suite", SteamCyan, url = "https://www.office.com/", actionLabel = "OPEN"),
            StoreEntry("Windows App / Microsoft RDP", "Real Windows 10/11 remote desktop client", SteamCyan, packageName = LaunchBridge.RDP_PACKAGE, actionLabel = "PLAY STORE"),
            StoreEntry("Steam Mobile & Steam Link", "Official Valve login & PC game streaming", SteamCyan, packageName = LaunchBridge.STEAM_LINK_PACKAGE, actionLabel = "GET"),
            StoreEntry("Moonlight Game Streaming", "Stream your real RTX/Windows PC via Sunshine", OnlineGreen, packageName = LaunchBridge.MOONLIGHT_PACKAGE, actionLabel = "GET"),
            StoreEntry("Visual Studio Code Web", "Lightweight PC code editor in browser", Color(0xFF64B5F6), url = "https://vscode.dev/", actionLabel = "OPEN"),
            StoreEntry("Microsoft Teams", "Video calls, chat & workspace", Color(0xFF9FA8DA), url = "https://teams.microsoft.com/", actionLabel = "OPEN"),
            StoreEntry("Xbox Cloud Gaming", "Stream Forza Horizon 5 & Game Pass", OnlineGreen, url = RealCloudServerCatalog.servers[1].webUrl, actionLabel = "OPEN"),
            StoreEntry("NVIDIA GeForce NOW", "Play Steam library on NVIDIA RTX servers", OnlineGreen, url = RealCloudServerCatalog.servers[0].webUrl, actionLabel = "OPEN"),
            StoreEntry("Google Chrome", "Full PC-style web browsing", DemoAmber, packageName = "com.android.chrome", actionLabel = "OPEN")
        )
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            Text(
                "Official Microsoft, Gaming & PC Productivity Apps (opens real web app or Play Store)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(entries) { entry ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        when {
                            entry.packageName != null -> {
                                if (LaunchBridge.isPackageInstalled(context, entry.packageName)) {
                                    runCatching {
                                        context.packageManager.getLaunchIntentForPackage(entry.packageName)
                                            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            ?.let { context.startActivity(it) }
                                    }
                                } else {
                                    LaunchBridge.openPlayStore(context, entry.packageName)
                                }
                            }
                            entry.url != null -> openExternalUrl(context, entry.url)
                        }
                    },
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.07f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = entry.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(entry.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text(entry.actionLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = entry.accent)
                }
            }
        }
    }
}

@Composable
internal fun BrowserHubApp(
    context: Context,
    preferChrome: Boolean,
    onOpenSteam: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val links = listOf(
        "Google Search" to "https://www.google.com/",
        "YouTube" to "https://www.youtube.com/",
        "Official Steam Login" to "https://steamcommunity.com/login/home/",
        "Microsoft 365 (Word / Excel / Docs)" to "https://www.office.com/",
        "Windows 365 Cloud PC" to "https://www.microsoft.com/windows-365",
        "Shadow PC (Real Windows 11 Gaming PC)" to "https://shadow.tech/",
        "NVIDIA GeForce NOW" to RealCloudServerCatalog.servers[0].webUrl,
        "Xbox Cloud Gaming (Forza Horizon 5)" to RealCloudServerCatalog.servers[1].webUrl,
        "Boosteroid (Steam GTA V / RDR2)" to RealCloudServerCatalog.servers[2].webUrl
    )
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Google or type URL...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SteamCyan,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Button(
                onClick = {
                    val trimmed = query.trim()
                    if (trimmed.isNotEmpty()) {
                        val target = if (trimmed.contains(".") && !trimmed.contains(" ")) trimmed
                        else "https://www.google.com/search?q=${Uri.encode(trimmed)}"
                        openExternalUrl(context, target, preferChrome = preferChrome)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SteamCyan, contentColor = Color.Black)
            ) {
                Text("GO", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(links) { (label, url) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (label.startsWith("Official Steam")) {
                                onOpenSteam()
                            } else {
                                openExternalUrl(context, url, preferChrome = preferChrome)
                            }
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.07f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(16.dp))
                            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Open", tint = SteamCyan, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun RdpConnectionApp(
    host: String,
    port: String,
    username: String,
    statusMsg: String?,
    testing: Boolean,
    online: Boolean,
    isRdpAppInstalled: Boolean,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUserChange: (String) -> Unit,
    onTestPort: () -> Unit,
    onLaunchRdp: () -> Unit,
    onOpenSunshine: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = DemoAmberBg,
            border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.55f))
        ) {
            Text(
                text = "Demo Desktop Mode runs locally. For a real Windows 10/11 PC, enter your PC IP (free via Tailscale) or use Shadow PC / Windows 365 below via Microsoft RDP.",
                style = MaterialTheme.typography.bodySmall,
                color = DemoAmber,
                modifier = Modifier.padding(8.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = host,
                onValueChange = onHostChange,
                label = { Text("Windows IP / Hostname") },
                singleLine = true,
                modifier = Modifier.weight(2f).testTag("rdp_host_input"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            OutlinedTextField(
                value = port,
                onValueChange = onPortChange,
                label = { Text("Port") },
                singleLine = true,
                modifier = Modifier.weight(0.8f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
        }

        OutlinedTextField(
            value = username,
            onValueChange = onUserChange,
            label = { Text("Windows Username (password inside Microsoft RDP)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SteamCyan, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )

        if (statusMsg != null) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.labelSmall,
                color = if (online) OnlineGreen else DemoAmber
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onTestPort,
                border = BorderStroke(1.dp, SteamCyan),
                modifier = Modifier.weight(1f).testTag("rdp_test_btn")
            ) {
                Text(if (testing) "TESTING..." else "CHECK PORT", color = SteamCyan, style = MaterialTheme.typography.labelSmall)
            }
            Button(
                onClick = onLaunchRdp,
                colors = ButtonDefaults.buttonColors(containerColor = SteamCyan, contentColor = Color.Black),
                modifier = Modifier.weight(1.3f).testTag("rdp_connect_btn")
            ) {
                Text(
                    if (isRdpAppInstalled) "CONNECT RDP" else "GET WIN APP / RDP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onOpenSunshine, modifier = Modifier.weight(1f)) {
                Text("Sunshine PC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            OutlinedButton(onClick = { onOpenUrl("https://shadow.tech/") }, modifier = Modifier.weight(1f)) {
                Text("Shadow PC", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            OutlinedButton(onClick = { onOpenUrl("https://www.microsoft.com/windows-365") }, modifier = Modifier.weight(1f)) {
                Text("Win 365", style = MaterialTheme.typography.labelSmall, color = SteamCyan)
            }
        }
    }
}

@Composable
internal fun NotepadApp(
    fileName: String,
    text: String,
    onTextChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "Editing $fileName — auto-saved locally on your device",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxSize().testTag("pc_notepad_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF070B09),
                unfocusedContainerColor = Color(0xFF070B09),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
        )
    }
}

@Composable
internal fun CalculatorApp(accent: Color) {
    var display by remember { mutableStateOf("0") }
    var first by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun press(key: String) {
        when (key) {
            "C" -> { display = "0"; first = null; op = null; resetNext = false }
            "+", "-", "×", "÷" -> { first = display.toDoubleOrNull() ?: 0.0; op = key; resetNext = true }
            "=" -> {
                val a = first ?: return
                val b = display.toDoubleOrNull() ?: 0.0
                val res = when (op) {
                    "+" -> a + b
                    "-" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else Double.NaN
                    else -> b
                }
                display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else "%.4f".format(res).trimEnd('0').trimEnd('.')
                first = null; op = null; resetNext = true
            }
            else -> {
                display = if (display == "0" || resetNext) key else display + key
                resetNext = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), color = Color(0xFF060A08)) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { k ->
                    val isOp = k in setOf("÷", "×", "-", "+", "=")
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { press(k) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (k == "=") accent else if (isOp) Color(0xFF1A2820) else Color(0xFF121A16)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(k, style = MaterialTheme.typography.titleMedium, color = if (k == "=") Color.Black else Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GamesExplorerApp(games: List<GameEntity>, onOpenGame: (GameEntity) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(games, key = { "exp_${it.id}" }) { game ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenGame(game) },
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.06f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(game.title, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Text(game.platformEnum.label, style = MaterialTheme.typography.labelSmall, color = SteamCyan)
                }
            }
        }
    }
}

@Composable
internal fun TaskManagerApp(
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onRunTest: () -> Unit,
    onConnectHost: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Input: Gamepad=${if (connectedDevices.hasGamepad) "Connected" else "Touch"} • KB=${if (connectedDevices.hasKeyboard) "Yes" else "No"} • Mouse=${if (connectedDevices.hasMouse) "Yes" else "No"}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White
        )
        when (networkTestState) {
            is NetworkTestState.Running -> {
                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
                Text(networkTestState.phase, style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            is NetworkTestState.Completed -> {
                val m = networkTestState.metrics
                Text("Ping: ${m.pingMs}ms  •  Jitter: ${m.jitterMs}ms  •  ${"%.1f".format(m.downloadMbps)} Mbps", style = MaterialTheme.typography.labelMedium, color = OnlineGreen)
                Text(m.verdict, style = MaterialTheme.typography.bodySmall, color = OnlineGreen)
            }
            is NetworkTestState.Failed -> Text(networkTestState.reason, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
            NetworkTestState.Idle -> Text("Run speed test to check streaming quality.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onRunTest, modifier = Modifier.weight(1f)) { Text("Speed Test") }
            OutlinedButton(onClick = onConnectHost, modifier = Modifier.weight(1f)) { Text("Sunshine PC") }
            OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight") }
        }
    }
}

@Composable
internal fun SettingsPersonalizationApp(
    wallpaperIndex: Int,
    cursorEnabled: Boolean,
    onSelectWallpaper: (Int) -> Unit,
    onToggleCursor: (Boolean) -> Unit,
    onOpenRdp: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(18.dp))
            Text("Desktop Wallpaper", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            pcWallpaperOptions.forEachIndexed { idx, opt ->
                val selected = idx == wallpaperIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectWallpaper(idx) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) SteamCyan.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, if (selected) SteamCyan else Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = opt.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                        color = if (selected) SteamCyan else Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.06f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Mouse, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Custom Blue-Green Gaming Cursor", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("Hides default white arrow when a mouse connects", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(checked = cursorEnabled, onCheckedChange = onToggleCursor)
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.06f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Computer, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Connect Real Windows 10/11 PC", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("Open Win RDP for a real remote Windows host", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedButton(onClick = onOpenRdp) {
                    Text("Open RDP", style = MaterialTheme.typography.labelSmall, color = SteamCyan)
                }
            }
        }
    }
}
