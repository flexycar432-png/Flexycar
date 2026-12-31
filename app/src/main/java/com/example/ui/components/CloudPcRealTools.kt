package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloudpc.CloudPcWindowState
import com.example.data.cloudpc.CloudPcWindowType
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalculatorWindowContent(
    isDarkMode: Boolean,
    accentColor: Color
) {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var clearOnNext by remember { mutableStateOf(false) }

    val fmt = remember { DecimalFormat("#.########") }
    val bg = if (isDarkMode) Color(0xFF141824) else Color(0xFFF3F6FA)
    val keyBg = if (isDarkMode) Color(0xFF21283B) else Color.White
    val textPrimary = if (isDarkMode) Color.White else Color(0xFF0F172A)

    fun compute(a: Double, b: Double, op: String): Double? = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) null else a / b
        else -> b
    }

    fun pressKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"; operand = null; pendingOp = null; clearOnNext = false
            }
            "⌫" -> {
                display = if (clearOnNext || display.length <= 1) "0" else display.dropLast(1)
            }
            "±" -> {
                val v = display.toDoubleOrNull() ?: return
                display = fmt.format(-v)
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: return
                display = fmt.format(v / 100.0)
            }
            "." -> {
                if (clearOnNext) { display = "0."; clearOnNext = false }
                else if (!display.contains(".")) display += "."
            }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (operand != null && pendingOp != null && !clearOnNext) {
                    val res = compute(operand!!, cur, pendingOp!!)
                    if (res == null) { display = "Error"; operand = null; pendingOp = null; clearOnNext = true; return }
                    operand = res
                    display = fmt.format(res)
                } else {
                    operand = cur
                }
                pendingOp = key
                clearOnNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: return
                if (operand != null && pendingOp != null) {
                    val res = compute(operand!!, cur, pendingOp!!)
                    display = if (res == null) "Error" else fmt.format(res)
                    operand = null
                    pendingOp = null
                    clearOnNext = true
                }
            }
            else -> {
                if (clearOnNext || display == "0" || display == "Error") {
                    display = key
                    clearOnNext = false
                } else if (display.length < 16) {
                    display += key
                }
            }
        }
    }

    val rows = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("±", "0", ".", "=")
    )

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(12.dp).testTag("win_calc_root"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (pendingOp != null && operand != null) "${fmt.format(operand!!)} $pendingOp" else "Standard",
            color = textPrimary.copy(alpha = 0.6f),
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isDarkMode) Color(0xFF0C101B) else Color(0xFFE7EEF6),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = display,
                color = textPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp)
            )
        }
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    val isEq = key == "="
                    val isOp = key in setOf("÷", "×", "−", "+")
                    Button(
                        onClick = { pressKey(key) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isEq -> accentColor
                                isOp -> accentColor.copy(alpha = 0.22f)
                                else -> keyBg
                            },
                            contentColor = if (isEq) Color.White else textPrimary
                        ),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("calc_key_$key")
                    ) {
                        Text(key, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NotepadWindowContent(
    isDarkMode: Boolean,
    accentColor: Color,
    onCopy: (String, String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("playverse_cloud_pc_notepad_v1", Context.MODE_PRIVATE) }
    var noteText by remember { mutableStateOf(prefs.getString("saved_note", "") ?: "") }
    var statusText by remember { mutableStateOf("Ready • Saved locally on device") }

    val bg = if (isDarkMode) Color(0xFF141824) else Color(0xFFFBFBFD)
    val textPrimary = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val border = if (isDarkMode) Color.White.copy(alpha = 0.14f) else Color(0xFFD0D7E2)
    val words = remember(noteText) { noteText.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(10.dp).testTag("win_notepad_root"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = {
                    prefs.edit().putString("saved_note", noteText).apply()
                    statusText = "Saved at ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}"
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(40.dp).testTag("notepad_save_btn")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save", fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = { onCopy("Notepad", noteText) },
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copy", fontSize = 11.sp, color = textPrimary)
            }
            IconButton(onClick = { noteText = ""; prefs.edit().remove("saved_note").apply(); statusText = "Cleared" }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear note", tint = Color(0xFFF87171))
            }
        }
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = { Text("Write notes, code snippets, or scripts here...", fontSize = 12.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = border,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            ),
            modifier = Modifier.fillMaxWidth().weight(1f).testTag("notepad_text_input")
        )
        Text(
            text = "$statusText • $words words • ${noteText.length} chars",
            color = textPrimary.copy(alpha = 0.6f),
            fontSize = 10.sp
        )
    }
}

@Composable
fun TerminalWindowContent(
    ownerTag: String,
    primaryPcName: String?,
    stagedFileNames: List<String>,
    accentColor: Color,
    onCopy: (String, String) -> Unit
) {
    val context = LocalContext.current
    val lines = remember {
        mutableStateListOf(
            "Play Verse Cloud PC Terminal [Version 10.0.22631]",
            "Type 'help' for available commands.",
            ""
        )
    }
    var command by remember { mutableStateOf("") }

    fun runCommand(raw: String) {
        val trimmed = raw.trim()
        lines.add("PS C:\\Users\\${ownerTag.ifBlank { "User" }}> $trimmed")
        val lower = trimmed.lowercase(Locale.US)
        when {
            lower == "help" -> {
                lines.add("Available commands: help, whoami, ver, systeminfo, date, time, dir, echo <text>, clear")
            }
            lower == "clear" || lower == "cls" -> {
                lines.clear()
            }
            lower == "whoami" -> {
                lines.add("${primaryPcName ?: "DESKTOP-CLOUDPC"}\\${ownerTag.ifBlank { "User" }}")
            }
            lower == "ver" -> {
                lines.add("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) • Cloud PC Workspace")
            }
            lower == "date" -> {
                lines.add(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
            }
            lower == "time" -> {
                lines.add(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()))
            }
            lower == "dir" || lower == "ls" -> {
                if (stagedFileNames.isEmpty()) lines.add("Directory is empty (stage files in This PC Explorer).")
                else stagedFileNames.forEach { lines.add("  [FILE] $it") }
            }
            lower == "systeminfo" -> {
                val mem = readMemoryInfo(context)
                val cores = Runtime.getRuntime().availableProcessors()
                lines.add("Host Name:     ${primaryPcName ?: "Local Android Host"}")
                lines.add("Device Model:  ${Build.MANUFACTURER} ${Build.MODEL}")
                lines.add("CPU Cores:     $cores")
                lines.add("Memory Free:   ${"%.1f".format(mem.first)} GB / ${"%.1f".format(mem.second)} GB")
            }
            lower.startsWith("echo ") -> {
                lines.add(trimmed.substring(5))
            }
            lower.isEmpty() -> Unit
            else -> {
                lines.add("Local shell does not execute arbitrary binaries. Copied '$trimmed' to clipboard to run on your connected Windows PC.")
                onCopy("Terminal command", trimmed)
            }
        }
        command = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D12))
            .padding(10.dp)
            .testTag("win_terminal_root"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            lines.forEach { line ->
                Text(
                    text = line,
                    color = if (line.startsWith("PS ")) Color(0xFF38BDF8) else Color(0xFFE2E8F0),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                placeholder = { Text("Enter command (e.g. help, systeminfo)...", fontSize = 11.sp, color = Color(0xFF64748B)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { runCommand(command) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f).testTag("terminal_cmd_input")
            )
            IconButton(onClick = { runCommand(command) }, modifier = Modifier.testTag("terminal_send_btn")) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Run command", tint = accentColor)
            }
        }
    }
}

@Composable
fun TaskManagerWindowContent(
    openWindows: List<CloudPcWindowState>,
    isDarkMode: Boolean,
    accentColor: Color,
    onEndTask: (CloudPcWindowType) -> Unit
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val mem = remember(tick) { readMemoryInfo(context) }
    val storage = remember(tick) { readStorageInfo() }
    val cpuCores = remember { Runtime.getRuntime().availableProcessors() }
    val usedMemRatio = if (mem.second > 0) ((mem.second - mem.first) / mem.second).toFloat().coerceIn(0f, 1f) else 0f
    val usedStorageRatio = if (storage.second > 0) ((storage.second - storage.first) / storage.second).toFloat().coerceIn(0f, 1f) else 0f

    val bg = if (isDarkMode) Color(0xFF141824) else Color(0xFFF3F6FA)
    val cardBg = if (isDarkMode) Color(0xFF1C2233) else Color.White
    val border = if (isDarkMode) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D7E2)
    val textPrimary = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        modifier = Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(12.dp).testTag("win_taskmgr_root"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Task Manager — Live Device Metrics", color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { tick++ }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh metrics", tint = accentColor)
            }
        }

        Surface(shape = RoundedCornerShape(10.dp), color = cardBg, border = BorderStroke(0.8.dp, border), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Text("Memory: ${"%.1f".format(mem.second - mem.first)} / ${"%.1f".format(mem.second)} GB", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { usedMemRatio }, color = accentColor, trackColor = border, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)))
                Text("CPU Cores: $cpuCores • Model: ${Build.MODEL}", color = textMuted, fontSize = 10.sp)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                    Text("Storage Free: ${"%.1f".format(storage.first)} / ${"%.1f".format(storage.second)} GB", color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { usedStorageRatio }, color = Color(0xFF4ADE80), trackColor = border, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)))
            }
        }

        Text("Running Desktop Windows (${openWindows.size})", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        openWindows.forEach { win ->
            Surface(shape = RoundedCornerShape(10.dp), color = cardBg, border = BorderStroke(0.7.dp, border), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(win.type.icon, contentDescription = null, tint = Color(win.type.accentHex), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(win.type.title, color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (win.isMinimized) "Suspended (Minimized)" else "Active", color = textMuted, fontSize = 9.sp)
                    }
                    OutlinedButton(onClick = { onEndTask(win.type) }, modifier = Modifier.height(36.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("End task", color = Color(0xFFF87171), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

private fun readMemoryInfo(context: Context): Pair<Double, Double> {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return 0.0 to 0.0
    val info = ActivityManager.MemoryInfo()
    am.getMemoryInfo(info)
    val gb = 1024.0 * 1024.0 * 1024.0
    return (info.availMem / gb) to (info.totalMem / gb)
}

private fun readStorageInfo(): Pair<Double, Double> {
    return runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val gb = 1024.0 * 1024.0 * 1024.0
        (stat.availableBytes / gb) to (stat.totalBytes / gb)
    }.getOrDefault(0.0 to 0.0)
}
