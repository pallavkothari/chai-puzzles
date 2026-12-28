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
import androidx.compose.material.icons.rounded.AutoFixHigh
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.queens.QueensCellState
import com.chaipuzzles.app.engine.queens.QueensEngine
import com.chaipuzzles.app.engine.queens.QueensGenerator
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.ui.components.BottomActionChip
import com.chaipuzzles.app.ui.components.GameTopBar
import com.chaipuzzles.app.ui.components.drawCrownShape
import com.chaipuzzles.app.ui.components.rememberChaiHaptics
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun QueensScreen(
    mode: PuzzleMode,
    hapticsEnabled: Boolean,
    initialAutoMarkX: Boolean,
    onAutoMarkXChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)

    var engine by remember(mode) { mutableStateOf<QueensEngine?>(null) }
    var tick by remember(mode) { mutableIntStateOf(0) }
    var elapsed by remember(mode) { mutableIntStateOf(0) }
    var reported by remember(mode) { mutableStateOf(false) }

    LaunchedEffect(mode) {
        engine = null
        val puzzle = withContext(Dispatchers.Default) { QueensGenerator.generateForMode(mode) }
        engine = QueensEngine(puzzle, autoMarkXInitial = initialAutoMarkX)
    }

    LaunchedEffect(engine, engine?.won) {
        val e = engine ?: return@LaunchedEffect
        while (!e.won) {
            delay(1000)
            elapsed += 1
        }
    }

    fun maybeReportWin(e: QueensEngine) {
        if (e.won && !reported) {
            reported = true
            haptics.confirm()
            onFinished(
                GameResult(
                    gameType = GameType.QUEENS,
                    mode = mode,
                    won = true,
                    elapsedSeconds = elapsed,
                    mistakes = e.mistakes,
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
            gameType = GameType.QUEENS,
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
                CircularProgressIndicator(color = Color(GameType.QUEENS.accentHex), modifier = Modifier.size(32.dp))
            }
        } else {
            @Suppress("UNUSED_EXPRESSION")
            tick
            val conflicts = e.conflicts()

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Place ${e.size} Crowns · ${e.crownsPlaced()}/${e.size} placed",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (conflicts.isNotEmpty()) palette.error else palette.mutedInk,
            )

            Spacer(Modifier.height(6.dp))

            // Max-width crisp region board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                QueensBoardCanvas(
                    engine = e,
                    conflicts = conflicts,
                    tick = tick,
                    onTapCell = { cell ->
                        val next = e.tapCell(cell)
                        if (cell in e.conflicts() && next == QueensCellState.CROWN) haptics.reject() else haptics.tick()
                        tick++
                        maybeReportWin(e)
                    },
                    onDragMarkCell = { cell ->
                        if (e.paintMarkX(cell)) {
                            haptics.tick()
                            tick++
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }

            Text(
                text = "Tap: Empty → × → Crown · Drag to paint ×",
                fontSize = 12.sp,
                color = palette.mutedInk,
            )

            Spacer(Modifier.height(10.dp))

            // Bottom control bar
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
                    label = "Auto-×",
                    icon = Icons.Rounded.AutoFixHigh,
                    active = e.autoMarkX,
                    accentColor = Color(GameType.QUEENS.accentHex),
                    onClick = {
                        val next = !e.autoMarkX
                        e.setAutoMarkX(next)
                        onAutoMarkXChanged(next)
                        haptics.tap()
                        tick++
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
private fun QueensBoardCanvas(
    engine: QueensEngine,
    conflicts: Set<Int>,
    tick: Int,
    onTapCell: (Int) -> Unit,
    onDragMarkCell: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val n = engine.size
    var lastDragCell by remember(engine) { mutableIntStateOf(-1) }

    Canvas(
        modifier = modifier
            .pointerInput(engine) {
                detectTapGestures { offset ->
                    val cellW = size.width.toFloat() / n
                    val cellH = size.height.toFloat() / n
                    val c = (offset.x / cellW).toInt().coerceIn(0, n - 1)
                    val r = (offset.y / cellH).toInt().coerceIn(0, n - 1)
                    onTapCell(r * n + c)
                }
            }
            .pointerInput(engine) {
                detectDragGestures(
                    onDragStart = { start ->
                        lastDragCell = -1
                        val c = (start.x / (size.width.toFloat() / n)).toInt().coerceIn(0, n - 1)
                        val r = (start.y / (size.height.toFloat() / n)).toInt().coerceIn(0, n - 1)
                        val cell = r * n + c
                        lastDragCell = cell
                        onDragMarkCell(cell)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pos = change.position
                        if (pos.x !in 0f..size.width.toFloat() || pos.y !in 0f..size.height.toFloat()) return@detectDragGestures
                        val c = (pos.x / (size.width.toFloat() / n)).toInt().coerceIn(0, n - 1)
                        val r = (pos.y / (size.height.toFloat() / n)).toInt().coerceIn(0, n - 1)
                        val cell = r * n + c
                        if (cell != lastDragCell) {
                            lastDragCell = cell
                            onDragMarkCell(cell)
                        }
                    },
                    onDragEnd = { lastDragCell = -1 },
                    onDragCancel = { lastDragCell = -1 },
                )
            },
    ) {
        @Suppress("UNUSED_EXPRESSION")
        tick
        val cellSize = size.width / n
        val borderColor = palette.queensRegionBorder

        // 1. Fill cells by region color + soft red shimmer on conflicts
        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val reg = engine.puzzle.regions[cell]
                val baseColor = palette.queensRegions[reg % palette.queensRegions.size]
                val topLeft = Offset(c * cellSize, r * cellSize)
                drawRect(color = baseColor, topLeft = topLeft, size = Size(cellSize + 0.5f, cellSize + 0.5f))
                if (cell in conflicts) {
                    drawRect(
                        color = palette.error.copy(alpha = 0.28f),
                        topLeft = topLeft,
                        size = Size(cellSize, cellSize),
                    )
                }
            }
        }

        // 2. Subtle inner cell lines within same region
        val thinStroke = 1.dp.toPx()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val reg = engine.puzzle.regionAt(r, c)
                if (c + 1 < n && engine.puzzle.regionAt(r, c + 1) == reg) {
                    val x = (c + 1) * cellSize
                    drawLine(borderColor.copy(alpha = 0.24f), Offset(x, r * cellSize), Offset(x, (r + 1) * cellSize), thinStroke)
                }
                if (r + 1 < n && engine.puzzle.regionAt(r + 1, c) == reg) {
                    val y = (r + 1) * cellSize
                    drawLine(borderColor.copy(alpha = 0.24f), Offset(c * cellSize, y), Offset((c + 1) * cellSize, y), thinStroke)
                }
            }
        }

        // 3. Bold region boundary walls for instant visual clarity
        val boldStroke = 2.6.dp.toPx()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val reg = engine.puzzle.regionAt(r, c)
                if (c + 1 < n && engine.puzzle.regionAt(r, c + 1) != reg) {
                    val x = (c + 1) * cellSize
                    drawLine(borderColor, Offset(x, r * cellSize), Offset(x, (r + 1) * cellSize), boldStroke, cap = StrokeCap.Square)
                }
                if (r + 1 < n && engine.puzzle.regionAt(r + 1, c) != reg) {
                    val y = (r + 1) * cellSize
                    drawLine(borderColor, Offset(c * cellSize, y), Offset((c + 1) * cellSize, y), boldStroke, cap = StrokeCap.Square)
                }
            }
        }

        // Outer crisp frame
        drawRect(
            color = borderColor,
            topLeft = Offset.Zero,
            size = size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.5.dp.toPx()),
        )

        // 4. Draw Crowns & × marks
        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val center = Offset((c + 0.5f) * cellSize, (r + 0.5f) * cellSize)
                when (engine.stateAt(cell)) {
                    QueensCellState.CROWN -> {
                        val crownColor = when {
                            cell in conflicts -> palette.error
                            palette.isDark -> Color(0xFFF5F1E9)
                            else -> Color(0xFF1A1917)
                        }
                        drawCrownShape(center = center, radius = cellSize * 0.28f, color = crownColor)
                    }
                    QueensCellState.MARKED_X -> {
                        val isAuto = engine.isAutoXAt(cell)
                        val xColor = (if (palette.isDark) Color(0xFFF5F1E9) else Color(0xFF1A1917))
                            .copy(alpha = if (isAuto) 0.28f else 0.65f)
                        val d = cellSize * 0.14f
                        val sw = (if (isAuto) 1.5.dp else 2.dp).toPx()
                        drawLine(xColor, Offset(center.x - d, center.y - d), Offset(center.x + d, center.y + d), sw, cap = StrokeCap.Round)
                        drawLine(xColor, Offset(center.x + d, center.y - d), Offset(center.x - d, center.y + d), sw, cap = StrokeCap.Round)
                    }
                    QueensCellState.EMPTY -> Unit
                }
            }
        }
    }
}
