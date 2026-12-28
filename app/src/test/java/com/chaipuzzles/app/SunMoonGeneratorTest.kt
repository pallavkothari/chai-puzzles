package com.chaipuzzles.app

import com.chaipuzzles.app.engine.sunmoon.EdgeConstraint
import com.chaipuzzles.app.engine.sunmoon.SunMoonGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SunMoonGeneratorTest {

    @Test
    fun generates20UniqueValidSunMoonPuzzles() {
        val specs = listOf(6 to 0, 6 to 1, 8 to 2)
        for (i in 0 until 20) {
            val (size, tier) = specs[i % specs.size]
            val p = SunMoonGenerator.generate(size, tier, seed = 5000L + i * 73L)
            val half = size / 2

            // Validate row/col balance & no 3-in-a-row
            for (r in 0 until size) {
                val rowVals = (0 until size).map { c -> p.solution[r * size + c] }
                assertEquals(half, rowVals.count { it == 0 })
                assertEquals(half, rowVals.count { it == 1 })
                for (c in 0 until size - 2) {
                    assertTrue(!(rowVals[c] == rowVals[c + 1] && rowVals[c + 1] == rowVals[c + 2]))
                }
            }
            for (c in 0 until size) {
                val colVals = (0 until size).map { r -> p.solution[r * size + c] }
                assertEquals(half, colVals.count { it == 0 })
                assertEquals(half, colVals.count { it == 1 })
                for (r in 0 until size - 2) {
                    assertTrue(!(colVals[r] == colVals[r + 1] && colVals[r + 1] == colVals[r + 2]))
                }
            }
            // Validate edge constraints match solution
            for (r in 0 until size) {
                for (c in 0 until size - 1) {
                    val con = p.hConstraintAt(r, c)
                    val eq = p.solution[r * size + c] == p.solution[r * size + c + 1]
                    if (con == EdgeConstraint.SAME) assertTrue(eq)
                    if (con == EdgeConstraint.OPPOSITE) assertTrue(!eq)
                }
            }
            for (r in 0 until size - 1) {
                for (c in 0 until size) {
                    val con = p.vConstraintAt(r, c)
                    val eq = p.solution[r * size + c] == p.solution[(r + 1) * size + c]
                    if (con == EdgeConstraint.SAME) assertTrue(eq)
                    if (con == EdgeConstraint.OPPOSITE) assertTrue(!eq)
                }
            }

            // Uniqueness == 1
            val count = SunMoonGenerator.countSolutions(size, p.givens, p.hConstraints, p.vConstraints, limit = 2)
            assertEquals("SunMoon size=$size i=$i must be unique", 1, count)
        }
    }
}
