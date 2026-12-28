package com.chaipuzzles.app

import com.chaipuzzles.app.engine.queens.QueensEngine
import com.chaipuzzles.app.engine.queens.QueensGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class QueensGeneratorTest {

    @Test
    fun generates20UniqueContiguousQueensPuzzles() {
        val sizes = listOf(5, 6, 7, 8)
        for (size in sizes) {
            repeat(5) { idx ->
                val puzzle = QueensGenerator.generate(size, seed = size * 1000L + idx * 37L)
                // Check every cell assigned to 0..size-1
                assertEquals(size * size, puzzle.regions.size)
                assertTrue(puzzle.regions.all { it in 0 until size })
                // Check contiguity of every region via BFS
                for (reg in 0 until size) {
                    val cells = puzzle.regions.indices.filter { puzzle.regions[it] == reg }
                    assertTrue("Region $reg in size $size must be non-empty", cells.isNotEmpty())
                    val visited = mutableSetOf(cells.first())
                    val queue = ArrayDeque<Int>().apply { add(cells.first()) }
                    while (queue.isNotEmpty()) {
                        val cur = queue.removeFirst()
                        val r = cur / size
                        val c = cur % size
                        for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                            val nr = r + dr
                            val nc = c + dc
                            if (nr in 0 until size && nc in 0 until size) {
                                val nb = nr * size + nc
                                if (puzzle.regions[nb] == reg && visited.add(nb)) queue.add(nb)
                            }
                        }
                    }
                    assertEquals("Region $reg must be contiguous", cells.size, visited.size)
                }

                // Check solution validity
                val cols = puzzle.solutionCols
                assertEquals(size, cols.toSet().size)
                val regs = (0 until size).map { r -> puzzle.regionAt(r, cols[r]) }
                assertEquals(size, regs.toSet().size)
                for (r in 0 until size - 1) {
                    assertTrue(abs(cols[r] - cols[r + 1]) >= 2)
                }

                // Check uniqueness == 1
                val count = QueensGenerator.countSolutions(size, puzzle.regions, limit = 2)
                assertEquals("Queens size=$size idx=$idx must have unique solution", 1, count)
            }
        }
    }

    @Test
    fun autoMarkXTracksIndependentlyFromManualX() {
        val puzzle = QueensGenerator.generate(5, seed = 42L)
        val engine = QueensEngine(puzzle, autoMarkXInitial = true)
        val crownCell = puzzle.solutionCols[0] // row 0
        engine.tapCell(crownCell) // -> X
        engine.tapCell(crownCell) // -> CROWN
        assertEquals(1, engine.crownsPlaced())
        // Row 0 neighbor must be auto-marked X
        val otherCol = if (crownCell == 0) 1 else 0
        assertTrue(engine.isAutoXAt(otherCol))
        // Removing crown clears auto-X
        engine.tapCell(crownCell) // -> EMPTY
        assertEquals(0, engine.crownsPlaced())
        assertTrue(!engine.isAutoXAt(otherCol))
    }
}
