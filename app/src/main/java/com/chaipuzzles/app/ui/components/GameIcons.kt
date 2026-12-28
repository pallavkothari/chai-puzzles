package com.chaipuzzles.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.chaipuzzles.app.model.GameType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TeacupMark(
    color: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Steam wisps
        val steam1 = Path().apply {
            moveTo(w * 0.34f, h * 0.28f)
            quadraticTo(w * 0.28f, h * 0.16f, w * 0.38f, h * 0.08f)
        }
        val steam2 = Path().apply {
            moveTo(w * 0.56f, h * 0.28f)
            quadraticTo(w * 0.50f, h * 0.16f, w * 0.60f, h * 0.08f)
        }
        drawPath(steam1, accent, style = Stroke(w * 0.07f, cap = StrokeCap.Round))
        drawPath(steam2, accent, style = Stroke(w * 0.07f, cap = StrokeCap.Round))
        // Cup body
        val cup = Path().apply {
            moveTo(w * 0.16f, h * 0.36f)
            lineTo(w * 0.74f, h * 0.36f)
            lineTo(w * 0.74f, h * 0.56f)
            quadraticTo(w * 0.74f, h * 0.79f, w * 0.45f, h * 0.79f)
            quadraticTo(w * 0.16f, h * 0.79f, w * 0.16f, h * 0.56f)
            close()
        }
        drawPath(cup, color)
        // Handle
        drawArc(
            color = color,
            startAngle = -80f,
            sweepAngle = 170f,
            useCenter = false,
            topLeft = Offset(w * 0.62f, h * 0.41f),
            size = Size(w * 0.26f, h * 0.26f),
            style = Stroke(w * 0.08f, cap = StrokeCap.Round),
        )
        // Saucer
        drawRoundRect(
            color = accent,
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.72f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
    }
}

@Composable
fun GameIcon(
    gameType: GameType,
    modifier: Modifier = Modifier,
) {
    when (gameType) {
        GameType.WORDCRAFT -> WordCraftIcon(modifier)
        GameType.CONNECTIONS -> ConnectionsIcon(modifier)
        GameType.QUEENS -> QueensIcon(modifier)
        GameType.SUN_MOON -> SunMoonIcon(modifier)
        GameType.PATHWAY -> PathwayIcon(modifier)
        GameType.SUDOKU -> SudokuIcon(modifier)
    }
}

@Composable
private fun WordCraftIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.07f
        val tile = (size.width - gap * 2f) / 3f
        val colors = listOf(
            Color(0xFF538D4E), Color(0xFFC9B458), Color(0xFF8C8E90),
            Color(0xFF538D4E), Color(0xFF538D4E), Color(0xFFC9B458),
            Color(0xFFD9D3C7), Color(0xFF538D4E), Color(0xFF538D4E),
        )
        for (r in 0..2) {
            for (c in 0..2) {
                drawRoundRect(
                    color = colors[r * 3 + c],
                    topLeft = Offset(c * (tile + gap), r * (tile + gap)),
                    size = Size(tile, tile),
                    cornerRadius = CornerRadius(tile * 0.22f, tile * 0.22f),
                )
            }
        }
    }
}

@Composable
private fun ConnectionsIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.height * 0.08f
        val barH = (size.height - gap * 3f) / 4f
        val colors = listOf(
            Color(0xFFF3C63F),
            Color(0xFF8BB746),
            Color(0xFF6B94D6),
            Color(0xFFA265B8),
        )
        for (i in 0..3) {
            drawRoundRect(
                color = colors[i],
                topLeft = Offset(0f, i * (barH + gap)),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(barH * 0.4f, barH * 0.4f),
            )
        }
    }
}

@Composable
private fun QueensIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val half = size.width / 2f
        val cr = CornerRadius(size.width * 0.18f, size.width * 0.18f)
        drawRoundRect(Color(0xFFE0D2F2), Offset.Zero, size, cr)
        drawRect(Color(0xFFBBD7F2), Offset(half, 0f), Size(half, half))
        drawRect(Color(0xFFCAE3BF), Offset(0f, half), Size(half, half))
        drawRect(Color(0xFFF7D1A9), Offset(half, half), Size(half, half))
        drawRoundRect(Color(0xFF2B2824), Offset.Zero, size, cr, style = Stroke(size.width * 0.045f))
        drawCrownShape(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.width * 0.28f,
            color = Color(0xFF2B2824),
        )
    }
}

@Composable
private fun SunMoonIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        // Golden sunburst on top-left
        drawSunShape(
            center = Offset(size.width * 0.36f, size.height * 0.36f),
            radius = size.width * 0.27f,
            color = Color(0xFFE59A28),
        )
        // Indigo crescent moon on bottom-right
        drawMoonShape(
            center = Offset(size.width * 0.67f, size.height * 0.67f),
            radius = size.width * 0.26f,
            color = Color(0xFF3E559B),
            cutColor = Color(0xFFFBF2E6),
        )
    }
}

@Composable
private fun PathwayIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val p = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.78f)
            lineTo(size.width * 0.18f, size.height * 0.28f)
            lineTo(size.width * 0.54f, size.height * 0.28f)
            lineTo(size.width * 0.54f, size.height * 0.74f)
            lineTo(size.width * 0.84f, size.height * 0.74f)
            lineTo(size.width * 0.84f, size.height * 0.22f)
        }
        drawPath(
            path = p,
            color = Color(0xFFC85A32),
            style = Stroke(width = size.width * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(Color(0xFFFFFFFF), radius = size.width * 0.08f, center = Offset(size.width * 0.18f, size.height * 0.78f))
        drawCircle(Color(0xFF2B2824), radius = size.width * 0.08f, center = Offset(size.width * 0.84f, size.height * 0.22f))
    }
}

@Composable
private fun SudokuIcon(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cr = CornerRadius(w * 0.16f, w * 0.16f)
        drawRoundRect(Color(0xFFFFFFFF), Offset.Zero, size, cr)
        drawRoundRect(Color(0xFF3A6EA5), Offset(0f, 0f), Size(w / 2f, h / 2f), CornerRadius(w * 0.10f, w * 0.10f))
        drawRect(Color(0xFFD5E3F2), Offset(w / 2f, h / 2f), Size(w / 2f, h / 2f))
        // Grid lines
        drawLine(Color(0xFF3A6EA5), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = w * 0.06f)
        drawLine(Color(0xFF3A6EA5), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = w * 0.06f)
        drawRoundRect(Color(0xFF3A6EA5), Offset.Zero, size, cr, style = Stroke(w * 0.06f))
        // Crisp dots representing digits
        drawCircle(Color.White, w * 0.085f, Offset(w * 0.25f, h * 0.25f))
        drawCircle(Color(0xFF3A6EA5), w * 0.085f, Offset(w * 0.75f, h * 0.25f))
        drawCircle(Color(0xFF3A6EA5), w * 0.085f, Offset(w * 0.25f, h * 0.75f))
        drawCircle(Color(0xFF1E3E62), w * 0.085f, Offset(w * 0.75f, h * 0.75f))
    }
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCrownShape(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val left = center.x - radius
    val right = center.x + radius
    val top = center.y - radius * 0.75f
    val bottom = center.y + radius * 0.75f
    val path = Path().apply {
        moveTo(left + radius * 0.12f, bottom)
        lineTo(left, top + radius * 0.35f)
        lineTo(center.x - radius * 0.42f, center.y + radius * 0.08f)
        lineTo(center.x, top)
        lineTo(center.x + radius * 0.42f, center.y + radius * 0.08f)
        lineTo(right, top + radius * 0.35f)
        lineTo(right - radius * 0.12f, bottom)
        close()
    }
    drawPath(path, color)
    drawCircle(color, radius = radius * 0.13f, center = Offset(left, top + radius * 0.22f))
    drawCircle(color, radius = radius * 0.14f, center = Offset(center.x, top - radius * 0.08f))
    drawCircle(color, radius = radius * 0.13f, center = Offset(right, top + radius * 0.22f))
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSunShape(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val rayInner = radius * 0.76f
    val rayOuter = radius * 1.06f
    for (i in 0 until 8) {
        val angle = i * 45.0 * Math.PI / 180.0
        val start = Offset(
            center.x + (rayInner * cos(angle)).toFloat(),
            center.y + (rayInner * sin(angle)).toFloat(),
        )
        val end = Offset(
            center.x + (rayOuter * cos(angle)).toFloat(),
            center.y + (rayOuter * sin(angle)).toFloat(),
        )
        drawLine(color, start, end, strokeWidth = radius * 0.19f, cap = StrokeCap.Round)
    }
    drawCircle(color, radius = radius * 0.56f, center = center)
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMoonShape(
    center: Offset,
    radius: Float,
    color: Color,
    cutColor: Color,
) {
    rotate(degrees = -24f, pivot = center) {
        drawCircle(color = color, radius = radius * 0.88f, center = center)
        drawCircle(
            color = cutColor,
            radius = radius * 0.74f,
            center = Offset(center.x + radius * 0.42f, center.y - radius * 0.12f),
        )
    }
}
