package com.chaipuzzles.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.sunmoon.EdgeConstraint
import com.chaipuzzles.app.engine.sunmoon.SunMoonEngine
import com.chaipuzzles.app.engine.sunmoon.SunMoonGenerator
import com.chaipuzzles.app.engine.sunmoon.SunMoonVal
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.ui.components.BottomActionChip
import com.chaipuzzles.app.ui.components.GameTopBar
import com.chaipuzzles.app.ui.components.drawMoonShape
import com.chaipuzzles.app.ui.components.drawSunShape
import com.chaipuzzles.app.ui.components.rememberChaiHaptics
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun SunMoonScreen(
    mode: PuzzleMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)

    var engine by remember(mode) { mutableStateOf<SunMoonEngine?>(null) }
    var tick by remember(mode) { mutableIntStateOf(0) }
    var elapsed by remember(mode) { mutableIntStateOf(0) }
    var reported by remember(mode) { mutableStateOf(false) }
    // Debounce error highlight by 450ms so cycling EMPTY -> SUN -> MOON never flashes red prematurely!
    var shownViolations by remember(mode) { mutableStateOf<Set<Int>>(emptySet()) }

    LaunchedEffect(mode) {
        engine = null
        val puzzle = withContext(Dispatchers.Default) { SunMoonGenerator.generateForMode(mode) }
        engine = SunMoonEngine(puzzle)
    }

    LaunchedEffect(engine, engine?.won) {
        val e = engine ?: return@LaunchedEffect
        while (!e.won) {
            delay(1000)
            elapsed += 1
        }
    }

    LaunchedEffect(tick, engine) {
        val e = engine ?: return@LaunchedEffect
        val live = e.ruleViolations()
        if (live.isEmpty()) {
            shownViolations = emptySet()
        } else {
            delay(450)
            shownViolations = e.ruleViolations()
        }
    }

    fun maybeReportWin(e: SunMoonEngine) {
        if (e.won && !reported) {
            reported = true
            haptics.confirm()
            onFinished(
                GameResult(
                    gameType = GameType.SUN_MOON,
                    mode = mode,
                    won = true,
                    elapsedSeconds = elapsed,
                    hintsUsed = e.hintsUsed,
                    shareVisualBlock = e.buildShareBlock(),
                    rankTitle = e.rankTitle(),
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameTopBar(
            gameType = GameType.SUN_MOON,
            modeLabel = mode.shortLabel,
            elapsedSeconds = elapsed,
            onBack = onBack,
            onOpenModePicker = onOpenModePicker,
            hintEnabled = engine?.won == false,
            onHint = {
                val e = engine ?: return@GameTopBar
                if (e.useHint() != null) {
                    haptics.tap()
                    tick++
                    maybeReportWin(e)
                }
            },
            onOpenRules = onOpenRules,
        )

        val e = engine
        if (e == null) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(GameType.SUN_MOON.accentHex), modifier = Modifier.size(32.dp))
            }
        } else {
            @Suppress("UNUSED_EXPRESSION")
            tick
            val total = e.size * e.size
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Equal Suns & Moons · ${e.filledCount()}/$total filled",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (shownViolations.isNotEmpty()) palette.error else palette.mutedInk,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                SunMoonBoardCanvas(
                    engine = e,
                    violations = shownViolations,
                    tick = tick,
                    onTapCell = { cell ->
                        if (!e.isGiven(cell) && !e.won) {
                            e.tapCell(cell)
                            haptics.tick()
                            tick++
                            maybeReportWin(e)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp)),
                )
            }

            Text(
                text = "Tap: Empty → Sun → Moon · '=' same, '×' opposite",
                fontSize = 12.sp,
                color = palette.mutedInk,
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                BottomActionChip(
                    label = "Undo",
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    enabled = e.canUndo() && !e.won,
                    onClick = {
                        if (e.undo()) {
                            haptics.tick()
                            tick++
                        }
                    },
                )
                BottomActionChip(
                    label = "Reset",
                    icon = Icons.Rounded.Refresh,
                    enabled = !e.won,
                    onClick = {
                        e.reset()
                        haptics.tap()
                        tick++
                    },
                )
            }
        }
    }
}

@Composable
private fun SunMoonBoardCanvas(
    engine: SunMoonEngine,
    violations: Set<Int>,
    tick: Int,
    onTapCell: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val n = engine.size
    val sunColor = if (palette.isDark) Color(0xFFF3B34C) else Color(0xFFE08E1E)
    val moonColor = if (palette.isDark) Color(0xFF93AAEC) else Color(0xFF3E559B)

    Canvas(
        modifier = modifier.pointerInput(engine) {
            detectTapGestures { offset ->
                val cellSize = size.width.toFloat() / n
                val c = (offset.x / cellSize).toInt().coerceIn(0, n - 1)
                val r = (offset.y / cellSize).toInt().coerceIn(0, n - 1)
                onTapCell(r * n + c)
            }
        },
    ) {
        @Suppress("UNUSED_EXPRESSION")
        tick
        val cellSize = size.width / n

        // 1. Cell backgrounds (locked givens have subtle warm tint)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val bg = when {
                    cell in violations -> palette.errorSoft
                    engine.isGiven(cell) -> palette.surfaceVariant
                    else -> palette.surface
                }
                drawRect(
                    color = bg,
                    topLeft = Offset(c * cellSize, r * cellSize),
                    size = Size(cellSize + 0.5f, cellSize + 0.5f),
                )
            }
        }

        // 2. Crisp grid lines
        val lineStroke = 1.2.dp.toPx()
        for (i in 1 until n) {
            val pos = i * cellSize
            drawLine(palette.hairline, Offset(pos, 0f), Offset(pos, size.height), lineStroke)
            drawLine(palette.hairline, Offset(0f, pos), Offset(size.width, pos), lineStroke)
        }
        drawRect(palette.ink.copy(alpha = 0.25f), Offset.Zero, size, style = Stroke(2.dp.toPx()))

        // 3. Draw Suns & Moons
        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val center = Offset((c + 0.5f) * cellSize, (r + 0.5f) * cellSize)
                val cellBg = when {
                    cell in violations -> palette.errorSoft
                    engine.isGiven(cell) -> palette.surfaceVariant
                    else -> palette.surface
                }
                when (engine.valueAt(cell)) {
                    SunMoonVal.SUN -> drawSunShape(center, cellSize * 0.26f, sunColor)
                    SunMoonVal.MOON -> drawMoonShape(center, cellSize * 0.26f, moonColor, cellBg)
                    SunMoonVal.EMPTY -> Unit
                }
            }
        }

        // 4. Draw '=' and '×' edge constraint badges cleanly on shared cell borders
        val badgeRadius = cellSize * 0.17f
        val symSize = badgeRadius * 0.52f
        val badgeStroke = 1.8.dp.toPx()

        for (r in 0 until n) {
            for (c in 0 until n - 1) {
                val con = engine.puzzle.hConstraintAt(r, c)
                if (con == EdgeConstraint.NONE) continue
                val center = Offset((c + 1) * cellSize, (r + 0.5f) * cellSize)
                drawConstraintBadge(center, badgeRadius, symSize, badgeStroke, con, palette.background, palette.hairline, palette.ink)
            }
        }
        for (r in 0 until n - 1) {
            for (c in 0 until n) {
                val con = engine.puzzle.vConstraintAt(r, c)
                if (con == EdgeConstraint.NONE) continue
                val center = Offset((c + 0.5f) * cellSize, (r + 1) * cellSize)
                drawConstraintBadge(center, badgeRadius, symSize, badgeStroke, con, palette.background, palette.hairline, palette.ink)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConstraintBadge(
    center: Offset,
    radius: Float,
    sym: Float,
    strokeWidth: Float,
    constraint: EdgeConstraint,
    bg: Color,
    border: Color,
    ink: Color,
) {
    drawCircle(color = bg, radius = radius, center = center)
    drawCircle(color = border, radius = radius, center = center, style = Stroke(1.dp.toPx()))
    if (constraint == EdgeConstraint.SAME) {
        drawLine(ink, Offset(center.x - sym, center.y - sym * 0.45f), Offset(center.x + sym, center.y - sym * 0.45f), strokeWidth, StrokeCap.Round)
        drawLine(ink, Offset(center.x - sym, center.y + sym * 0.45f), Offset(center.x + sym, center.y + sym * 0.45f), strokeWidth, StrokeCap.Round)
    } else {
        drawLine(ink, Offset(center.x - sym * 0.85f, center.y - sym * 0.85f), Offset(center.x + sym * 0.85f, center.y + sym * 0.85f), strokeWidth, StrokeCap.Round)
        drawLine(ink, Offset(center.x + sym * 0.85f, center.y - sym * 0.85f), Offset(center.x - sym * 0.85f, center.y + sym * 0.85f), strokeWidth, StrokeCap.Round)
    }
}
