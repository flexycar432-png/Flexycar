package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREF_IPHONE_NOTES = "iphone_demo_notes_v1"

@Composable
internal fun IPhoneNotesApp(isDark: Boolean) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(PREF_IPHONE_NOTES, Context.MODE_PRIVATE) }
    val bg = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    val notes = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString("notes_list", null)
            if (saved.isNullOrBlank()) {
                add("Welcome to iPhone 18 Pro Demo! Tap + to save a quick note.")
            } else {
                addAll(saved.split("|||").filter { it.isNotBlank() })
            }
        }
    }
    var draft by remember { mutableStateOf("") }

    fun persist() {
        prefs.edit().putString("notes_list", notes.joinToString("|||")).apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Notes", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = fg)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Write a note...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val t = draft.trim()
                    if (t.isNotEmpty()) {
                        notes.add(0, t)
                        draft = ""
                        persist()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFB703))
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add note", tint = Color.Black)
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes.size) { idx ->
                val text = notes[idx]
                Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text, color = fg, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { notes.removeAt(idx); persist() }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = Color(0xFFFF453A), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
        Text("${notes.size} note(s) saved locally on this phone", color = sub, fontSize = 11.sp)
    }
}

@Composable
internal fun IPhoneCalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }

    fun formatNum(v: Double): String {
        return if (v.isNaN() || v.isInfinite()) "Error"
        else if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) v.toLong().toString()
        else "%.6f".format(Locale.US, v).trimEnd('0').trimEnd('.')
    }

    fun calculate(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun press(key: String) {
        when (key) {
            "AC" -> { display = "0"; firstOperand = null; pendingOp = null; resetOnNext = false }
            "±" -> {
                val cur = display.toDoubleOrNull() ?: return
                display = formatNum(-cur)
            }
            "%" -> {
                val cur = display.toDoubleOrNull() ?: return
                display = formatNum(cur / 100.0)
            }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (firstOperand != null && pendingOp != null && !resetOnNext) {
                    val res = calculate(firstOperand!!, cur, pendingOp!!)
                    display = formatNum(res)
                    firstOperand = res
                } else {
                    firstOperand = cur
                }
                pendingOp = key
                resetOnNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: return
                val f = firstOperand
                val op = pendingOp
                if (f != null && op != null) {
                    display = formatNum(calculate(f, cur, op))
                    firstOperand = null
                    pendingOp = null
                    resetOnNext = true
                }
            }
            "." -> {
                if (resetOnNext) { display = "0."; resetOnNext = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                if (display == "0" || display == "Error" || resetOnNext) {
                    display = key
                    resetOnNext = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    val rows = listOf(
        listOf("AC", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            color = Color.White,
            fontSize = if (display.length > 8) 42.sp else 58.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp, end = 6.dp)
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in setOf("÷", "×", "−", "+", "=")
                    val isFn = key in setOf("AC", "±", "%")
                    val bg = when {
                        isOp && pendingOp == key -> Color.White
                        isOp -> Color(0xFFFF9F0A)
                        isFn -> Color(0xFFA5A5A5)
                        else -> Color(0xFF333333)
                    }
                    val fg = when {
                        isOp && pendingOp == key -> Color(0xFFFF9F0A)
                        isFn -> Color.Black
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .weight(if (key == "0") 2.1f else 1f)
                            .then(if (key == "0") Modifier.height(64.dp) else Modifier.aspectRatio(1f))
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { press(key) },
                        contentAlignment = if (key == "0") Alignment.CenterStart else Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = fg,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = if (key == "0") Modifier.padding(start = 26.dp) else Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun IPhoneClockApp(isDark: Boolean) {
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val fg = if (isDark) Color.White else Color.Black
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var now by remember { mutableStateOf(Date()) }
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    LaunchedEffect(running) {
        while (running) {
            delay(50)
            elapsedMs += 50
        }
    }

    val mins = (elapsedMs / 60_000)
    val secs = (elapsedMs / 1_000) % 60
    val centi = (elapsedMs % 1_000) / 10
    val swText = "%02d:%02d.%02d".format(Locale.US, mins, secs, centi)

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Clock & Stopwatch", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = fg, modifier = Modifier.fillMaxWidth())
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now), fontSize = 36.sp, fontWeight = FontWeight.Light, color = fg)
                Text(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now), fontSize = 13.sp, color = sub)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(swText, fontSize = 46.sp, fontWeight = FontWeight.Light, color = Color(0xFFFF9F0A))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    if (running) laps.add(0, "Lap ${laps.size + 1}  •  $swText")
                    else { elapsedMs = 0L; laps.clear() }
                },
                shape = CircleShape
            ) {
                Text(if (running) "Lap" else "Reset", color = fg)
            }
            Button(
                onClick = { running = !running },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFFFF453A) else Color(0xFF30D158))
            ) {
                Text(if (running) "Pause" else "Start", color = Color.White)
            }
        }
        if (laps.isNotEmpty()) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(laps) { lap ->
                    Text(lap, color = sub, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
                    HorizontalDivider(color = sub.copy(alpha = 0.2f))
                }
            }
        }
    }
}

@Composable
internal fun IPhoneFilesApp(allGames: List<GameEntity>, isDark: Boolean, demoCacheGb: Float = 18.6f, onOpenGames: () -> Unit) {
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)
    val used = IosDemoSpecs.totalUsedGb(demoCacheGb)
    val free = IosDemoSpecs.availableGb(demoCacheGb)

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Files", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = fg)
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("On My iPhone (Demo Profile)", fontWeight = FontWeight.SemiBold, color = fg, fontSize = 14.sp)
                Text("%.1f GB used / 512 GB".format(used), color = Color(0xFF0A84FF), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("%.1f GB free available".format(free), color = sub, fontSize = 12.sp)
            }
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = card,
            border = BorderStroke(0.5.dp, sub.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenGames)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFF30D158), modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Play Verse Game Library", color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("${allGames.size} games ready in iOS 18 Launcher", color = sub, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color(0xFF0A84FF))
            }
        }
        Text("iCloud & System (Demo)", color = sub, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("• iOS Version: ${IosDemoSpecs.IOS_VERSION}", color = fg, fontSize = 13.sp)
                Text("• Chip: ${IosDemoSpecs.CHIP_NAME}", color = sub, fontSize = 12.sp)
                Text("• Memory: ${IosDemoSpecs.RAM_LABEL}", color = sub, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun IPhoneWeatherCardApp(onOpenLiveWebWeather: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A4B84))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text("Weather", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Open live weather forecast inside Safari so you always see real local temperature and radar.",
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onOpenLiveWebWeather,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1A4B84))
        ) {
            Text("Open Live Weather in Safari")
        }
    }
}
