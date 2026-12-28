package com.chaipuzzles.app.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.engine.connections.ConnectionGroup
import com.chaipuzzles.app.engine.connections.ConnectionsEngine
import com.chaipuzzles.app.engine.connections.ConnectionsGuessOutcome
import com.chaipuzzles.app.engine.connections.ConnectionsStatus
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.ui.components.BottomActionChip
import com.chaipuzzles.app.ui.components.GameTopBar
import com.chaipuzzles.app.ui.components.rememberChaiHaptics
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlinx.coroutines.delay

@Composable
fun ConnectionsScreen(
    mode: PuzzleMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onOpenRules: () -> Unit,
    onFinished: (GameResult) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val haptics = rememberChaiHaptics(hapticsEnabled)

    val engine = remember(mode) {
        ConnectionsEngine(ConnectionsEngine.forMode(mode), shuffleSeed = mode.modeKey.hashCode().toLong())
    }

    var tick by remember(engine) { mutableIntStateOf(0) }
    var elapsed by remember(engine) { mutableIntStateOf(0) }
    var bannerMsg by remember(engine) { mutableStateOf<String?>(null) }
    var reported by remember(engine) { mutableStateOf(false) }

    LaunchedEffect(engine, engine.status) {
        while (engine.status == ConnectionsStatus.PLAYING) {
            delay(1000)
            elapsed += 1
        }
    }

    LaunchedEffect(bannerMsg) {
        if (bannerMsg != null) {
            delay(1800)
            bannerMsg = null
        }
    }

    fun reportResult() {
        onFinished(
            GameResult(
                gameType = GameType.CONNECTIONS,
                mode = mode,
                won = engine.status == ConnectionsStatus.WON,
                elapsedSeconds = elapsed,
                mistakes = engine.mistakes,
                hintsUsed = engine.hintsUsed,
                shareVisualBlock = engine.buildShareBlock(),
                rankTitle = engine.rankTitle(),
            )
        )
    }

    fun tierColor(tier: Int): Color = when (tier) {
        0 -> palette.connYellow
        1 -> palette.connGreen
        2 -> palette.connBlue
        else -> palette.connPurple
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameTopBar(
            gameType = GameType.CONNECTIONS,
            modeLabel = mode.shortLabel,
            elapsedSeconds = elapsed,
            onBack = onBack,
            onOpenModePicker = onOpenModePicker,
            hintEnabled = engine.status == ConnectionsStatus.PLAYING,
            onHint = {
                val hinted = engine.useHint()
                if (hinted.isNotEmpty()) {
                    haptics.tap()
                    bannerMsg = "Hint highlighted 2 linked words!"
                    tick++
                }
            },
            onOpenRules = onOpenRules,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Create four groups of four!",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = palette.mutedInk,
        )

        // Banner slot (One away! / Already guessed!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.animation.AnimatedVisibility(visible = bannerMsg != null, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = palette.ink,
                ) {
                    Text(
                        text = bannerMsg.orEmpty(),
                        color = palette.background,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }
        }

        @Suppress("UNUSED_EXPRESSION")
        tick

        // Max-screen 4x4 board with solved category banners stacking neatly on top
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            engine.solvedGroups.forEach { group ->
                SolvedGroupBanner(group = group, color = tierColor(group.tier), ink = palette.connInk)
            }

            val rows = engine.remainingWords.chunked(4)
            rows.forEach { rowWords ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowWords.forEach { word ->
                        val selected = word in engine.selectedWords
                        val hinted = word in engine.hintedWords
                        val bg by animateColorAsState(
                            targetValue = if (selected) palette.ink else palette.surfaceVariant,
                            label = "connTileBg",
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) palette.background else palette.ink,
                            label = "connTileFg",
                        )
                        val fontSize = when {
                            word.length >= 10 -> 10.5.sp
                            word.length >= 8 -> 12.sp
                            else -> 13.5.sp
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .border(
                                    width = if (hinted && !selected) 2.dp else 1.dp,
                                    color = if (hinted) palette.warning else if (selected) palette.ink else palette.hairline,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    if (engine.toggleSelect(word)) {
                                        haptics.tick()
                                        tick++
                                    }
                                }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = word,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Mistakes dots
        if (engine.status == ConnectionsStatus.PLAYING) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 10.dp),
            ) {
                Text(
                    text = "Mistakes remaining:",
                    fontSize = 13.sp,
                    color = palette.mutedInk,
                )
                repeat(engine.maxMistakes) { idx ->
                    val alive = idx < engine.mistakesRemaining
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (alive) palette.ink else palette.hairline),
                    )
                }
            }

            // Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomActionChip(
                    label = "Shuffle",
                    icon = Icons.Rounded.Shuffle,
                    onClick = {
                        engine.shuffleRemaining()
                        haptics.tap()
                        tick++
                    },
                )
                BottomActionChip(
                    label = "Clear",
                    icon = Icons.Rounded.Close,
                    enabled = engine.selectedWords.isNotEmpty(),
                    onClick = {
                        engine.deselectAll()
                        haptics.tick()
                        tick++
                    },
                )
                Button(
                    onClick = {
                        val res = engine.submitSelection()
                        when (res.outcome) {
                            ConnectionsGuessOutcome.SOLVED_GROUP -> {
                                haptics.confirm()
                                tick++
                                if (engine.status != ConnectionsStatus.PLAYING && !reported) {
                                    reported = true
                                    reportResult()
                                }
                            }
                            ConnectionsGuessOutcome.ONE_AWAY -> {
                                haptics.reject()
                                bannerMsg = "One away! So close…"
                                tick++
                                if (engine.status != ConnectionsStatus.PLAYING && !reported) {
                                    reported = true
                                    reportResult()
                                }
                            }
                            ConnectionsGuessOutcome.WRONG -> {
                                haptics.reject()
                                bannerMsg = "Not quite — try again"
                                tick++
                                if (engine.status != ConnectionsStatus.PLAYING && !reported) {
                                    reported = true
                                    reportResult()
                                }
                            }
                            ConnectionsGuessOutcome.ALREADY_GUESSED -> {
                                bannerMsg = "Already tried that combo!"
                                haptics.tick()
                            }
                            else -> Unit
                        }
                    },
                    enabled = engine.selectedWords.size == 4,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.background,
                    ),
                    modifier = Modifier.height(44.dp),
                ) {
                    Text("Submit", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp))
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BottomActionChip(
                    label = "Show Summary",
                    icon = Icons.Rounded.Refresh,
                    onClick = { reportResult() },
                )
            }
        }
    }
}

@Composable
private fun SolvedGroupBanner(
    group: ConnectionGroup,
    color: Color,
    ink: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color,
        border = BorderStroke(1.dp, ink.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = group.title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = group.words.joinToString(" · "),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ink.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
