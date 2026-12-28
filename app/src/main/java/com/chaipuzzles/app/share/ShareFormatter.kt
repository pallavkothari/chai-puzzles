package com.chaipuzzles.app.share

import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.formatDuration

object ShareFormatter {

    fun formatGameResult(result: GameResult): String {
        val header = "*☕ Chai Puzzles · ${result.gameType.title} ${result.mode.shareModeLabel}*"
        val parts = mutableListOf<String>()

        if (result.gameType == GameType.WORDCRAFT && result.maxAttempts > 0) {
            val score = if (result.won) "${result.attemptsUsed}/${result.maxAttempts}" else "X/${result.maxAttempts}"
            parts.add(score)
            parts.add("⏱ ${formatDuration(result.elapsedSeconds)}")
        } else if (result.gameType == GameType.CONNECTIONS) {
            parts.add(if (result.won) "${result.mistakes} mistake${if (result.mistakes == 1) "" else "s"}" else "Out of tries")
            parts.add("⏱ ${formatDuration(result.elapsedSeconds)}")
        } else {
            parts.add("⏱ ${formatDuration(result.elapsedSeconds)}")
            when {
                !result.won -> parts.add("Next time!")
                result.mistakes == 0 && result.hintsUsed == 0 -> parts.add("✨ Flawless!")
                result.hintsUsed > 0 -> parts.add("💡 ${result.hintsUsed} hint${if (result.hintsUsed == 1) "" else "s"}")
                else -> parts.add("${result.mistakes} slip${if (result.mistakes == 1) "" else "s"}")
            }
        }

        if (result.streakAfter > 0 && result.won) {
            parts.add("🔥${result.streakAfter} streak")
        }

        val metrics = parts.joinToString(" · ")
        val visual = result.shareVisualBlock.trim()
        val footer = if (result.won) {
            "_${result.rankTitle} · Play your daily brain stretch!_"
        } else {
            "_That was a tricky one — try again tomorrow!_"
        }

        return buildString {
            appendLine(header)
            appendLine(metrics)
            if (visual.isNotEmpty()) {
                appendLine()
                appendLine(visual)
            }
            if (result.subtitleNote.isNotBlank()) {
                appendLine(result.subtitleNote)
            }
            appendLine()
            append(footer)
        }
    }

    fun formatDailyScorecard(
        dateLabel: String,
        summaries: Map<GameType, String>,
        globalStreak: Int,
    ): String {
        val total = GameType.entries.size
        val done = summaries.size
        return buildString {
            appendLine("*☕ Chai Puzzles · Daily Mix ($dateLabel)*")
            val streakPart = if (globalStreak > 0) " · 🔥$globalStreak day streak" else ""
            appendLine("Solved *$done/$total*$streakPart")
            appendLine()
            for (gt in GameType.entries) {
                val summary = summaries[gt]
                val icon = gameEmoji(gt)
                if (summary != null) {
                    appendLine("$icon *${gt.title}:* $summary")
                } else {
                    appendLine("▫️ ${gt.title}: —")
                }
            }
            appendLine()
            append("_Sip some chai & keep the streak going!_")
        }
    }

    private fun gameEmoji(gameType: GameType): String = when (gameType) {
        GameType.WORDCRAFT -> "🟩"
        GameType.CONNECTIONS -> "🟨"
        GameType.QUEENS -> "👑"
        GameType.SUN_MOON -> "☀️"
        GameType.PATHWAY -> "🟠"
        GameType.SUDOKU -> "🟦"
    }
}
