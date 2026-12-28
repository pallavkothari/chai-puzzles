package com.chaipuzzles.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameProgress
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.model.ThemePreference
import com.chaipuzzles.app.share.ShareFormatter
import com.chaipuzzles.app.ui.components.GameIcon
import com.chaipuzzles.app.ui.components.TeacupMark
import com.chaipuzzles.app.ui.theme.LocalChaiPalette

@Composable
fun HomeScreen(
    allProgress: Map<GameType, GameProgress>,
    todaySummaries: Map<GameType, String>,
    globalStreak: Int,
    themePreference: ThemePreference,
    hapticsEnabled: Boolean,
    onCycleTheme: () -> Unit,
    onToggleHaptics: () -> Unit,
    onLaunchGame: (GameType, PuzzleMode) -> Unit,
    onShareDailyCard: (String) -> Unit,
) {
    val palette = LocalChaiPalette.current
    val today = DailyCalendar.todayMode()
    val dateHeader = DailyCalendar.formattedHeaderDate()
    val shortDate = DailyCalendar.formattedShortDate()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        // Editorial Masthead
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateHeader,
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.mutedInk,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Chai Puzzles",
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.ink,
                    )
                    Spacer(Modifier.width(8.dp))
                    TeacupMark(
                        color = palette.ink,
                        accent = palette.accent,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            if (globalStreak > 0) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.padding(end = 2.dp),
                ) {
                    Text(
                        text = "🔥 $globalStreak",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink,
                    )
                }
            }

            IconButton(onClick = onToggleHaptics, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Vibration,
                    contentDescription = "Toggle haptics",
                    tint = palette.ink,
                    modifier = Modifier
                        .size(20.dp)
                        .alpha(if (hapticsEnabled) 1f else 0.35f),
                )
            }

            IconButton(onClick = onCycleTheme, modifier = Modifier.size(38.dp)) {
                val icon = when (themePreference) {
                    ThemePreference.SYSTEM -> Icons.Rounded.BrightnessAuto
                    ThemePreference.LIGHT -> Icons.Rounded.LightMode
                    ThemePreference.DARK -> Icons.Rounded.DarkMode
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Switch theme",
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Compact Daily Mix Strip
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.hairline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Today's Mix · #${today.dayNumber}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink,
                        )
                        val doneCount = todaySummaries.size
                        Text(
                            text = when (doneCount) {
                                0 -> "Tap any game to start today's brain stretch"
                                6 -> "All 6 solved today — brilliant!"
                                else -> "$doneCount of 6 daily puzzles solved"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                            color = palette.mutedInk,
                        )
                    }
                    if (todaySummaries.isNotEmpty()) {
                        Surface(
                            onClick = {
                                val text = ShareFormatter.formatDailyScorecard(
                                    dateLabel = shortDate,
                                    summaries = todaySummaries,
                                    globalStreak = globalStreak,
                                )
                                onShareDailyCard(text)
                            },
                            shape = RoundedCornerShape(100.dp),
                            color = palette.whatsApp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share Daily Card",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Share",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    GameType.entries.forEach { gt ->
                        val accent = Color(gt.accentHex)
                        val done = gt in todaySummaries
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onLaunchGame(gt, today) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (done) accent else accent.copy(alpha = 0.14f))
                                    .border(
                                        width = if (done) 0.dp else 1.dp,
                                        color = if (done) Color.Transparent else accent.copy(alpha = 0.35f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Done",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Text(
                                        text = gt.title.first().toString(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = gt.title.split(" ").first(),
                                fontSize = 10.sp,
                                color = palette.mutedInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 2-Column Editorial Game Grid
        val rows = GameType.entries.chunked(2)
        rows.forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { gt ->
                    val prog = allProgress[gt] ?: GameProgress()
                    val dailyDone = today.epochDay in prog.completedDailyDays
                    GameCard(
                        gameType = gt,
                        progress = prog,
                        dailyDone = dailyDone,
                        onClick = {
                            // Open Today's Daily if not yet done; otherwise jump to next Journey level
                            val mode = if (!dailyDone) today else PuzzleMode.Journey(prog.nextJourneyLevel(gt.journeyCount))
                            onLaunchGame(gt, mode)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (rowIdx < rows.lastIndex) {
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(18.dp))

        // Surprise Me endless random button
        Button(
            onClick = {
                val seed = System.nanoTime()
                val gt = GameType.entries[((seed.hashCode().let { if (it < 0) -it else it }) % GameType.entries.size)]
                val diff = gt.difficultyOptions.random()
                onLaunchGame(gt, PuzzleMode.Random(seed, diff))
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.ink,
                contentColor = palette.background,
            ),
            shape = RoundedCornerShape(100.dp),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Surprise Me · Random Puzzle",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "100% offline · Daily, Journey & endless random puzzles",
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedInk.copy(alpha = 0.75f),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun GameCard(
    gameType: GameType,
    progress: GameProgress,
    dailyDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalChaiPalette.current
    val accent = Color(gameType.accentHex)
    val tint = if (palette.isDark) Color(gameType.darkTintHex) else Color(gameType.lightTintHex)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = tint,
        border = BorderStroke(1.dp, accent.copy(alpha = if (palette.isDark) 0.25f else 0.18f)),
        modifier = modifier.height(176.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                GameIcon(
                    gameType = gameType,
                    modifier = Modifier.size(48.dp),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (dailyDone) accent else palette.surface.copy(alpha = 0.75f),
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (dailyDone) "✓ Daily" else "Daily",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (dailyDone) Color.White else accent,
                    )
                }
            }

            Column {
                Text(
                    text = gameType.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = gameType.tagline,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = palette.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                // Thin editorial progress bar + level counter
                val ratio = (progress.completedJourney.size.toFloat() / gameType.journeyCount).coerceIn(0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent.copy(alpha = 0.18f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio.coerceAtLeast(if (progress.completedJourney.isNotEmpty()) 0.04f else 0f))
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accent),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${progress.completedJourney.size}/${gameType.journeyCount}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                    )
                }
            }
        }
    }
}
