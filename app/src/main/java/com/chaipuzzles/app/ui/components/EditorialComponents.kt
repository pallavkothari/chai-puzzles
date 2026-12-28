package com.chaipuzzles.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.data.DailyCalendar
import com.chaipuzzles.app.model.GameProgress
import com.chaipuzzles.app.model.GameResult
import com.chaipuzzles.app.model.GameType
import com.chaipuzzles.app.model.PuzzleMode
import com.chaipuzzles.app.model.formatDuration
import com.chaipuzzles.app.share.ShareFormatter
import com.chaipuzzles.app.ui.theme.LocalChaiPalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameTopBar(
    gameType: GameType,
    modeLabel: String,
    elapsedSeconds: Int,
    onBack: () -> Unit,
    onOpenModePicker: () -> Unit,
    onHint: () -> Unit,
    onOpenRules: () -> Unit,
    hintEnabled: Boolean = true,
) {
    val palette = LocalChaiPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.ink,
                )
            }

            Surface(
                onClick = onOpenModePicker,
                shape = RoundedCornerShape(100.dp),
                color = palette.surfaceVariant,
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${gameType.title} · $modeLabel",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Choose puzzle",
                        tint = palette.mutedInk,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = formatDuration(elapsedSeconds),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.mutedInk,
                modifier = Modifier.padding(end = 4.dp),
            )

            IconButton(
                onClick = onHint,
                enabled = hintEnabled,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "Hint",
                    tint = if (hintEnabled) palette.warning else palette.hairline,
                    modifier = Modifier.size(21.dp),
                )
            }

            IconButton(onClick = onOpenRules, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "How to play",
                    tint = palette.ink,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
        HorizontalDivider(color = palette.hairline, thickness = 1.dp)
    }
}

@Composable
fun BottomActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean = false,
    accentColor: Color = LocalChaiPalette.current.accent,
) {
    val palette = LocalChaiPalette.current
    val bg = when {
        active -> accentColor.copy(alpha = 0.16f)
        else -> palette.surfaceVariant
    }
    val fg = when {
        !enabled -> palette.mutedInk.copy(alpha = 0.4f)
        active -> accentColor
        else -> palette.ink
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(100.dp),
        color = bg,
        border = if (active) BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = fg,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LevelPickerBottomSheet(
    gameType: GameType,
    currentMode: PuzzleMode,
    progress: GameProgress,
    onSelectMode: (PuzzleMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalChaiPalette.current
    val accent = Color(gameType.accentHex)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialTab = when (currentMode) {
        is PuzzleMode.Daily -> 0
        is PuzzleMode.Journey -> 1
        is PuzzleMode.Random -> 2
    }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var selectedDifficulty by remember { mutableStateOf(gameType.difficultyOptions.first()) }
    val todayMode = remember { DailyCalendar.todayMode() }
    val todayDone = todayMode.epochDay in progress.completedDailyDays

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameIcon(gameType = gameType, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(gameType.title, style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    Text(
                        text = "${progress.completedJourney.size}/${gameType.journeyCount} Journey · ${progress.endlessWins} Random wins",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedInk,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            val tabs = listOf("Daily", "Journey", "Random")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = accent,
                indicator = { positions ->
                    Box(
                        Modifier
                            .tabIndicatorOffset(positions[selectedTab])
                            .height(2.5.dp)
                            .background(accent, RoundedCornerShape(2.dp)),
                    )
                },
                divider = { HorizontalDivider(color = palette.hairline) },
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) palette.ink else palette.mutedInk,
                            )
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            when (selectedTab) {
                0 -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (palette.isDark) Color(gameType.darkTintHex) else Color(gameType.lightTintHex),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = DailyCalendar.formattedHeaderDate(),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.mutedInk,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Daily #${todayMode.dayNumber}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.ink,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (todayDone) "Already completed today! Play again or try Journey levels." else "Fresh handcrafted daily puzzle ready for your chai break.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedInk,
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    onSelectMode(todayMode)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                shape = RoundedCornerShape(100.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (todayDone) "Replay Today's Daily" else "Play Today's Daily")
                            }
                        }
                    }
                }
                1 -> {
                    val levels = (1..gameType.journeyCount).toList()
                    val nextLv = progress.nextJourneyLevel(gameType.journeyCount)
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 54.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(levels) { lv ->
                            val done = lv in progress.completedJourney
                            val isCurrent = currentMode is PuzzleMode.Journey && currentMode.level == lv
                            val isNext = lv == nextLv && !done
                            val bg = when {
                                isCurrent -> accent
                                done -> accent.copy(alpha = 0.16f)
                                else -> palette.surface
                            }
                            val fg = when {
                                isCurrent -> Color.White
                                done -> accent
                                else -> palette.ink
                            }
                            Box(
                                modifier = Modifier
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(
                                        width = if (isNext) 2.dp else 1.dp,
                                        color = if (isNext) accent else if (done) accent.copy(alpha = 0.35f) else palette.hairline,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        onSelectMode(PuzzleMode.Journey(lv))
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$lv",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = fg,
                                    )
                                    if (done && !isCurrent) {
                                        Spacer(Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Done",
                                            tint = accent,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "Endless fresh puzzles generated on demand — no repeats, no waiting.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                    )
                    if (gameType.difficultyOptions.size > 1) {
                        Spacer(Modifier.height(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            gameType.difficultyOptions.forEach { diff ->
                                val selected = diff == selectedDifficulty
                                Surface(
                                    onClick = { selectedDifficulty = diff },
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (selected) accent else palette.surfaceVariant,
                                ) {
                                    Text(
                                        text = diff,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else palette.ink,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            onSelectMode(PuzzleMode.Random(System.nanoTime(), selectedDifficulty))
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Fresh Puzzle", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VictoryBottomSheet(
    result: GameResult,
    onShareWhatsApp: (String) -> Unit,
    onCopy: (String) -> Unit,
    onNextPuzzle: () -> Unit,
    onHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalChaiPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shareText = remember(result) { ShareFormatter.formatGameResult(result) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (result.won) {
                ConfettiBurst(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (result.won) result.rankTitle else "Good Try!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${result.gameType.title} · ${result.mode.shareModeLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                )

                Spacer(Modifier.height(14.dp))

                // Compact editorial stat pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatBox("Time", formatDuration(result.elapsedSeconds), Modifier.weight(1f))
                    val secondLabel = if (result.gameType == GameType.WORDCRAFT) "Tries" else "Hints"
                    val secondVal = if (result.gameType == GameType.WORDCRAFT) {
                        if (result.won) "${result.attemptsUsed}/${result.maxAttempts}" else "X/${result.maxAttempts}"
                    } else {
                        "${result.hintsUsed}"
                    }
                    StatBox(secondLabel, secondVal, Modifier.weight(1f))
                    StatBox("Streak", "🔥 ${result.streakAfter}", Modifier.weight(1f))
                }

                Spacer(Modifier.height(14.dp))

                // Paper card preview of WhatsApp share text
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = shareText,
                        modifier = Modifier.padding(14.dp),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = palette.ink,
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onShareWhatsApp(shareText) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.whatsApp,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share on WhatsApp", fontWeight = FontWeight.SemiBold)
                    }

                    Surface(
                        onClick = { onCopy(shareText) },
                        shape = CircleShape,
                        color = palette.surfaceVariant,
                        modifier = Modifier.size(50.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = palette.ink, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onHome,
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text("All Games", color = palette.ink)
                    }

                    Button(
                        onClick = onNextPuzzle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.ink,
                            contentColor = palette.background,
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(46.dp),
                    ) {
                        Text("Next Puzzle", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalChaiPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = palette.ink,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = palette.mutedInk,
            )
        }
    }
}

@Composable
private fun ConfettiBurst(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        val colors = listOf(
            Color(0xFF538D4E),
            Color(0xFFF3C63F),
            Color(0xFF7B5EA7),
            Color(0xFFC85A32),
            Color(0xFF3A6EA5),
            Color(0xFFD48A28),
        )
        List(34) {
            ConfettiParticle(
                angle = rng.nextFloat() * Math.PI.toFloat() * 1.1f - Math.PI.toFloat() * 1.05f,
                speed = 0.35f + rng.nextFloat() * 0.65f,
                color = colors[it % colors.size],
                size = 6f + rng.nextFloat() * 6f,
                spin = rng.nextFloat() * 360f,
            )
        }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1500, easing = LinearEasing))
    }
    Canvas(modifier = modifier) {
        val t = progress.value
        val origin = Offset(size.width / 2f, size.height * 0.45f)
        val alpha = (1f - t).coerceIn(0f, 1f)
        particles.forEach { p ->
            val dist = p.speed * t * size.width * 0.55f
            val x = origin.x + cos(p.angle) * dist
            val y = origin.y + sin(p.angle) * dist * 0.65f + (t * t * 140f)
            rotate(degrees = p.spin + t * 240f, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(x, y),
                    size = Size(p.size, p.size * 0.6f),
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val angle: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
    val spin: Float,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlaySheet(
    gameType: GameType,
    onDismiss: () -> Unit,
) {
    val palette = LocalChaiPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rules = remember(gameType) { rulesFor(gameType) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 30.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameIcon(gameType = gameType, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(12.dp))
                Text("How to play ${gameType.title}", style = MaterialTheme.typography.titleLarge, color = palette.ink)
            }
            Spacer(Modifier.height(14.dp))
            rules.forEachIndexed { idx, line ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(gameType.accentHex),
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(16.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
                        color = palette.ink,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = palette.ink, contentColor = palette.background),
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Got it — let's play!")
            }
        }
    }
}

private fun rulesFor(gameType: GameType): List<String> = when (gameType) {
    GameType.WORDCRAFT -> listOf(
        "Guess the secret 5-letter word in 6 tries or fewer.",
        "Green means right letter, right spot. Gold means right letter, wrong spot.",
        "Grey means that letter isn't in the word. Includes everyday favorites too!",
    )
    GameType.CONNECTIONS -> listOf(
        "Find 4 groups of 4 words that share a hidden theme.",
        "Tap 4 words and hit Submit. Groups range from Yellow (easiest) to Purple (wordplay).",
        "You can make up to 4 mistakes — watch out for red herrings!",
    )
    GameType.QUEENS -> listOf(
        "Place exactly one Crown in every row, every column, and every color region.",
        "Two Crowns can never touch — not even diagonally!",
        "Tap to cycle Empty → × → Crown. Drag smoothly across empty squares to paint × marks.",
    )
    GameType.SUN_MOON -> listOf(
        "Fill every cell with a Sun or a Moon so each row and column has an equal number.",
        "No three Suns or three Moons may sit side-by-side horizontally or vertically.",
        "Cells across '=' must match; cells across '×' must be opposite. Tap to cycle!",
    )
    GameType.PATHWAY -> listOf(
        "Draw one continuous trail visiting every single square on the grid.",
        "Pass through the numbered circles in exact order: 1 → 2 → 3 → … → finish!",
        "Swipe or tap step-by-step. You can't cross dark wall bars. Drag back to undo smoothly.",
    )
    GameType.SUDOKU -> listOf(
        "Fill each row, column, and bold box with the digits 1–6 (Mini) or 1–9 (Classic).",
        "Every digit appears exactly once per row, column, and box.",
        "Toggle Notes to jot tiny pencil candidates — placing a real number clears matching notes automatically!",
    )
}
