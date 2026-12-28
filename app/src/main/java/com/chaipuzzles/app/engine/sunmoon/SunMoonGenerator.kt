package com.chaipuzzles.app.engine.sunmoon

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.random.Random

enum class SunMoonVal(val bit: Int) {
    EMPTY(-1),
    SUN(0),
    MOON(1),
}

enum class EdgeConstraint {
    NONE,
    SAME,     // '='
    OPPOSITE, // '×'
}

data class SunMoonPuzzle(
    val size: Int, // 6 or 8
    val givens: IntArray, // -1 empty, 0 sun, 1 moon
    val hConstraints: Array<EdgeConstraint>, // size * (size - 1): between (r, c) and (r, c+1)
    val vConstraints: Array<EdgeConstraint>, // (size - 1) * size: between (r, c) and (r+1, c)
    val solution: IntArray, // 0 sun, 1 moon
) {
    fun hConstraintAt(r: Int, c: Int): EdgeConstraint = hConstraints[r * (size - 1) + c]
    fun vConstraintAt(r: Int, c: Int): EdgeConstraint = vConstraints[r * size + c]
}

object SunMoonGenerator {

    private val validRowsCache = mutableMapOf<Int, IntArray>()

    private fun validRows(size: Int): IntArray = validRowsCache.getOrPut(size) {
        val half = size / 2
        val list = mutableListOf<Int>()
        val maxMask = 1 shl size
        for (mask in 0 until maxMask) {
            if (Integer.bitCount(mask) != half) continue
            var ok = true
            for (c in 0 until size - 2) {
                val b0 = (mask shr c) and 1
                val b1 = (mask shr (c + 1)) and 1
                val b2 = (mask shr (c + 2)) and 1
                if (b0 == b1 && b1 == b2) {
                    ok = false
                    break
                }
            }
            if (ok) list.add(mask)
        }
        list.toIntArray()
    }

    fun generateForMode(mode: PuzzleMode): SunMoonPuzzle {
        val (size, tier) = when (mode) {
            is PuzzleMode.Daily -> if (DailyCalendar.isWeekend(mode.epochDay)) 8 to 2 else 6 to 1
            is PuzzleMode.Journey -> when {
                mode.level <= 20 -> 6 to 0
                mode.level <= 38 -> 6 to 1
                else -> 8 to 2
            }
            is PuzzleMode.Random -> when {
                mode.difficulty.startsWith("Easy") -> 6 to 0
                mode.difficulty.startsWith("Medium") -> 6 to 1
                else -> 8 to 2
            }
        }
        val salt = when (mode) {
            is PuzzleMode.Daily -> mode.epochDay * 211L
            is PuzzleMode.Journey -> mode.level * 1301L + 19L
            is PuzzleMode.Random -> mode.seed
        }
        return generate(size, tier, DailyCalendar.deterministicSeed(GameType.SUN_MOON, salt))
    }

    fun generate(size: Int, difficultyTier: Int, seed: Long): SunMoonPuzzle {
        val rng = Random(seed)
        val solution = generateCompleteGrid(size, rng)
        val total = size * size
        val hTotal = size * (size - 1)
        val vTotal = (size - 1) * size

        val givens = IntArray(total) { -1 }
        val hCons = Array(hTotal) { EdgeConstraint.NONE }
        val vCons = Array(vTotal) { EdgeConstraint.NONE }

        // Start with target density of clues matching Tango feel: mix of icons and '=' / '×'
        val targetGivens = when {
            size == 6 && difficultyTier == 0 -> rng.nextInt(9, 13)
            size == 6 -> rng.nextInt(5, 9)
            else -> rng.nextInt(12, 17)
        }
        val targetConstraints = when {
            size == 6 && difficultyTier == 0 -> rng.nextInt(9, 13)
            size == 6 -> rng.nextInt(7, 11)
            else -> rng.nextInt(14, 20)
        }

        // Seed every cell and every edge first, then prune down toward target keeping uniqueness == 1
        for (i in 0 until total) givens[i] = solution[i]
        for (r in 0 until size) {
            for (c in 0 until size - 1) {
                val same = solution[r * size + c] == solution[r * size + c + 1]
                hCons[r * (size - 1) + c] = if (same) EdgeConstraint.SAME else EdgeConstraint.OPPOSITE
            }
        }
        for (r in 0 until size - 1) {
            for (c in 0 until size) {
                val same = solution[r * size + c] == solution[(r + 1) * size + c]
                vCons[r * size + c] = if (same) EdgeConstraint.SAME else EdgeConstraint.OPPOSITE
            }
        }

        // Build interleaved removal order (cells and constraints)
        val clues = mutableListOf<Pair<Int, Int>>() // type (0=cell, 1=h, 2=v), index
        for (i in 0 until total) clues.add(0 to i)
        for (i in 0 until hTotal) clues.add(1 to i)
        for (i in 0 until vTotal) clues.add(2 to i)
        clues.shuffle(rng)

        var currentGivens = total
        var currentConstraints = hTotal + vTotal

        for ((kind, idx) in clues) {
            when (kind) {
                0 -> {
                    if (currentGivens <= targetGivens) continue
                    val prev = givens[idx]
                    givens[idx] = -1
                    if (countSolutions(size, givens, hCons, vCons, limit = 2) == 1) {
                        currentGivens--
                    } else {
                        givens[idx] = prev
                    }
                }
                1 -> {
                    if (currentConstraints <= targetConstraints) continue
                    val prev = hCons[idx]
                    hCons[idx] = EdgeConstraint.NONE
                    if (countSolutions(size, givens, hCons, vCons, limit = 2) == 1) {
                        currentConstraints--
                    } else {
                        hCons[idx] = prev
                    }
                }
                else -> {
                    if (currentConstraints <= targetConstraints) continue
                    val prev = vCons[idx]
                    vCons[idx] = EdgeConstraint.NONE
                    if (countSolutions(size, givens, hCons, vCons, limit = 2) == 1) {
                        currentConstraints--
                    } else {
                        vCons[idx] = prev
                    }
                }
            }
        }

        return SunMoonPuzzle(size, givens, hCons, vCons, solution)
    }

    private fun generateCompleteGrid(size: Int, rng: Random): IntArray {
        val rows = validRows(size)
        val half = size / 2
        val chosen = IntArray(size)
        val onesInCol = IntArray(size)

        fun backtrack(r: Int): Boolean {
            if (r == size) return true
            val order = rows.toMutableList()
            order.shuffle(rng)
            val remainingAfter = size - 1 - r
            for (mask in order) {
                var ok = true
                for (c in 0 until size) {
                    val bit = (mask shr c) and 1
                    val nextOnes = onesInCol[c] + bit
                    if (nextOnes > half || nextOnes + remainingAfter < half) {
                        ok = false
                        break
                    }
                    if (r >= 2) {
                        val b1 = (chosen[r - 1] shr c) and 1
                        val b2 = (chosen[r - 2] shr c) and 1
                        if (bit == b1 && b1 == b2) {
                            ok = false
                            break
                        }
                    }
                }
                if (!ok) continue
                chosen[r] = mask
                for (c in 0 until size) onesInCol[c] += (mask shr c) and 1
                if (backtrack(r + 1)) return true
                for (c in 0 until size) onesInCol[c] -= (mask shr c) and 1
            }
            return false
        }

        backtrack(0)
        return IntArray(size * size) { idx ->
            val r = idx / size
            val c = idx % size
            (chosen[r] shr c) and 1
        }
    }

    fun countSolutions(
        size: Int,
        givens: IntArray,
        hCons: Array<EdgeConstraint>,
        vCons: Array<EdgeConstraint>,
        limit: Int = 2,
    ): Int {
        val allRows = validRows(size)
        val half = size / 2

        // Pre-filter candidate bitmasks per row using givens & horizontal edge clues
        val candidatesPerRow = Array(size) { r ->
            allRows.filter { mask ->
                var ok = true
                for (c in 0 until size) {
                    val bit = (mask shr c) and 1
                    val g = givens[r * size + c]
                    if (g != -1 && g != bit) {
                        ok = false
                        break
                    }
                    if (c < size - 1) {
                        val cons = hCons[r * (size - 1) + c]
                        if (cons != EdgeConstraint.NONE) {
                            val nextBit = (mask shr (c + 1)) and 1
                            if (cons == EdgeConstraint.SAME && bit != nextBit) {
                                ok = false
                                break
                            }
                            if (cons == EdgeConstraint.OPPOSITE && bit == nextBit) {
                                ok = false
                                break
                            }
                        }
                    }
                }
                ok
            }.toIntArray()
        }

        val chosen = IntArray(size)
        val onesInCol = IntArray(size)
        var solutions = 0

        fun backtrack(r: Int) {
            if (solutions >= limit) return
            if (r == size) {
                solutions++
                return
            }
            val remainingAfter = size - 1 - r
            val cands = candidatesPerRow[r]
            for (i in cands.indices) {
                val mask = cands[i]
                var ok = true
                for (c in 0 until size) {
                    val bit = (mask shr c) and 1
                    val nextOnes = onesInCol[c] + bit
                    if (nextOnes > half || nextOnes + remainingAfter < half) {
                        ok = false
                        break
                    }
                    if (r >= 1) {
                        val prevBit = (chosen[r - 1] shr c) and 1
                        val vCon = vCons[(r - 1) * size + c]
                        if (vCon == EdgeConstraint.SAME && prevBit != bit) {
                            ok = false
                            break
                        }
                        if (vCon == EdgeConstraint.OPPOSITE && prevBit == bit) {
                            ok = false
                            break
                        }
                    }
                    if (r >= 2) {
                        val b1 = (chosen[r - 1] shr c) and 1
                        val b2 = (chosen[r - 2] shr c) and 1
                        if (bit == b1 && b1 == b2) {
                            ok = false
                            break
                        }
                    }
                }
                if (!ok) continue
                chosen[r] = mask
                for (c in 0 until size) onesInCol[c] += (mask shr c) and 1
                backtrack(r + 1)
                for (c in 0 until size) onesInCol[c] -= (mask shr c) and 1
                if (solutions >= limit) return
            }
        }

        backtrack(0)
        return solutions
    }
}
