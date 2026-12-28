package com.chaipuzzles.app

import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.share.ShareFormatter
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareFormatterTest {

    @Test
    fun formatsEveryGameAndDailyScorecard() {
        for (gt in GameType.entries) {
            val res = GameResult(
                gameType = gt,
                mode = PuzzleMode.Daily(20815L, 2),
                won = true,
                elapsedSeconds = 78,
                attemptsUsed = if (gt == GameType.WORDCRAFT) 4 else 0,
                maxAttempts = if (gt == GameType.WORDCRAFT) 6 else 0,
                streakAfter = 5,
                shareVisualBlock = "🟩🟨⬜⬜🟩\n🟩🟩🟩🟩🟩",
                rankTitle = "Splendid",
            )
            val text = ShareFormatter.formatGameResult(res)
            assertTrue(text.contains("Chai Puzzles"))
            assertTrue(text.contains(gt.title))
            assertTrue(text.contains("Daily #2"))
            assertTrue(text.contains("🔥5 streak"))
            assertTrue(text.contains("1:18"))
        }

        val card = ShareFormatter.formatDailyScorecard(
            dateLabel = "28 Dec",
            summaries = mapOf(
                GameType.WORDCRAFT to "4/6",
                GameType.QUEENS to "1:12 ✨",
            ),
            globalStreak = 4,
        )
        assertTrue(card.contains("Solved *2/6*"))
        assertTrue(card.contains("4/6"))
        assertTrue(card.contains("1:12 ✨"))
        assertTrue(card.contains("🔥4 day streak"))
    }
}
