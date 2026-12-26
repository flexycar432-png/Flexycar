package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.PlayVerseEmblem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class IPhoneWallpaper(val label: String) {
    DESERT_TITANIUM("Desert Titanium"),
    COSMIC_BLUE("Cosmic Blue"),
    NATURAL_TITANIUM("Natural Titanium"),
    MIDNIGHT_OBSIDIAN("Midnight")
}

private data class WallpaperPalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBot: Color,
    val glow1: Color,
    val glow2: Color,
    val glow3: Color
)

@Composable
internal fun IPhoneTitaniumWallpaper(
    wallpaper: IPhoneWallpaper,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val p = when (wallpaper) {
            IPhoneWallpaper.DESERT_TITANIUM -> WallpaperPalette(
                Color(0xFF1A120E),
                Color(0xFF2B1C14),
                Color(0xFF0D0907),
                Color(0xFFE09F67).copy(alpha = 0.65f),
                Color(0xFF9C5E3B).copy(alpha = 0.55f),
                Color(0xFFF5CCA0).copy(alpha = 0.35f)
            )
            IPhoneWallpaper.COSMIC_BLUE -> WallpaperPalette(
                Color(0xFF071124),
                Color(0xFF0B1F42),
                Color(0xFF040914),
                Color(0xFF3A8BFF).copy(alpha = 0.60f),
                Color(0xFF5D3FD3).copy(alpha = 0.48f),
                Color(0xFF66D9FF).copy(alpha = 0.32f)
            )
            IPhoneWallpaper.NATURAL_TITANIUM -> WallpaperPalette(
                Color(0xFF1C1E22),
                Color(0xFF2D3036),
                Color(0xFF0F1012),
                Color(0xFFB8BDC7).copy(alpha = 0.45f),
                Color(0xFF6F7682).copy(alpha = 0.40f),
                Color(0xFFE2E6EE).copy(alpha = 0.25f)
            )
            IPhoneWallpaper.MIDNIGHT_OBSIDIAN -> WallpaperPalette(
                Color(0xFF04060A),
                Color(0xFF0A0F18),
                Color(0xFF020305),
                Color(0xFF1F4E79).copy(alpha = 0.50f),
                Color(0xFF2B1B4C).copy(alpha = 0.40f),
                Color(0xFF3B82F6).copy(alpha = 0.22f)
            )
        }
        val bgTop = p.bgTop
        val bgMid = p.bgMid
        val bgBot = p.bgBot
        val glow1 = p.glow1
        val glow2 = p.glow2
        val glow3 = p.glow3

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(bgTop, bgMid, bgBot)
            )
        )

        // Sculpted metallic glass light orbs inspired by modern Pro iOS wallpapers
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow1, Color.Transparent),
                center = Offset(w * 0.2f, h * 0.30f),
                radius = w * 0.95f
            ),
            center = Offset(w * 0.2f, h * 0.30f),
            radius = w * 0.95f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow2, Color.Transparent),
                center = Offset(w * 0.85f, h * 0.58f),
                radius = w * 0.90f
            ),
            center = Offset(w * 0.85f, h * 0.58f),
            radius = w * 0.90f
        )

        // Flowing titanium silk arc 1
        val arc1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.44f)
            cubicTo(w * 0.25f, h * 0.20f, w * 0.72f, h * 0.68f, w * 1.1f, h * 0.34f)
            lineTo(w * 1.1f, h * 0.64f)
            cubicTo(w * 0.68f, h * 0.90f, w * 0.28f, h * 0.42f, -w * 0.1f, h * 0.70f)
            close()
        }
        drawPath(
            path = arc1,
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, glow3, glow1.copy(alpha = 0.32f), Color.Transparent),
                start = Offset(0f, h * 0.25f),
                end = Offset(w, h * 0.75f)
            )
        )

        // Sharp highlight ribbon
        val arc2 = Path().apply {
            moveTo(-w * 0.05f, h * 0.52f)
            cubicTo(w * 0.30f, h * 0.32f, w * 0.66f, h * 0.72f, w * 1.05f, h * 0.42f)
        }
        drawPath(
            path = arc2,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, glow3.copy(alpha = 0.8f), Color.Transparent)
            ),
            style = Stroke(width = w * 0.012f, cap = StrokeCap.Round)
        )

        // Soft bottom vignette for crisp icon label contrast
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                startY = h * 0.65f,
                endY = h
            )
        )
    }
}

@Composable
internal fun IPhoneSquircleIcon(
    iconId: String,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.24f)
    val bgBrush = when (iconId) {
        "phone" -> Brush.verticalGradient(listOf(Color(0xFF63E674), Color(0xFF28B446)))
        "messages" -> Brush.verticalGradient(listOf(Color(0xFF66EA78), Color(0xFF2BC84C)))
        "safari" -> Brush.verticalGradient(listOf(Color(0xFF47C5FF), Color(0xFF0A66E6)))
        "mail" -> Brush.verticalGradient(listOf(Color(0xFF50B9FF), Color(0xFF1766E8)))
        "photos" -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F3F7)))
        "camera" -> Brush.verticalGradient(listOf(Color(0xFFE6E8EC), Color(0xFF9EA3AD)))
        "youtube" -> Brush.verticalGradient(listOf(Color(0xFFFFF5F5), Color(0xFFFFFFFF)))
        "maps" -> Brush.verticalGradient(listOf(Color(0xFF59D185), Color(0xFF1C9B58)))
        "notes" -> Brush.verticalGradient(listOf(Color(0xFFFFD84D), Color(0xFFFFB703)))
        "calculator" -> Brush.verticalGradient(listOf(Color(0xFF2B2D31), Color(0xFF111214)))
        "clock" -> Brush.verticalGradient(listOf(Color(0xFF17181C), Color(0xFF090A0C)))
        "appstore" -> Brush.verticalGradient(listOf(Color(0xFF39A7FF), Color(0xFF0064E0)))
        "settings" -> Brush.verticalGradient(listOf(Color(0xFF8E949E), Color(0xFF545963)))
        "steam" -> Brush.verticalGradient(listOf(Color(0xFF243B55), Color(0xFF0F1D2E)))
        "moonlight" -> Brush.verticalGradient(listOf(Color(0xFF123026), Color(0xFF081712)))
        "controller" -> Brush.verticalGradient(listOf(Color(0xFF163547), Color(0xFF0C1E2B)))
        "speedtest" -> Brush.verticalGradient(listOf(Color(0xFF332611), Color(0xFF171107)))
        "files" -> Brush.verticalGradient(listOf(Color(0xFFFAFAFC), Color(0xFFE2E6EE)))
        "weather" -> Brush.verticalGradient(listOf(Color(0xFF4BA6FF), Color(0xFF1C6EDB)))
        "playverse" -> Brush.verticalGradient(listOf(Color(0xFF112419), Color(0xFF07100B)))
        else -> Brush.verticalGradient(listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)))
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = shape, clip = false)
            .clip(shape)
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        when (iconId) {
            "phone" -> Icon(Icons.Rounded.Call, contentDescription = "Phone", tint = Color.White, modifier = Modifier.size(size * 0.56f))
            "messages" -> Icon(Icons.Rounded.ChatBubble, contentDescription = "Messages", tint = Color.White, modifier = Modifier.size(size * 0.54f))
            "safari" -> SafariGlyph(size = size * 0.80f)
            "mail" -> Icon(Icons.Rounded.Mail, contentDescription = "Mail", tint = Color.White, modifier = Modifier.size(size * 0.58f))
            "photos" -> PhotosFlowerGlyph(size = size * 0.72f)
            "camera" -> Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera", tint = Color(0xFF202226), modifier = Modifier.size(size * 0.56f))
            "youtube" -> PcAppIcon("pc_youtube", size = size * 0.68f)
            "maps" -> Icon(Icons.Rounded.Map, contentDescription = "Maps", tint = Color.White, modifier = Modifier.size(size * 0.56f))
            "notes" -> NotesGlyph(size = size * 0.76f)
            "calculator" -> CalculatorGlyph(size = size * 0.70f)
            "clock" -> ClockGlyph(size = size * 0.78f)
            "appstore" -> Icon(Icons.Rounded.Storefront, contentDescription = "App Store", tint = Color.White, modifier = Modifier.size(size * 0.56f))
            "settings" -> SettingsGearGlyph(size = size * 0.76f)
            "steam" -> PcAppIcon("pc_steam", size = size * 0.64f)
            "moonlight" -> Icon(Icons.Rounded.CloudQueue, contentDescription = "Moonlight", tint = Color(0xFF4ADE80), modifier = Modifier.size(size * 0.58f))
            "controller" -> Icon(Icons.Rounded.SportsEsports, contentDescription = "Controller", tint = Color(0xFF38BDF8), modifier = Modifier.size(size * 0.58f))
            "speedtest" -> Icon(Icons.Rounded.Speed, contentDescription = "Speed Test", tint = Color(0xFFFBBF24), modifier = Modifier.size(size * 0.58f))
            "files" -> Icon(Icons.Rounded.Folder, contentDescription = "Files", tint = Color(0xFF0A84FF), modifier = Modifier.size(size * 0.60f))
            "weather" -> Icon(Icons.Rounded.WbSunny, contentDescription = "Weather", tint = Color(0xFFFFD60A), modifier = Modifier.size(size * 0.58f))
            "playverse" -> PlayVerseEmblem(size = size * 0.60f)
        }
    }
}

@Composable
private fun SafariGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f
        drawCircle(color = Color.White, radius = r, center = c)
        drawCircle(color = Color(0xFF0A84FF), radius = r * 0.88f, center = c)
        // Compass tick marks
        for (i in 0 until 24) {
            val angle = (i * 15.0) * PI / 180.0
            val inner = if (i % 3 == 0) r * 0.68f else r * 0.76f
            val outer = r * 0.84f
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(c.x + (cos(angle) * inner).toFloat(), c.y + (sin(angle) * inner).toFloat()),
                end = Offset(c.x + (cos(angle) * outer).toFloat(), c.y + (sin(angle) * outer).toFloat()),
                strokeWidth = 1.4f
            )
        }
        // Red/White needle
        val redNeedle = Path().apply {
            moveTo(c.x + r * 0.45f, c.y - r * 0.45f)
            lineTo(c.x - r * 0.12f, c.y - r * 0.12f)
            lineTo(c.x + r * 0.12f, c.y + r * 0.12f)
            close()
        }
        val whiteNeedle = Path().apply {
            moveTo(c.x - r * 0.45f, c.y + r * 0.45f)
            lineTo(c.x - r * 0.12f, c.y - r * 0.12f)
            lineTo(c.x + r * 0.12f, c.y + r * 0.12f)
            close()
        }
        drawPath(redNeedle, Color(0xFFFF3B30))
        drawPath(whiteNeedle, Color.White)
    }
}

@Composable
private fun PhotosFlowerGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.24f
        val petalColors = listOf(
            Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF34C759), Color(0xFF00C7BE),
            Color(0xFF007AFF), Color(0xFF5856D6), Color(0xFFAF52DE), Color(0xFFFF2D55)
        )
        petalColors.forEachIndexed { idx, col ->
            val a = (idx * 45.0 - 90.0) * PI / 180.0
            val p = Offset(c.x + (cos(a) * r * 1.15f).toFloat(), c.y + (sin(a) * r * 1.15f).toFloat())
            drawCircle(color = col.copy(alpha = 0.85f), radius = r * 0.85f, center = p)
        }
    }
}

@Composable
private fun NotesGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(color = Color.White, cornerRadius = CornerRadius(w * 0.15f))
        drawRoundRect(
            color = Color(0xFFFFC107),
            size = Size(w, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.12f)
        )
        for (i in 1..3) {
            val y = h * (0.36f + i * 0.17f)
            drawLine(Color(0xFFD0D5DD), Offset(w * 0.12f, y), Offset(w * 0.88f, y), strokeWidth = 2.2f)
        }
    }
}

@Composable
private fun CalculatorGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.17f
        val cols = listOf(Color(0xFF636366), Color(0xFFFF9F0A))
        drawCircle(color = cols[0], radius = r, center = Offset(w * 0.26f, h * 0.26f))
        drawCircle(color = cols[0], radius = r, center = Offset(w * 0.74f, h * 0.26f))
        drawCircle(color = cols[0], radius = r, center = Offset(w * 0.26f, h * 0.74f))
        drawCircle(color = cols[1], radius = r, center = Offset(w * 0.74f, h * 0.74f))
        // Plus / Equal strokes
        drawLine(Color.White, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.34f, h * 0.26f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.26f, h * 0.18f), Offset(w * 0.26f, h * 0.34f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.66f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.66f, h * 0.70f), Offset(w * 0.82f, h * 0.70f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.66f, h * 0.79f), Offset(w * 0.82f, h * 0.79f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.20f, h * 0.68f), Offset(w * 0.32f, h * 0.80f), 3f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.32f, h * 0.68f), Offset(w * 0.20f, h * 0.80f), 3f, StrokeCap.Round)
    }
}

@Composable
private fun ClockGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f
        drawCircle(color = Color.White, radius = r, center = c)
        drawLine(Color.Black, c, Offset(c.x, c.y - r * 0.56f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(Color.Black, c, Offset(c.x + r * 0.44f, c.y + r * 0.22f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF9500), c, Offset(c.x - r * 0.34f, c.y - r * 0.50f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFFFF9500), radius = 3.2f, center = c)
    }
}

@Composable
private fun SettingsGearGlyph(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f
        drawCircle(color = Color(0xFF2B2E35), radius = r, center = c)
        // Outer gear teeth
        for (i in 0 until 12) {
            val a = (i * 30.0) * PI / 180.0
            val p1 = Offset(c.x + (cos(a) * r * 0.58f).toFloat(), c.y + (sin(a) * r * 0.58f).toFloat())
            val p2 = Offset(c.x + (cos(a) * r * 0.88f).toFloat(), c.y + (sin(a) * r * 0.88f).toFloat())
            drawLine(color = Color(0xFFD5D9E0), start = p1, end = p2, strokeWidth = r * 0.20f, cap = StrokeCap.Round)
        }
        drawCircle(color = Color(0xFFD5D9E0), radius = r * 0.66f, center = c)
        drawCircle(color = Color(0xFF3F444E), radius = r * 0.44f, center = c)
        // Inner spokes
        for (i in 0 until 3) {
            val a = (i * 120.0 - 90.0) * PI / 180.0
            val end = Offset(c.x + (cos(a) * r * 0.44f).toFloat(), c.y + (sin(a) * r * 0.44f).toFloat())
            drawLine(Color(0xFFD5D9E0), c, end, strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        }
        drawCircle(color = Color(0xFF8E949E), radius = r * 0.18f, center = c)
    }
}
