package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlin.math.abs

internal object CloudPcDemoRigSpecs {
    const val RIG_NAME = "PlayVerse-RTX5060 (Demo Rig)"
    const val GPU = "NVIDIA GeForce RTX 5060 (8 GB GDDR7)"
    const val CPU = "AMD Ryzen 7 7800X3D • 8C / 16T"
    const val RAM = "16 GB DDR5 (5600 MHz)"
    const val RAM_USED_GB = 6.4
    const val RAM_TOTAL_GB = 16.0
    const val SSD_LABEL = "Local Disk (C:) — 236 GB NVMe SSD"
    const val SSD_USED_GB = 92.4
    const val SSD_TOTAL_GB = 236.0
    const val HDD_LABEL = "Game Drive (D:) — 1 TB HDD"
    const val HDD_USED_GB = 336.0
    const val HDD_TOTAL_GB = 1000.0
    const val OS_VERSION = "Windows 11 Pro 24H2 (Demo Workspace)"
}

@Composable
internal fun GamingRigSpecCard(palette: WinPalette, modifier: Modifier = Modifier) {
    var cpuUtil by remember { mutableIntStateOf(24) }
    var gpuUtil by remember { mutableIntStateOf(18) }
    LaunchedEffect(Unit) {
        while (true) {
            cpuUtil = (19..34).random()
            gpuUtil = (12..29).random()
            delay(2000)
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(CloudPcDemoRigSpecs.RIG_NAME, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Surface(shape = RoundedCornerShape(4.dp), color = WinWarnAmber.copy(alpha = 0.18f)) {
                    Text("DEMO RIG", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = WinWarnAmber, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                }
            }
            Text("GPU: ${CloudPcDemoRigSpecs.GPU} ($gpuUtil%)", fontSize = 10.sp, color = WinSuccessGreen, fontWeight = FontWeight.Medium)
            Text("CPU: ${CloudPcDemoRigSpecs.CPU} ($cpuUtil%)", fontSize = 10.sp, color = palette.textPrimary)
            Text("RAM: ${CloudPcDemoRigSpecs.RAM} (${CloudPcDemoRigSpecs.RAM_USED_GB} GB used)", fontSize = 10.sp, color = palette.textSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("SSD (C:): 92.4 / 236 GB", fontSize = 9.sp, color = palette.textSecondary)
                    LinearProgressIndicator(progress = { (CloudPcDemoRigSpecs.SSD_USED_GB / CloudPcDemoRigSpecs.SSD_TOTAL_GB).toFloat() }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)), color = palette.accent, trackColor = palette.border)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("HDD (D:): 336 / 1000 GB", fontSize = 9.sp, color = palette.textSecondary)
                    LinearProgressIndicator(progress = { (CloudPcDemoRigSpecs.HDD_USED_GB / CloudPcDemoRigSpecs.HDD_TOTAL_GB).toFloat() }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)), color = WinSuccessGreen, trackColor = palette.border)
                }
            }
        }
    }
}

private data class DemoExeProgram(
    val fileName: String,
    val path: String,
    val sizeLabel: String,
    val description: String,
    val targetWindow: DesktopWindow?,
    val openRdp: Boolean = false
)

@Composable
internal fun ExeRunnerApp(
    palette: WinPalette,
    onOpenWindow: (DesktopWindow) -> Unit,
    onLaunchSteam: () -> Unit
) {
    val exeList = remember {
        listOf(
            DemoExeProgram("GTA5.exe", "D:\\Games\\GTA V\\GTA5.exe", "112 GB", "Opens Cloud Games / Steam Link bridge for real GTA V", DesktopWindow.MY_GAMES),
            DemoExeProgram("ForzaHorizon5.exe", "D:\\Games\\FH5\\ForzaHorizon5.exe", "103 GB", "Opens Cloud Games / Steam Link bridge", DesktopWindow.MY_GAMES),
            DemoExeProgram("VSCode.exe", "C:\\Program Files\\VSCode\\VSCode.exe", "380 MB", "Launches built-in Code Studio IDE", DesktopWindow.CODE_STUDIO),
            DemoExeProgram("PhotoEditor.exe", "C:\\Program Files\\EditStudio\\PhotoEditor.exe", "640 MB", "Launches Photo & Design Editing Studio", DesktopWindow.EDIT_STUDIO),
            DemoExeProgram("BookReader.exe", "C:\\Program Files\\Reader\\BookReader.exe", "85 MB", "Launches E-Book & Docs Reading Studio", DesktopWindow.READER_STUDIO),
            DemoExeProgram("Chrome.exe", "C:\\Program Files\\Google\\Chrome\\chrome.exe", "320 MB", "Opens embedded real Chrome WebView", DesktopWindow.CHROME),
            DemoExeProgram("Steam.exe", "C:\\Program Files (x86)\\Steam\\steam.exe", "910 MB", "Opens Steam Store / Link", null),
            DemoExeProgram("Notepad.exe", "C:\\Windows\\System32\\notepad.exe", "4 MB", "Opens persistent Notepad editor", DesktopWindow.NOTEPAD),
            DemoExeProgram("CustomSetup.exe", "D:\\Downloads\\CustomSetup.exe", "External", "Requires real Windows PC via Win RDP", DesktopWindow.RDP, openRdp = true)
        )
    }
    var statusBanner by remember { mutableStateOf("Select a program to run inside the Demo Rig or connect Win RDP for real Windows .exe binaries.") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = WinWarnAmber.copy(alpha = 0.14f), border = BorderStroke(0.7.dp, WinWarnAmber.copy(alpha = 0.5f))) {
            Text(
                "Honest .EXE Runner: Android cannot natively execute Windows x86 .exe binaries. Built-in tools & game bridges launch here; for native .exe apps, use Win RDP.",
                fontSize = 10.sp,
                color = palette.textPrimary,
                modifier = Modifier.padding(8.dp)
            )
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(exeList, key = { it.fileName }) { prog ->
                Surface(shape = RoundedCornerShape(8.dp), color = palette.card, border = BorderStroke(0.7.dp, palette.border)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prog.fileName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("${prog.path}  •  ${prog.sizeLabel}", fontSize = 9.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(prog.description, fontSize = 9.sp, color = palette.accent)
                        }
                        Button(
                            onClick = {
                                statusBanner = "Launching ${prog.fileName}..."
                                if (prog.targetWindow != null) onOpenWindow(prog.targetWindow)
                                else onLaunchSteam()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Run", tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("Run", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }
        }
        Text(statusBanner, fontSize = 10.sp, color = WinSuccessGreen)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun CodeStudioApp(palette: WinPalette) {
    val tabs = listOf("index.html", "main.py", "App.kt")
    var activeTab by remember { mutableIntStateOf(0) }
    val codeBuffers = remember {
        mutableStateListOf(
            "<html>\n  <body style='font-family:sans-serif;background:#111827;color:#38bdf8;padding:12px;'>\n    <h3 style='margin:0 0 6px;'>Hello Cloud PC!</h3>\n    <p id='msg' style='color:#e5e7eb;font-size:13px;'>Edit HTML/CSS/JS and tap Run.</p>\n    <button onclick=\"document.getElementById('msg').innerText='Live JS executed!'\" style='background:#22c55e;color:#000;border:0;padding:6px 10px;border-radius:6px;font-weight:bold;'>Click Me</button>\n  </body>\n</html>",
            "# Python Sandbox (lightweight)\nname = 'Cloud PC'\nram_gb = 16\nprint(f'Ready on {name}!')\nprint('RAM:', ram_gb, 'GB')",
            "fun main() {\n    println(\"Hello from Play Verse Code Studio!\")\n}"
        )
    }
    var outputLog by remember { mutableStateOf("Console ready. Tap Run ▶ to execute preview.") }
    var htmlPreview by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E1E)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { idx, name ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (activeTab == idx) Color(0xFF007ACC) else Color(0xFF2D2D30),
                    modifier = Modifier.clickable { activeTab = idx }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Text(name, color = Color.White, fontSize = 10.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = {
                    val src = codeBuffers[activeTab]
                    when (activeTab) {
                        0 -> {
                            htmlPreview = src
                            outputLog = "> Live HTML/CSS/JS preview rendered (${src.length} chars)."
                        }
                        1 -> {
                            htmlPreview = null
                            val vars = mutableMapOf<String, String>()
                            src.lines().forEach { raw ->
                                val line = raw.trim()
                                if (line.contains("=") && !line.startsWith("#") && !line.startsWith("print(") && !line.contains("==")) {
                                    val (k, v) = line.split("=", limit = 2)
                                    vars[k.trim()] = v.trim().trim('\'', '"')
                                }
                            }
                            val prints = Regex("print\\((.*?)\\)").findAll(src).map { match ->
                                val arg = match.groupValues[1].trim()
                                if (arg.startsWith("f'") || arg.startsWith("f\"")) {
                                    var text = arg.drop(2).dropLast(1)
                                    vars.forEach { (k, v) -> text = text.replace("{$k}", v) }
                                    text
                                } else {
                                    arg.split(",").joinToString(" ") { part ->
                                        val tok = part.trim()
                                        vars[tok] ?: tok.trim('\'', '"')
                                    }
                                }
                            }.toList()
                            outputLog = buildString {
                                append("> python main.py (sandbox)\n")
                                if (prints.isEmpty()) append("(0 print statements found)") else prints.forEach { append("$it\n") }
                            }
                        }
                        else -> {
                            htmlPreview = null
                            val prints = Regex("println\\((.*?)\\)").findAll(src).map {
                                it.groupValues[1].trim().trim('"')
                            }.toList()
                            outputLog = buildString {
                                append("> kotlinc App.kt (preview)\n")
                                if (prints.isEmpty()) append("(Use Win RDP for full Kotlin/JVM compiler)") else prints.forEach { append("$it\n") }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WinSuccessGreen)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Run", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Run", fontSize = 10.sp, color = Color.White)
            }
            if (htmlPreview != null) {
                OutlinedButton(onClick = { htmlPreview = null }) {
                    Text("Close Preview", fontSize = 9.sp, color = Color.White)
                }
            }
        }
        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF141416), modifier = Modifier.weight(1f).fillMaxWidth()) {
            BasicTextField(
                value = codeBuffers[activeTab],
                onValueChange = { codeBuffers[activeTab] = it },
                textStyle = TextStyle(color = Color(0xFFD4D4D4), fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 16.sp),
                cursorBrush = SolidColor(Color(0xFF60CDFF)),
                modifier = Modifier.fillMaxSize().padding(10.dp).verticalScroll(rememberScrollState())
            )
        }
        val activeHtml = htmlPreview
        if (activeHtml != null && activeTab == 0) {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0C0C0C), modifier = Modifier.fillMaxWidth().height(92.dp)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            loadDataWithBaseURL(null, activeHtml, "text/html", "UTF-8", null)
                        }
                    },
                    update = { wv ->
                        wv.loadDataWithBaseURL(null, activeHtml, "text/html", "UTF-8", null)
                    }
                )
            }
        } else {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0C0C0C), modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(14.dp))
                    Text(outputLog, color = Color(0xFF4ADE80), fontFamily = FontFamily.Monospace, fontSize = 10.sp, modifier = Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
    }
}

@Composable
internal fun PhotoEditStudioApp(palette: WinPalette) {
    val filters = listOf("Normal", "Vivid", "Warm", "Cyber", "B&W")
    var selectedFilter by remember { mutableStateOf("Normal") }
    var brightness by remember { mutableFloatStateOf(1f) }
    var strokes = remember { mutableStateListOf<Pair<Offset, Offset>>() }
    var brushColor by remember { mutableStateOf(Color(0xFF00E5FF)) }
    var lastPt by remember { mutableStateOf<Offset?>(null) }

    val canvasGrad = when (selectedFilter) {
        "Vivid" -> listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
        "Warm" -> listOf(Color(0xFF42275A), Color(0xFF734B6D), Color(0xFFD9822B))
        "Cyber" -> listOf(Color(0xFF0A0A2A), Color(0xFF6D28D9), Color(0xFF06B6D4))
        "B&W" -> listOf(Color(0xFF1F1F1F), Color(0xFF525252), Color(0xFFD4D4D4))
        else -> listOf(Color(0xFF102A43), Color(0xFF243B53), Color(0xFF486581))
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            filters.forEach { f ->
                Surface(shape = RoundedCornerShape(6.dp), color = if (selectedFilter == f) palette.accent else palette.card, border = BorderStroke(0.7.dp, palette.border), modifier = Modifier.clickable { selectedFilter = f }) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = if (selectedFilter == f) Color.White else palette.textPrimary, modifier = Modifier.size(12.dp))
                        Text(f, fontSize = 10.sp, color = if (selectedFilter == f) Color.White else palette.textPrimary)
                    }
                }
            }
            listOf(Color(0xFF00E5FF), Color(0xFFFFD60A), Color(0xFFFF453A), Color.White).forEach { col ->
                Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(col).clickable { brushColor = col })
            }
            OutlinedButton(onClick = { strokes.clear() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Clear", modifier = Modifier.size(14.dp))
                Text("Clear", fontSize = 9.sp)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(canvasGrad))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { lastPt = it },
                        onDragEnd = { lastPt = null },
                        onDrag = { change, _ ->
                            val prev = lastPt
                            if (prev != null) strokes.add(prev to change.position)
                            lastPt = change.position
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                strokes.forEach { (a, b) -> drawLine(brushColor, a, b, strokeWidth = 5f, cap = StrokeCap.Round) }
            }
            if (brightness < 1f) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.6f))))
            }
            Text("Edit Canvas • Filter: $selectedFilter (Draw with mouse/finger)", color = Color.White.copy(alpha = 0.78f), fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Exposure ${(brightness * 100).toInt()}%", fontSize = 10.sp, color = palette.textPrimary)
            Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0.4f..1.0f, modifier = Modifier.weight(1f), colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
        }
    }
}

@Composable
internal fun ReaderStudioApp(palette: WinPalette) {
    val chapters = listOf(
        "1. Cloud Gaming Setup" to "Connect a Steam Link or Moonlight/Sunshine host to stream GTA V, Forza Horizon 5, Cyberpunk 2077, and your entire Steam library with full Bluetooth/USB controller and keyboard support at 1080p–4K.",
        "2. RTX 5060 Demo Rig" to "This local Cloud PC workspace previews a high-end gaming workstation profile (RTX 5060 8GB, AMD Ryzen 7 7800X3D, 16 GB DDR5, 236 GB NVMe SSD C:, 1 TB HDD D: with 336 GB used). To run heavy PC games or native Windows .exe software, pair a real remote Windows PC via Win RDP.",
        "3. Productivity Shortcuts" to "Right-click or long-press the desktop to Refresh, create folders, and save text files. Open Code Studio to edit Python/HTML/Kotlin snippets, Editing Studio to sketch and grade visuals, and Notepad for persistent notes."
    )
    var chapterIdx by remember { mutableIntStateOf(0) }
    var fontSizeSp by remember { mutableFloatStateOf(13f) }
    var sepia by remember { mutableStateOf(true) }

    val pageBg = if (sepia) Color(0xFFF6EFE2) else palette.card
    val pageFg = if (sepia) Color(0xFF2B2118) else palette.textPrimary

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            chapters.forEachIndexed { idx, (title, _) ->
                Surface(shape = RoundedCornerShape(6.dp), color = if (chapterIdx == idx) palette.accent else palette.card, modifier = Modifier.clickable { chapterIdx = idx }) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Book, contentDescription = null, tint = if (chapterIdx == idx) Color.White else palette.textPrimary, modifier = Modifier.size(12.dp))
                        Text(title.substringBefore(" "), fontSize = 10.sp, color = if (chapterIdx == idx) Color.White else palette.textPrimary)
                        Text(title.substringAfter(" ").take(10), fontSize = 10.sp, color = if (chapterIdx == idx) Color.White else palette.textPrimary)
                    }
                }
            }
            OutlinedButton(onClick = { sepia = !sepia }) { Text(if (sepia) "Sepia" else "Theme", fontSize = 9.sp) }
            OutlinedButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(20f) }) { Text("A+", fontSize = 9.sp) }
            OutlinedButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(11f) }) { Text("A-", fontSize = 9.sp) }
        }
        Surface(shape = RoundedCornerShape(10.dp), color = pageBg, border = BorderStroke(0.8.dp, palette.border), modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(chapters[chapterIdx].first, fontSize = (fontSizeSp + 4f).sp, fontWeight = FontWeight.Bold, color = pageFg)
                HorizontalDivider(color = pageFg.copy(alpha = 0.16f))
                Text(chapters[chapterIdx].second, fontSize = fontSizeSp.sp, lineHeight = (fontSizeSp + 7f).sp, color = pageFg)
            }
        }
    }
}
