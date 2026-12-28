package com.chaipuzzles.app.data

import android.content.Context
import android.content.SharedPreferences
import com.chaipuzzles.app.model.GameProgress
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.model.ThemePreference
import com.chaipuzzles.app.model.formatDuration
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DailyCalendar {
    val LAUNCH_EPOCH_DAY: Long = LocalDate.of(2026, 12, 27).toEpochDay()

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun dayNumber(epochDay: Long): Int = maxOf(1, (epochDay - LAUNCH_EPOCH_DAY).toInt() + 1)

    fun todayMode(): PuzzleMode.Daily {
        val today = todayEpochDay()
        return PuzzleMode.Daily(today, dayNumber(today))
    }

    fun formattedHeaderDate(date: LocalDate = LocalDate.now()): String {
        val fmt = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.ENGLISH)
        return date.format(fmt).uppercase(Locale.ENGLISH)
    }

    fun formattedShortDate(date: LocalDate = LocalDate.now()): String {
        val fmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
        return date.format(fmt)
    }

    fun isWeekend(epochDay: Long): Boolean {
        val dow = LocalDate.ofEpochDay(epochDay).dayOfWeek.value
        return dow == 6 || dow == 7
    }

    /** SplitMix64 mixing so Daily and Journey levels are 100% deterministic & well-spread. */
    fun deterministicSeed(gameType: GameType, salt: Long): Long {
        var z = salt + (gameType.ordinal.toLong() + 1L) * -0x61c8864680b583ebL
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }
}

class ProgressStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("chai_puzzles_store", Context.MODE_PRIVATE)

    fun loadProgress(gameType: GameType): GameProgress {
        val raw = prefs.getString("progress_${gameType.name}", null) ?: return GameProgress()
        return try {
            val obj = JSONObject(raw)
            val journeySet = mutableSetOf<Int>()
            val jArr = obj.optJSONArray("journey") ?: JSONArray()
            for (i in 0 until jArr.length()) journeySet.add(jArr.getInt(i))

            val dailySet = mutableSetOf<Long>()
            val dArr = obj.optJSONArray("daily") ?: JSONArray()
            for (i in 0 until dArr.length()) dailySet.add(dArr.getLong(i))

            val best = if (obj.has("bestTime") && !obj.isNull("bestTime")) obj.getInt("bestTime") else null
            GameProgress(
                completedJourney = journeySet,
                completedDailyDays = dailySet,
                endlessWins = obj.optInt("endlessWins", 0),
                bestTimeSeconds = best,
                currentStreak = obj.optInt("streak", 0),
                lastWinEpochDay = obj.optLong("lastWinDay", Long.MIN_VALUE),
            )
        } catch (_: Exception) {
            GameProgress()
        }
    }

    fun loadAllProgress(): Map<GameType, GameProgress> =
        GameType.entries.associateWith { loadProgress(it) }

    fun loadTodaySummaries(epochDay: Long = DailyCalendar.todayEpochDay()): Map<GameType, String> {
        val raw = prefs.getString("daily_summary_$epochDay", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = linkedMapOf<GameType, String>()
            for (gt in GameType.entries) {
                if (obj.has(gt.name)) {
                    map[gt] = obj.getString(gt.name)
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun getGlobalStreak(): Int {
        val today = DailyCalendar.todayEpochDay()
        val lastDay = prefs.getLong("global_last_day", Long.MIN_VALUE)
        val streak = prefs.getInt("global_streak", 0)
        return when {
            lastDay == today || lastDay == today - 1 -> streak
            else -> 0
        }
    }

    fun recordResult(result: GameResult): Int {
        val gt = result.gameType
        val prev = loadProgress(gt)
        val today = DailyCalendar.todayEpochDay()
        val mode = result.mode

        val newJourney = prev.completedJourney.toMutableSet()
        val newDaily = prev.completedDailyDays.toMutableSet()
        var newEndless = prev.endlessWins
        var newBest = prev.bestTimeSeconds
        var newStreak = prev.currentStreak
        var newLastDay = prev.lastWinEpochDay

        if (result.won) {
            when (mode) {
                is PuzzleMode.Journey -> newJourney.add(mode.level)
                is PuzzleMode.Daily -> newDaily.add(mode.epochDay)
                is PuzzleMode.Random -> newEndless += 1
            }
            if (newBest == null || result.elapsedSeconds < newBest) {
                newBest = result.elapsedSeconds
            }
            if (newLastDay != today) {
                newStreak = if (newLastDay == today - 1) newStreak + 1 else 1
                newLastDay = today
            }
            updateGlobalStreak(today)
        } else if (mode is PuzzleMode.Daily) {
            // Still record attempt summary cleanly without extending win streak
            newDaily.add(mode.epochDay)
        }

        val obj = JSONObject().apply {
            put("journey", JSONArray(newJourney.sorted()))
            put("daily", JSONArray(newDaily.sorted()))
            put("endlessWins", newEndless)
            if (newBest != null) put("bestTime", newBest)
            put("streak", newStreak)
            put("lastWinDay", newLastDay)
        }
        prefs.edit().putString("progress_${gt.name}", obj.toString()).apply()

        if (mode is PuzzleMode.Daily) {
            saveTodaySummary(mode.epochDay, gt, buildDailySnippet(result))
        }

        return newStreak
    }

    private fun updateGlobalStreak(today: Long) {
        val last = prefs.getLong("global_last_day", Long.MIN_VALUE)
        if (last == today) return
        val current = prefs.getInt("global_streak", 0)
        val updated = if (last == today - 1) current + 1 else 1
        prefs.edit()
            .putInt("global_streak", updated)
            .putLong("global_last_day", today)
            .apply()
    }

    private fun saveTodaySummary(epochDay: Long, gameType: GameType, snippet: String) {
        val existing = loadTodaySummaries(epochDay).toMutableMap()
        existing[gameType] = snippet
        val obj = JSONObject()
        for ((k, v) in existing) obj.put(k.name, v)
        prefs.edit().putString("daily_summary_$epochDay", obj.toString()).apply()
    }

    private fun buildDailySnippet(result: GameResult): String {
        val time = formatDuration(result.elapsedSeconds)
        return when (result.gameType) {
            GameType.WORDCRAFT -> if (result.won) "${result.attemptsUsed}/6" else "X/6"
            GameType.CONNECTIONS -> {
                if (!result.won) "Missed"
                else if (result.mistakes == 0) "Perfect"
                else "${result.mistakes} miss${if (result.mistakes == 1) "" else "es"}"
            }
            else -> if (result.won) "$time${if (result.hintsUsed == 0 && result.mistakes == 0) " ✨" else ""}" else "Stopped"
        }
    }

    fun getPlayedWordCraftIndices(): Set<Int> {
        val raw = prefs.getString("wc_played_random", null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getInt(it) }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun markWordCraftIndexPlayed(index: Int, totalPoolSize: Int) {
        val current = getPlayedWordCraftIndices().toMutableSet()
        if (current.size >= totalPoolSize - 1) {
            current.clear()
        }
        current.add(index)
        prefs.edit().putString("wc_played_random", JSONArray(current.toList()).toString()).apply()
    }

    fun getThemePreference(): ThemePreference {
        val raw = prefs.getString("theme_pref", ThemePreference.SYSTEM.name)
        return ThemePreference.entries.firstOrNull { it.name == raw } ?: ThemePreference.SYSTEM
    }

    fun setThemePreference(pref: ThemePreference) {
        prefs.edit().putString("theme_pref", pref.name).apply()
    }

    fun isHapticsEnabled(): Boolean = prefs.getBoolean("haptics_enabled", true)

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("haptics_enabled", enabled).apply()
    }

    fun isQueensAutoMarkX(): Boolean = prefs.getBoolean("queens_auto_x", true)

    fun setQueensAutoMarkX(enabled: Boolean) {
        prefs.edit().putBoolean("queens_auto_x", enabled).apply()
    }
}
