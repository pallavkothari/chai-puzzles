package com.chaipuzzles.app.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.chaipuzzles.app.data.ProgressStore
import com.chaipuzzles.app.engine.wordcraft.WordDictionary
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.model.ThemePreference
import com.chaipuzzles.app.share.ShareLauncher
import com.chaipuzzles.app.ui.components.HowToPlaySheet
import com.chaipuzzles.app.ui.components.LevelPickerBottomSheet
import com.chaipuzzles.app.ui.components.VictoryBottomSheet
import com.chaipuzzles.app.ui.games.ConnectionsScreen
import com.chaipuzzles.app.ui.games.PathwayScreen
import com.chaipuzzles.app.ui.games.QueensScreen
import com.chaipuzzles.app.ui.games.SudokuScreen
import com.chaipuzzles.app.ui.games.SunMoonScreen
import com.chaipuzzles.app.ui.games.WordCraftScreen
import com.chaipuzzles.app.ui.home.HomeScreen
import com.chaipuzzles.app.ui.theme.ChaiPuzzlesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ActiveSession(
    val gameType: GameType,
    val mode: PuzzleMode,
)

@Composable
fun ChaiPuzzlesApp(context: Context = LocalContext.current) {
    val store = remember { ProgressStore(context.applicationContext) }

    var themePref by remember { mutableStateOf(store.getThemePreference()) }
    var hapticsEnabled by remember { mutableStateOf(store.isHapticsEnabled()) }
    var queensAutoX by remember { mutableStateOf(store.isQueensAutoMarkX()) }

    var refreshKey by remember { mutableIntStateOf(0) }
    val allProgress = remember(refreshKey) { store.loadAllProgress() }
    val todaySummaries = remember(refreshKey) { store.loadTodaySummaries() }
    val globalStreak = remember(refreshKey) { store.getGlobalStreak() }

    var validWords by remember { mutableStateOf<Set<String>>(WordDictionary.ANSWERS.toSet()) }
    LaunchedEffect(Unit) {
        validWords = withContext(Dispatchers.IO) {
            WordDictionary.loadValidGuesses(context.assets)
        }
    }

    var activeSession by remember { mutableStateOf<ActiveSession?>(null) }
    var showModePicker by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var pendingVictory by remember { mutableStateOf<GameResult?>(null) }

    BackHandler(enabled = activeSession != null) {
        pendingVictory = null
        showModePicker = false
        showRules = false
        activeSession = null
    }

    fun recordAndCelebrate(result: GameResult, wordCraftAnswerIdx: Int? = null) {
        val streakAfter = store.recordResult(result)
        if (wordCraftAnswerIdx != null && result.mode is PuzzleMode.Random && result.won) {
            store.markWordCraftIndexPlayed(wordCraftAnswerIdx, WordDictionary.ANSWERS.size)
        }
        refreshKey++
        pendingVictory = result.copy(streakAfter = streakAfter)
    }

    fun nextPuzzleMode(gameType: GameType, current: PuzzleMode): PuzzleMode {
        return when (current) {
            is PuzzleMode.Journey -> {
                if (current.level < gameType.journeyCount) PuzzleMode.Journey(current.level + 1)
                else PuzzleMode.Random(System.nanoTime(), gameType.difficultyOptions.first())
            }
            is PuzzleMode.Daily -> {
                val nextLv = store.loadProgress(gameType).nextJourneyLevel(gameType.journeyCount)
                PuzzleMode.Journey(nextLv)
            }
            is PuzzleMode.Random -> PuzzleMode.Random(System.nanoTime(), current.difficulty)
        }
    }

    ChaiPuzzlesTheme(themePreference = themePref) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(targetState = activeSession, label = "screenFade") { session ->
                if (session == null) {
                    HomeScreen(
                        allProgress = allProgress,
                        todaySummaries = todaySummaries,
                        globalStreak = globalStreak,
                        themePreference = themePref,
                        hapticsEnabled = hapticsEnabled,
                        onCycleTheme = {
                            val values = ThemePreference.entries
                            val next = values[(themePref.ordinal + 1) % values.size]
                            themePref = next
                            store.setThemePreference(next)
                        },
                        onToggleHaptics = {
                            hapticsEnabled = !hapticsEnabled
                            store.setHapticsEnabled(hapticsEnabled)
                        },
                        onLaunchGame = { gt, mode ->
                            pendingVictory = null
                            activeSession = ActiveSession(gt, mode)
                        },
                        onShareDailyCard = { text ->
                            ShareLauncher.shareToWhatsApp(context, text)
                        },
                    )
                } else {
                    val onBack: () -> Unit = {
                        pendingVictory = null
                        activeSession = null
                    }
                    when (session.gameType) {
                        GameType.WORDCRAFT -> WordCraftScreen(
                            mode = session.mode,
                            validGuesses = validWords,
                            playedRandomIndices = store.getPlayedWordCraftIndices(),
                            hapticsEnabled = hapticsEnabled,
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res, idx -> recordAndCelebrate(res, idx) },
                        )
                        GameType.CONNECTIONS -> ConnectionsScreen(
                            mode = session.mode,
                            hapticsEnabled = hapticsEnabled,
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res -> recordAndCelebrate(res) },
                        )
                        GameType.QUEENS -> QueensScreen(
                            mode = session.mode,
                            hapticsEnabled = hapticsEnabled,
                            initialAutoMarkX = queensAutoX,
                            onAutoMarkXChanged = { enabled ->
                                queensAutoX = enabled
                                store.setQueensAutoMarkX(enabled)
                            },
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res -> recordAndCelebrate(res) },
                        )
                        GameType.SUN_MOON -> SunMoonScreen(
                            mode = session.mode,
                            hapticsEnabled = hapticsEnabled,
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res -> recordAndCelebrate(res) },
                        )
                        GameType.PATHWAY -> PathwayScreen(
                            mode = session.mode,
                            hapticsEnabled = hapticsEnabled,
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res -> recordAndCelebrate(res) },
                        )
                        GameType.SUDOKU -> SudokuScreen(
                            mode = session.mode,
                            hapticsEnabled = hapticsEnabled,
                            onBack = onBack,
                            onOpenModePicker = { showModePicker = true },
                            onOpenRules = { showRules = true },
                            onFinished = { res -> recordAndCelebrate(res) },
                        )
                    }
                }
            }

            val current = activeSession
            if (showModePicker && current != null) {
                LevelPickerBottomSheet(
                    gameType = current.gameType,
                    currentMode = current.mode,
                    progress = allProgress[current.gameType] ?: com.chaipuzzles.app.model.GameProgress(),
                    onSelectMode = { mode ->
                        pendingVictory = null
                        activeSession = current.copy(mode = mode)
                    },
                    onDismiss = { showModePicker = false },
                )
            }

            if (showRules && current != null) {
                HowToPlaySheet(
                    gameType = current.gameType,
                    onDismiss = { showRules = false },
                )
            }

            val victory = pendingVictory
            if (victory != null && current != null) {
                VictoryBottomSheet(
                    result = victory,
                    onShareWhatsApp = { text -> ShareLauncher.shareToWhatsApp(context, text) },
                    onCopy = { text -> ShareLauncher.copyToClipboard(context, text) },
                    onNextPuzzle = {
                        val next = nextPuzzleMode(current.gameType, current.mode)
                        pendingVictory = null
                        activeSession = current.copy(mode = next)
                    },
                    onHome = {
                        pendingVictory = null
                        activeSession = null
                    },
                    onDismiss = { pendingVictory = null },
                )
            }
        }
    }
}
