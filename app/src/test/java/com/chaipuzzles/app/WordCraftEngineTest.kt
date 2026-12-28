package com.chaipuzzles.app

import com.chaipuzzles.app.engine.wordcraft.LetterState
import com.chaipuzzles.app.engine.wordcraft.SubmitWordOutcome
import com.chaipuzzles.app.engine.wordcraft.WordCraftEngine
import com.chaipuzzles.app.engine.wordcraft.WordCraftStatus
import com.chaipuzzles.app.engine.wordcraft.WordDictionary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WordCraftEngineTest {

    @Test
    fun answersListIsRichAndValid() {
        val answers = WordDictionary.ANSWERS
        assertTrue("Expected >= 350 answers, got ${answers.size}", answers.size >= 350)
        assertEquals("Answers must be unique", answers.size, answers.toSet().size)
        for (w in answers) {
            assertEquals("Word must be 5 chars: $w", 5, w.length)
            assertTrue("Word must be uppercase A-Z: $w", w.all { it in 'A'..'Z' })
        }

        val assetFile = File("src/main/assets/words_5.txt")
        assertTrue("words_5.txt should exist at ${assetFile.absolutePath}", assetFile.exists())
        val dict = assetFile.readLines().map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        assertTrue("Expected >= 4000 dictionary words, got ${dict.size}", dict.size >= 4000)

        val missing = answers.filter { it !in dict }
        assertTrue("All answers must be in words_5.txt, missing: $missing", missing.isEmpty())
    }

    @Test
    fun duplicateLetterEvaluationMatchesWordleRules() {
        // Target: ABBEY, Guess: KEBAB
        // K: absent, E: present, B(2): correct, A: present, B(4): present
        val r1 = WordCraftEngine.evaluateGuess("KEBAB", "ABBEY")
        assertEquals(
            listOf(LetterState.ABSENT, LetterState.PRESENT, LetterState.CORRECT, LetterState.PRESENT, LetterState.PRESENT),
            r1.states,
        )

        // Target: CRANE, Guess: EERIE -> only one E should light up
        val r2 = WordCraftEngine.evaluateGuess("EERIE", "CRANE")
        assertEquals(
            listOf(LetterState.ABSENT, LetterState.ABSENT, LetterState.PRESENT, LetterState.ABSENT, LetterState.CORRECT),
            r2.states,
        )

        // Exact match
        val r3 = WordCraftEngine.evaluateGuess("SPICE", "SPICE")
        assertTrue(r3.states.all { it == LetterState.CORRECT })
    }

    @Test
    fun engineFlowAndShareBlock() {
        val engine = WordCraftEngine("MANGO", 0, setOf("CRANE", "MANGO"))
        "CRA".forEach { engine.typeLetter(it) }
        assertEquals(SubmitWordOutcome.TOO_SHORT, engine.submitGuess())
        "NE".forEach { engine.typeLetter(it) }
        assertEquals(SubmitWordOutcome.ACCEPTED, engine.submitGuess())
        assertEquals(WordCraftStatus.PLAYING, engine.status)

        "MANGO".forEach { engine.typeLetter(it) }
        assertEquals(SubmitWordOutcome.ACCEPTED, engine.submitGuess())
        assertEquals(WordCraftStatus.WON, engine.status)
        val share = engine.buildShareBlock()
        assertTrue(share.contains("🟩🟩🟩🟩🟩"))
    }
}
