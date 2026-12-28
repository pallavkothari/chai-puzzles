package com.chaipuzzles.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.sudoku.SudokuEngine
import com.chaipuzzles.app.engine.sudoku.SudokuGenerator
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
fun SudokuScreen(
    mode: PuzzleMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)
    val accent = Color(GameType.SUDOKU.accentHex)

    var engine by remember(mode) { mutableStateOf<SudokuEngine?>(null) }
    var tick by remember(mode) { mutableIntStateOf(0) }
    var elapsed by remember(mode) { mutableIntStateOf(0) }
    var reported by remember(mode) { mutableStateOf(false) }

    LaunchedEffect(mode) {
        engine = null
        val puzzle = withContext(Dispatchers.Default) { SudokuGenerator.generateForMode(mode) }
        engine = SudokuEngine(puzzle)
    }

    LaunchedEffect(engine, engine?.won) {
        val e = engine ?: return@LaunchedEffect
        while (!e.won) {
            delay(1000)
            elapsed += 1
        }
    }

    fun maybeReportWin(e: SudokuEngine) {
        if (e.won && !reported) {
            reported = true
            haptics.confirm()
            onFinished(
                GameResult(
                    gameType = GameType.SUDOKU,
                    mode = mode,
                    won = true,
                    elapsedSeconds = elapsed,
                    mistakes = e.mistakes,
                    hintsUsed = e.hintsUsed,
                    shareVisualBlock = e.buildShareBlock(),
                    rankTitle = e.rankTitle(),
                    subtitleNote = e.puzzle.difficultyLabel,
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
            gameType = GameType.SUDOKU,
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
                CircularProgressIndicator(color = accent, modifier = Modifier.size(32.dp))
            }
        } else {
            @Suppress("UNUSED_EXPRESSION")
            tick
            val conflicts = e.conflicts()

            Spacer(Modifier.height(10.dp))

            Text(
                text = e.puzzle.difficultyLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (conflicts.isNotEmpty()) palette.error else palette.mutedInk,
            )

            // Max-width crisp square Sudoku board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                SudokuBoardCanvas(
                    engine = e,
                    conflicts = conflicts,
                    accent = accent,
                    tick = tick,
                    onSelectCell = { cell ->
                        e.selectCell(cell)
                        haptics.tick()
                        tick++
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }

            // Action chips: Undo / Erase / Notes
            Row(
                modifier = Modifier.padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    label = "Erase",
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    enabled = !e.won && !e.isGiven(e.selectedCell),
                    onClick = {
                        if (e.eraseSelected()) {
                            haptics.tick()
                            tick++
                        }
                    },
                )
                BottomActionChip(
                    label = if (e.notesMode) "Notes ON" else "Notes",
                    icon = Icons.Rounded.Edit,
                    active = e.notesMode,
                    accentColor = accent,
                    onClick = {
                        e.notesMode = !e.notesMode
                        haptics.tap()
                        tick++
                    },
                )
            }

            // Single-row clean tactile digit pad (1..6 or 1..9) with remaining counts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (e.size == 9) 5.dp else 8.dp),
            ) {
                for (digit in 1..e.size) {
                    val left = e.remainingCount(digit)
                    val faded = left == 0 && !e.notesMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .alpha(if (faded) 0.35f else 1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.hairline, RoundedCornerShape(10.dp))
                            .clickable {
                                if (e.enterDigit(digit)) {
                                    val cellVal = e.valueAt(e.selectedCell)
                                    if (!e.notesMode && cellVal == digit && digit != e.puzzle.solution[e.selectedCell]) {
                                        haptics.reject()
                                    } else {
                                        haptics.tick()
                                    }
                                    tick++
                                    maybeReportWin(e)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = digit.toString(),
                                fontSize = if (e.size == 9) 21.sp else 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (e.notesMode) palette.mutedInk else accent,
                            )
                            Text(
                                text = left.toString(),
                                fontSize = 9.sp,
                                color = palette.mutedInk,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuBoardCanvas(
    engine: SudokuEngine,
    conflicts: Set<Int>,
    accent: Color,
    tick: Int,
    onSelectCell: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val n = engine.size
    val boxR = engine.puzzle.boxRows
    val boxC = engine.puzzle.boxCols

    val digitPaint = remember(palette.isDark) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }
    val notePaint = remember(palette.isDark) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Canvas(
        modifier = modifier.pointerInput(engine) {
            detectTapGestures { offset ->
                val cellSize = size.width.toFloat() / n
                val c = (offset.x / cellSize).toInt().coerceIn(0, n - 1)
                val r = (offset.y / cellSize).toInt().coerceIn(0, n - 1)
                onSelectCell(r * n + c)
            }
        },
    ) {
        @Suppress("UNUSED_EXPRESSION")
        tick
        val cellSize = size.width / n
        val sel = engine.selectedCell
        val selR = sel / n
        val selC = sel % n
        val selBox = engine.puzzle.boxIndex(selR, selC)
        val selVal = engine.valueAt(sel)

        // 1. Cell shading: selected cell, matching digits, peer row/col/box, conflicts
        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val isSelected = cell == sel
                val isPeer = r == selR || c == selC || engine.puzzle.boxIndex(r, c) == selBox
                val matchesDigit = selVal != 0 && engine.valueAt(cell) == selVal && !isSelected

                val bg = when {
                    cell in conflicts -> palette.errorSoft
                    isSelected -> accent.copy(alpha = if (palette.isDark) 0.36f else 0.24f)
                    matchesDigit -> accent.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                    isPeer -> palette.surfaceVariant.copy(alpha = 0.85f)
                    else -> palette.surface
                }
                drawRect(bg, Offset(c * cellSize, r * cellSize), Size(cellSize + 0.5f, cellSize + 0.5f))
            }
        }

        // 2. Thin cell lines & bold box dividers
        val thinStroke = 0.9.dp.toPx()
        val boldStroke = 2.4.dp.toPx()
        val thinColor = palette.hairline
        val boldColor = if (palette.isDark) Color(0xFFB5AFA5) else Color(0xFF282522)

        for (i in 1 until n) {
            val pos = i * cellSize
            drawLine(
                color = if (i % boxC == 0) boldColor else thinColor,
                start = Offset(pos, 0f),
                end = Offset(pos, size.height),
                strokeWidth = if (i % boxC == 0) boldStroke else thinStroke,
            )
            drawLine(
                color = if (i % boxR == 0) boldColor else thinColor,
                start = Offset(0f, pos),
                end = Offset(size.width, pos),
                strokeWidth = if (i % boxR == 0) boldStroke else thinStroke,
            )
        }
        drawRect(boldColor, Offset.Zero, size, style = Stroke(3.dp.toPx()))

        // 3. Draw digits and tiny pencil notes
        digitPaint.textSize = cellSize * 0.56f
        val dFm = digitPaint.fontMetrics
        val dOffsetY = -(dFm.ascent + dFm.descent) / 2f

        val noteCols = boxC
        val noteRows = boxR
        notePaint.textSize = cellSize * (if (n == 9) 0.22f else 0.24f)
        val nFm = notePaint.fontMetrics
        val nOffsetY = -(nFm.ascent + nFm.descent) / 2f

        for (r in 0 until n) {
            for (c in 0 until n) {
                val cell = r * n + c
                val value = engine.valueAt(cell)
                if (value != 0) {
                    val isGiven = engine.isGiven(cell)
                    digitPaint.typeface = if (isGiven) {
                        android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    } else {
                        android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                    }
                    digitPaint.color = when {
                        cell in conflicts && !isGiven -> palette.error.toArgb()
                        isGiven -> palette.ink.toArgb()
                        else -> accent.toArgb()
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        value.toString(),
                        (c + 0.5f) * cellSize,
                        (r + 0.5f) * cellSize + dOffsetY,
                        digitPaint,
                    )
                } else {
                    val mask = engine.notesMaskAt(cell)
                    if (mask != 0) {
                        notePaint.color = palette.mutedInk.toArgb()
                        val subW = cellSize / noteCols
                        val subH = cellSize / noteRows
                        for (d in 1..n) {
                            if ((mask and (1 shl d)) == 0) continue
                            val nr = (d - 1) / noteCols
                            val nc = (d - 1) % noteCols
                            drawContext.canvas.nativeCanvas.drawText(
                                d.toString(),
                                c * cellSize + (nc + 0.5f) * subW,
                                r * cellSize + (nr + 0.5f) * subH + nOffsetY,
                                notePaint,
                            )
                        }
                    }
                }
            }
        }
    }
}
