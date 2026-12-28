package com.chaipuzzles.app.engine.sudoku

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.random.Random

data class SudokuPuzzle(
    val size: Int, // 6 or 9
    val boxRows: Int, // 2 for 6x6, 3 for 9x9
    val boxCols: Int, // 3 for 6x6, 3 for 9x9
    val givens: IntArray, // 0 = empty, 1..size = locked digit
    val solution: IntArray,
    val difficultyLabel: String,
) {
    fun boxIndex(r: Int, c: Int): Int {
        val boxesPerRow = size / boxCols
        return (r / boxRows) * boxesPerRow + (c / boxCols)
    }
}

object SudokuGenerator {

    fun generateForMode(mode: PuzzleMode): SudokuPuzzle {
        val (size, boxR, boxC, targetGivens, label) = when (mode) {
            is PuzzleMode.Daily -> {
                if (DailyCalendar.isWeekend(mode.epochDay)) Spec(9, 3, 3, 32, "Medium 9×9")
                else Spec(6, 2, 3, 15, "Mini 6×6")
            }
            is PuzzleMode.Journey -> when {
                mode.level <= 10 -> Spec(6, 2, 3, 17, "Mini 6×6")
                mode.level <= 20 -> Spec(6, 2, 3, 13, "Mini 6×6")
                mode.level <= 30 -> Spec(9, 3, 3, 40, "Easy 9×9")
                mode.level <= 45 -> Spec(9, 3, 3, 32, "Medium 9×9")
                else -> Spec(9, 3, 3, 27, "Hard 9×9")
            }
            is PuzzleMode.Random -> when {
                mode.difficulty.startsWith("Mini") -> Spec(6, 2, 3, 14, "Mini 6×6")
                mode.difficulty.startsWith("Easy") -> Spec(9, 3, 3, 40, "Easy 9×9")
                mode.difficulty.startsWith("Medium") -> Spec(9, 3, 3, 32, "Medium 9×9")
                else -> Spec(9, 3, 3, 27, "Hard 9×9")
            }
        }
        val salt = when (mode) {
            is PuzzleMode.Daily -> mode.epochDay * 419L
            is PuzzleMode.Journey -> mode.level * 1901L + 43L
            is PuzzleMode.Random -> mode.seed
        }
        return generate(size, boxR, boxC, targetGivens, label, DailyCalendar.deterministicSeed(GameType.SUDOKU, salt))
    }

    private data class Spec(val size: Int, val boxR: Int, val boxC: Int, val givens: Int, val label: String)

    fun generate(
        size: Int,
        boxRows: Int,
        boxCols: Int,
        targetGivens: Int,
        label: String,
        seed: Long,
    ): SudokuPuzzle {
        val rng = Random(seed)
        val solution = generateFullGrid(size, boxRows, boxCols, rng)
        val givens = solution.copyOf()
        val total = size * size
        val boxesPerRow = size / boxCols

        // Try symmetric pairs first for classic aesthetics
        val indices = (0 until total).shuffled(rng)
        var filled = total

        for (idx in indices) {
            if (filled <= targetGivens) break
            if (givens[idx] == 0) continue
            val sym = total - 1 - idx
            if (size == 9 && idx != sym && givens[sym] != 0 && filled - 2 >= targetGivens) {
                val prevA = givens[idx]
                val prevB = givens[sym]
                givens[idx] = 0
                givens[sym] = 0
                if (countSolutions(size, boxRows, boxCols, givens, boxesPerRow, limit = 2) == 1) {
                    filled -= 2
                    continue
                } else {
                    givens[idx] = prevA
                    givens[sym] = prevB
                }
            }
            val prev = givens[idx]
            givens[idx] = 0
            if (countSolutions(size, boxRows, boxCols, givens, boxesPerRow, limit = 2) == 1) {
                filled--
            } else {
                givens[idx] = prev
            }
        }

        return SudokuPuzzle(size, boxRows, boxCols, givens, solution, label)
    }

    private fun generateFullGrid(size: Int, boxRows: Int, boxCols: Int, rng: Random): IntArray {
        val grid = IntArray(size * size)
        val rowMask = IntArray(size)
        val colMask = IntArray(size)
        val boxMask = IntArray(size)
        val boxesPerRow = size / boxCols
        val digits = (1..size).toList()

        fun fill(pos: Int): Boolean {
            if (pos == size * size) return true
            val r = pos / size
            val c = pos % size
            val b = (r / boxRows) * boxesPerRow + (c / boxCols)
            val used = rowMask[r] or colMask[c] or boxMask[b]
            val order = digits.shuffled(rng)
            for (d in order) {
                val bit = 1 shl d
                if ((used and bit) != 0) continue
                grid[pos] = d
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit
                if (fill(pos + 1)) return true
                rowMask[r] = rowMask[r] xor bit
                colMask[c] = colMask[c] xor bit
                boxMask[b] = boxMask[b] xor bit
            }
            grid[pos] = 0
            return false
        }

        fill(0)
        return grid
    }

    fun countSolutions(
        size: Int,
        boxRows: Int,
        boxCols: Int,
        board: IntArray,
        boxesPerRow: Int = size / boxCols,
        limit: Int = 2,
    ): Int {
        val allDigitsMask = ((1 shl size) - 1) shl 1 // bits 1..size
        val rowMask = IntArray(size)
        val colMask = IntArray(size)
        val boxMask = IntArray(size)
        val total = size * size
        val empties = IntArray(total)
        var emptyCount = 0

        for (i in 0 until total) {
            val d = board[i]
            val r = i / size
            val c = i % size
            val b = (r / boxRows) * boxesPerRow + (c / boxCols)
            if (d == 0) {
                empties[emptyCount++] = i
            } else {
                val bit = 1 shl d
                if ((rowMask[r] and bit) != 0 || (colMask[c] and bit) != 0 || (boxMask[b] and bit) != 0) {
                    return 0
                }
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit
            }
        }

        var solutions = 0

        fun solve(remaining: Int) {
            if (solutions >= limit) return
            if (remaining == 0) {
                solutions++
                return
            }
            // Pick MRV empty cell
            var bestIdx = -1
            var bestCell = -1
            var bestAvail = 0
            var bestCount = Int.MAX_VALUE

            for (k in 0 until remaining) {
                val cell = empties[k]
                val r = cell / size
                val c = cell % size
                val b = (r / boxRows) * boxesPerRow + (c / boxCols)
                val avail = allDigitsMask and (rowMask[r] or colMask[c] or boxMask[b]).inv()
                val cnt = Integer.bitCount(avail)
                if (cnt == 0) return
                if (cnt < bestCount) {
                    bestCount = cnt
                    bestIdx = k
                    bestCell = cell
                    bestAvail = avail
                    if (cnt == 1) break
                }
            }

            // Swap chosen empty with end of active prefix
            val lastIdx = remaining - 1
            empties[bestIdx] = empties[lastIdx]
            empties[lastIdx] = bestCell

            val r = bestCell / size
            val c = bestCell % size
            val b = (r / boxRows) * boxesPerRow + (c / boxCols)
            var avail = bestAvail
            while (avail != 0) {
                val bit = avail and -avail
                avail = avail xor bit
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit
                solve(remaining - 1)
                rowMask[r] = rowMask[r] xor bit
                colMask[c] = colMask[c] xor bit
                boxMask[b] = boxMask[b] xor bit
                if (solutions >= limit) break
            }

            // Restore swap
            empties[lastIdx] = empties[bestIdx]
            empties[bestIdx] = bestCell
        }

        solve(emptyCount)
        return solutions
    }
}
