package com.chaipuzzles.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.pathway.PathwayEngine
import com.chaipuzzles.app.engine.pathway.PathwayGenerator
import com.chaipuzzles.app.engine.pathway.PathwayStepResult
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.ui.components.BottomActionChip
import com.chaipuzzles.app.ui.components.GameTopBar
import com.chaipuzzles.app.ui.components.rememberChaiHaptics
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun PathwayScreen(
    mode: PuzzleMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)

    var engine by remember(mode) { mutableStateOf<PathwayEngine?>(null) }
    var tick by remember(mode) { mutableIntStateOf(0) }
    var elapsed by remember(mode) { mutableIntStateOf(0) }
    var reported by remember(mode) { mutableStateOf(false) }

    LaunchedEffect(mode) {
        engine = null
        val puzzle = withContext(Dispatchers.Default) { PathwayGenerator.generateForMode(mode) }
        engine = PathwayEngine(puzzle)
    }

    LaunchedEffect(engine, engine?.won) {
        val e = engine ?: return@LaunchedEffect
        while (!e.won) {
            delay(1000)
            elapsed += 1
        }
    }

    fun maybeReportWin(e: PathwayEngine) {
        if (e.won && !reported) {
            reported = true
            haptics.confirm()
            onFinished(
                GameResult(
                    gameType = GameType.PATHWAY,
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
            gameType = GameType.PATHWAY,
            modeLabel = mode.shortLabel,
            elapsedSeconds = elapsed,
            onBack = onBack,
            onOpenModePicker = onOpenModePicker,
            hintEnabled = engine?.won == false,
            onHint = {
                val e = engine ?: return@GameTopBar
                if (e.useHint() > 0) {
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
                CircularProgressIndicator(color = Color(GameType.PATHWAY.accentHex), modifier = Modifier.size(32.dp))
            }
        } else {
            @Suppress("UNUSED_EXPRESSION")
            tick
            val total = e.size * e.size
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Next: ${e.nextExpectedWaypoint()} · ${e.path.size}/$total tiles",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.mutedInk,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                PathwayBoardCanvas(
                    engine = e,
                    tick = tick,
                    onInteractCell = { cell, isTap ->
                        if (e.won) return@PathwayBoardCanvas
                        val res = if (isTap && cell in e.path && cell != e.path.last()) {
                            if (e.rewindTo(cell)) PathwayStepResult.BACKTRACKED else PathwayStepResult.IGNORED
                        } else {
                            e.tryExtendTo(cell)
                        }
                        when (res) {
                            PathwayStepResult.EXTENDED -> { haptics.tick(); tick++ }
                            PathwayStepResult.BACKTRACKED -> { haptics.tick(); tick++ }
                            PathwayStepResult.WON -> { tick++; maybeReportWin(e) }
                            PathwayStepResult.BLOCKED_WALL, PathwayStepResult.WRONG_ORDER -> if (isTap) haptics.reject()
                            PathwayStepResult.IGNORED -> Unit
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp)),
                )
            }

            Text(
                text = "Drag from the head or tap squares · 1 → ${e.puzzle.waypointCount}",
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
                    enabled = e.path.size > 1 && !e.won,
                    onClick = {
                        if (e.undo()) {
                            haptics.tick()
                            tick++
                        }
                    },
                )
                BottomActionChip(
                    label = "Clear",
                    icon = Icons.Rounded.Refresh,
                    enabled = e.path.size > 1 && !e.won,
                    onClick = {
                        e.clear()
                        haptics.tap()
                        tick++
                    },
                )
            }
        }
    }
}

@Composable
private fun PathwayBoardCanvas(
    engine: PathwayEngine,
    tick: Int,
    onInteractCell: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val n = engine.size
    var lastCell by remember(engine) { mutableIntStateOf(-1) }

    val textPaint = remember(palette.isDark) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .pointerInput(engine) {
                detectTapGestures { offset ->
                    val cellSize = size.width.toFloat() / n
                    val c = (offset.x / cellSize).toInt().coerceIn(0, n - 1)
                    val r = (offset.y / cellSize).toInt().coerceIn(0, n - 1)
                    onInteractCell(r * n + c, true)
                }
            }
            .pointerInput(engine) {
                detectDragGestures(
                    onDragStart = { start ->
                        val cellSize = size.width.toFloat() / n
                        val c = (start.x / cellSize).toInt().coerceIn(0, n - 1)
                        val r = (start.y / cellSize).toInt().coerceIn(0, n - 1)
                        val cell = r * n + c
                        lastCell = cell
                        onInteractCell(cell, false)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pos = change.position
                        if (pos.x !in 0f..size.width.toFloat() || pos.y !in 0f..size.height.toFloat()) return@detectDragGestures
                        val cellSize = size.width.toFloat() / n
                        val c = (pos.x / cellSize).toInt().coerceIn(0, n - 1)
                        val r = (pos.y / cellSize).toInt().coerceIn(0, n - 1)
                        val cell = r * n + c
                        if (cell != lastCell) {
                            lastCell = cell
                            onInteractCell(cell, false)
                        }
                    },
                    onDragEnd = { lastCell = -1 },
                    onDragCancel = { lastCell = -1 },
                )
            },
    ) {
        @Suppress("UNUSED_EXPRESSION")
        tick
        val cellSize = size.width / n
        val pad = cellSize * 0.06f

        // 1. Background card + subtle rounded grid cells
        drawRect(palette.surfaceVariant)
        for (r in 0 until n) {
            for (c in 0 until n) {
                drawRoundRect(
                    color = palette.surface,
                    topLeft = Offset(c * cellSize + pad, r * cellSize + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = CornerRadius(cellSize * 0.16f, cellSize * 0.16f),
                )
            }
        }

        // 2. Smooth thick rounded continuous path ribbon
        val pathList = engine.path
        if (pathList.size >= 2) {
            val ribbon = Path()
            pathList.forEachIndexed { idx, cell ->
                val cx = (cell % n + 0.5f) * cellSize
                val cy = (cell / n + 0.5f) * cellSize
                if (idx == 0) ribbon.moveTo(cx, cy) else ribbon.lineTo(cx, cy)
            }
            val startColor = Color(0xFFC85A32)
            val endColor = Color(0xFFE9943A)
            drawPath(
                path = ribbon,
                brush = Brush.linearGradient(
                    colors = listOf(startColor, endColor),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
                style = Stroke(
                    width = cellSize * 0.62f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        } else if (pathList.size == 1) {
            val cell = pathList[0]
            drawCircle(
                color = Color(0xFFC85A32),
                radius = cellSize * 0.31f,
                center = Offset((cell % n + 0.5f) * cellSize, (cell / n + 0.5f) * cellSize),
            )
        }

        // 3. Bold non-crossing wall bars between cells
        val wallColor = if (palette.isDark) Color(0xFFF5F1E9) else Color(0xFF1A1917)
        val wallStroke = (5.dp).toPx()
        for ((a, b) in engine.puzzle.walls) {
            val ra = a / n; val ca = a % n
            val rb = b / n; val cb = b % n
            if (ra == rb) {
                val x = (maxOf(ca, cb)) * cellSize
                drawLine(
                    color = wallColor,
                    start = Offset(x, ra * cellSize + cellSize * 0.1f),
                    end = Offset(x, (ra + 1) * cellSize - cellSize * 0.1f),
                    strokeWidth = wallStroke,
                    cap = StrokeCap.Round,
                )
            } else {
                val y = (maxOf(ra, rb)) * cellSize
                drawLine(
                    color = wallColor,
                    start = Offset(ca * cellSize + cellSize * 0.1f, y),
                    end = Offset((ca + 1) * cellSize - cellSize * 0.1f, y),
                    strokeWidth = wallStroke,
                    cap = StrokeCap.Round,
                )
            }
        }

        // 4. Numbered waypoint circles (with subtle halo on head/next)
        val nextWp = engine.nextExpectedWaypoint()
        val headCell = pathList.last()
        textPaint.textSize = cellSize * 0.34f
        val fm = textPaint.fontMetrics
        val textOffsetY = -(fm.ascent + fm.descent) / 2f

        for ((cell, num) in engine.puzzle.waypoints) {
            val cx = (cell % n + 0.5f) * cellSize
            val cy = (cell / n + 0.5f) * cellSize
            val visited = cell in pathList
            val isNext = num == nextWp && !engine.won
            val isHead = cell == headCell

            if (isNext || isHead) {
                drawCircle(
                    color = Color.White.copy(alpha = if (isHead) 0.55f else 0.0f),
                    radius = cellSize * 0.36f,
                    center = Offset(cx, cy),
                )
            }

            val circleFill = when {
                visited -> Color(0xFF1A1917)
                isNext -> Color(0xFFC85A32)
                else -> if (palette.isDark) Color(0xFF3A352E) else Color(0xFF2E2A25)
            }
            drawCircle(
                color = circleFill,
                radius = cellSize * 0.28f,
                center = Offset(cx, cy),
            )
            if (isNext && !visited) {
                drawCircle(
                    color = Color(0xFFC85A32).copy(alpha = 0.32f),
                    radius = cellSize * 0.35f,
                    center = Offset(cx, cy),
                    style = Stroke(2.dp.toPx()),
                )
            }

            textPaint.color = Color.White.toArgb()
            drawContext.canvas.nativeCanvas.drawText(
                num.toString(),
                cx,
                cy + textOffsetY,
                textPaint,
            )
        }
    }
}
