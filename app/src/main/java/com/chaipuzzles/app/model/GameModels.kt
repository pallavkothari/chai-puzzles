package com.chaipuzzles.app.model

enum class GameType(
    val title: String,
    val tagline: String,
    val journeyCount: Int,
    val accentHex: Long,
    val lightTintHex: Long,
    val darkTintHex: Long,
    val difficultyOptions: List<String>,
) {
    WORDCRAFT(
        title = "WordCraft",
        tagline = "5-letter word play",
        journeyCount = 120,
        accentHex = 0xFF538D4E,
        lightTintHex = 0xFFEDF4EC,
        darkTintHex = 0xFF202A1F,
        difficultyOptions = listOf("Classic"),
    ),
    CONNECTIONS(
        title = "Connections",
        tagline = "Group 4 linked words",
        journeyCount = 30,
        accentHex = 0xFFC49328,
        lightTintHex = 0xFFFBF5E4,
        darkTintHex = 0xFF2B251A,
        difficultyOptions = listOf("Remix"),
    ),
    QUEENS(
        title = "Queens",
        tagline = "Color-region crown logic",
        journeyCount = 50,
        accentHex = 0xFF7B5EA7,
        lightTintHex = 0xFFF2EEF8,
        darkTintHex = 0xFF26202F,
        difficultyOptions = listOf("5×5", "6×6", "7×7", "8×8"),
    ),
    SUN_MOON(
        title = "Sun & Moon",
        tagline = "Balanced binary grid",
        journeyCount = 50,
        accentHex = 0xFFD48A28,
        lightTintHex = 0xFFFBF2E6,
        darkTintHex = 0xFF2D2418,
        difficultyOptions = listOf("Easy 6×6", "Medium 6×6", "Hard 8×8"),
    ),
    PATHWAY(
        title = "Pathway",
        tagline = "One continuous trail",
        journeyCount = 50,
        accentHex = 0xFFC85A32,
        lightTintHex = 0xFFFAEFE9,
        darkTintHex = 0xFF2D1F1B,
        difficultyOptions = listOf("5×5", "6×6", "7×7"),
    ),
    SUDOKU(
        title = "Sudoku",
        tagline = "Mini 6×6 & Classic 9×9",
        journeyCount = 60,
        accentHex = 0xFF3A6EA5,
        lightTintHex = 0xFFECF2F8,
        darkTintHex = 0xFF1A2430,
        difficultyOptions = listOf("Mini 6×6", "Easy 9×9", "Medium 9×9", "Hard 9×9"),
    ),
}

sealed class PuzzleMode {
    data class Daily(val epochDay: Long, val dayNumber: Int) : PuzzleMode()
    data class Journey(val level: Int) : PuzzleMode()
    data class Random(val seed: Long, val difficulty: String) : PuzzleMode()

    val shortLabel: String
        get() = when (this) {
            is Daily -> "Daily #$dayNumber"
            is Journey -> "Lv $level"
            is Random -> if (difficulty == "Classic" || difficulty == "Remix") "Random" else "Random · $difficulty"
        }

    val shareModeLabel: String
        get() = when (this) {
            is Daily -> "Daily #$dayNumber"
            is Journey -> "Level $level"
            is Random -> if (difficulty == "Classic" || difficulty == "Remix") "Random" else "Random · $difficulty"
        }

    val modeKey: String
        get() = when (this) {
            is Daily -> "daily_$epochDay"
            is Journey -> "journey_$level"
            is Random -> "random_${seed}_$difficulty"
        }
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

data class GameResult(
    val gameType: GameType,
    val mode: PuzzleMode,
    val won: Boolean,
    val elapsedSeconds: Int,
    val mistakes: Int = 0,
    val hintsUsed: Int = 0,
    val attemptsUsed: Int = 0,
    val maxAttempts: Int = 0,
    val streakAfter: Int = 0,
    val shareVisualBlock: String,
    val rankTitle: String,
    val subtitleNote: String = "",
)

data class GameProgress(
    val completedJourney: Set<Int> = emptySet(),
    val completedDailyDays: Set<Long> = emptySet(),
    val endlessWins: Int = 0,
    val bestTimeSeconds: Int? = null,
    val currentStreak: Int = 0,
    val lastWinEpochDay: Long = Long.MIN_VALUE,
) {
    fun nextJourneyLevel(maxLevel: Int): Int {
        for (lv in 1..maxLevel) {
            if (lv !in completedJourney) return lv
        }
        return maxLevel
    }
}

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins >= 60) {
        val hrs = mins / 60
        val remMins = mins % 60
        String.format("%d:%02d:%02d", hrs, remMins, secs)
    } else {
        String.format("%d:%02d", mins, secs)
    }
}
