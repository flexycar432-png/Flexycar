package com.example.ui.cloudos

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun CloudOsCalendarApp(
    sessionId: String,
    isDark: Boolean
) {
    val context = LocalContext.current
    val sp = remember(context, sessionId) {
        context.getSharedPreferences("cloud_os_cal_$sessionId", Context.MODE_PRIVATE)
    }
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    val cal = remember { Calendar.getInstance() }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time) }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }

    var selectedDay by remember { mutableIntStateOf(todayDay) }
    val dateKey = remember(year, month, selectedDay) { "%04d-%02d-%02d".format(year, month + 1, selectedDay) }
    var eventDraft by remember { mutableStateOf("") }
    var events by remember(dateKey) {
        mutableStateOf(
            sp.getString(dateKey, "")?.split("|||")?.filter { it.isNotBlank() }.orEmpty()
        )
    }

    fun persistEvents(next: List<String>) {
        events = next
        sp.edit().putString(dateKey, next.joinToString("|||")).apply()
    }

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color(0xFFFF453A))
            Text(monthTitle, color = fg, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        // Day Grid (1..daysInMonth in rows of 7)
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val weeks = (1..daysInMonth).toList().chunked(7)
                weeks.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        week.forEach { d ->
                            val isSelected = d == selectedDay
                            val isToday = d == todayDay
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> Color(0xFFFF453A)
                                            isToday -> Color(0xFF0A84FF).copy(alpha = 0.25f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { selectedDay = d },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$d",
                                    color = if (isSelected) Color.White else fg,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                        repeat(7 - week.size) {
                            Spacer(modifier = Modifier.size(38.dp))
                        }
                    }
                }
            }
        }

        Text("Events on $dateKey", color = sub, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = eventDraft,
                onValueChange = { eventDraft = it },
                placeholder = { Text("Add event...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val t = eventDraft.trim()
                    if (t.isNotEmpty()) {
                        persistEvents(listOf(t) + events)
                        eventDraft = ""
                    }
                },
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFFF453A))
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add event", tint = Color.White)
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(events.size) { idx ->
                Surface(shape = RoundedCornerShape(12.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(events[idx], color = fg, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            persistEvents(events.filterIndexed { i, _ -> i != idx })
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete event", tint = Color(0xFFFF453A))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CloudOsMusicApp(isDark: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var trackTitle by remember { mutableStateOf("Built-in Chime Synth (Real AudioTrack)") }
    var isPlaying by remember { mutableStateOf(false) }
    var playerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            playerRef?.release()
            playerRef = null
            selectedUri = uri
            trackTitle = uri.lastPathSegment ?: "Selected Audio File"
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, uri)
                prepare()
                setOnCompletionListener { isPlaying = false }
            }
            playerRef = mp
            mp.start()
            isPlaying = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { playerRef?.release() }
            playerRef = null
        }
    }

    fun playBuiltInTone() {
        isPlaying = true
        scope.launch(Dispatchers.IO) {
            runCatching {
                val sampleRate = 22050
                val notes = listOf(523.25, 659.25, 783.99, 1046.5)
                val samplesPerNote = (sampleRate * 0.28).toInt()
                val pcm = ShortArray(samplesPerNote * notes.size)
                notes.forEachIndexed { idx, freq ->
                    for (i in 0 until samplesPerNote) {
                        val env = 1.0 - (i.toDouble() / samplesPerNote)
                        val sample = (sin(2.0 * PI * freq * i / sampleRate) * env * 12000).toInt().toShort()
                        pcm[idx * samplesPerNote + i] = sample
                    }
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(1200)
                track.stop()
                track.release()
            }
            withContext(Dispatchers.Main) { isPlaying = false }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Music Player", color = fg, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.fillMaxWidth())

        Surface(shape = RoundedCornerShape(24.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(110.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFFFA2D48)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp))
                }
                Text(trackTitle, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                Text(
                    text = if (selectedUri != null) "Android MediaPlayer" else "Android AudioTrack PCM",
                    color = sub,
                    fontSize = 12.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = {
                            val mp = playerRef
                            if (mp != null) {
                                if (mp.isPlaying) {
                                    mp.pause()
                                    isPlaying = false
                                } else {
                                    mp.start()
                                    isPlaying = true
                                }
                            } else {
                                playBuiltInTone()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFA2D48)),
                        shape = CircleShape,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    if (playerRef != null) {
                        OutlinedButton(onClick = {
                            playerRef?.stop()
                            playerRef?.prepare()
                            isPlaying = false
                        }) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = fg)
                        }
                    }
                }
            }
        }

        Button(
            onClick = { audioPicker.launch(arrayOf("audio/*")) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pick Audio File from Device", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

private data class WeatherCity(val name: String, val lat: Double, val lon: Double)

@Composable
internal fun CloudOsWeatherApp() {
    val cities = remember {
        listOf(
            WeatherCity("Kathmandu", 27.7172, 85.3240),
            WeatherCity("Tokyo", 35.6762, 139.6503),
            WeatherCity("New York", 40.7128, -74.0060),
            WeatherCity("London", 51.5074, -0.1278),
            WeatherCity("Singapore", 1.3521, 103.8198)
        )
    }
    var selectedCity by remember { mutableStateOf(cities.first()) }
    var loading by remember { mutableStateOf(false) }
    var tempText by remember { mutableStateOf("--") }
    var windText by remember { mutableStateOf("--") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val client = remember { OkHttpClient() }

    LaunchedEffect(selectedCity) {
        loading = true
        errorText = null
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://api.open-meteo.com/v1/forecast?latitude=${selectedCity.lat}&longitude=${selectedCity.lon}&current=temperature_2m,wind_speed_10m"
                val req = Request.Builder().url(url).get().build()
                client.newCall(req).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    if (!res.isSuccessful) error("HTTP ${res.code}")
                    val cur = JSONObject(body).getJSONObject("current")
                    val t = cur.getDouble("temperature_2m")
                    val w = cur.getDouble("wind_speed_10m")
                    tempText = "${"%.1f".format(t)}°C"
                    windText = "Wind ${"%.1f".format(w)} km/h"
                }
            }.onFailure { err ->
                errorText = "Live forecast unavailable: ${err.localizedMessage ?: "Network offline"}"
            }
        }
        loading = false
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF133B6E)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cities) { city ->
                val active = city == selectedCity
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) Color.White else Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { selectedCity = city }
                ) {
                    Text(
                        city.name,
                        color = if (active) Color(0xFF133B6E) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(64.dp))
        Text(selectedCity.name, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        if (loading) {
            CircularProgressIndicator(color = Color.White)
        } else if (errorText != null) {
            Text(errorText ?: "", color = Color(0xFFFFD60A), textAlign = TextAlign.Center, fontSize = 13.sp)
        } else {
            Text(tempText, color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Light)
            Text(windText, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
            Text("Live data via Open-Meteo (Free & Open Source)", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
        }
    }
}

@Composable
internal fun CloudOsFilesApp(
    sessionRootDir: File,
    isDark: Boolean
) {
    val context = LocalContext.current
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var tick by remember { mutableIntStateOf(0) }
    val allFiles = remember(sessionRootDir, tick) {
        sessionRootDir.walkTopDown().filter { it.isFile }.sortedByDescending { it.lastModified() }.toList()
    }
    var status by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val dest = File(sessionRootDir, "DOC_${System.currentTimeMillis()}.bin")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { out -> input.copyTo(out) }
                }
                tick += 1
                status = "Imported ${dest.name} (${dest.length() / 1024} KB)"
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Files", color = fg, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Isolated Storage: ${sessionRootDir.name}", color = sub, fontSize = 11.sp)
            }
            Row {
                IconButton(onClick = { docPicker.launch(arrayOf("*/*")) }) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = "Import file", tint = Color(0xFF0A84FF))
                }
                IconButton(onClick = { tick += 1 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = fg)
                }
            }
        }

        status?.let { Text(it, color = Color(0xFF30D158), fontSize = 12.sp) }

        if (allFiles.isEmpty()) {
            Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "No files in this isolated session yet.\nTake a photo in Camera or tap the folder icon to import a file.",
                        color = sub,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allFiles, key = { it.absolutePath }) { f ->
                    Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(f.name, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${f.length() / 1024} KB • ${f.parentFile?.name}", color = sub, fontSize = 11.sp)
                            }
                            IconButton(onClick = {
                                runCatching {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "*/*"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share File").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color(0xFF0A84FF))
                            }
                            IconButton(onClick = {
                                f.delete()
                                tick += 1
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFFF453A))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class CatalogAppEntry(
    val title: String,
    val subtitle: String,
    val packageName: String,
    val category: String,
    val accentColor: Color,
    val storeUrl: String
)

@Composable
internal fun CloudOsAppCatalogApp(
    isDark: Boolean,
    onOpenCloudGames: () -> Unit = {},
    onOpenPlayStore: () -> Unit = {}
) {
    val context = LocalContext.current
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var refreshTick by remember { mutableIntStateOf(0) }

    val catalog = remember {
        listOf(
            CatalogAppEntry("Free Fire MAX", "Ultra HD Battle Royale • Garena", "com.dts.freefiremax", "Battle Royale", Color(0xFFFF6D00), "market://details?id=com.dts.freefiremax"),
            CatalogAppEntry("Free Fire", "Survival Shooter • Garena", "com.dts.freefireth", "Battle Royale", Color(0xFFFF9F0A), "market://details?id=com.dts.freefireth"),
            CatalogAppEntry("PUBG MOBILE", "Classic 100-Player Battle Royale", "com.tencent.ig", "Battle Royale", Color(0xFFEAB308), "market://details?id=com.tencent.ig"),
            CatalogAppEntry("BGMI", "Battlegrounds Mobile India", "com.pubg.imobile", "Battle Royale", Color(0xFFF97316), "market://details?id=com.pubg.imobile"),
            CatalogAppEntry("Call of Duty: Mobile", "Multiplayer & Battle Royale FPS", "com.activision.callofduty.shooter", "Battle Royale", Color(0xFF64748B), "market://details?id=com.activision.callofduty.shooter"),
            CatalogAppEntry("Roblox", "Millions of 3D Multiplayer Worlds", "com.roblox.client", "Cloud Gaming", Color(0xFF3B82F6), "market://details?id=com.roblox.client"),
            CatalogAppEntry("Minecraft", "Open-World Block Adventure", "com.mojang.minecraftpe", "Cloud Gaming", Color(0xFF22C55E), "market://details?id=com.mojang.minecraftpe"),
            CatalogAppEntry("Genshin Impact", "Open-World Action RPG", "com.miHoYo.GenshinImpact", "Battle Royale", Color(0xFF6366F1), "market://details?id=com.miHoYo.GenshinImpact"),
            CatalogAppEntry("Mobile Legends: Bang Bang", "5v5 MOBA Arena", "com.mobile.legends", "Battle Royale", Color(0xFF0EA5E9), "market://details?id=com.mobile.legends"),
            CatalogAppEntry("NVIDIA GeForce NOW", "Stream PC Games on Mobile", "com.nvidia.geforcenow", "Cloud Gaming", Color(0xFF76B900), "market://details?id=com.nvidia.geforcenow"),
            CatalogAppEntry("Steam Link", "Play Your Steam PC Library", "com.valvesoftware.steamlink", "Cloud Gaming", Color(0xFF1D4ED8), "market://details?id=com.valvesoftware.steamlink"),
            CatalogAppEntry("Moonlight Game Streaming", "Low-Latency PC Streaming", "com.limelight", "Cloud Gaming", Color(0xFF10B981), "market://details?id=com.limelight"),
            CatalogAppEntry("Discord", "Voice Chat & Gaming Communities", "com.discord", "Apps & Social", Color(0xFF5865F2), "market://details?id=com.discord"),
            CatalogAppEntry("YouTube", "Streams, Clips & Music", "com.google.android.youtube", "Apps & Social", Color(0xFFFF0000), "market://details?id=com.google.android.youtube"),
            CatalogAppEntry("Spotify", "Music & Gaming Playlists", "com.spotify.music", "Apps & Social", Color(0xFF1DB954), "market://details?id=com.spotify.music")
        )
    }

    val categories = remember { listOf("All", "Battle Royale", "Cloud Gaming", "Apps & Social") }
    val filtered = remember(catalog, query, selectedCategory) {
        val q = query.trim()
        catalog.filter { item ->
            val catOk = selectedCategory == "All" || item.category == selectedCategory
            val qOk = q.isEmpty() || item.title.contains(q, ignoreCase = true) || item.subtitle.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("ios_app_store_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF0A84FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Text("App Store", color = fg, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            IconButton(onClick = { refreshTick += 1 }, modifier = Modifier.testTag("app_store_refresh_btn")) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh App Store", tint = Color(0xFF0A84FF))
            }
        }

        // Featured Banner for Free Fire, Play Store & Cloud Games
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = card,
            border = BorderStroke(1.dp, Color(0xFF0A84FF).copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("GAMES & STORE READY", color = Color(0xFF0A84FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Launch Free Fire, Battle Royale & Cloud PC Games directly or install via Google Play.", color = fg, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenCloudGames,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cloud Games", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenPlayStore,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Shop, contentDescription = null, tint = Color(0xFF30D158), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play Store", color = Color(0xFF30D158), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search Free Fire, PUBG, Roblox, apps...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = sub) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = card,
                unfocusedContainerColor = card,
                focusedBorderColor = Color(0xFF0A84FF),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = fg,
                unfocusedTextColor = fg
            ),
            modifier = Modifier.fillMaxWidth().testTag("app_store_search")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                val active = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) Color(0xFF0A84FF) else card,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedCategory = cat }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(cat, color = if (active) Color.White else fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { "${it.packageName}_$refreshTick" }) { item ->
                val launchIntent = remember(item.packageName, refreshTick) {
                    context.packageManager.getLaunchIntentForPackage(item.packageName)
                }
                val installed = launchIntent != null
                Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(11.dp)).background(item.accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Apps, contentDescription = null, tint = item.accentColor, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.subtitle, color = sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (installed) "Installed on Device" else "Available on Play Store", color = if (installed) Color(0xFF30D158) else Color(0xFF0A84FF), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                if (launchIntent != null) {
                                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(launchIntent) }
                                } else {
                                    val market = Intent(Intent.ACTION_VIEW, Uri.parse(item.storeUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    val openedMarket = runCatching { context.startActivity(market); true }.getOrDefault(false)
                                    if (!openedMarket) {
                                        val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${item.packageName}"))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        runCatching { context.startActivity(web) }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (installed) Color(0xFF30D158) else Color(0xFF0A84FF),
                                contentColor = if (installed) Color.Black else Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (installed) "OPEN" else "GET", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CloudOsClockApp(isDark: Boolean) {
    val context = LocalContext.current
    val bg = if (isDark) Color.Black else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var now by remember { mutableStateOf(Date()) }
    var swRunning by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var timerSec by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    LaunchedEffect(swRunning) {
        while (swRunning) {
            delay(50)
            elapsedMs += 50
        }
    }
    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSec > 0) {
            delay(1000)
            timerSec -= 1
            if (timerSec == 0) {
                timerRunning = false
                triggerHapticPulse(context)
            }
        }
    }

    val mins = elapsedMs / 60_000
    val secs = (elapsedMs / 1_000) % 60
    val centi = (elapsedMs % 1_000) / 10

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Clock, Stopwatch & Timer", color = fg, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now), color = fg, fontSize = 34.sp, fontWeight = FontWeight.Light)
                Text(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now), color = sub, fontSize = 12.sp)
            }
        }
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stopwatch", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("%02d:%02d.%02d".format(Locale.US, mins, secs, centi), color = Color(0xFFFF9F0A), fontSize = 34.sp, fontWeight = FontWeight.Light)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { if (!swRunning) elapsedMs = 0L }) { Text("Reset", color = fg) }
                    Button(
                        onClick = { swRunning = !swRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = if (swRunning) Color(0xFFFF453A) else Color(0xFF30D158))
                    ) { Text(if (swRunning) "Pause" else "Start", color = Color.White) }
                }
            }
        }
        Surface(shape = RoundedCornerShape(16.dp), color = card, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Countdown Timer", color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("%02d:%02d".format(timerSec / 60, timerSec % 60), color = Color(0xFF0A84FF), fontSize = 34.sp, fontWeight = FontWeight.Light)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { timerRunning = false; timerSec = 60 }) { Text("1m Reset", color = fg) }
                    Button(
                        onClick = { if (timerSec > 0) timerRunning = !timerRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))
                    ) { Text(if (timerRunning) "Stop" else "Start", color = Color.White) }
                }
            }
        }
    }
}

internal fun triggerHapticPulse(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(45)
            }
        }
    }
}
