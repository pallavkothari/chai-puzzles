package com.chaipuzzles.app

import com.chaipuzzles.app.engine.pathway.PathwayEngine
import com.chaipuzzles.app.engine.pathway.PathwayGenerator
import com.chaipuzzles.app.engine.pathway.PathwayStepResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PathwayGeneratorTest {

    @Test
    fun generates30ValidHamiltonianPathwayPuzzles() {
        val specs = listOf(5 to 0, 6 to 3, 7 to 5)
        for (i in 0 until 30) {
            val (size, walls) = specs[i % specs.size]
            val puzzle = PathwayGenerator.generate(size, walls, seed = 9000L + i * 41L)
            val total = size * size
            val sol = puzzle.solutionPath

            // Visits every cell once
            assertEquals(total, sol.size)
            assertEquals(total, sol.toSet().size)
            assertTrue(sol.all { it in 0 until total })

            // Every step is orthogonal and does not cross a wall
            for (k in 0 until total - 1) {
                val a = sol[k]
                val b = sol[k + 1]
                val dist = abs(a / size - b / size) + abs(a % size - b % size)
                assertEquals("Step $k must be orthogonal", 1, dist)
                assertTrue("Solution cannot cross wall", !puzzle.hasWallBetween(a, b))
            }

            // Waypoints strictly ascending along path
            assertEquals(1, puzzle.waypoints[sol.first()])
            assertEquals(puzzle.waypointCount, puzzle.waypoints[sol.last()])
            var expected = 1
            for (cell in sol) {
                val wp = puzzle.waypoints[cell]
                if (wp != null) {
                    assertEquals(expected, wp)
                    expected++
                }
            }
            assertEquals(puzzle.waypointCount + 1, expected)

            // Engine actually reaches WON when replaying the solution path
            val engine = PathwayEngine(puzzle)
            var last = PathwayStepResult.EXTENDED
            for (k in 1 until sol.size) {
                last = engine.tryExtendTo(sol[k])
            }
            assertEquals(PathwayStepResult.WON, last)
            assertTrue(engine.won)
        }
    }
}
