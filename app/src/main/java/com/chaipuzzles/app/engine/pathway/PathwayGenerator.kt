package com.chaipuzzles.app.engine.pathway

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.math.abs
import kotlin.random.Random

data class PathwayPuzzle(
    val size: Int,
    val solutionPath: IntArray, // length size*size, cell indices r*size + c
    val waypoints: Map<Int, Int>, // cellIndex -> waypoint number 1..K
    val walls: Set<Pair<Int, Int>>, // canonical Pair(min(a,b), max(a,b))
) {
    val waypointCount: Int = waypoints.size
    val startCell: Int = waypoints.entries.first { it.value == 1 }.key
    val endCell: Int = waypoints.entries.first { it.value == waypointCount }.key

    fun hasWallBetween(a: Int, b: Int): Boolean {
        val key = if (a < b) a to b else b to a
        return key in walls
    }
}

object PathwayGenerator {

    fun generateForMode(mode: PuzzleMode): PathwayPuzzle {
        val (size, wallCount) = when (mode) {
            is PuzzleMode.Daily -> {
                if (DailyCalendar.isWeekend(mode.epochDay)) 7 to 5 else 6 to 3
            }
            is PuzzleMode.Journey -> when {
                mode.level <= 12 -> 5 to 0
                mode.level <= 20 -> 6 to 0
                mode.level <= 32 -> 6 to 3
                else -> 7 to 5
            }
            is PuzzleMode.Random -> when {
                mode.difficulty.startsWith("5") -> 5 to 0
                mode.difficulty.startsWith("6") -> 6 to 3
                else -> 7 to 5
            }
        }
        val salt = when (mode) {
            is PuzzleMode.Daily -> mode.epochDay * 313L
            is PuzzleMode.Journey -> mode.level * 1601L + 31L
            is PuzzleMode.Random -> mode.seed
        }
        return generate(size, wallCount, DailyCalendar.deterministicSeed(GameType.PATHWAY, salt))
    }

    fun generate(size: Int, targetWalls: Int, seed: Long): PathwayPuzzle {
        val rng = Random(seed)
        val total = size * size
        val path = MutableList(total) { 0 }

        // Start from a snake Hamiltonian path
        var idx = 0
        for (r in 0 until size) {
            if (r % 2 == 0) {
                for (c in 0 until size) path[idx++] = r * size + c
            } else {
                for (c in size - 1 downTo 0) path[idx++] = r * size + c
            }
        }

        // Backbite Markov-chain moves for organic winding Hamiltonian paths
        val dr = intArrayOf(-1, 1, 0, 0)
        val dc = intArrayOf(0, 0, -1, 1)
        val posOf = IntArray(total)
        for (i in path.indices) posOf[path[i]] = i

        val iterations = 400 * size
        repeat(iterations) {
            val fromTail = rng.nextBoolean()
            if (!fromTail) {
                path.reverse()
                for (i in path.indices) posOf[path[i]] = i
            }
            val head = path[0]
            val hr = head / size
            val hc = head % size
            val neighbors = mutableListOf<Int>()
            for (d in 0..3) {
                val nr = hr + dr[d]
                val nc = hc + dc[d]
                if (nr in 0 until size && nc in 0 until size) {
                    val nb = nr * size + nc
                    if (posOf[nb] > 1) neighbors.add(nb)
                }
            }
            if (neighbors.isEmpty()) return@repeat
            val chosen = neighbors[rng.nextInt(neighbors.size)]
            val cut = posOf[chosen]
            // Reverse prefix [0 .. cut - 1]
            var l = 0
            var r = cut - 1
            while (l < r) {
                val tmp = path[l]
                path[l] = path[r]
                path[r] = tmp
                posOf[path[l]] = l
                posOf[path[r]] = r
                l++
                r--
            }
        }

        // Decide waypoints: 1 at start, K at end, and intermediates at turning points well-spaced along path
        val targetWaypoints = when (size) {
            5 -> rng.nextInt(6, 8)
            6 -> rng.nextInt(7, 10)
            else -> rng.nextInt(8, 12)
        }.coerceAtMost(total - 2)

        val turningIndices = mutableListOf<Int>()
        for (i in 1 until total - 1) {
            val prev = path[i - 1]
            val curr = path[i]
            val next = path[i + 1]
            val dr1 = (curr / size) - (prev / size)
            val dc1 = (curr % size) - (prev % size)
            val dr2 = (next / size) - (curr / size)
            val dc2 = (next % size) - (curr % size)
            if (dr1 != dr2 || dc1 != dc2) turningIndices.add(i)
        }

        val chosenIndices = sortedSetOf(0, total - 1)
        val interiorCount = targetWaypoints - 2
        val step = (total - 1).toDouble() / (interiorCount + 1)
        for (k in 1..interiorCount) {
            val ideal = (step * k).toInt()
            val candidate = turningIndices
                .filter { it !in chosenIndices && chosenIndices.all { ex -> abs(ex - it) >= 2 } }
                .minByOrNull { abs(it - ideal) }
                ?: (1 until total - 1).firstOrNull { it !in chosenIndices && chosenIndices.all { ex -> abs(ex - it) >= 2 } }
            if (candidate != null) chosenIndices.add(candidate)
        }

        val waypoints = linkedMapOf<Int, Int>()
        chosenIndices.forEachIndexed { orderIdx, pathIdx ->
            waypoints[path[pathIdx]] = orderIdx + 1
        }

        // Add non-blocking wall segments between adjacent cells NOT consecutive on the solution path
        val walls = mutableSetOf<Pair<Int, Int>>()
        if (targetWalls > 0) {
            val pathPos = IntArray(total)
            for (i in path.indices) pathPos[path[i]] = i
            val nonPathEdges = mutableListOf<Pair<Int, Int>>()
            for (r in 0 until size) {
                for (c in 0 until size) {
                    val a = r * size + c
                    if (c + 1 < size) {
                        val b = a + 1
                        if (abs(pathPos[a] - pathPos[b]) > 1) nonPathEdges.add(a to b)
                    }
                    if (r + 1 < size) {
                        val b = (r + 1) * size + c
                        if (abs(pathPos[a] - pathPos[b]) > 1) nonPathEdges.add(a to b)
                    }
                }
            }
            nonPathEdges.shuffle(rng)
            for (edge in nonPathEdges) {
                if (walls.size >= targetWalls) break
                walls.add(edge)
            }
        }

        return PathwayPuzzle(size, path.toIntArray(), waypoints, walls)
    }
}
