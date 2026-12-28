package com.chaipuzzles.app.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.wordcraft.LetterState
import com.chaipuzzles.app.engine.wordcraft.SubmitWordOutcome
import com.chaipuzzles.app.engine.wordcraft.WordCraftEngine
import com.chaipuzzles.app.engine.wordcraft.WordCraftStatus
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.ui.components.BottomActionChip
import com.chaipuzzles.app.ui.components.GameTopBar
import com.chaipuzzles.app.ui.components.rememberChaiHaptics
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun WordCraftScreen(
    mode: PuzzleMode,
    validGuesses: Set<String>,
    playedRandomIndices: Set<Int>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult, Int) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)

    val engine = remember(mode, validGuesses.size) {
        val (idx, word) = WordCraftEngine.pickAnswerForMode(mode, playedRandomIndices)
        WordCraftEngine(word, idx, validGuesses)
    }

    var tick by remember(engine) { mutableIntStateOf(0) }
    var elapsed by remember(engine) { mutableIntStateOf(0) }
    var toastMsg by remember(engine) { mutableStateOf<String?>(null) }
    var lastFinishedReported by remember(engine) { mutableStateOf(false) }
    val shakeOffset = remember(engine) { Animatable(0f) }

    LaunchedEffect(engine, engine.status) {
        while (engine.status == WordCraftStatus.PLAYING) {
            delay(1000)
            elapsed += 1
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(1600)
            toastMsg = null
        }
    }

    fun triggerShake() {
        tick++
    }

    var shakeTrigger by remember(engine) { mutableIntStateOf(0) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            for (delta in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                shakeOffset.animateTo(delta, tween(45))
            }
        }
    }

    fun checkCompletion() {
        if (engine.status != WordCraftStatus.PLAYING && !lastFinishedReported) {
            lastFinishedReported = true
            onFinished(
                GameResult(
                    gameType = GameType.WORDCRAFT,
                    mode = mode,
                    won = engine.status == WordCraftStatus.WON,
                    elapsedSeconds = elapsed,
                    hintsUsed = engine.hintsUsed,
                    attemptsUsed = engine.guesses.size,
                    maxAttempts = engine.maxAttempts,
                    shareVisualBlock = engine.buildShareBlock(),
                    rankTitle = engine.rankTitle(),
                    subtitleNote = if (engine.hintsUsed > 0) "Used ${engine.hintsUsed} letter hint${if (engine.hintsUsed == 1) "" else "s"}" else "",
                ),
                engine.answerIndex,
            )
        }
    }

    fun onKeyPress(ch: Char) {
        if (engine.typeLetter(ch)) {
            haptics.tick()
            tick++
        }
    }

    fun onBackspace() {
        if (engine.backspace()) {
            haptics.tick()
            tick++
        }
    }

    fun onEnter() {
        when (engine.submitGuess()) {
            SubmitWordOutcome.ACCEPTED -> {
                if (engine.status == WordCraftStatus.WON) haptics.confirm() else haptics.tap()
                tick++
                checkCompletion()
            }
            SubmitWordOutcome.TOO_SHORT -> {
                haptics.reject()
                toastMsg = "Need 5 letters"
                shakeTrigger++
                triggerShake()
            }
            SubmitWordOutcome.NOT_IN_LIST -> {
                haptics.reject()
                toastMsg = "Not in word list"
                shakeTrigger++
                triggerShake()
            }
            SubmitWordOutcome.GAME_OVER -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameTopBar(
            gameType = GameType.WORDCRAFT,
            modeLabel = mode.shortLabel,
            elapsedSeconds = elapsed,
            onBack = onBack,
            onOpenModePicker = onOpenModePicker,
            hintEnabled = engine.status == WordCraftStatus.PLAYING && engine.hintsUsed < 2,
            onHint = {
                val hint = engine.useHint()
                if (hint != null) {
                    haptics.tap()
                    toastMsg = "Letter ${hint.first + 1} is '${hint.second}'"
                    tick++
                }
            },
            onOpenRules = onOpenRules,
        )

        // Subtle toast banner / revealed hints pill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.animation.AnimatedVisibility(visible = toastMsg != null, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = palette.ink,
                ) {
                    Text(
                        text = toastMsg.orEmpty(),
                        color = palette.background,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }
            if (toastMsg == null && engine.revealedHints.isNotEmpty()) {
                val hintText = engine.revealedHints.entries
                    .sortedBy { it.key }
                    .joinToString(" · ") { "${it.key + 1}:${it.value}" }
                Text(
                    text = "Hint: $hintText",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.warning,
                )
            }
        }

        // Max-screen centered 6x5 board
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 350.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                @Suppress("UNUSED_EXPRESSION")
                tick
                for (row in 0 until engine.maxAttempts) {
                    val isCurrentRow = row == engine.guesses.size && engine.status == WordCraftStatus.PLAYING
                    val evaluated = engine.guesses.getOrNull(row)
                    val rowModifier = if (isCurrentRow) {
                        Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Row(
                        modifier = rowModifier,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        for (col in 0 until 5) {
                            val ch = when {
                                evaluated != null -> evaluated.word[col].toString()
                                isCurrentRow -> engine.currentInput.getOrNull(col)?.toString().orEmpty()
                                else -> ""
                            }
                            val state = evaluated?.states?.get(col)
                            val hintedChar = if (isCurrentRow && ch.isEmpty()) engine.revealedHints[col] else null

                            WordTile(
                                letter = ch,
                                ghostHint = hintedChar?.toString(),
                                state = state,
                                colIndex = col,
                                isCurrentInput = isCurrentRow && ch.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        }
                    }
                }
            }
        }

        // Tiny quick action bar when game ended
        if (engine.status != WordCraftStatus.PLAYING) {
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BottomActionChip(
                    label = "Show Summary",
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        onFinished(
                            GameResult(
                                gameType = GameType.WORDCRAFT,
                                mode = mode,
                                won = engine.status == WordCraftStatus.WON,
                                elapsedSeconds = elapsed,
                                hintsUsed = engine.hintsUsed,
                                attemptsUsed = engine.guesses.size,
                                maxAttempts = engine.maxAttempts,
                                shareVisualBlock = engine.buildShareBlock(),
                                rankTitle = engine.rankTitle(),
                            ),
                            engine.answerIndex,
                        )
                    },
                )
            }
        }

        // Full-width responsive custom QWERTY keyboard (zero clipping on 360dp screens)
        WordKeyboard(
            keyStates = engine.keyStates,
            onLetter = ::onKeyPress,
            onEnter = ::onEnter,
            onBackspace = ::onBackspace,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp)
                .padding(bottom = 10.dp, top = 4.dp),
        )
    }
}

@Composable
private fun WordTile(
    letter: String,
    ghostHint: String?,
    state: LetterState?,
    colIndex: Int,
    isCurrentInput: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val flip = remember(state != null) { Animatable(if (state != null) 0f else 1f) }
    val pop = remember { Animatable(1f) }

    LaunchedEffect(state != null) {
        if (state != null) {
            delay(colIndex * 85L)
            flip.animateTo(1f, tween(340))
        }
    }

    LaunchedEffect(letter) {
        if (isCurrentInput && letter.isNotEmpty()) {
            pop.snapTo(1.12f)
            pop.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    val revealed = state != null && flip.value >= 0.5f
    val bgColor = when {
        revealed && state == LetterState.CORRECT -> palette.wordCorrect
        revealed && state == LetterState.PRESENT -> palette.wordPresent
        revealed && state == LetterState.ABSENT -> palette.wordAbsent
        else -> palette.surface
    }
    val borderColor = when {
        revealed -> Color.Transparent
        isCurrentInput -> palette.ink.copy(alpha = 0.65f)
        ghostHint != null -> palette.warning.copy(alpha = 0.7f)
        else -> palette.hairline
    }
    val textColor = when {
        revealed -> Color.White
        ghostHint != null && letter.isEmpty() -> palette.warning.copy(alpha = 0.65f)
        else -> palette.ink
    }

    val scaleY = if (state != null) {
        kotlin.math.abs(flip.value * 2f - 1f).coerceAtLeast(0.06f)
    } else {
        1f
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                this.scaleX = pop.value
                this.scaleY = pop.value * scaleY
            }
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = if (isCurrentInput || ghostHint != null) 2.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (letter.isNotEmpty()) letter else ghostHint.orEmpty(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
        )
    }
}

@Composable
private fun WordKeyboard(
    keyStates: Map<Char, LetterState>,
    onLetter: (Char) -> Unit,
    onEnter: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val rows = remember {
        listOf(
            "QWERTYUIOP",
            "ASDFGHJKL",
            "ZXCVBNM",
        )
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        rows.forEachIndexed { rowIdx, rowLetters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (rowIdx == 1) Spacer(Modifier.weight(0.45f))
                if (rowIdx == 2) {
                    KeyCap(
                        label = "ENTER",
                        bgColor = palette.ink,
                        fgColor = palette.background,
                        onClick = onEnter,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(54.dp),
                        fontSize = 11.sp,
                    )
                }

                rowLetters.forEach { ch ->
                    val st = keyStates[ch] ?: LetterState.UNUSED
                    val bg = when (st) {
                        LetterState.CORRECT -> palette.wordCorrect
                        LetterState.PRESENT -> palette.wordPresent
                        LetterState.ABSENT -> palette.wordAbsent
                        LetterState.UNUSED -> palette.keyBg
                    }
                    val fg = if (st == LetterState.UNUSED) palette.keyText else Color.White
                    KeyCap(
                        label = ch.toString(),
                        bgColor = bg,
                        fgColor = fg,
                        onClick = { onLetter(ch) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                    )
                }

                if (rowIdx == 1) Spacer(Modifier.weight(0.45f))
                if (rowIdx == 2) {
                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.keyBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onBackspace,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Delete",
                            tint = palette.keyText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyCap(
    label: String,
    bgColor: Color,
    fgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 15.sp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = fgColor,
            maxLines = 1,
        )
    }
}
