package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.ui.components.PlayVerseArtworkImage
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

/**
 * Windows 11 Registry Editor (regedit) styled after desktop Windows 11:
 * - Menu strip (File, Edit, View, Favorites, Help)
 * - Address path bar
 * - Collapsible key tree on the left
 * - Name / Type / Data table on the right with persistent Edit String / DWORD modal
 */
@Composable
internal fun RegistryEditorApp(
    palette: WinPalette,
    registryTree: Map<String, List<RegistryValueEntry>>,
    onUpdateEntry: (path: String, entry: RegistryValueEntry, newData: String) -> Unit,
    onAddEntry: (path: String, entry: RegistryValueEntry) -> Unit,
    onResetDefaults: () -> Unit
) {
    val allPaths = remember(registryTree) { registryTree.keys.toList() }
    var selectedPath by remember(allPaths) {
        mutableStateOf(
            allPaths.firstOrNull { it.contains("Policies\\Explorer") } ?: allPaths.firstOrNull().orEmpty()
        )
    }
    var editingEntry by remember { mutableStateOf<RegistryValueEntry?>(null) }
    var editDataDraft by remember { mutableStateOf("") }
    var showNewDialog by remember { mutableStateOf(false) }
    var newNameDraft by remember { mutableStateOf("") }
    var newDataDraft by remember { mutableStateOf("") }
    var statusTip by remember { mutableStateOf("Double-tap or click any value to edit string/DWORD data.") }

    val entries = registryTree[selectedPath].orEmpty()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        // Classic Registry Editor Menu Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(palette.surfaceAlt)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("File", "Edit", "View", "Favorites", "Help").forEach { m ->
                    Text(m, fontSize = 10.sp, color = palette.textPrimary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = palette.accent.copy(alpha = 0.14f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { newNameDraft = ""; newDataDraft = ""; showNewDialog = true }
                        .testTag("regedit_add_value")
                ) {
                    Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.Add, contentDescription = "New Value", tint = palette.accent, modifier = Modifier.size(12.dp))
                        Text("New", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
                    }
                }
                IconButton(onClick = { onResetDefaults(); statusTip = "Registry restored to defaults." }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset registry", tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                }
            }
        }

        // Address Bar
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = palette.card,
            border = BorderStroke(0.8.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = selectedPath,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Split Tree + Values Table
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Left Tree Pane
            Surface(
                modifier = Modifier.weight(0.42f).fillMaxHeight(),
                shape = RoundedCornerShape(5.dp),
                color = palette.card,
                border = BorderStroke(0.8.dp, palette.border)
            ) {
                LazyColumn(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(allPaths, key = { "regpath_$it" }) { path ->
                        val isSelected = path == selectedPath
                        val shortLabel = path.substringAfterLast("\\")
                        val hive = path.substringAfter("Computer\\").substringBefore("\\").replace("HKEY_", "HK")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) palette.accent.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable { selectedPath = path }
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                if (isSelected) Icons.Outlined.FolderOpen else Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(14.dp)
                            )
                            Column {
                                Text(shortLabel, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(hive, fontSize = 8.sp, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }

            // Right Name / Type / Data Table
            Surface(
                modifier = Modifier.weight(0.58f).fillMaxHeight(),
                shape = RoundedCornerShape(5.dp),
                color = palette.card,
                border = BorderStroke(0.8.dp, palette.border)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surfaceAlt)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text("Name", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(1.3f))
                        Text("Type", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(0.85f))
                        Text("Data", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(1.1f))
                    }
                    HorizontalDivider(color = palette.border)
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(entries, key = { "regval_${selectedPath}_${it.name}" }) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingEntry = entry
                                        editDataDraft = entry.data
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry.name, fontSize = 9.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.3f))
                                Text(entry.type, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = palette.accent, maxLines = 1, modifier = Modifier.weight(0.85f))
                                Text(entry.data, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.1f))
                            }
                            HorizontalDivider(color = palette.border.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        Text(statusTip, fontSize = 9.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }

    // Edit String / DWORD Dialog (matching screenshot 4!)
    editingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = palette.card,
            title = { Text(if (entry.type == "REG_DWORD") "Edit DWORD Value" else "Edit String", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Value name:", fontSize = 10.sp, color = palette.textSecondary)
                    Surface(shape = RoundedCornerShape(4.dp), color = palette.surfaceAlt, modifier = Modifier.fillMaxWidth()) {
                        Text(entry.name, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = palette.textPrimary, modifier = Modifier.padding(8.dp))
                    }
                    OutlinedTextField(
                        value = editDataDraft,
                        onValueChange = { editDataDraft = it },
                        label = { Text("Value data:") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("regedit_value_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateEntry(selectedPath, entry, editDataDraft.trim())
                        statusTip = "Updated ${entry.name} = ${editDataDraft.trim()}"
                        editingEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("OK", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("Cancel") }
            }
        )
    }

    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            containerColor = palette.card,
            title = { Text("New String Value", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newNameDraft, onValueChange = { newNameDraft = it }, label = { Text("Value name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newDataDraft, onValueChange = { newDataDraft = it }, label = { Text("Value data") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val n = newNameDraft.trim()
                        if (n.isNotEmpty()) {
                            onAddEntry(selectedPath, RegistryValueEntry(n, "REG_SZ", newDataDraft.trim().ifEmpty { "(value not set)" }))
                            statusTip = "Added $n under ${selectedPath.substringAfterLast("\\")}"
                        }
                        showNewDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Create", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showNewDialog = false }) { Text("Cancel") } }
        )
    }
}

private data class TrafficCar(
    val id: Int,
    val lane: Int, // 0, 1, 2
    val yNorm: Float, // 0 = horizon, 1 = bottom
    val color: Color
)

/**
 * Embedded playable game window INSIDE Cloud PC!
 * Runs a smooth 60 FPS Los Santos Night Highway demo right inside the desktop window
 * with touch steering, gas/brake/nitro, minimap radar, radio toggle, and honest
 * one-tap bridge buttons for real PC GTA V via Steam Link / Moonlight / Win RDP.
 */
@Composable
internal fun CloudPcGamePlayerApp(
    game: GameEntity?,
    palette: WinPalette,
    gameModeEnabled: Boolean,
    onToggleMaximize: () -> Unit,
    onLaunchSteamLink: () -> Unit,
    onLaunchMoonlight: () -> Unit,
    onOpenRdp: () -> Unit,
    onLaunchOpenNow: () -> Unit = {},
    onOpenThreeACloud: () -> Unit = {},
    onOpenCloudUrl: (String) -> Unit = {}
) {
    val gameTitle = game?.title ?: "Grand Theft Auto V"
    var isPlaying by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var playerX by remember { mutableFloatStateOf(0f) } // -1f (left) to 1f (right)
    var speedMph by remember { mutableFloatStateOf(52f) }
    var roadScroll by remember { mutableFloatStateOf(0f) }
    var score by remember { mutableIntStateOf(0) }
    var nearMisses by remember { mutableIntStateOf(0) }
    var wantedStars by remember { mutableIntStateOf(1) }
    var radioIdx by remember { mutableIntStateOf(0) }
    val radioStations = listOf("Non-Stop Pop", "Los Santos Rock", "Radio Mirror Park", "West Coast Classics")

    var steerLeft by remember { mutableStateOf(false) }
    var steerRight by remember { mutableStateOf(false) }
    var accelerating by remember { mutableStateOf(false) }
    var braking by remember { mutableStateOf(false) }
    var nitroActive by remember { mutableStateOf(false) }
    var nitroFuel by remember { mutableFloatStateOf(1f) }
    var crashFlash by remember { mutableFloatStateOf(0f) }
    var nextCarId by remember { mutableIntStateOf(4) }

    val traffic = remember {
        mutableStateListOf(
            TrafficCar(1, 0, 0.25f, Color(0xFF42A5F5)),
            TrafficCar(2, 2, 0.55f, Color(0xFFEF5350)),
            TrafficCar(3, 1, 0.12f, Color(0xFFFFCA28))
        )
    }

    LaunchedEffect(isPlaying, isPaused) {
        while (isPlaying && !isPaused) {
            val targetSpeed = when {
                nitroActive && nitroFuel > 0.05f -> 158f
                accelerating -> 118f
                braking -> 24f
                else -> 64f
            }
            speedMph += (targetSpeed - speedMph) * 0.08f
            if (nitroActive && nitroFuel > 0f) nitroFuel = (nitroFuel - 0.012f).coerceAtLeast(0f)
            else nitroFuel = (nitroFuel + 0.004f).coerceAtMost(1f)

            val steerSpeed = 0.052f
            if (steerLeft) playerX = (playerX - steerSpeed).coerceIn(-0.88f, 0.88f)
            if (steerRight) playerX = (playerX + steerSpeed).coerceIn(-0.88f, 0.88f)

            roadScroll = (roadScroll + speedMph * 0.0012f) % 1f
            score += (speedMph / 18f).toInt().coerceAtLeast(1)
            wantedStars = (1 + (score / 1800)).coerceAtMost(5)
            if (crashFlash > 0f) crashFlash = (crashFlash - 0.08f).coerceAtLeast(0f)

            val updated = mutableListOf<TrafficCar>()
            for (car in traffic) {
                val nextY = car.yNorm + (0.006f + speedMph * 0.00018f)
                val carX = (car.lane - 1) * 0.58f
                if (nextY in 0.72f..0.88f && abs(carX - playerX) < 0.28f) {
                    crashFlash = 1f
                    speedMph = (speedMph * 0.45f).coerceAtLeast(18f)
                    score = (score - 120).coerceAtLeast(0)
                    nextCarId++
                    updated.add(
                        TrafficCar(
                            id = nextCarId,
                            lane = Random.nextInt(3),
                            yNorm = 0.02f,
                            color = listOf(Color(0xFF42A5F5), Color(0xFFEF5350), Color(0xFFFFCA28), Color(0xFFECEFF1)).random()
                        )
                    )
                } else if (nextY > 1.12f) {
                    if (abs(carX - playerX) < 0.55f) nearMisses++
                    nextCarId++
                    updated.add(
                        TrafficCar(
                            id = nextCarId,
                            lane = Random.nextInt(3),
                            yNorm = 0.0f,
                            color = listOf(Color(0xFF42A5F5), Color(0xFFEF5350), Color(0xFFFFCA28), Color(0xFFAB47BC), Color(0xFFECEFF1)).random()
                        )
                    )
                } else {
                    updated.add(car.copy(yNorm = nextY))
                }
            }
            traffic.clear()
            traffic.addAll(updated)
            delay(20L)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1020))) {
        // Subtle distant skyline backdrop
        if (game != null) {
            PlayVerseArtworkImage(
                drawableRes = game.drawableRes,
                imageUrl = game.steamCoverUrl,
                contentDescription = gameTitle,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.42f).align(Alignment.TopCenter).alpha(0.32f)
            )
        }

        // 60 FPS Interactive Night Highway Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val horizonY = h * 0.36f

            // Sunset / Los Santos sky gradient
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF131B3A), Color(0xFF2B235A), Color(0xFF7B3F61), Color(0xFFE07A5F)),
                    startY = 0f,
                    endY = horizonY
                ),
                size = Size(w, horizonY)
            )
            // Warm glowing sun on horizon
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFE082), Color(0xFFFF7043), Color.Transparent), center = Offset(w * 0.5f, horizonY * 0.96f), radius = w * 0.22f),
                center = Offset(w * 0.5f, horizonY * 0.96f),
                radius = w * 0.22f
            )

            // Palm/City skyline silhouettes
            val skyline = listOf(0.05f to 0.14f, 0.14f to 0.22f, 0.24f to 0.16f, 0.36f to 0.25f, 0.62f to 0.20f, 0.72f to 0.26f, 0.84f to 0.18f, 0.93f to 0.12f)
            skyline.forEach { (sx, sh) ->
                drawRect(Color(0xFF101324), Offset(w * sx, horizonY - h * sh * 0.45f), Size(w * 0.06f, h * sh * 0.45f))
            }

            // Ground / beach sides
            drawRect(Color(0xFF17202A), Offset(0f, horizonY), Size(w, h - horizonY))

            // Perspective highway asphalt
            val topHalfW = w * 0.08f
            val botHalfW = w * 0.44f
            val roadPath = Path().apply {
                moveTo(w * 0.5f - topHalfW, horizonY)
                lineTo(w * 0.5f + topHalfW, horizonY)
                lineTo(w * 0.5f + botHalfW, h)
                lineTo(w * 0.5f - botHalfW, h)
                close()
            }
            drawPath(roadPath, Color(0xFF232830))

            // Highway edge stripes
            drawLine(Color(0xFFFFCA28), Offset(w * 0.5f - topHalfW, horizonY), Offset(w * 0.5f - botHalfW, h), strokeWidth = 5f)
            drawLine(Color(0xFFFFCA28), Offset(w * 0.5f + topHalfW, horizonY), Offset(w * 0.5f + botHalfW, h), strokeWidth = 5f)

            // Animated lane dashes
            for (laneSep in listOf(-0.33f, 0.33f)) {
                for (i in 0..8) {
                    val t = (i / 9f + roadScroll) % 1f
                    val p = t * t
                    val y1 = horizonY + (h - horizonY) * p
                    val y2 = horizonY + (h - horizonY) * (p + 0.055f).coerceAtMost(1f)
                    val hw1 = topHalfW + (botHalfW - topHalfW) * p
                    val hw2 = topHalfW + (botHalfW - topHalfW) * (p + 0.055f).coerceAtMost(1f)
                    drawLine(
                        Color.White.copy(alpha = 0.8f),
                        Offset(w * 0.5f + hw1 * laneSep, y1),
                        Offset(w * 0.5f + hw2 * laneSep, y2),
                        strokeWidth = 2f + p * 4f
                    )
                }
            }

            // Traffic vehicles
            traffic.forEach { car ->
                val p = car.yNorm.coerceIn(0f, 1.15f)
                val perspective = p * p
                val cy = horizonY + (h - horizonY) * perspective
                val roadHalf = topHalfW + (botHalfW - topHalfW) * perspective
                val cx = w * 0.5f + (car.lane - 1) * 0.58f * roadHalf
                val cw = (18f + perspective * 72f)
                val ch = cw * 0.58f
                drawRoundRect(car.color, Offset(cx - cw / 2, cy - ch), Size(cw, ch), CornerRadius(6f))
                drawRoundRect(Color(0xFF111827), Offset(cx - cw * 0.34f, cy - ch * 0.85f), Size(cw * 0.68f, ch * 0.34f), CornerRadius(3f))
                // Taillights
                drawCircle(Color(0xFFFF1744), (2f + perspective * 4f), Offset(cx - cw * 0.35f, cy - ch * 0.22f))
                drawCircle(Color(0xFFFF1744), (2f + perspective * 4f), Offset(cx + cw * 0.35f, cy - ch * 0.22f))
            }

            // Player Sports Car (Los Santos Super)
            val px = w * 0.5f + playerX * botHalfW * 0.82f
            val py = h * 0.86f
            val pw = w * 0.14f
            val ph = pw * 0.52f
            // Shadow
            drawRoundRect(Color.Black.copy(alpha = 0.45f), Offset(px - pw * 0.54f, py - ph * 0.10f), Size(pw * 1.08f, ph * 0.28f), CornerRadius(12f))
            // Nitro exhaust flame
            if (nitroActive && nitroFuel > 0.05f) {
                drawCircle(Color(0xFF00E5FF), pw * 0.12f, Offset(px - pw * 0.28f, py + 4f))
                drawCircle(Color(0xFF00E5FF), pw * 0.12f, Offset(px + pw * 0.28f, py + 4f))
            }
            // Car body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF67C15E), Color(0xFF2E7D32))),
                topLeft = Offset(px - pw / 2, py - ph),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(14f)
            )
            drawRoundRect(Color(0xFF0D1B2A), Offset(px - pw * 0.34f, py - ph * 0.88f), Size(pw * 0.68f, ph * 0.36f), CornerRadius(6f))
            // Glowing taillights
            drawRoundRect(Color(0xFFFF1744), Offset(px - pw * 0.42f, py - ph * 0.30f), Size(pw * 0.22f, ph * 0.14f), CornerRadius(3f))
            drawRoundRect(Color(0xFFFF1744), Offset(px + pw * 0.20f, py - ph * 0.30f), Size(pw * 0.22f, ph * 0.14f), CornerRadius(3f))

            if (crashFlash > 0f) {
                drawRect(Color.Red.copy(alpha = crashFlash * 0.38f))
            }
        }

        // Top HUD Strip (RTX 5060 Demo Telemetry + Wanted Stars + Pause / Fullscreen)
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(999.dp), color = Color.Black.copy(alpha = 0.68f), border = BorderStroke(0.8.dp, Color(0xFF67C15E))) {
                    Text(
                        text = "$gameTitle • DEMO ${if (gameModeEnabled) "60 FPS" else "45 FPS"}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB4F07C),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(999.dp), color = Color.Black.copy(alpha = 0.6f)) {
                    Text("SCORE $score  •  ${"★".repeat(wantedStars)}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFCA28), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { radioIdx = (radioIdx + 1) % radioStations.size }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Radio", tint = Color(0xFF60CDFF), modifier = Modifier.size(11.dp))
                        Text(radioStations[radioIdx], fontSize = 8.sp, color = Color.White, maxLines = 1)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF14532D).copy(alpha = 0.9f),
                    border = BorderStroke(0.8.dp, Color(0xFF4ADE80)),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onLaunchOpenNow)
                ) {
                    Text("OpenNOW", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDCFCE7), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF1F3308).copy(alpha = 0.9f),
                    border = BorderStroke(0.8.dp, Color(0xFFB5F22B)),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onOpenThreeACloud)
                ) {
                    Text("3A云游", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB5F22B), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                IconButton(onClick = onToggleMaximize, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = "Fullscreen", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { isPaused = !isPaused }, modifier = Modifier.size(48.dp)) {
                    Icon(if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Bottom-Left Mini-Map Radar + Steering Controls
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // GTA-style Mini-Map Radar
            Surface(
                modifier = Modifier.size(width = 86.dp, height = 50.dp),
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF14212B).copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(Color(0xFF455A64), Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), strokeWidth = 10f)
                    drawLine(Color(0xFF455A64), Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 6f)
                    traffic.forEach { c ->
                        drawCircle(Color(0xFFEF5350), 3.5f, Offset(size.width * (0.5f + (c.lane - 1) * 0.14f), size.height * c.yNorm.coerceIn(0.1f, 0.9f)))
                    }
                    drawCircle(Color(0xFF67C15E), 4.5f, Offset(size.width * (0.5f + playerX * 0.2f), size.height * 0.8f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameTouchButton(label = "LEFT", active = steerLeft, modifier = Modifier.size(width = 58.dp, height = 42.dp)) { steerLeft = it }
                GameTouchButton(label = "RIGHT", active = steerRight, modifier = Modifier.size(width = 58.dp, height = 42.dp)) { steerRight = it }
            }
        }

        // Bottom-Right Speedometer + Nitro + Brake/Gas Pedals
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.65f), border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${speedMph.toInt()} MPH", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("NOS ${(nitroFuel * 100).toInt()}%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GameTouchButton("BRAKE", braking, Color(0xFFFF5252), Modifier.size(width = 54.dp, height = 42.dp)) { braking = it }
                GameTouchButton("NOS", nitroActive, Color(0xFF00E5FF), Modifier.size(width = 48.dp, height = 42.dp)) { nitroActive = it }
                GameTouchButton("GAS", accelerating, Color(0xFF67C15E), Modifier.size(width = 58.dp, height = 42.dp)) { accelerating = it }
            }
        }

        // Pause Menu with honest Real PC Streaming Bridges
        if (isPaused) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.width(340.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            Text("$gameTitle — Paused", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        }
                        Text(
                            "Playing built-in 60 FPS Demo stream right inside Cloud PC. Near misses: $nearMisses • Score: $score.\nTo play your real PC copy of GTA V, connect via Steam Link, Moonlight, or Win RDP.",
                            fontSize = 10.sp,
                            color = palette.textSecondary
                        )
                        Button(onClick = { isPaused = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resume Demo Game", fontSize = 11.sp, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = onLaunchOpenNow, modifier = Modifier.weight(1f)) { Text("OpenNOW", fontSize = 10.sp) }
                            OutlinedButton(onClick = onOpenThreeACloud, modifier = Modifier.weight(1f)) { Text("3A云游", fontSize = 10.sp) }
                            OutlinedButton(onClick = { onOpenCloudUrl("https://play.geforcenow.com/") }, modifier = Modifier.weight(1f)) { Text("GFN", fontSize = 10.sp) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = onLaunchSteamLink, modifier = Modifier.weight(1f)) { Text("Steam Link", fontSize = 10.sp) }
                            OutlinedButton(onClick = onLaunchMoonlight, modifier = Modifier.weight(1f)) { Text("Moonlight", fontSize = 10.sp) }
                            OutlinedButton(onClick = onOpenRdp, modifier = Modifier.weight(1f)) { Text("Win RDP", fontSize = 10.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTouchButton(
    label: String,
    active: Boolean,
    accent: Color = Color(0xFF60CDFF),
    modifier: Modifier = Modifier,
    onPressChange: (Boolean) -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        onPressChange(true)
                        tryAwaitRelease()
                        onPressChange(false)
                    }
                )
            },
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent.copy(alpha = 0.50f) else Color.Black.copy(alpha = 0.58f),
        border = BorderStroke(1.2.dp, if (active) accent else Color.White.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}
