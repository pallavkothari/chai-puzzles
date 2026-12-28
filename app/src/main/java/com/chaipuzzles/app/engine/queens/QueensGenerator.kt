package com.chaipuzzles.app.engine.queens

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.math.abs
import kotlin.random.Random

data class QueensPuzzle(
    val size: Int,
    val regions: IntArray, // length size*size, values in 0 until size
    val solutionCols: IntArray, // length size, solutionCols[r] = queen column in row r
) {
    fun regionAt(r: Int, c: Int): Int = regions[r * size + c]
}

object QueensGenerator {

    fun generateForMode(mode: PuzzleMode): QueensPuzzle {
        val size = when (mode) {
            is PuzzleMode.Daily -> if (DailyCalendar.isWeekend(mode.epochDay)) 7 else 6
            is PuzzleMode.Journey -> when {
                mode.level <= 10 -> 5
                mode.level <= 25 -> 6
                mode.level <= 40 -> 7
                else -> 8
            }
            is PuzzleMode.Random -> when {
                mode.difficulty.startsWith("5") -> 5
                mode.difficulty.startsWith("6") -> 6
                mode.difficulty.startsWith("7") -> 7
                mode.difficulty.startsWith("8") -> 8
                else -> 6
            }
        }
        val salt = when (mode) {
            is PuzzleMode.Daily -> mode.epochDay * 101L
            is PuzzleMode.Journey -> mode.level * 1009L + 7L
            is PuzzleMode.Random -> mode.seed
        }
        val seed = DailyCalendar.deterministicSeed(GameType.QUEENS, salt)
        return generate(size, seed)
    }

    fun generate(size: Int, seed: Long): QueensPuzzle {
        val rng = Random(seed)
        val total = size * size
        val maxAttempts = if (size >= 8) 3500 else 1800

        repeat(maxAttempts) {
            val solCols = generateQueenPlacement(size, rng) ?: return@repeat
            val regions = growRegions(size, solCols, rng)
            if (countSolutions(size, regions, limit = 2) == 1) {
                return QueensPuzzle(size, regions, solCols)
            }
        }

        // Fallback: keep trying with slightly tighter single-cell seed regions (guarantees unique fast)
        repeat(500) {
            val solCols = generateQueenPlacement(size, rng) ?: return@repeat
            val regions = growRegionsTight(size, solCols, rng)
            if (countSolutions(size, regions, limit = 2) == 1) {
                return QueensPuzzle(size, regions, solCols)
            }
        }

        // Deterministic guaranteed fallback board (never happens in practice)
        val sol = fallbackSolution(size)
        val regions = IntArray(total) { idx -> idx / size }
        return QueensPuzzle(size, regions, sol)
    }

    private fun generateQueenPlacement(size: Int, rng: Random): IntArray? {
        val cols = IntArray(size) { -1 }
        val used = BooleanArray(size)
        val colOrder = (0 until size).toList()

        fun backtrack(row: Int): Boolean {
            if (row == size) return true
            val candidates = colOrder.shuffled(rng)
            for (c in candidates) {
                if (used[c]) continue
                if (row > 0 && abs(c - cols[row - 1]) <= 1) continue
                cols[row] = c
                used[c] = true
                if (backtrack(row + 1)) return true
                used[c] = false
                cols[row] = -1
            }
            return false
        }
        return if (backtrack(0)) cols else null
    }

    private fun growRegions(size: Int, solCols: IntArray, rng: Random): IntArray {
        val total = size * size
        val regions = IntArray(total) { -1 }
        val frontiers = Array(size) { mutableListOf<Int>() }
        val regionCounts = IntArray(size)

        // Optionally make 1 small 1-to-3 cell seed region for organic uniqueness on larger boards
        val smallSeedRegion = if (size >= 7 && rng.nextFloat() < 0.7f) rng.nextInt(size) else -1
        val smallSeedCap = if (size >= 8) rng.nextInt(1, 4) else rng.nextInt(2, 4)

        val dr = intArrayOf(-1, 1, 0, 0)
        val dc = intArrayOf(0, 0, -1, 1)

        fun addToFrontier(reg: Int, cell: Int) {
            val r = cell / size
            val c = cell % size
            for (d in 0..3) {
                val nr = r + dr[d]
                val nc = c + dc[d]
                if (nr in 0 until size && nc in 0 until size) {
                    val ni = nr * size + nc
                    if (regions[ni] == -1) frontiers[reg].add(ni)
                }
            }
        }

        for (r in 0 until size) {
            val cell = r * size + solCols[r]
            regions[cell] = r
            regionCounts[r] = 1
        }
        for (r in 0 until size) {
            addToFrontier(r, r * size + solCols[r])
        }

        var assigned = size
        val activeRegs = mutableListOf<Int>()
        while (assigned < total) {
            activeRegs.clear()
            for (reg in 0 until size) {
                if (reg == smallSeedRegion && regionCounts[reg] >= smallSeedCap) continue
                frontiers[reg].removeAll { regions[it] != -1 }
                if (frontiers[reg].isNotEmpty()) activeRegs.add(reg)
            }
            if (activeRegs.isEmpty()) {
                // Allow small seed region to grow if it's the only one bordering an unassigned cell
                for (reg in 0 until size) {
                    frontiers[reg].removeAll { regions[it] != -1 }
                    if (frontiers[reg].isNotEmpty()) activeRegs.add(reg)
                }
                if (activeRegs.isEmpty()) break
            }

            // Favor smaller regions so shapes stay balanced and readable on a phone screen
            val minCount = activeRegs.minOf { regionCounts[it] }
            val chosenReg = if (rng.nextFloat() < 0.72f) {
                val candidates = activeRegs.filter { regionCounts[it] <= minCount + 2 }
                candidates[rng.nextInt(candidates.size)]
            } else {
                activeRegs[rng.nextInt(activeRegs.size)]
            }

            val f = frontiers[chosenReg]
            val cell = f.removeAt(rng.nextInt(f.size))
            if (regions[cell] != -1) continue
            regions[cell] = chosenReg
            regionCounts[chosenReg]++
            assigned++
            addToFrontier(chosenReg, cell)
        }
        return regions
    }

    private fun growRegionsTight(size: Int, solCols: IntArray, rng: Random): IntArray {
        val total = size * size
        val regions = IntArray(total) { -1 }
        val caps = IntArray(size) { if (it < 2) rng.nextInt(1, 3) else total }
        val dr = intArrayOf(-1, 1, 0, 0)
        val dc = intArrayOf(0, 0, -1, 1)
        val regionCounts = IntArray(size)
        val frontiers = Array(size) { mutableListOf<Int>() }

        for (r in 0 until size) {
            val cell = r * size + solCols[r]
            regions[cell] = r
            regionCounts[r] = 1
        }
        for (r in 0 until size) {
            val c = solCols[r]
            for (d in 0..3) {
                val nr = r + dr[d]
                val nc = c + dc[d]
                if (nr in 0 until size && nc in 0 until size && regions[nr * size + nc] == -1) {
                    frontiers[r].add(nr * size + nc)
                }
            }
        }
        var assigned = size
        while (assigned < total) {
            val active = (0 until size).filter { reg ->
                frontiers[reg].removeAll { regions[it] != -1 }
                frontiers[reg].isNotEmpty() && regionCounts[reg] < caps[reg]
            }.ifEmpty {
                (0 until size).filter { frontiers[it].isNotEmpty() }
            }
            if (active.isEmpty()) break
            val reg = active[rng.nextInt(active.size)]
            val cell = frontiers[reg].removeAt(rng.nextInt(frontiers[reg].size))
            if (regions[cell] != -1) continue
            regions[cell] = reg
            regionCounts[reg]++
            assigned++
            val cr = cell / size
            val cc = cell % size
            for (d in 0..3) {
                val nr = cr + dr[d]
                val nc = cc + dc[d]
                if (nr in 0 until size && nc in 0 until size && regions[nr * size + nc] == -1) {
                    frontiers[reg].add(nr * size + nc)
                }
            }
        }
        return regions
    }

    /**
     * Fast bitmask MRV backtracking solver verifying:
     * 1 queen per row, 1 per column, 1 per region, and no 8-neighbor adjacency.
     */
    fun countSolutions(size: Int, regions: IntArray, limit: Int = 2): Int {
        // Precompute cell bitmask lists per region for fast MRV
        val regCells = Array(size) { mutableListOf<Int>() }
        for (i in regions.indices) {
            val reg = regions[i]
            if (reg in 0 until size) regCells[reg].add(i)
        }

        val regionUsed = BooleanArray(size)
        val rowUsed = BooleanArray(size)
        val colMaskInit = 0
        val placedColInRow = IntArray(size) { -1 }
        var solutions = 0

        fun canPlace(r: Int, c: Int, colMask: Int): Boolean {
            if (rowUsed[r] || (colMask and (1 shl c)) != 0) return false
            if (r > 0 && placedColInRow[r - 1] != -1 && abs(placedColInRow[r - 1] - c) <= 1) return false
            if (r + 1 < size && placedColInRow[r + 1] != -1 && abs(placedColInRow[r + 1] - c) <= 1) return false
            return true
        }

        fun solve(placed: Int, colMask: Int) {
            if (solutions >= limit) return
            if (placed == size) {
                solutions++
                return
            }

            // Pick unused region OR unused row with fewest valid choices (MRV)
            var bestIsRegion = true
            var bestId = -1
            var bestCount = Int.MAX_VALUE

            for (reg in 0 until size) {
                if (regionUsed[reg]) continue
                var count = 0
                val cells = regCells[reg]
                for (i in cells.indices) {
                    val cell = cells[i]
                    if (canPlace(cell / size, cell % size, colMask)) count++
                }
                if (count == 0) return
                if (count < bestCount) {
                    bestCount = count
                    bestId = reg
                    bestIsRegion = true
                }
            }

            for (r in 0 until size) {
                if (rowUsed[r]) continue
                var count = 0
                for (c in 0 until size) {
                    val reg = regions[r * size + c]
                    if (!regionUsed[reg] && canPlace(r, c, colMask)) count++
                }
                if (count == 0) return
                if (count < bestCount) {
                    bestCount = count
                    bestId = r
                    bestIsRegion = false
                }
            }

            if (bestIsRegion) {
                regionUsed[bestId] = true
                val cells = regCells[bestId]
                for (i in cells.indices) {
                    val cell = cells[i]
                    val r = cell / size
                    val c = cell % size
                    if (!canPlace(r, c, colMask)) continue
                    rowUsed[r] = true
                    placedColInRow[r] = c
                    solve(placed + 1, colMask or (1 shl c))
                    placedColInRow[r] = -1
                    rowUsed[r] = false
                    if (solutions >= limit) break
                }
                regionUsed[bestId] = false
            } else {
                val r = bestId
                rowUsed[r] = true
                for (c in 0 until size) {
                    val reg = regions[r * size + c]
                    if (regionUsed[reg] || !canPlace(r, c, colMask)) continue
                    regionUsed[reg] = true
                    placedColInRow[r] = c
                    solve(placed + 1, colMask or (1 shl c))
                    placedColInRow[r] = -1
                    regionUsed[reg] = false
                    if (solutions >= limit) break
                }
                rowUsed[r] = false
            }
        }

        solve(0, colMaskInit)
        return solutions
    }

    private fun fallbackSolution(size: Int): IntArray {
        val sol = IntArray(size)
        var idx = 0
        for (c in 1 until size step 2) sol[idx++] = c
        for (c in 0 until size step 2) sol[idx++] = c
        return sol
    }
}
