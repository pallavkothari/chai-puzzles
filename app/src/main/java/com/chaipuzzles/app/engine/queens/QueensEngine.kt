package com.chaipuzzles.app.engine.queens

import kotlin.math.abs

enum class QueensCellState {
    EMPTY,
    MARKED_X,
    CROWN,
}

class QueensEngine(
    val puzzle: QueensPuzzle,
    autoMarkXInitial: Boolean = true,
) {
    val size: Int = puzzle.size
    private val total = size * size

    private val crowns = BooleanArray(total)
    private val manualX = BooleanArray(total)
    private val autoX = BooleanArray(total)
    private val undoStack = ArrayDeque<Pair<BooleanArray, BooleanArray>>()
    private val crownOrderRegions = mutableListOf<Int>()

    var autoMarkX: Boolean = autoMarkXInitial
        private set

    var hintsUsed: Int = 0
        private set

    var mistakes: Int = 0
        private set

    var won: Boolean = false
        private set

    fun setAutoMarkX(enabled: Boolean) {
        autoMarkX = enabled
        recomputeAutoX()
    }

    fun stateAt(cell: Int): QueensCellState = when {
        crowns[cell] -> QueensCellState.CROWN
        manualX[cell] || (autoMarkX && autoX[cell]) -> QueensCellState.MARKED_X
        else -> QueensCellState.EMPTY
    }

    fun isAutoXAt(cell: Int): Boolean = !crowns[cell] && !manualX[cell] && autoMarkX && autoX[cell]

    fun conflicts(): Set<Int> {
        val crownCells = (0 until total).filter { crowns[it] }
        val conflictSet = mutableSetOf<Int>()
        for (i in crownCells.indices) {
            for (j in i + 1 until crownCells.size) {
                val a = crownCells[i]
                val b = crownCells[j]
                val ra = a / size
                val ca = a % size
                val rb = b / size
                val cb = b % size
                val sameRow = ra == rb
                val sameCol = ca == cb
                val sameReg = puzzle.regions[a] == puzzle.regions[b]
                val touching = abs(ra - rb) <= 1 && abs(ca - cb) <= 1
                if (sameRow || sameCol || sameReg || touching) {
                    conflictSet.add(a)
                    conflictSet.add(b)
                }
            }
        }
        return conflictSet
    }

    fun crownsPlaced(): Int = crowns.count { it }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    private fun pushUndo() {
        undoStack.addLast(crowns.copyOf() to manualX.copyOf())
        if (undoStack.size > 100) undoStack.removeFirst()
    }

    /** Tap cycle: EMPTY -> MARKED_X -> CROWN -> EMPTY. */
    fun tapCell(cell: Int): QueensCellState {
        if (won || cell !in 0 until total) return stateAt(cell)
        pushUndo()
        when (stateAt(cell)) {
            QueensCellState.EMPTY -> {
                manualX[cell] = true
            }
            QueensCellState.MARKED_X -> {
                manualX[cell] = false
                crowns[cell] = true
                crownOrderRegions.remove(puzzle.regions[cell])
                crownOrderRegions.add(puzzle.regions[cell])
            }
            QueensCellState.CROWN -> {
                crowns[cell] = false
                manualX[cell] = false
            }
        }
        recomputeAutoX()
        val currentConflicts = conflicts()
        if (crowns[cell] && cell in currentConflicts) {
            mistakes += 1
        }
        checkWin(currentConflicts)
        return stateAt(cell)
    }

    /** Drag painting mode: only marks EMPTY cells as manual X (never overwrites crowns). */
    fun paintMarkX(cell: Int): Boolean {
        if (won || cell !in 0 until total) return false
        if (crowns[cell] || manualX[cell] || (autoMarkX && autoX[cell])) return false
        pushUndo()
        manualX[cell] = true
        return true
    }

    fun clearDragMarkIfManual(cell: Int): Boolean {
        if (won || cell !in 0 until total) return false
        if (crowns[cell] || !manualX[cell]) return false
        pushUndo()
        manualX[cell] = false
        return true
    }

    fun undo(): Boolean {
        if (undoStack.isEmpty() || won) return false
        val (prevCrowns, prevManual) = undoStack.removeLast()
        prevCrowns.copyInto(crowns)
        prevManual.copyInto(manualX)
        recomputeAutoX()
        return true
    }

    fun reset() {
        pushUndo()
        crowns.fill(false)
        manualX.fill(false)
        autoX.fill(false)
        crownOrderRegions.clear()
        won = false
    }

    /** Smart hint: removes a wrong crown if present, otherwise places the next correct crown. */
    fun useHint(): Int? {
        if (won) return null
        pushUndo()
        hintsUsed += 1
        // Remove an incorrectly placed crown first
        for (cell in 0 until total) {
            val r = cell / size
            val c = cell % size
            if (crowns[cell] && puzzle.solutionCols[r] != c) {
                crowns[cell] = false
                manualX[cell] = true
                recomputeAutoX()
                return cell
            }
        }
        // Otherwise place the next missing correct crown
        for (r in 0 until size) {
            val cell = r * size + puzzle.solutionCols[r]
            if (!crowns[cell]) {
                manualX[cell] = false
                crowns[cell] = true
                crownOrderRegions.add(puzzle.regions[cell])
                recomputeAutoX()
                checkWin(conflicts())
                return cell
            }
        }
        return null
    }

    private fun recomputeAutoX() {
        autoX.fill(false)
        if (!autoMarkX) return
        for (cell in 0 until total) {
            if (!crowns[cell]) continue
            val r = cell / size
            val c = cell % size
            val reg = puzzle.regions[cell]
            for (other in 0 until total) {
                if (other == cell || crowns[other]) continue
                val or = other / size
                val oc = other % size
                if (or == r || oc == c || puzzle.regions[other] == reg ||
                    (abs(or - r) <= 1 && abs(oc - c) <= 1)
                ) {
                    autoX[other] = true
                }
            }
        }
    }

    private fun checkWin(currentConflicts: Set<Int>) {
        if (currentConflicts.isEmpty() && crownsPlaced() == size) {
            won = true
        }
    }

    fun buildShareBlock(): String {
        val swatches = listOf("🟪", "🟦", "🟩", "🟨", "🟧", "🟥", "🟫", "⬛")
        val order = if (crownOrderRegions.size >= size) {
            crownOrderRegions.takeLast(size)
        } else {
            (0 until size).toList()
        }
        val mosaic = order.joinToString("") { swatches[it % swatches.size] }
        val accuracyRow = buildString {
            repeat(size) { i ->
                append(if (i < hintsUsed) "🟡" else "🟢")
            }
        }
        return "👑 $mosaic\n${size}×${size} · $accuracyRow"
    }

    fun rankTitle(): String = when {
        hintsUsed == 0 && mistakes == 0 -> "Royal Logic!"
        hintsUsed == 0 -> "Crowned!"
        else -> "Queen's Court"
    }
}
