package com.chaipuzzles.app.engine.sunmoon

class SunMoonEngine(val puzzle: SunMoonPuzzle) {
    val size: Int = puzzle.size
    private val total = size * size
    private val board = puzzle.givens.copyOf()
    private val undoStack = ArrayDeque<IntArray>()

    var hintsUsed: Int = 0
        private set

    var mistakes: Int = 0
        private set

    var won: Boolean = false
        private set

    fun isGiven(cell: Int): Boolean = puzzle.givens[cell] != -1

    fun valueAt(cell: Int): SunMoonVal = when (board[cell]) {
        0 -> SunMoonVal.SUN
        1 -> SunMoonVal.MOON
        else -> SunMoonVal.EMPTY
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    fun tapCell(cell: Int): SunMoonVal {
        if (won || cell !in 0 until total || isGiven(cell)) return valueAt(cell)
        undoStack.addLast(board.copyOf())
        if (undoStack.size > 120) undoStack.removeFirst()

        board[cell] = when (board[cell]) {
            -1 -> 0
            0 -> 1
            else -> -1
        }
        checkWin()
        return valueAt(cell)
    }

    fun undo(): Boolean {
        if (undoStack.isEmpty() || won) return false
        undoStack.removeLast().copyInto(board)
        return true
    }

    fun reset() {
        undoStack.addLast(board.copyOf())
        puzzle.givens.copyInto(board)
        won = false
    }

    fun useHint(): Int? {
        if (won) return null
        undoStack.addLast(board.copyOf())
        hintsUsed += 1
        // Prefer fixing a wrong filled cell, otherwise fill the first empty cell
        val wrong = (0 until total).firstOrNull { !isGiven(it) && board[it] != -1 && board[it] != puzzle.solution[it] }
        val target = wrong ?: (0 until total).firstOrNull { !isGiven(it) && board[it] == -1 } ?: return null
        board[target] = puzzle.solution[target]
        checkWin()
        return target
    }

    fun ruleViolations(): Set<Int> {
        val bad = mutableSetOf<Int>()
        val half = size / 2

        // Rows: > half of sun or moon, or 3 in a row
        for (r in 0 until size) {
            var suns = 0
            var moons = 0
            for (c in 0 until size) {
                when (board[r * size + c]) {
                    0 -> suns++
                    1 -> moons++
                }
            }
            if (suns > half) for (c in 0 until size) if (board[r * size + c] == 0) bad.add(r * size + c)
            if (moons > half) for (c in 0 until size) if (board[r * size + c] == 1) bad.add(r * size + c)
            for (c in 0 until size - 2) {
                val i0 = r * size + c
                val v0 = board[i0]
                if (v0 != -1 && v0 == board[i0 + 1] && v0 == board[i0 + 2]) {
                    bad.add(i0); bad.add(i0 + 1); bad.add(i0 + 2)
                }
            }
        }

        // Columns: > half of sun or moon, or 3 in a row
        for (c in 0 until size) {
            var suns = 0
            var moons = 0
            for (r in 0 until size) {
                when (board[r * size + c]) {
                    0 -> suns++
                    1 -> moons++
                }
            }
            if (suns > half) for (r in 0 until size) if (board[r * size + c] == 0) bad.add(r * size + c)
            if (moons > half) for (r in 0 until size) if (board[r * size + c] == 1) bad.add(r * size + c)
            for (r in 0 until size - 2) {
                val v0 = board[r * size + c]
                if (v0 != -1 && v0 == board[(r + 1) * size + c] && v0 == board[(r + 2) * size + c]) {
                    bad.add(r * size + c)
                    bad.add((r + 1) * size + c)
                    bad.add((r + 2) * size + c)
                }
            }
        }

        // Horizontal edge constraints
        for (r in 0 until size) {
            for (c in 0 until size - 1) {
                val con = puzzle.hConstraintAt(r, c)
                if (con == EdgeConstraint.NONE) continue
                val a = r * size + c
                val b = a + 1
                if (board[a] != -1 && board[b] != -1) {
                    val violated = (con == EdgeConstraint.SAME && board[a] != board[b]) ||
                        (con == EdgeConstraint.OPPOSITE && board[a] == board[b])
                    if (violated) { bad.add(a); bad.add(b) }
                }
            }
        }

        // Vertical edge constraints
        for (r in 0 until size - 1) {
            for (c in 0 until size) {
                val con = puzzle.vConstraintAt(r, c)
                if (con == EdgeConstraint.NONE) continue
                val a = r * size + c
                val b = (r + 1) * size + c
                if (board[a] != -1 && board[b] != -1) {
                    val violated = (con == EdgeConstraint.SAME && board[a] != board[b]) ||
                        (con == EdgeConstraint.OPPOSITE && board[a] == board[b])
                    if (violated) { bad.add(a); bad.add(b) }
                }
            }
        }
        return bad
    }

    fun filledCount(): Int = board.count { it != -1 }

    private fun checkWin() {
        if (board.any { it == -1 }) return
        if (ruleViolations().isEmpty()) {
            won = true
        }
    }

    fun buildShareBlock(): String {
        val pattern = if (size == 6) "☀️🌙☀️🌙☀️🌙" else "☀️🌙☀️🌙☀️🌙☀️🌙"
        val badge = if (hintsUsed == 0) "✨ Balanced cleanly!" else "💡 $hintsUsed hint${if (hintsUsed == 1) "" else "s"}"
        return "$pattern\n${size}×${size} · $badge"
    }

    fun rankTitle(): String = if (hintsUsed == 0) "Perfect Balance" else "In Harmony"
}
