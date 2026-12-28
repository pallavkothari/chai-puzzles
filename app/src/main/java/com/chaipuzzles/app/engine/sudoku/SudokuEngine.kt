package com.chaipuzzles.app.engine.sudoku

class SudokuEngine(val puzzle: SudokuPuzzle) {
    val size: Int = puzzle.size
    private val total = size * size
    private val board = puzzle.givens.copyOf()
    private val notes = IntArray(total) // bit d set if pencil note d present
    private val hintedBoxes = BooleanArray(size)
    private val undoStack = ArrayDeque<Pair<IntArray, IntArray>>()

    var selectedCell: Int = (0 until total).firstOrNull { puzzle.givens[it] == 0 } ?: 0
        private set

    var notesMode: Boolean = false

    var hintsUsed: Int = 0
        private set

    var mistakes: Int = 0
        private set

    var won: Boolean = false
        private set

    fun isGiven(cell: Int): Boolean = puzzle.givens[cell] != 0

    fun valueAt(cell: Int): Int = board[cell]

    fun notesMaskAt(cell: Int): Int = notes[cell]

    fun hasNote(cell: Int, digit: Int): Boolean = (notes[cell] and (1 shl digit)) != 0

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    fun selectCell(cell: Int) {
        if (cell in 0 until total) selectedCell = cell
    }

    private fun pushUndo() {
        undoStack.addLast(board.copyOf() to notes.copyOf())
        if (undoStack.size > 150) undoStack.removeFirst()
    }

    fun enterDigit(digit: Int): Boolean {
        if (won || digit !in 1..size) return false
        val cell = selectedCell
        if (isGiven(cell)) return false
        pushUndo()

        if (notesMode) {
            notes[cell] = notes[cell] xor (1 shl digit)
            return true
        }

        if (board[cell] == digit) {
            board[cell] = 0
            return true
        }

        board[cell] = digit
        notes[cell] = 0
        stripPeerNotes(cell, digit)

        if (digit != puzzle.solution[cell]) {
            mistakes += 1
        }
        checkWin()
        return true
    }

    fun eraseSelected(): Boolean {
        if (won) return false
        val cell = selectedCell
        if (isGiven(cell) || (board[cell] == 0 && notes[cell] == 0)) return false
        pushUndo()
        board[cell] = 0
        notes[cell] = 0
        return true
    }

    fun undo(): Boolean {
        if (won || undoStack.isEmpty()) return false
        val (prevBoard, prevNotes) = undoStack.removeLast()
        prevBoard.copyInto(board)
        prevNotes.copyInto(notes)
        return true
    }

    fun useHint(): Int? {
        if (won) return null
        val target = if (!isGiven(selectedCell) && board[selectedCell] != puzzle.solution[selectedCell]) {
            selectedCell
        } else {
            (0 until total).firstOrNull { !isGiven(it) && board[it] != puzzle.solution[it] } ?: return null
        }
        pushUndo()
        val digit = puzzle.solution[target]
        board[target] = digit
        notes[target] = 0
        stripPeerNotes(target, digit)
        selectedCell = target
        hintsUsed += 1
        val r = target / size
        val c = target % size
        hintedBoxes[puzzle.boxIndex(r, c)] = true
        checkWin()
        return target
    }

    private fun stripPeerNotes(cell: Int, digit: Int) {
        val bitInv = (1 shl digit).inv()
        val r = cell / size
        val c = cell % size
        val box = puzzle.boxIndex(r, c)
        for (i in 0 until total) {
            val ir = i / size
            val ic = i % size
            if (ir == r || ic == c || puzzle.boxIndex(ir, ic) == box) {
                notes[i] = notes[i] and bitInv
            }
        }
    }

    fun conflicts(): Set<Int> {
        val bad = mutableSetOf<Int>()
        for (i in 0 until total) {
            val d = board[i]
            if (d == 0) continue
            val r = i / size
            val c = i % size
            val b = puzzle.boxIndex(r, c)
            for (j in i + 1 until total) {
                if (board[j] != d) continue
                val jr = j / size
                val jc = j % size
                if (jr == r || jc == c || puzzle.boxIndex(jr, jc) == b) {
                    bad.add(i)
                    bad.add(j)
                }
            }
        }
        return bad
    }

    fun remainingCount(digit: Int): Int =
        (size - board.count { it == digit }).coerceAtLeast(0)

    private fun checkWin() {
        for (i in 0 until total) {
            if (board[i] == 0) return
        }
        if (conflicts().isEmpty()) {
            won = true
        }
    }

    fun buildShareBlock(): String {
        val rows = size / puzzle.boxRows
        val cols = size / puzzle.boxCols
        return buildString {
            for (br in 0 until rows) {
                for (bc in 0 until cols) {
                    val bIdx = br * cols + bc
                    append(if (hintedBoxes[bIdx]) "🟨" else "🟦")
                }
                if (br < rows - 1) append('\n')
            }
        }
    }

    fun rankTitle(): String = when {
        hintsUsed == 0 && mistakes == 0 -> "Flawless Sudoku!"
        hintsUsed == 0 -> "Sharp Deduction!"
        else -> "Sudoku Solved!"
    }
}
