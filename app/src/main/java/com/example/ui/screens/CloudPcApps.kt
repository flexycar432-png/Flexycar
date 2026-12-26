package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.LaunchBridge
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameEntity
import com.example.data.model.NetworkTestState
import com.example.ui.components.PlayVerseArtworkImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal val WinAccentBlue = Color(0xFF0067C0)
internal val WinSuccessGreen = Color(0xFF0F7B0F)
internal val WinDangerRed = Color(0xFFC42B1C)
internal val WinWarnAmber = Color(0xFF9D5D00)

internal data class WinPalette(
    val isDark: Boolean,
    val surface: Color,
    val surfaceAlt: Color,
    val card: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color = WinAccentBlue
)

internal fun winPalette(isDark: Boolean) = if (isDark) {
    WinPalette(
        isDark = true,
        surface = Color(0xFF202020),
        surfaceAlt = Color(0xFF191919),
        card = Color(0xFF2B2B2B),
        border = Color.White.copy(alpha = 0.09f),
        textPrimary = Color(0xFFF3F3F3),
        textSecondary = Color(0xFFB3B3B3),
        accent = Color(0xFF60CDFF)
    )
} else {
    WinPalette(
        isDark = false,
        surface = Color(0xFFF9F9F9),
        surfaceAlt = Color(0xFFF0F3F7),
        card = Color.White,
        border = Color.Black.copy(alpha = 0.09f),
        textPrimary = Color(0xFF1A1A1A),
        textSecondary = Color(0xFF5D5D5D),
        accent = WinAccentBlue
    )
}

@Composable
internal fun ThisPcApp(
    context: Context,
    palette: WinPalette,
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
            "%.1f GB free / %.1f GB RAM".format(mi.availMem / 1_073_741_824.0, mi.totalMem / 1_073_741_824.0)
        }.getOrDefault("Device RAM")
    }
    val activeItems = remember(userItems) { userItems.filter { !it.inRecycleBin } }
    val binCount = remember(userItems) { userItems.count { it.inRecycleBin } }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Devices and drives — ${Build.MODEL}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PcAppIcon("pc_this_pc", size = 24.dp)
                            Text("Local Disk (C:)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        }
                        LinearProgressIndicator(
                            progress = { storageStats.third },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(3.dp)),
                            color = if (storageStats.third > 0.85f) WinDangerRed else palette.accent,
                            trackColor = palette.border
                        )
                        Text(
                            "${"%.1f".format(storageStats.first)} GB used of ${"%.1f".format(storageStats.second)} GB",
                            fontSize = 10.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f).clickable { onOpenGames() },
                    shape = RoundedCornerShape(8.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PcAppIcon("pc_explorer", size = 24.dp)
                            Text("Games Library (D:)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        }
                        Text("$gamesCount games available", fontSize = 11.sp, color = palette.textPrimary)
                        Text(ramInfo, fontSize = 10.sp, color = WinSuccessGreen)
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Desktop & Documents (${activeItems.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                OutlinedButton(onClick = onOpenRecycleBin) {
                    Text("Recycle Bin ($binCount)", fontSize = 11.sp, color = palette.accent)
                }
            }
        }
        items(activeItems, key = { "pcfile_${it.id}" }) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { onOpenItem(item) },
                shape = RoundedCornerShape(6.dp),
                color = palette.card,
                border = BorderStroke(0.7.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        PcAppIcon(if (item.type == UserItemType.FOLDER) "pc_folder" else "pc_notepad", size = 22.dp)
                        Column {
                            Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.createdAt, fontSize = 10.sp, color = palette.textSecondary)
                        }
                    }
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Move to Recycle Bin", tint = WinDangerRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun RecycleBinApp(
    palette: WinPalette,
    trashedItems: List<DesktopUserItem>,
    onRestore: (DesktopUserItem) -> Unit,
    onDeleteForever: (DesktopUserItem) -> Unit,
    onEmptyAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${trashedItems.size} item(s) in Recycle Bin", fontSize = 12.sp, color = palette.textPrimary)
            Button(
                onClick = onEmptyAll,
                enabled = trashedItems.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = WinDangerRed, contentColor = Color.White)
            ) {
                Text("Empty Recycle Bin", fontSize = 11.sp)
            }
        }
        if (trashedItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("This folder is empty.", fontSize = 12.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(trashedItems, key = { "trash_${it.id}" }) { item ->
                    Surface(shape = RoundedCornerShape(6.dp), color = palette.card, border = BorderStroke(0.7.dp, palette.border)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(if (item.type == UserItemType.FOLDER) Icons.Outlined.Folder else Icons.Outlined.Description, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                Text(item.name, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row {
                                IconButton(onClick = { onRestore(item) }) {
                                    Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore", tint = WinSuccessGreen, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteForever(item) }) {
                                    Icon(Icons.Rounded.DeleteForever, contentDescription = "Delete permanently", tint = WinDangerRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class WinStoreItem(
    val iconId: String,
    val title: String,
    val subtitle: String,
    val url: String? = null,
    val packageName: String? = null,
    val action: String = "Open"
)

@Composable
internal fun MicrosoftStoreApp(
    context: Context,
    palette: WinPalette,
    onOpenInBrowser: (String) -> Unit
) {
    val entries = remember {
        listOf(
            WinStoreItem("pc_chrome", "Google Chrome (Web)", "Opens right inside Cloud PC browser", url = "https://www.google.com/"),
            WinStoreItem("pc_youtube", "YouTube", "Watch videos inside Cloud PC window", url = "https://m.youtube.com/"),
            WinStoreItem("pc_ms_store", "Microsoft 365 (Word / Excel / PPT)", "Official Microsoft Office Web suite", url = "https://www.office.com/"),
            WinStoreItem("pc_terminal", "Visual Studio Code Web", "Official code editor in Cloud PC", url = "https://vscode.dev/"),
            WinStoreItem("pc_steam", "Steam Store", "Browse your real Steam catalog", url = "https://store.steampowered.com/"),
            WinStoreItem("pc_rdp", "Windows App / Microsoft RDP", "Connect real Windows 10/11 PC", packageName = LaunchBridge.RDP_PACKAGE, action = "Get"),
            WinStoreItem("pc_explorer", "Xbox Cloud Gaming", "Stream Forza Horizon 5 & Game Pass", url = RealCloudServerCatalog.servers[1].webUrl),
            WinStoreItem("pc_explorer", "NVIDIA GeForce NOW", "Stream Steam PC library via RTX", url = RealCloudServerCatalog.servers[0].webUrl),
            WinStoreItem("pc_steam", "Steam Link App", "Official Valve mobile streaming app", packageName = LaunchBridge.STEAM_LINK_PACKAGE, action = "Get"),
            WinStoreItem("pc_explorer", "Moonlight Streaming", "Pair Sunshine PC for low-latency gaming", packageName = LaunchBridge.MOONLIGHT_PACKAGE, action = "Get")
        )
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item { Text("Apps & Games (Web apps open directly inside Cloud PC!)", fontSize = 11.sp, color = palette.textSecondary) }
        items(entries) { entry ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (entry.url != null) {
                            onOpenInBrowser(entry.url)
                        } else if (entry.packageName != null) {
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
                    },
                shape = RoundedCornerShape(8.dp),
                color = palette.card,
                border = BorderStroke(0.7.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        PcAppIcon(entry.iconId, size = 26.dp)
                        Column {
                            Text(entry.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.subtitle, fontSize = 10.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(shape = RoundedCornerShape(5.dp), color = palette.accent) {
                        Text(entry.action, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun NotepadApp(palette: WinPalette, fileName: String, text: String, onTextChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$fileName — Auto-saved locally", fontSize = 10.sp, color = palette.textSecondary)
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(6.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border)
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxSize().padding(10.dp).testTag("pc_notepad_input")
            )
        }
    }
}

@Composable
internal fun CalculatorApp(palette: WinPalette) {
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
                    "+" -> a + b; "-" -> a - b; "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else Double.NaN
                    else -> b
                }
                display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else "%.4f".format(res).trimEnd('0').trimEnd('.')
                first = null; op = null; resetNext = true
            }
            else -> { display = if (display == "0" || resetNext) key else display + key; resetNext = false }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = display,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
        )
        listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        ).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { k ->
                    val isEq = k == "="
                    val isOp = k in setOf("÷", "×", "-", "+", "C")
                    Surface(
                        modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(6.dp)).clickable { press(k) },
                        shape = RoundedCornerShape(6.dp),
                        color = if (isEq) palette.accent else if (isOp) palette.surfaceAlt else palette.card,
                        border = BorderStroke(0.7.dp, palette.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(k, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = if (isEq) Color.White else palette.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

private data class PaintStroke(val start: Offset, val end: Offset, val color: Color, val width: Float)

@Composable
internal fun PaintApp(palette: WinPalette) {
    val strokes = remember { mutableStateListOf<PaintStroke>() }
    var activeColor by remember { mutableStateOf(Color(0xFF0067C0)) }
    var brushSize by remember { mutableFloatStateOf(8f) }
    val colors = listOf(Color.Black, Color(0xFFE53935), Color(0xFF0067C0), Color(0xFF2E7D32), Color(0xFFF9A825), Color(0xFF8E24AA))

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                colors.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(if (c == activeColor) 2.5.dp else 1.dp, if (c == activeColor) palette.accent else Color.Gray, CircleShape)
                            .clickable { activeColor = c }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { brushSize = if (brushSize < 12f) 16f else 6f }) {
                    Text(if (brushSize > 12f) "Thick" else "Thin", fontSize = 10.sp)
                }
                Button(onClick = { strokes.clear() }, colors = ButtonDefaults.buttonColors(containerColor = palette.accent)) {
                    Text("Clear", fontSize = 10.sp, color = Color.White)
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)),
            color = Color.White,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeColor, brushSize) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val end = change.position
                            val start = end - dragAmount
                            strokes.add(PaintStroke(start, end, activeColor, brushSize))
                        }
                    }
            ) {
                strokes.forEach { s ->
                    drawLine(s.color, s.start, s.end, strokeWidth = s.width, cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
internal fun TerminalApp(
    userItems: List<DesktopUserItem>,
    onCreateItem: (name: String, type: UserItemType) -> Unit,
    onDeleteByName: (String) -> Boolean
) {
    var cmdInput by remember { mutableStateOf("") }
    val history = remember {
        mutableStateListOf(
            "Play Verse Windows Terminal [Demo Shell v1.0]",
            "Type 'help' to see supported commands.",
            ""
        )
    }

    fun runCommand(raw: String) {
        val line = raw.trim()
        history.add("C:\\Users\\Gamer> $line")
        if (line.isEmpty()) return
        val parts = line.split(" ", limit = 2)
        val cmd = parts[0].lowercase(Locale.getDefault())
        val arg = parts.getOrNull(1).orEmpty().trim()
        when (cmd) {
            "help" -> history.add("Commands: help, dir, ls, ver, date, time, whoami, ipconfig, echo, mkdir, type, del, cls")
            "cls", "clear" -> history.clear()
            "ver" -> history.add("Play Verse Cloud PC Workspace (Android ${Build.VERSION.RELEASE} • ${Build.MODEL})")
            "date" -> history.add(formatPcDate())
            "time" -> history.add(formatPcTime())
            "whoami" -> history.add("playverse\\${Build.MODEL.replace(" ", "_").lowercase(Locale.getDefault())}")
            "ipconfig" -> history.add("Local Demo Adapter — Open Task Manager or Speed Test for live network details.")
            "echo" -> history.add(arg)
            "dir", "ls" -> {
                val active = userItems.filter { !it.inRecycleBin }
                if (active.isEmpty()) history.add("(empty)")
                else active.forEach { history.add(if (it.type == UserItemType.FOLDER) "<DIR>  ${it.name}" else "FILE   ${it.name}") }
            }
            "mkdir" -> {
                if (arg.isEmpty()) history.add("Usage: mkdir <folder_name>")
                else { onCreateItem(arg, UserItemType.FOLDER); history.add("Created folder: $arg") }
            }
            "type" -> {
                val match = userItems.firstOrNull { it.name.equals(arg, true) && !it.inRecycleBin }
                history.add(match?.content?.ifEmpty { "(empty file)" } ?: "File not found: $arg")
            }
            "del" -> {
                if (arg.isEmpty()) history.add("Usage: del <name>")
                else history.add(if (onDeleteByName(arg)) "Moved '$arg' to Recycle Bin." else "Item not found: $arg")
            }
            else -> history.add("'$cmd' is not recognized. Type 'help'.")
        }
        cmdInput = ""
    }

    Column(
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)).background(Color(0xFF0C0C0C)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(history) { line ->
                Text(line, color = Color(0xFFCCCCCC), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("C:\\Users\\Gamer>", color = Color(0xFF60CDFF), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            BasicTextField(
                value = cmdInput,
                onValueChange = { cmdInput = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                cursorBrush = SolidColor(Color.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { runCommand(cmdInput) }),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun GamesExplorerApp(palette: WinPalette, games: List<GameEntity>, onOpenGame: (GameEntity) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 128.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(games, key = { "win_game_${it.id}" }) { game ->
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onOpenGame(game) },
                shape = RoundedCornerShape(8.dp),
                color = palette.card,
                border = BorderStroke(0.8.dp, palette.border)
            ) {
                Column {
                    PlayVerseArtworkImage(
                        drawableRes = game.drawableRes,
                        imageUrl = game.steamCoverUrl,
                        contentDescription = game.title,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    )
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(game.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(game.platformEnum.label, fontSize = 9.sp, color = palette.accent)
                    }
                }
            }
        }
    }
}

@Composable
internal fun RdpConnectionApp(
    palette: WinPalette,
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
    onOpenUrlInBrowser: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = palette.accent.copy(alpha = 0.10f), border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f))) {
            Text(
                "Connect a real Windows 10/11 PC (free via Tailscale) or a real cloud Windows PC (Windows 365 / Shadow PC) using Microsoft RDP to run real .exe apps & PC games.",
                fontSize = 11.sp,
                color = palette.textPrimary,
                modifier = Modifier.padding(8.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = host, onValueChange = onHostChange, label = { Text("Windows IP / Hostname") }, singleLine = true, modifier = Modifier.weight(2f).testTag("rdp_host_input"))
            OutlinedTextField(value = port, onValueChange = onPortChange, label = { Text("Port") }, singleLine = true, modifier = Modifier.weight(0.8f))
        }
        OutlinedTextField(value = username, onValueChange = onUserChange, label = { Text("Windows Username (password inside Microsoft RDP)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (statusMsg != null) {
            Text(statusMsg, fontSize = 11.sp, color = if (online) WinSuccessGreen else WinWarnAmber)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTestPort, modifier = Modifier.weight(1f).testTag("rdp_test_btn")) {
                Text(if (testing) "Testing..." else "Check Port", fontSize = 11.sp, color = palette.accent)
            }
            Button(onClick = onLaunchRdp, colors = ButtonDefaults.buttonColors(containerColor = palette.accent), modifier = Modifier.weight(1.3f).testTag("rdp_connect_btn")) {
                Text(if (isRdpAppInstalled) "Connect RDP" else "Get Win App", fontSize = 11.sp, color = Color.White)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onOpenSunshine, modifier = Modifier.weight(1f)) { Text("Sunshine PC", fontSize = 10.sp) }
            OutlinedButton(onClick = { onOpenUrlInBrowser("https://shadow.tech/") }, modifier = Modifier.weight(1f)) { Text("Shadow PC", fontSize = 10.sp) }
            OutlinedButton(onClick = { onOpenUrlInBrowser("https://www.microsoft.com/windows-365") }, modifier = Modifier.weight(1f)) { Text("Win 365", fontSize = 10.sp) }
        }
    }
}

@Composable
internal fun TaskManagerApp(
    context: Context,
    palette: WinPalette,
    networkTestState: NetworkTestState,
    connectedDevices: ConnectedInputDevices,
    onRunTest: () -> Unit,
    onConnectHost: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    val hw = remember(context) { collectDeviceHardwareStats(context) }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.7.dp, palette.border)) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("CPU — ${hw.cpuSummary}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text("Display: ${hw.displaySummary}  •  Battery: ${hw.batteryPct}%  •  Kernel: ${hw.kernelVersion}", fontSize = 10.sp, color = palette.textSecondary)
            }
        }
        Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.7.dp, palette.border)) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Memory (RAM): ${hw.ramSummary}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                LinearProgressIndicator(progress = { hw.ramRatio }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)), color = palette.accent)
            }
        }
        Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.7.dp, palette.border)) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Disk (Storage): ${hw.storageSummary}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                LinearProgressIndicator(progress = { hw.storageRatio }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)), color = if (hw.storageRatio > 0.85f) WinDangerRed else WinSuccessGreen)
            }
        }
        Text(
            "Input: Gamepad=${if (connectedDevices.hasGamepad) "Connected" else "None"} • Keyboard=${if (connectedDevices.hasKeyboard) "Connected" else "Touch"} • Mouse=${if (connectedDevices.hasMouse) "Connected" else "Touch"}",
            fontSize = 10.sp,
            color = palette.textPrimary
        )
        when (networkTestState) {
            is NetworkTestState.Running -> {
                LinearProgressIndicator(progress = { networkTestState.progress }, modifier = Modifier.fillMaxWidth(), color = palette.accent)
                Text(networkTestState.phase, fontSize = 10.sp, color = palette.textSecondary)
            }
            is NetworkTestState.Completed -> {
                val m = networkTestState.metrics
                Text("Ping: ${m.pingMs}ms • Jitter: ${m.jitterMs}ms • ${"%.1f".format(m.downloadMbps)} Mbps", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = WinSuccessGreen)
                Text(m.verdict, fontSize = 10.sp, color = palette.textSecondary)
            }
            is NetworkTestState.Failed -> Text(networkTestState.reason, fontSize = 11.sp, color = WinDangerRed)
            NetworkTestState.Idle -> Text("Run speed test to check cloud streaming latency.", fontSize = 10.sp, color = palette.textSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onRunTest, colors = ButtonDefaults.buttonColors(containerColor = palette.accent), modifier = Modifier.weight(1f)) {
                Text("Speed Test", fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(onClick = onConnectHost, modifier = Modifier.weight(1f)) { Text("Sunshine PC", fontSize = 11.sp) }
            OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight", fontSize = 11.sp) }
        }
    }
}

@Composable
internal fun WindowsSettingsApp(
    context: Context,
    palette: WinPalette,
    themeMode: PcThemeMode,
    wallpaperIndex: Int,
    cursorEnabled: Boolean,
    cursorStyle: PcCursorStyle,
    showDesktopIcons: Boolean,
    connectedDevices: ConnectedInputDevices,
    rdpUser: String,
    rdpHost: String,
    onSelectTheme: (PcThemeMode) -> Unit,
    onSelectWallpaper: (Int) -> Unit,
    onToggleCursor: (Boolean) -> Unit,
    onSelectCursorStyle: (PcCursorStyle) -> Unit,
    onToggleDesktopIcons: (Boolean) -> Unit,
    onRunSpeedTest: () -> Unit,
    onOpenRdp: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit
) {
    var section by remember { mutableStateOf(SettingsSection.SYSTEM) }
    val audioMgr = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember(audioMgr) { audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeLevel by remember { mutableFloatStateOf(audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()) }
    val hw = remember(context) { collectDeviceHardwareStats(context) }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Left Windows 11 Settings Sidebar
        LazyColumn(modifier = Modifier.width(138.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(SettingsSection.entries) { item ->
                val selected = item == section
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (selected) palette.accent.copy(alpha = 0.14f) else Color.Transparent,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { section = item }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                        Box(modifier = Modifier.width(3.dp).height(14.dp).clip(CircleShape).background(if (selected) palette.accent else Color.Transparent))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(item.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Right Settings Detail Pane
        Column(modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(section.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            when (section) {
                SettingsSection.SYSTEM -> {
                    SettingsCard(palette, "Processor (CPU)", hw.cpuSummary) {
                        Text("Kernel: ${hw.kernelVersion}  •  Battery: ${hw.batteryPct}%", fontSize = 10.sp, color = palette.textSecondary)
                    }
                    SettingsCard(palette, "Installed Memory (RAM)", hw.ramSummary) {
                        LinearProgressIndicator(progress = { hw.ramRatio }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)), color = palette.accent)
                    }
                    SettingsCard(palette, "Storage (Local Disk C:)", hw.storageSummary) {
                        LinearProgressIndicator(progress = { hw.storageRatio }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)), color = if (hw.storageRatio > 0.85f) WinDangerRed else WinSuccessGreen)
                    }
                    SettingsCard(palette, "Display", hw.displaySummary) {
                        Text("Device: ${hw.deviceName} • Android ${hw.androidVersion}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                    SettingsCard(palette, "Sound — Master Volume", "${(volumeLevel * 100).toInt()}%") {
                        Slider(
                            value = volumeLevel,
                            onValueChange = {
                                volumeLevel = it
                                audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                            },
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                }
                SettingsSection.DEVICES -> {
                    SettingsCard(palette, "Connected Hardware", "Mouse: ${if (connectedDevices.hasMouse) "Yes" else "No"} • KB: ${if (connectedDevices.hasKeyboard) "Yes" else "No"}") {
                        Text("Gamepads detected: ${connectedDevices.gamepadNames.joinToString().ifEmpty { "None" }}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                    SettingsToggleCard(palette, "Custom Gaming Mouse Cursor", "Hide Android white pointer when mouse connects", cursorEnabled, onToggleCursor)
                    SettingsCard(palette, "Cursor Style", cursorStyle.name.replace('_', ' ')) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onSelectCursorStyle(PcCursorStyle.BLUE_GREEN) }, modifier = Modifier.weight(1f)) { Text("Blue-Green", fontSize = 10.sp) }
                            OutlinedButton(onClick = { onSelectCursorStyle(PcCursorStyle.CLASSIC_WHITE) }, modifier = Modifier.weight(1f)) { Text("Windows White", fontSize = 10.sp) }
                        }
                    }
                }
                SettingsSection.NETWORK -> {
                    SettingsCard(palette, "Wi-Fi & Cloud Latency", "Check ping, jitter & download bandwidth") {
                        Button(onClick = onRunSpeedTest, colors = ButtonDefaults.buttonColors(containerColor = palette.accent)) {
                            Text("Run Speed Test", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
                SettingsSection.PERSONALIZATION -> {
                    SettingsCard(palette, "Windows Theme Mode", if (themeMode == PcThemeMode.LIGHT) "Light (Windows 11)" else "Dark Mode") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onSelectTheme(PcThemeMode.LIGHT) }, modifier = Modifier.weight(1f)) { Text("Light", fontSize = 11.sp) }
                            OutlinedButton(onClick = { onSelectTheme(PcThemeMode.DARK) }, modifier = Modifier.weight(1f)) { Text("Dark", fontSize = 11.sp) }
                        }
                    }
                    SettingsCard(palette, "Background Wallpaper", pcWallpaperOptions[wallpaperIndex].label) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            pcWallpaperOptions.forEachIndexed { idx, opt ->
                                val sel = idx == wallpaperIndex
                                Surface(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).clickable { onSelectWallpaper(idx) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (sel) palette.accent else palette.surfaceAlt
                                ) {
                                    Text(opt.label.split(" ").first(), fontSize = 9.sp, color = if (sel) Color.White else palette.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp))
                                }
                            }
                        }
                    }
                    SettingsToggleCard(palette, "Show Desktop Icons", "Display shortcuts on the left edge", showDesktopIcons, onToggleDesktopIcons)
                }
                SettingsSection.APPS -> {
                    SettingsCard(palette, "Installed PC Workspace Apps", "14 built-in shortcuts") {
                        Text("Chrome, Edge, YouTube (in-app WebView), MS Store, This PC, Recycle Bin, Notepad, Calculator, Paint, Terminal, Task Manager, Win RDP, Games, Settings.", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }
                SettingsSection.ACCOUNTS -> {
                    SettingsCard(palette, "Saved RDP Account", rdpUser.ifEmpty { "Not configured" }) {
                        Text("Host: ${rdpHost.ifEmpty { "None" }} — Passwords are only entered inside official Microsoft RDP.", fontSize = 10.sp, color = palette.textSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(onClick = onOpenRdp) { Text("Configure Win RDP", fontSize = 10.sp) }
                    }
                }
                SettingsSection.TIME_LANGUAGE -> {
                    val tz = remember { TimeZone.getDefault().id }
                    val now = remember { SimpleDateFormat("EEEE, MMMM d, yyyy HH:mm", Locale.getDefault()).format(Date()) }
                    SettingsCard(palette, "Date, Time & Region", now) {
                        Text("Time zone: $tz • Locale: ${Locale.getDefault().displayName}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }
                SettingsSection.GAMING -> {
                    SettingsCard(palette, "Cloud Gaming Bridges", "Real PC streaming") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = onLaunchSteamLink, modifier = Modifier.weight(1f)) { Text("Steam Link", fontSize = 10.sp) }
                            OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight", fontSize = 10.sp) }
                        }
                    }
                }
                SettingsSection.UPDATE -> {
                    SettingsCard(palette, "Play Verse Cloud PC Status", "Up to date (v1.0)") {
                        Text("This is an Android-hosted Windows 11-style workspace with real in-app Chrome/YouTube WebView and Steam covers. For real Windows 10/11 OS updates & .exe apps, connect via Win RDP.", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(palette: WinPalette, title: String, subtitle: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.8.dp, palette.border)) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Text(subtitle, fontSize = 10.sp, color = palette.textSecondary)
            content()
        }
    }
}

@Composable
private fun SettingsToggleCard(palette: WinPalette, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.8.dp, palette.border)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text(subtitle, fontSize = 10.sp, color = palette.textSecondary)
            }
            Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = palette.accent))
        }
    }
}
