package com.chaipuzzles.app.engine.pathway

import kotlin.math.abs

enum class PathwayStepResult {
    EXTENDED,
    BACKTRACKED,
    BLOCKED_WALL,
    WRONG_ORDER,
    IGNORED,
    WON,
}

class PathwayEngine(val puzzle: PathwayPuzzle) {
    val size: Int = puzzle.size
    private val total: Int = size * size

    private val _path = mutableListOf(puzzle.startCell)
    val path: List<Int> get() = _path

    var backtracks: Int = 0
        private set

    var hintsUsed: Int = 0
        private set

    var won: Boolean = false
        private set

    fun nextExpectedWaypoint(): Int {
        var maxSeen = 1
        for (cell in _path) {
            val w = puzzle.waypoints[cell]
            if (w != null && w > maxSeen) maxSeen = w
        }
        return (maxSeen + 1).coerceAtMost(puzzle.waypointCount)
    }

    fun isWaypointVisited(num: Int): Boolean =
        _path.any { puzzle.waypoints[it] == num }

    fun canStep(from: Int, to: Int): PathwayStepResult {
        if (from !in 0 until total || to !in 0 until total || from == to) {
            return PathwayStepResult.IGNORED
        }
        val fr = from / size
        val fc = from % size
        val tr = to / size
        val tc = to % size
        if (abs(fr - tr) + abs(fc - tc) != 1) return PathwayStepResult.IGNORED
        if (puzzle.hasWallBetween(from, to)) return PathwayStepResult.BLOCKED_WALL

        val wp = puzzle.waypoints[to]
        if (wp != null && wp > nextExpectedWaypoint()) {
            return PathwayStepResult.WRONG_ORDER
        }
        return PathwayStepResult.EXTENDED
    }

    fun tryExtendTo(cell: Int): PathwayStepResult {
        if (won || cell !in 0 until total) return PathwayStepResult.IGNORED
        val head = _path.last()
        if (cell == head) return PathwayStepResult.IGNORED

        // Smooth backtrack if moving onto previous cell
        if (_path.size >= 2 && cell == _path[_path.size - 2]) {
            _path.removeAt(_path.lastIndex)
            backtracks += 1
            return PathwayStepResult.BACKTRACKED
        }

        // If cell is already visited elsewhere on the path, ignore during drag
        if (cell in _path) return PathwayStepResult.IGNORED

        val hr = head / size
        val hc = head % size
        val cr = cell / size
        val cc = cell % size
        val manhattan = abs(hr - cr) + abs(hc - cc)

        if (manhattan == 1) {
            val check = canStep(head, cell)
            if (check != PathwayStepResult.EXTENDED) return check
            _path.add(cell)
            return if (checkWin()) PathwayStepResult.WON else PathwayStepResult.EXTENDED
        }

        // Fast swipe diagonal corner bridging if exactly one orthogonal bridge is open & valid
        if (abs(hr - cr) == 1 && abs(hc - cc) == 1) {
            val b1 = hr * size + cc
            val b2 = cr * size + hc
            val validBridges = listOf(b1, b2).filter { bridge ->
                bridge !in _path &&
                    !puzzle.hasWallBetween(head, bridge) &&
                    !puzzle.hasWallBetween(bridge, cell) &&
                    (puzzle.waypoints[bridge] == null || puzzle.waypoints[bridge]!! <= nextExpectedWaypoint())
            }
            if (validBridges.size == 1) {
                val bridge = validBridges.first()
                _path.add(bridge)
                val check = canStep(bridge, cell)
                if (check == PathwayStepResult.EXTENDED) {
                    _path.add(cell)
                    return if (checkWin()) PathwayStepResult.WON else PathwayStepResult.EXTENDED
                } else {
                    return if (checkWin()) PathwayStepResult.WON else PathwayStepResult.EXTENDED
                }
            }
        }

        return PathwayStepResult.IGNORED
    }

    /** Tap an earlier visited cell to rewind cleanly to that point. */
    fun rewindTo(cell: Int): Boolean {
        if (won) return false
        val idx = _path.indexOf(cell)
        if (idx < 0 || idx == _path.lastIndex) return false
        while (_path.lastIndex > idx) _path.removeAt(_path.lastIndex)
        backtracks += 1
        return true
    }

    fun undo(): Boolean {
        if (won || _path.size <= 1) return false
        _path.removeAt(_path.lastIndex)
        backtracks += 1
        return true
    }

    fun clear() {
        _path.clear()
        _path.add(puzzle.startCell)
        won = false
    }

    /** Extends from the longest valid prefix matching solutionPath by up to 3 cells. */
    fun useHint(): Int {
        if (won) return 0
        hintsUsed += 1
        val sol = puzzle.solutionPath
        var validPrefix = 0
        while (validPrefix < _path.size && validPrefix < sol.size && _path[validPrefix] == sol[validPrefix]) {
            validPrefix++
        }
        while (_path.size > validPrefix) {
            _path.removeAt(_path.lastIndex)
        }
        if (_path.isEmpty()) _path.add(sol[0])
        val targetLen = (_path.size + 3).coerceAtMost(sol.size)
        val added = targetLen - _path.size
        for (i in _path.size until targetLen) {
            _path.add(sol[i])
        }
        checkWin()
        return added
    }

    private fun checkWin(): Boolean {
        if (_path.size == total && _path.last() == puzzle.endCell) {
            // Confirm waypoints visited in strictly ascending order
            var expected = 1
            for (cell in _path) {
                val wp = puzzle.waypoints[cell]
                if (wp != null) {
                    if (wp != expected) return false
                    expected++
                }
            }
            if (expected == puzzle.waypointCount + 1) {
                won = true
                return true
            }
        }
        return false
    }

    fun buildShareBlock(): String {
        val midCount = (puzzle.waypointCount - 2).coerceIn(1, 5)
        val ribbon = buildString {
            append("🟠")
            repeat(midCount) { append("→🟨") }
            append("→🟢")
        }
        val cleanNote = if (backtracks == 0) "One clean sweep!" else "$backtracks backtrack${if (backtracks == 1) "" else "s"}"
        return "$ribbon\n$total/$total tiles · $cleanNote"
    }

    fun rankTitle(): String = when {
        hintsUsed == 0 && backtracks <= 1 -> "Effortless Flow"
        hintsUsed == 0 -> "Trailblazer!"
        else -> "Path Complete"
    }
}
