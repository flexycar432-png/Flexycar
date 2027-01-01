package com.example.ui.cloudos

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import kotlinx.coroutines.delay
import java.util.Locale

private enum class VmStage {
    BOOTLOADER,
    BOOTING_LOGO,
    SETUP_WIZARD,
    RUNNING_OS
}

private const val VM_PREFS_NAME = "iphone_18_cloud_vm_prefs_v1"

@Composable
fun IPhone18CloudVmScreen(
    allGames: List<GameEntity>,
    onOpenGameDetails: (GameEntity) -> Unit,
    onOpenCloudStream: (url: String, title: String) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(VM_PREFS_NAME, Context.MODE_PRIVATE) }

    var stage by remember { mutableStateOf(VmStage.BOOTLOADER) }
    var setupComplete by remember { mutableStateOf(prefs.getBoolean("setup_complete", false)) }
    var selectedLanguage by remember { mutableStateOf(prefs.getString("language", "English (US)") ?: "English (US)") }
    var vmName by remember { mutableStateOf(prefs.getString("vm_name", "iPhone 18 Pro Cloud VM") ?: "iPhone 18 Pro Cloud VM") }
    var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", true)) }
    var wallpaperIdx by remember { mutableIntStateOf(prefs.getInt("wallpaper_idx", 0)) }
    var bootProgress by remember { mutableFloatStateOf(0f) }
    var bootMessage by remember { mutableStateOf("Initializing iPhone 18 Cloud VM...") }

    BackHandler {
        when (stage) {
            VmStage.RUNNING_OS -> stage = VmStage.BOOTLOADER
            VmStage.SETUP_WIZARD -> stage = VmStage.BOOTLOADER
            VmStage.BOOTING_LOGO -> stage = VmStage.BOOTLOADER
            VmStage.BOOTLOADER -> onExit()
        }
    }

    LaunchedEffect(stage) {
        if (stage == VmStage.BOOTING_LOGO) {
            bootProgress = 0f
            val steps = listOf(
                0.15f to "Booting kernel & virtual display...",
                0.38f to "Loading iOS 18-style SpringBoard UI...",
                0.62f to "Mounting Cloud VM user storage...",
                0.85f to "Connecting CameraX, Audio & Settings...",
                1.00f to "Ready"
            )
            for ((target, msg) in steps) {
                bootMessage = msg
                val start = bootProgress
                repeat(10) { i ->
                    bootProgress = start + (target - start) * ((i + 1) / 10f)
                    delay(48)
                }
            }
            delay(280)
            stage = if (setupComplete) VmStage.RUNNING_OS else VmStage.SETUP_WIZARD
        }
    }

    AnimatedContent(
        targetState = stage,
        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(250)) },
        label = "iphone18_vm_stage"
    ) { current ->
        when (current) {
            VmStage.BOOTLOADER -> VmBootloaderScreen(
                vmName = vmName,
                setupComplete = setupComplete,
                onBoot = { stage = VmStage.BOOTING_LOGO },
                onResetSetup = {
                    prefs.edit().putBoolean("setup_complete", false).apply()
                    setupComplete = false
                    stage = VmStage.BOOTING_LOGO
                },
                onBack = onExit
            )

            VmStage.BOOTING_LOGO -> VmBootLogoScreen(
                progress = bootProgress,
                statusText = bootMessage
            )

            VmStage.SETUP_WIZARD -> VmSetupWizardScreen(
                selectedLanguage = selectedLanguage,
                onLanguageChange = { selectedLanguage = it },
                vmName = vmName,
                onVmNameChange = { vmName = it },
                darkTheme = darkTheme,
                onDarkThemeChange = { darkTheme = it },
                wallpaperIdx = wallpaperIdx,
                onWallpaperChange = { wallpaperIdx = it },
                onOpenWifi = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                onFinish = {
                    prefs.edit()
                        .putBoolean("setup_complete", true)
                        .putString("language", selectedLanguage)
                        .putString("vm_name", vmName.ifBlank { "iPhone 18 Pro Cloud VM" })
                        .putBoolean("dark_theme", darkTheme)
                        .putInt("wallpaper_idx", wallpaperIdx)
                        .apply()
                    setupComplete = true
                    stage = VmStage.RUNNING_OS
                }
            )

            VmStage.RUNNING_OS -> IPhone16CloudOsScreen(
                allGames = allGames,
                onOpenGameDetails = onOpenGameDetails,
                onOpenCloudStream = onOpenCloudStream,
                onExit = { stage = VmStage.BOOTLOADER },
                initialProfile = CloudOsDeviceProfile.IPHONE_18_PRO_MAX
            )
        }
    }
}

@Composable
private fun VmBootloaderScreen(
    vmName: String,
    setupComplete: Boolean,
    onBoot: () -> Unit,
    onResetSetup: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val (availGb, totalGb) = remember(context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val gb = 1024.0 * 1024.0 * 1024.0
        (info.availMem / gb) to (info.totalMem / gb)
    }
    val freeDiskGb = remember {
        runCatching {
            val s = StatFs(Environment.getDataDirectory().path)
            s.availableBytes / (1024.0 * 1024.0 * 1024.0)
        }.getOrDefault(0.0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF05070E), Color(0xFF0D1426), Color(0xFF060811))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("iphone18_vm_bootloader")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("iphone18_vm_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("iPhone 18 Cloud VM", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            // Sleek Bootloader Emblem
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFFA855F7)))),
                modifier = Modifier.size(116.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    IPhone18BootEmblem(color = Color.White, modifier = Modifier.size(64.dp))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(vmName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Text("iOS 18-Style Custom ROM • Android Cloud VM", color = Color(0xFF93C5FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            // Hardware Info Card (real device values)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0D1528),
                border = BorderStroke(1.dp, Color(0xFF243B61)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        Text("Virtual Device Specs (Host Android)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    SpecRow("Profile", "iPhone 18 Pro Style (iOS 18 UI)")
                    SpecRow("Memory Available", "${"%.1f".format(Locale.US, availGb)} / ${"%.1f".format(Locale.US, totalGb)} GB")
                    SpecRow("Storage Free", "${"%.1f".format(Locale.US, freeDiskGb)} GB")
                    SpecRow("Setup Status", if (setupComplete) "Completed" else "First-Time Setup Ready")
                }
            }

            // Honest notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF172554).copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(16.dp))
                    Text(
                        "Booting launches the iOS 18-inspired Android Cloud VM with CameraX, Photos, Safari, Control Center, Dynamic Island, and real Android Settings. It does not claim to run Apple's proprietary licensed iOS.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            Button(
                onClick = onBoot,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("iphone18_vm_boot_btn")
            ) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("BOOT iPhone 18 Cloud VM", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

            if (setupComplete) {
                OutlinedButton(
                    onClick = onResetSetup,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("iphone18_vm_reset_setup_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Replay Boot Logo & Setup Wizard", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun VmBootLogoScreen(
    progress: Float,
    statusText: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("iphone18_vm_boot_logo_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(26.dp),
            modifier = Modifier.padding(horizontal = 48.dp)
        ) {
            IPhone18BootEmblem(
                color = Color.White,
                modifier = Modifier.size(88.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = Color.White,
                    trackColor = Color(0xFF27272A),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.width(200.dp).height(5.dp).clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = statusText,
                    color = Color(0xFFA1A1AA),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun VmSetupWizardScreen(
    selectedLanguage: String,
    onLanguageChange: (String) -> Unit,
    vmName: String,
    onVmNameChange: (String) -> Unit,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    wallpaperIdx: Int,
    onWallpaperChange: (Int) -> Unit,
    onOpenWifi: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val greetings = remember { listOf("hello", "नमस्ते", "bonjour", "hola", "こんにちは") }
    var greetingIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(step) {
        if (step == 0) {
            while (true) {
                delay(1400)
                greetingIdx = (greetingIdx + 1) % greetings.size
            }
        }
    }

    val bg = if (darkTheme) Color(0xFF000000) else Color(0xFFF5F7FB)
    val cardBg = if (darkTheme) Color(0xFF1C1C1E) else Color.White
    val textPrimary = if (darkTheme) Color.White else Color(0xFF0F172A)
    val textMuted = if (darkTheme) Color(0xFF98989D) else Color(0xFF475569)

    val wallpapers = listOf(
        listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6)),
        listOf(Color(0xFF30D158), Color(0xFF0A84FF)),
        listOf(Color(0xFFFF375F), Color(0xFFBF5AF2)),
        listOf(Color(0xFFFF9F0A), Color(0xFFFF375F))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("iphone18_vm_setup_wizard"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Step Indicator Dots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(5) { i ->
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (i == step) 22.dp else 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (i <= step) Color(0xFF0A84FF) else Color(0xFF3A3A3C))
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (step) {
                0 -> {
                    IPhone18BootEmblem(color = textPrimary, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(22.dp))
                    AnimatedContent(targetState = greetings[greetingIdx], label = "hello_cycle") { word ->
                        Text(
                            text = word,
                            color = textPrimary,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("iPhone 18 Cloud VM Setup", color = textMuted, fontSize = 14.sp)
                }

                1 -> {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Language & Region", color = textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    listOf("English (US)", "नेपाली (Nepali)", "हिन्दी (Hindi)", "日本語 (Japanese)", "Français").forEach { lang ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selectedLanguage == lang) Color(0xFF0A84FF).copy(alpha = 0.2f) else cardBg,
                            border = BorderStroke(1.dp, if (selectedLanguage == lang) Color(0xFF0A84FF) else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onLanguageChange(lang) }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lang, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                if (selectedLanguage == lang) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF0A84FF))
                            }
                        }
                    }
                }

                2 -> {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Choose a Wi-Fi Network", color = textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Uses your Android device's real Wi-Fi connection.", color = textMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(onClick = onOpenWifi, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Android Wi-Fi Settings", color = Color(0xFF0A84FF), fontWeight = FontWeight.SemiBold)
                    }
                }

                3 -> {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Appearance", color = textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = darkTheme,
                            onClick = { onDarkThemeChange(true) },
                            label = { Text("Dark") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0A84FF), selectedLabelColor = Color.White)
                        )
                        FilterChip(
                            selected = !darkTheme,
                            onClick = { onDarkThemeChange(false) },
                            label = { Text("Light") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0A84FF), selectedLabelColor = Color.White)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        wallpapers.forEachIndexed { idx, colors ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(colors))
                                    .clickable { onWallpaperChange(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (wallpaperIdx == idx) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }

                else -> {
                    Icon(Icons.Rounded.PhoneIphone, contentDescription = null, tint = Color(0xFF30D158), modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Welcome to iPhone 18", color = textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text("Name your Cloud VM device to finish setup.", color = textMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = vmName,
                        onValueChange = onVmNameChange,
                        label = { Text("Cloud VM Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0A84FF),
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("iphone18_vm_name_input")
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text("Back", color = textPrimary)
                }
            }
            Button(
                onClick = {
                    if (step < 4) step++ else onFinish()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                modifier = Modifier.weight(2f).height(52.dp).testTag("iphone18_setup_next_btn")
            ) {
                Text(
                    text = when (step) {
                        0 -> "Set Up iPhone 18"
                        4 -> "Get Started"
                        else -> "Continue"
                    },
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Clean geometric iPhone 18 Cloud VM boot emblem (minimalist glowing titanium phone silhouette
 * with Dynamic Island pill) drawn with Compose Canvas.
 */
@Composable
private fun IPhone18BootEmblem(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val phoneW = w * 0.56f
        val phoneH = h * 0.90f
        val left = (w - phoneW) / 2f
        val top = (h - phoneH) / 2f
        val stroke = (w * 0.055f).coerceAtLeast(3f)

        // Titanium frame outline
        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(phoneW * 0.24f, phoneW * 0.24f),
            style = Stroke(width = stroke)
        )
        // Dynamic Island pill at top
        val islandW = phoneW * 0.42f
        val islandH = phoneH * 0.075f
        drawRoundRect(
            color = color,
            topLeft = Offset((w - islandW) / 2f, top + phoneH * 0.085f),
            size = Size(islandW, islandH),
            cornerRadius = CornerRadius(islandH / 2f, islandH / 2f)
        )
        // Subtle "18" accent dot / home indicator bar
        val barW = phoneW * 0.42f
        val barH = stroke * 0.7f
        drawRoundRect(
            color = color.copy(alpha = 0.75f),
            topLeft = Offset((w - barW) / 2f, top + phoneH * 0.87f),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barH / 2f, barH / 2f)
        )
        // Center glowing orb representing Cloud VM core
        drawCircle(
            color = color,
            radius = phoneW * 0.14f,
            center = Offset(w / 2f, h / 2f + phoneH * 0.02f)
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF94A3B8), fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
