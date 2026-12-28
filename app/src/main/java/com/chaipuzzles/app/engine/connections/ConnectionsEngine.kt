package com.chaipuzzles.app.engine.connections

import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import kotlin.random.Random

enum class ConnectionsStatus {
    PLAYING,
    WON,
    LOST,
}

enum class ConnectionsGuessOutcome {
    SOLVED_GROUP,
    ONE_AWAY,
    WRONG,
    ALREADY_GUESSED,
    NEED_FOUR,
    GAME_OVER,
}

data class ConnectionsSubmitResult(
    val outcome: ConnectionsGuessOutcome,
    val solvedGroup: ConnectionGroup? = null,
)

class ConnectionsEngine(
    val puzzle: ConnectionsPuzzle,
    shuffleSeed: Long = puzzle.id.hashCode().toLong(),
    val maxMistakes: Int = 4,
) {
    private val wordToTier: Map<String, Int> = puzzle.groups
        .flatMap { g -> g.words.map { it to g.tier } }
        .toMap()

    private val _remainingWords = puzzle.allWords.shuffled(Random(shuffleSeed)).toMutableList()
    val remainingWords: List<String> get() = _remainingWords

    private val _selectedWords = linkedSetOf<String>()
    val selectedWords: Set<String> get() = _selectedWords

    private val _solvedGroups = mutableListOf<ConnectionGroup>()
    val solvedGroups: List<ConnectionGroup> get() = _solvedGroups

    private val _guessHistory = mutableListOf<List<Int>>() // list of 4 tier ints per guess
    val guessHistory: List<List<Int>> get() = _guessHistory

    private val seenGuesses = mutableSetOf<Set<String>>()

    var mistakes: Int = 0
        private set

    var hintsUsed: Int = 0
        private set

    private val _hintedWords = mutableSetOf<String>()
    val hintedWords: Set<String> get() = _hintedWords

    var status: ConnectionsStatus = ConnectionsStatus.PLAYING
        private set

    val mistakesRemaining: Int get() = (maxMistakes - mistakes).coerceAtLeast(0)

    fun toggleSelect(word: String): Boolean {
        if (status != ConnectionsStatus.PLAYING || word !in _remainingWords) return false
        return if (word in _selectedWords) {
            _selectedWords.remove(word)
            true
        } else if (_selectedWords.size < 4) {
            _selectedWords.add(word)
            true
        } else {
            false
        }
    }

    fun deselectAll() {
        _selectedWords.clear()
    }

    fun shuffleRemaining(seed: Long = System.nanoTime()) {
        _remainingWords.shuffle(Random(seed))
    }

    fun submitSelection(): ConnectionsSubmitResult {
        if (status != ConnectionsStatus.PLAYING) {
            return ConnectionsSubmitResult(ConnectionsGuessOutcome.GAME_OVER)
        }
        if (_selectedWords.size != 4) {
            return ConnectionsSubmitResult(ConnectionsGuessOutcome.NEED_FOUR)
        }

        val guessSet = _selectedWords.toSet()
        if (guessSet in seenGuesses) {
            return ConnectionsSubmitResult(ConnectionsGuessOutcome.ALREADY_GUESSED)
        }
        seenGuesses.add(guessSet)

        // Record tier grid row for WhatsApp sharing
        _guessHistory.add(_selectedWords.map { wordToTier[it] ?: 0 })

        val unsolved = puzzle.groups.filter { it !in _solvedGroups }
        val exactMatch = unsolved.firstOrNull { it.words.toSet() == guessSet }
        if (exactMatch != null) {
            _solvedGroups.add(exactMatch)
            _remainingWords.removeAll(exactMatch.words)
            _hintedWords.removeAll(exactMatch.words.toSet())
            _selectedWords.clear()
            if (_solvedGroups.size == puzzle.groups.size) {
                status = ConnectionsStatus.WON
            }
            return ConnectionsSubmitResult(ConnectionsGuessOutcome.SOLVED_GROUP, exactMatch)
        }

        val oneAway = unsolved.any { group ->
            group.words.count { it in guessSet } == 3
        }

        mistakes += 1
        if (mistakes >= maxMistakes) {
            status = ConnectionsStatus.LOST
            // Reveal remaining groups in tier order
            unsolved.sortedBy { it.tier }.forEach { _solvedGroups.add(it) }
            _remainingWords.clear()
            _selectedWords.clear()
        }

        return ConnectionsSubmitResult(
            if (oneAway) ConnectionsGuessOutcome.ONE_AWAY else ConnectionsGuessOutcome.WRONG
        )
    }

    /** Highlights 2 words belonging to the easiest unsolved group. */
    fun useHint(): List<String> {
        if (status != ConnectionsStatus.PLAYING) return emptyList()
        val nextGroup = puzzle.groups
            .filter { it !in _solvedGroups }
            .minByOrNull { it.tier } ?: return emptyList()
        val pair = nextGroup.words.take(2)
        _hintedWords.clear()
        _hintedWords.addAll(pair)
        _selectedWords.clear()
        _selectedWords.addAll(pair)
        hintsUsed += 1
        return pair
    }

    fun buildShareBlock(): String = _guessHistory.joinToString("\n") { row ->
        row.joinToString("") { tier ->
            when (tier) {
                0 -> "🟨"
                1 -> "🟩"
                2 -> "🟦"
                else -> "🟪"
            }
        }
    }

    fun rankTitle(): String = when {
        status != ConnectionsStatus.WON -> "Tricky Connections!"
        mistakes == 0 && hintsUsed == 0 -> "Spotless Connections"
        mistakes == 1 -> "Sharp Eye"
        mistakes == 2 -> "Nicely Connected"
        else -> "Close Call!"
    }

    companion object {
        fun forMode(mode: PuzzleMode): ConnectionsPuzzle = when (mode) {
            is PuzzleMode.Journey -> {
                val idx = (mode.level - 1).coerceIn(0, ConnectionsBank.JOURNEY_PUZZLES.lastIndex)
                ConnectionsBank.JOURNEY_PUZZLES[idx]
            }
            is PuzzleMode.Daily -> {
                val seed = DailyCalendar.deterministicSeed(GameType.CONNECTIONS, mode.epochDay)
                if (mode.dayNumber <= ConnectionsBank.JOURNEY_PUZZLES.size && mode.dayNumber % 2 == 1) {
                    val idx = (mode.dayNumber * 7 + 3) % ConnectionsBank.JOURNEY_PUZZLES.size
                    ConnectionsBank.JOURNEY_PUZZLES[idx]
                } else {
                    ConnectionsBank.generateRemixPuzzle(seed)
                }
            }
            is PuzzleMode.Random -> {
                val seed = DailyCalendar.deterministicSeed(GameType.CONNECTIONS, mode.seed)
                ConnectionsBank.generateRemixPuzzle(seed)
            }
        }
    }
}
