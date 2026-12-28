package com.chaipuzzles.app

import com.chaipuzzles.app.engine.sudoku.SudokuEngine
import com.chaipuzzles.app.engine.sudoku.SudokuGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuGeneratorTest {

    @Test
    fun generates20UniqueValidSudokuPuzzles() {
        val specs = listOf(
            Triple(6, 2, 17),
            Triple(6, 2, 13),
            Triple(9, 3, 40),
            Triple(9, 3, 32),
            Triple(9, 3, 27),
        )
        for (i in 0 until 20) {
            val (size, boxR, target) = specs[i % specs.size]
            val boxC = 3
            val p = SudokuGenerator.generate(size, boxR, boxC, target, "Test", seed = 3000L + i * 97L)

            // Verify solution rows, cols, boxes contain 1..size
            val fullSet = (1..size).toSet()
            for (r in 0 until size) {
                assertEquals(fullSet, (0 until size).map { c -> p.solution[r * size + c] }.toSet())
            }
            for (c in 0 until size) {
                assertEquals(fullSet, (0 until size).map { r -> p.solution[r * size + c] }.toSet())
            }
            val boxes = (0 until size * size).groupBy { idx -> p.boxIndex(idx / size, idx % size) }
            for ((_, cells) in boxes) {
                assertEquals(fullSet, cells.map { p.solution[it] }.toSet())
            }

            // Uniqueness == 1
            val count = SudokuGenerator.countSolutions(size, boxR, boxC, p.givens, limit = 2)
            assertEquals("Sudoku size=$size i=$i must be unique", 1, count)
        }
    }

    @Test
    fun notesAutoStripWhenDigitPlaced() {
        val p = SudokuGenerator.generate(6, 2, 3, 16, "Mini", seed = 77L)
        val engine = SudokuEngine(p)
        val empties = (0 until 36).filter { p.givens[it] == 0 }
        val first = empties.first()
        val peer = empties.firstOrNull { it != first && it / 6 == first / 6 } ?: return
        val digit = p.solution[first]

        engine.notesMode = true
        engine.selectCell(peer)
        engine.enterDigit(digit)
        assertTrue(engine.hasNote(peer, digit))

        engine.notesMode = false
        engine.selectCell(first)
        engine.enterDigit(digit)
        assertTrue("Peer note should auto-strip", !engine.hasNote(peer, digit))
    }
}
