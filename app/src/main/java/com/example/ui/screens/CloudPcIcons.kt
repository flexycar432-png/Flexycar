package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Authentic multi-color Windows 11 & PC application icons drawn with Compose Canvas.
 * Replaces neon monochrome boxes with recognizable real PC branding shapes.
 */
@Composable
internal fun PcAppIcon(iconId: String, size: Dp = 32.dp, hasTrash: Boolean = false) {
    val mod = Modifier.size(size)
    when (iconId) {
        "pc_start" -> Canvas(mod) {
            val g = this.size.width * 0.08f
            val s = (this.size.width - g * 3) / 2f
            val r = CornerRadius(this.size.width * 0.06f)
            drawRoundRect(Color(0xFF0091EA), Offset(g, g), Size(s, s), r)
            drawRoundRect(Color(0xFF29B6F6), Offset(g * 2 + s, g), Size(s, s), r)
            drawRoundRect(Color(0xFF0277BD), Offset(g, g * 2 + s), Size(s, s), r)
            drawRoundRect(Color(0xFF03A9F4), Offset(g * 2 + s, g * 2 + s), Size(s, s), r)
        }
        "pc_chrome" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.46f
            drawArc(Color(0xFFEA4335), 205f, 125f, true, Offset(c.x - rad, c.y - rad), Size(rad * 2, rad * 2))
            drawArc(Color(0xFFFBBC05), 330f, 120f, true, Offset(c.x - rad, c.y - rad), Size(rad * 2, rad * 2))
            drawArc(Color(0xFF34A853), 90f, 115f, true, Offset(c.x - rad, c.y - rad), Size(rad * 2, rad * 2))
            drawCircle(Color.White, rad * 0.48f, c)
            drawCircle(Color(0xFF4285F4), rad * 0.37f, c)
        }
        "pc_edge" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.46f
            drawCircle(
                brush = Brush.linearGradient(listOf(Color(0xFF0078D4), Color(0xFF00B4A0), Color(0xFF4BD474))),
                radius = rad,
                center = c
            )
            drawArc(
                color = Color(0xFF004F9E),
                startAngle = 15f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(c.x - rad * 0.72f, c.y - rad * 0.72f),
                size = Size(rad * 1.44f, rad * 1.44f),
                style = Stroke(width = rad * 0.38f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White.copy(alpha = 0.92f), rad * 0.28f, Offset(c.x + rad * 0.08f, c.y + rad * 0.06f))
        }
        "pc_youtube" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(
                color = Color(0xFFFF0000),
                topLeft = Offset(w * 0.04f, h * 0.16f),
                size = Size(w * 0.92f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.20f)
            )
            val tri = Path().apply {
                moveTo(w * 0.40f, h * 0.34f)
                lineTo(w * 0.40f, h * 0.66f)
                lineTo(w * 0.68f, h * 0.50f)
                close()
            }
            drawPath(tri, Color.White)
        }
        "pc_this_pc" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            // Monitor bezel
            drawRoundRect(Color(0xFF455A64), Offset(w * 0.06f, h * 0.10f), Size(w * 0.88f, h * 0.60f), CornerRadius(w * 0.08f))
            // Bright Windows screen
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))),
                topLeft = Offset(w * 0.12f, h * 0.16f),
                size = Size(w * 0.76f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            // Monitor stand
            drawRect(Color(0xFF90A4AE), Offset(w * 0.42f, h * 0.70f), Size(w * 0.16f, h * 0.14f))
            drawRoundRect(Color(0xFF607D8B), Offset(w * 0.26f, h * 0.82f), Size(w * 0.48f, h * 0.10f), CornerRadius(w * 0.04f))
        }
        "pc_recycle_bin" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            val bin = Path().apply {
                moveTo(w * 0.20f, h * 0.24f)
                lineTo(w * 0.80f, h * 0.24f)
                lineTo(w * 0.73f, h * 0.88f)
                lineTo(w * 0.27f, h * 0.88f)
                close()
            }
            drawPath(
                bin,
                brush = Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFF81D4FA), Color(0xFF29B6F6)))
            )
            drawPath(bin, Color(0xFF0277BD), style = Stroke(width = w * 0.04f, join = StrokeJoin.Round))
            // Rim
            drawRoundRect(Color(0xFFB3E5FC), Offset(w * 0.15f, h * 0.16f), Size(w * 0.70f, h * 0.10f), CornerRadius(w * 0.04f))
            // Paper peeking if bin has items
            if (hasTrash) {
                drawRect(Color.White, Offset(w * 0.30f, h * 0.12f), Size(w * 0.26f, h * 0.16f))
                drawRect(Color(0xFFFFD54F), Offset(w * 0.50f, h * 0.14f), Size(w * 0.20f, h * 0.14f))
            }
            // Recycle emblem lines
            drawLine(Color(0xFF01579B), Offset(w * 0.38f, h * 0.42f), Offset(w * 0.38f, h * 0.72f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawLine(Color(0xFF01579B), Offset(w * 0.50f, h * 0.40f), Offset(w * 0.50f, h * 0.74f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawLine(Color(0xFF01579B), Offset(w * 0.62f, h * 0.42f), Offset(w * 0.62f, h * 0.72f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        }
        "pc_ms_store" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            // Bag handle
            drawArc(
                color = Color(0xFFB0BEC5),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.08f),
                size = Size(w * 0.40f, h * 0.34f),
                style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
            )
            // White bag body
            drawRoundRect(Color(0xFFF5F7FA), Offset(w * 0.10f, h * 0.24f), Size(w * 0.80f, h * 0.66f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFFCFD8DC), Offset(w * 0.10f, h * 0.24f), Size(w * 0.80f, h * 0.66f), CornerRadius(w * 0.10f), style = Stroke(w * 0.03f))
            // 4-color Microsoft tiles
            val t = w * 0.16f
            val g = w * 0.04f
            val sx = w * 0.32f
            val sy = h * 0.42f
            drawRect(Color(0xFFF25022), Offset(sx, sy), Size(t, t))
            drawRect(Color(0xFF7FBA00), Offset(sx + t + g, sy), Size(t, t))
            drawRect(Color(0xFF00A4EF), Offset(sx, sy + t + g), Size(t, t))
            drawRect(Color(0xFFFFB900), Offset(sx + t + g, sy + t + g), Size(t, t))
        }
        "pc_folder", "user_folder" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            val tab = Path().apply {
                moveTo(w * 0.08f, h * 0.20f)
                lineTo(w * 0.42f, h * 0.20f)
                lineTo(w * 0.50f, h * 0.32f)
                lineTo(w * 0.92f, h * 0.32f)
                lineTo(w * 0.92f, h * 0.82f)
                lineTo(w * 0.08f, h * 0.82f)
                close()
            }
            drawPath(tab, Color(0xFFFFB300))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFFFCA28))),
                topLeft = Offset(w * 0.08f, h * 0.34f),
                size = Size(w * 0.84f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.08f)
            )
        }
        "pc_notepad", "user_file" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(Color(0xFFECEFF1), Offset(w * 0.16f, h * 0.12f), Size(w * 0.68f, h * 0.78f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFF0288D1), Offset(w * 0.16f, h * 0.12f), Size(w * 0.68f, h * 0.18f), CornerRadius(w * 0.06f))
            drawLine(Color(0xFF90A4AE), Offset(w * 0.28f, h * 0.44f), Offset(w * 0.72f, h * 0.44f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            drawLine(Color(0xFF90A4AE), Offset(w * 0.28f, h * 0.58f), Offset(w * 0.72f, h * 0.58f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            drawLine(Color(0xFF90A4AE), Offset(w * 0.28f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        }
        "pc_calc" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(Color(0xFF455A64), Offset(w * 0.16f, h * 0.08f), Size(w * 0.68f, h * 0.84f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFFB3E5FC), Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.20f), CornerRadius(w * 0.04f))
            val cols = listOf(0.26f, 0.45f, 0.64f)
            val rows = listOf(0.46f, 0.61f, 0.76f)
            rows.forEachIndexed { r, ry ->
                cols.forEachIndexed { c, cx ->
                    val col = if (r == 2 && c == 2) Color(0xFF0078D4) else Color(0xFFECEFF1)
                    drawRoundRect(col, Offset(w * cx, h * ry), Size(w * 0.13f, h * 0.10f), CornerRadius(w * 0.02f))
                }
            }
        }
        "pc_steam" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.46f
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF1B2838), Color(0xFF2A475E), Color(0xFF66C0F4))),
                radius = rad,
                center = c
            )
            drawLine(Color.White, Offset(c.x - rad * 0.55f, c.y + rad * 0.22f), Offset(c.x + rad * 0.28f, c.y - rad * 0.20f), strokeWidth = rad * 0.24f, cap = StrokeCap.Round)
            drawCircle(Color.White, rad * 0.26f, Offset(c.x + rad * 0.28f, c.y - rad * 0.20f))
            drawCircle(Color(0xFF1B2838), rad * 0.13f, Offset(c.x + rad * 0.28f, c.y - rad * 0.20f))
            drawCircle(Color.White, rad * 0.17f, Offset(c.x - rad * 0.16f, c.y + rad * 0.34f))
        }
        "pc_rdp" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.46f
            drawCircle(Color(0xFFD83B01), rad, c)
            val left = Path().apply {
                moveTo(c.x - rad * 0.05f, c.y - rad * 0.44f)
                lineTo(c.x - rad * 0.48f, c.y - rad * 0.16f)
                lineTo(c.x - rad * 0.05f, c.y + rad * 0.10f)
            }
            val right = Path().apply {
                moveTo(c.x + rad * 0.05f, c.y - rad * 0.10f)
                lineTo(c.x + rad * 0.48f, c.y + rad * 0.16f)
                lineTo(c.x + rad * 0.05f, c.y + rad * 0.44f)
            }
            drawPath(left, Color.White, style = Stroke(width = rad * 0.17f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(right, Color.White, style = Stroke(width = rad * 0.17f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        "pc_task" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(Color(0xFF263238), Offset(w * 0.06f, h * 0.14f), Size(w * 0.88f, h * 0.72f), CornerRadius(w * 0.10f))
            val wave = Path().apply {
                moveTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.32f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.28f)
                lineTo(w * 0.56f, h * 0.72f)
                lineTo(w * 0.68f, h * 0.46f)
                lineTo(w * 0.86f, h * 0.46f)
            }
            drawPath(wave, Color(0xFF00E676), style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        "pc_terminal" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(Color(0xFF1E1E1E), Offset(w * 0.06f, h * 0.14f), Size(w * 0.88f, h * 0.72f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFF3A3A3A), Offset(w * 0.06f, h * 0.14f), Size(w * 0.88f, h * 0.16f), CornerRadius(w * 0.06f))
            val chevron = Path().apply {
                moveTo(w * 0.24f, h * 0.44f)
                lineTo(w * 0.42f, h * 0.56f)
                lineTo(w * 0.24f, h * 0.68f)
            }
            drawPath(chevron, Color.White, style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(Color.White, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.74f, h * 0.68f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        }
        "pc_paint" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.44f
            drawCircle(Color(0xFFFFF3E0), rad, c)
            drawCircle(Color(0xFF8D6E63), rad, c, style = Stroke(rad * 0.10f))
            drawCircle(Color(0xFFE53935), rad * 0.17f, Offset(c.x - rad * 0.36f, c.y - rad * 0.28f))
            drawCircle(Color(0xFF1E88E5), rad * 0.17f, Offset(c.x + rad * 0.18f, c.y - rad * 0.38f))
            drawCircle(Color(0xFF43A047), rad * 0.17f, Offset(c.x + rad * 0.40f, c.y + rad * 0.06f))
            drawCircle(Color(0xFFFBC02D), rad * 0.17f, Offset(c.x - rad * 0.08f, c.y + rad * 0.40f))
        }
        "pc_explorer" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(Color(0xFF5E35B1), Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.56f), CornerRadius(w * 0.24f))
            drawCircle(Color.White, w * 0.08f, Offset(w * 0.30f, h * 0.50f))
            drawCircle(Color(0xFF4CAF50), w * 0.06f, Offset(w * 0.68f, h * 0.58f))
            drawCircle(Color(0xFFE53935), w * 0.06f, Offset(w * 0.76f, h * 0.48f))
            drawCircle(Color(0xFFFFCA28), w * 0.06f, Offset(w * 0.68f, h * 0.40f))
        }
        "pc_regedit" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            // Multi-cube Windows Registry Editor icon
            drawRoundRect(Color(0xFF0078D4), Offset(w * 0.14f, h * 0.42f), Size(w * 0.28f, h * 0.28f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF28A8EA), Offset(w * 0.48f, h * 0.48f), Size(w * 0.28f, h * 0.28f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF005A9E), Offset(w * 0.18f, h * 0.72f), Size(w * 0.24f, h * 0.18f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFF50E6FF), Offset(w * 0.32f, h * 0.14f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF00B7C3), Offset(w * 0.64f, h * 0.18f), Size(w * 0.20f, h * 0.20f), CornerRadius(w * 0.03f))
        }
        "pc_gtav" -> Canvas(mod) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1F3B26), Color(0xFF0F2114))),
                topLeft = Offset(w * 0.06f, h * 0.06f),
                size = Size(w * 0.88f, h * 0.88f),
                cornerRadius = CornerRadius(w * 0.20f)
            )
            drawRoundRect(
                color = Color(0xFF67C15E),
                topLeft = Offset(w * 0.06f, h * 0.06f),
                size = Size(w * 0.88f, h * 0.88f),
                cornerRadius = CornerRadius(w * 0.20f),
                style = Stroke(width = w * 0.06f)
            )
            val vPath = Path().apply {
                moveTo(w * 0.26f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.76f)
                lineTo(w * 0.74f, h * 0.26f)
            }
            drawPath(
                vPath,
                brush = Brush.verticalGradient(listOf(Color(0xFFB4F07C), Color(0xFF4CAF50))),
                style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        "pc_control_panel" -> Canvas(mod) {
            val w = this.size.width; val h = this.size.height
            drawRoundRect(Color(0xFFF3F6FB), Offset(w * 0.08f, h * 0.12f), Size(w * 0.84f, h * 0.76f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFF0078D4), Offset(w * 0.08f, h * 0.12f), Size(w * 0.84f, h * 0.18f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFF0078D4), Offset(w * 0.18f, h * 0.38f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF00B7C3), Offset(w * 0.54f, h * 0.38f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF4CAF50), Offset(w * 0.18f, h * 0.62f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFFFFB300), Offset(w * 0.54f, h * 0.62f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.04f))
        }
        "pc_epic" -> Canvas(mod) {
            val w = this.size.width; val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.16f, h * 0.08f)
                lineTo(w * 0.84f, h * 0.08f)
                lineTo(w * 0.84f, h * 0.72f)
                lineTo(w * 0.50f, h * 0.92f)
                lineTo(w * 0.16f, h * 0.72f)
                close()
            }
            drawPath(shield, Color(0xFF202020))
            drawPath(shield, Color(0xFFE5E7EB), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
            // Stylized E
            drawLine(Color.White, Offset(w * 0.36f, h * 0.26f), Offset(w * 0.64f, h * 0.26f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.36f, h * 0.44f), Offset(w * 0.58f, h * 0.44f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.36f, h * 0.62f), Offset(w * 0.64f, h * 0.62f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.36f, h * 0.26f), Offset(w * 0.36f, h * 0.62f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }
        "pc_ubisoft" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.44f
            drawCircle(Color(0xFF0070FF), rad, c)
            drawCircle(Color.White, rad * 0.70f, c, style = Stroke(width = rad * 0.16f))
            drawCircle(Color.White, rad * 0.42f, Offset(c.x + rad * 0.06f, c.y + rad * 0.08f), style = Stroke(width = rad * 0.14f))
            drawCircle(Color.White, rad * 0.18f, c)
        }
        "pc_xbox" -> Canvas(mod) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.45f
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF28B446), Color(0xFF107C10))),
                radius = rad,
                center = c
            )
            drawArc(Color.White, 210f, 120f, false, Offset(c.x - rad * 0.75f, c.y - rad * 0.55f), Size(rad * 1.5f, rad * 1.2f), style = Stroke(width = rad * 0.18f, cap = StrokeCap.Round))
            drawLine(Color.White, Offset(c.x - rad * 0.48f, c.y - rad * 0.36f), Offset(c.x + rad * 0.48f, c.y + rad * 0.46f), strokeWidth = rad * 0.18f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(c.x + rad * 0.48f, c.y - rad * 0.36f), Offset(c.x - rad * 0.48f, c.y + rad * 0.46f), strokeWidth = rad * 0.18f, cap = StrokeCap.Round)
        }
        "pc_bluestacks" -> Canvas(mod) {
            val w = this.size.width; val h = this.size.height
            // Stacked BlueStacks layers
            val pRed = Path().apply { moveTo(w * 0.5f, h * 0.54f); lineTo(w * 0.88f, h * 0.72f); lineTo(w * 0.5f, h * 0.90f); lineTo(w * 0.12f, h * 0.72f); close() }
            val pYellow = Path().apply { moveTo(w * 0.5f, h * 0.38f); lineTo(w * 0.88f, h * 0.56f); lineTo(w * 0.5f, h * 0.74f); lineTo(w * 0.12f, h * 0.56f); close() }
            val pGreen = Path().apply { moveTo(w * 0.5f, h * 0.24f); lineTo(w * 0.88f, h * 0.42f); lineTo(w * 0.5f, h * 0.60f); lineTo(w * 0.12f, h * 0.42f); close() }
            val pBlue = Path().apply { moveTo(w * 0.5f, h * 0.10f); lineTo(w * 0.88f, h * 0.28f); lineTo(w * 0.5f, h * 0.46f); lineTo(w * 0.12f, h * 0.28f); close() }
            drawPath(pRed, Color(0xFFEF5350))
            drawPath(pYellow, Color(0xFFFFCA28))
            drawPath(pGreen, Color(0xFF66BB6A))
            drawPath(pBlue, Color(0xFF2196F3))
        }
        else -> Canvas(mod) { // Settings gear
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.34f
            drawCircle(Color(0xFF546E7A), rad, c, style = Stroke(width = this.size.width * 0.17f))
            drawCircle(Color(0xFF0078D4), rad * 0.55f, c)
        }
    }
}
