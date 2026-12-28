package com.chaipuzzles.app.engine.wordcraft

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.random.Random

enum class LetterState(val priority: Int) {
    UNUSED(0),
    ABSENT(1),
    PRESENT(2),
    CORRECT(3),
}

data class EvaluatedGuess(
    val word: String,
    val states: List<LetterState>,
)

enum class WordCraftStatus {
    PLAYING,
    WON,
    LOST,
}

enum class SubmitWordOutcome {
    ACCEPTED,
    TOO_SHORT,
    NOT_IN_LIST,
    GAME_OVER,
}

class WordCraftEngine(
    val targetWord: String,
    val answerIndex: Int,
    private val validGuesses: Set<String>,
    val maxAttempts: Int = 6,
) {
    val target: String = targetWord.uppercase()
    private val _guesses = mutableListOf<EvaluatedGuess>()
    val guesses: List<EvaluatedGuess> get() = _guesses

    var currentInput: String = ""
        private set

    var status: WordCraftStatus = WordCraftStatus.PLAYING
        private set

    var hintsUsed: Int = 0
        private set

    private val _revealedHints = linkedMapOf<Int, Char>()
    val revealedHints: Map<Int, Char> get() = _revealedHints

    private val _keyStates = mutableMapOf<Char, LetterState>()
    val keyStates: Map<Char, LetterState> get() = _keyStates

    fun typeLetter(ch: Char): Boolean {
        if (status != WordCraftStatus.PLAYING) return false
        val upper = ch.uppercaseChar()
        if (upper !in 'A'..'Z' || currentInput.length >= 5) return false
        currentInput += upper
        return true
    }

    fun backspace(): Boolean {
        if (status != WordCraftStatus.PLAYING || currentInput.isEmpty()) return false
        currentInput = currentInput.dropLast(1)
        return true
    }

    fun submitGuess(): SubmitWordOutcome {
        if (status != WordCraftStatus.PLAYING) return SubmitWordOutcome.GAME_OVER
        if (currentInput.length < 5) return SubmitWordOutcome.TOO_SHORT
        val guess = currentInput.uppercase()
        if (guess !in validGuesses && guess != target) return SubmitWordOutcome.NOT_IN_LIST

        val evaluated = evaluateGuess(guess, target)
        _guesses.add(evaluated)
        for (i in 0 until 5) {
            val c = guess[i]
            val st = evaluated.states[i]
            val existing = _keyStates[c] ?: LetterState.UNUSED
            if (st.priority > existing.priority) {
                _keyStates[c] = st
            }
        }
        currentInput = ""

        if (guess == target) {
            status = WordCraftStatus.WON
        } else if (_guesses.size >= maxAttempts) {
            status = WordCraftStatus.LOST
        }
        return SubmitWordOutcome.ACCEPTED
    }

    /** Reveals one exact position not yet guessed green or hinted (max 2 hints). */
    fun useHint(): Pair<Int, Char>? {
        if (status != WordCraftStatus.PLAYING || hintsUsed >= 2) return null
        val solvedIndices = mutableSetOf<Int>()
        for (g in _guesses) {
            for (i in 0 until 5) {
                if (g.states[i] == LetterState.CORRECT) solvedIndices.add(i)
            }
        }
        val candidates = (0 until 5).filter { it !in solvedIndices && it !in _revealedHints }
        if (candidates.isEmpty()) return null
        val idx = candidates.first()
        val ch = target[idx]
        _revealedHints[idx] = ch
        hintsUsed += 1
        return idx to ch
    }

    fun buildShareBlock(): String = _guesses.joinToString("\n") { g ->
        g.states.joinToString("") { st ->
            when (st) {
                LetterState.CORRECT -> "🟩"
                LetterState.PRESENT -> "🟨"
                else -> "⬜"
            }
        }
    }

    fun rankTitle(): String = when {
        status != WordCraftStatus.WON -> "The word was $target"
        _guesses.size == 1 -> "Pure Genius"
        _guesses.size == 2 -> "Magnificent"
        _guesses.size == 3 -> "Impressive"
        _guesses.size == 4 -> "Splendid"
        _guesses.size == 5 -> "Great"
        else -> "Phew!"
    }

    companion object {
        /** Exact two-pass Wordle scoring handling duplicate letters accurately. */
        fun evaluateGuess(guessRaw: String, targetRaw: String): EvaluatedGuess {
            val guess = guessRaw.uppercase()
            val target = targetRaw.uppercase()
            val result = MutableList(5) { LetterState.ABSENT }
            val remainingCounts = IntArray(26)

            for (i in 0 until 5) {
                if (guess[i] == target[i]) {
                    result[i] = LetterState.CORRECT
                } else {
                    remainingCounts[target[i] - 'A']++
                }
            }
            for (i in 0 until 5) {
                if (result[i] == LetterState.CORRECT) continue
                val idx = guess[i] - 'A'
                if (idx in 0..25 && remainingCounts[idx] > 0) {
                    result[i] = LetterState.PRESENT
                    remainingCounts[idx]--
                }
            }
            return EvaluatedGuess(guess, result)
        }

        private val journeyOrder: List<Int> by lazy {
            WordDictionary.ANSWERS.indices.shuffled(Random(20261227L))
        }

        fun pickAnswerForMode(
            mode: PuzzleMode,
            playedRandomIndices: Set<Int> = emptySet(),
        ): Pair<Int, String> {
            val answers = WordDictionary.ANSWERS
            val size = answers.size
            val index = when (mode) {
                is PuzzleMode.Daily -> ((mode.dayNumber * 137 + 29) % size + size) % size
                is PuzzleMode.Journey -> journeyOrder[(mode.level - 1).coerceIn(0, journeyOrder.lastIndex)]
                is PuzzleMode.Random -> {
                    val rng = Random(DailyCalendar.deterministicSeed(GameType.WORDCRAFT, mode.seed))
                    val available = answers.indices.filter { it !in playedRandomIndices }
                    if (available.isNotEmpty()) available[rng.nextInt(available.size)]
                    else rng.nextInt(size)
                }
            }
            return index to answers[index]
        }
    }
}
