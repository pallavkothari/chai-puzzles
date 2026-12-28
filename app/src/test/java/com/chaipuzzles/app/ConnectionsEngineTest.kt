package com.chaipuzzles.app

import com.chaipuzzles.app.engine.connections.ConnectionsBank
import com.chaipuzzles.app.engine.connections.ConnectionsEngine
import com.chaipuzzles.app.engine.connections.ConnectionsGuessOutcome
import com.chaipuzzles.app.engine.connections.ConnectionsStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionsEngineTest {

    @Test
    fun allThirtyHandcraftedPuzzlesAreValid() {
        assertEquals(30, ConnectionsBank.JOURNEY_PUZZLES.size)
        for (p in ConnectionsBank.JOURNEY_PUZZLES) {
            assertEquals("Puzzle ${p.id} must have 4 groups", 4, p.groups.size)
            assertEquals("Puzzle ${p.id} must have tiers 0..3", setOf(0, 1, 2, 3), p.groups.map { it.tier }.toSet())
            val words = p.allWords
            assertEquals("Puzzle ${p.id} must have 16 words", 16, words.size)
            assertEquals("Puzzle ${p.id} words must be unique", 16, words.toSet().size)
        }
    }

    @Test
    fun remixGeneratorProduces100CleanPuzzles() {
        for (seed in 1L..100L) {
            val p = ConnectionsBank.generateRemixPuzzle(seed * 7919L)
            assertEquals(4, p.groups.size)
            assertEquals(setOf(0, 1, 2, 3), p.groups.map { it.tier }.toSet())
            assertEquals("Seed $seed must have 16 unique words", 16, p.allWords.toSet().size)
        }
    }

    @Test
    fun oneAwayAndDuplicateGuessProtection() {
        val puzzle = ConnectionsBank.JOURNEY_PUZZLES.first()
        val engine = ConnectionsEngine(puzzle, shuffleSeed = 1L)

        // Pick 3 from group 0 + 1 from group 1
        engine.toggleSelect(puzzle.groups[0].words[0])
        engine.toggleSelect(puzzle.groups[0].words[1])
        engine.toggleSelect(puzzle.groups[0].words[2])
        engine.toggleSelect(puzzle.groups[1].words[0])

        val first = engine.submitSelection()
        assertEquals(ConnectionsGuessOutcome.ONE_AWAY, first.outcome)
        assertEquals(1, engine.mistakes)

        // Submitting the exact same 4 words again does NOT deduct a second mistake
        val dup = engine.submitSelection()
        assertEquals(ConnectionsGuessOutcome.ALREADY_GUESSED, dup.outcome)
        assertEquals(1, engine.mistakes)

        // Solve all 4 groups
        engine.deselectAll()
        for (g in puzzle.groups) {
            g.words.forEach { engine.toggleSelect(it) }
            assertEquals(ConnectionsGuessOutcome.SOLVED_GROUP, engine.submitSelection().outcome)
        }
        assertEquals(ConnectionsStatus.WON, engine.status)
        assertTrue(engine.buildShareBlock().contains("🟨🟨🟨🟨"))
    }
}
