package com.paiggysudoku.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.paiggysudoku.R
import com.paiggysudoku.data.GameSnapshotRepository
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.sudoku.DailyPuzzle
import com.paiggysudoku.ui.theme.LocalPaiggyPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onPlayDaily: () -> Unit,
    onPractice: (String) -> Unit,
    onQuickTest: () -> Unit = {},
    onStats: () -> Unit,
    onAchievements: () -> Unit,
    onSettings: () -> Unit
) {
    val palette = LocalPaiggyPalette.current
    val dark = resolveAppDarkTheme()
    val stats by StatsRepository.stats.collectAsState()
    val showQuickTest = Settings.testMode
    var selectedDifficulty by rememberSaveable { mutableStateOf(DifficultyKeys.Easy) }
    var difficultyOpen by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val dailyDone = stats.lastStreakEpochDay == today.toEpochDay()
    val dailyStatus = dailyCardStatus(
        dailyDone = dailyDone,
        snapshot = GameSnapshotRepository.peek(),
        today = DailyPuzzle.dateString(today)
    )
    val dailyDifficulty = difficultyLabel(DifficultyKeys.Medium)
    val dailyAction = stringResource(
        if (dailyStatus == DailyCardStatus.Continue) {
            R.string.daily_continue
        } else {
            R.string.daily_start
        }
    )
    val dailyMeta = if (dailyStatus == DailyCardStatus.Done) {
        dailyDifficulty
    } else {
        stringResource(R.string.daily_status_fmt, dailyDifficulty, dailyAction)
    }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val dateText = remember(locale, today) {
        val pattern = when (locale.language) {
            "en" -> "MMM d"
            "ko" -> "M월 d일"
            else -> "M月d日"
        }
        today.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
    val avgSeconds = if (stats.puzzlesCompleted > 0) {
        stats.totalTimeSeconds / stats.puzzlesCompleted
    } else {
        0L
    }
    val avgText = "%02d:%02d".format(avgSeconds / 60, avgSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val compactHome = maxHeight < 620.dp
            val logoSize = if (compactHome) 140.dp else 184.dp
            val practiceTopGap = if (compactHome) 14.dp else 26.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeIconButton(
                        icon = Icons.Outlined.EmojiEvents,
                        contentDescription = stringResource(R.string.achievements),
                        onClick = onAchievements
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    HomeIconButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.settings),
                        onClick = onSettings
                    )
                }

                Image(
                    painter = painterResource(
                        if (dark) R.drawable.logo_paiggy_dark else R.drawable.logo_paiggy
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(logoSize)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.slogan),
                    fontSize = 18.sp,
                    color = palette.slogan,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(practiceTopGap))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .paiggyCard(shape = RoundedCornerShape(20.dp))
                        .padding(21.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_daily_practice),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    DifficultyDropdown(
                        selected = selectedDifficulty,
                        expanded = difficultyOpen,
                        onToggle = { difficultyOpen = !difficultyOpen },
                        onDismiss = { difficultyOpen = false },
                        onSelect = {
                            selectedDifficulty = it
                            difficultyOpen = false
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PaiggyPrimaryButton(
                        label = stringResource(R.string.home_start_practice),
                        onClick = { onPractice(selectedDifficulty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(TestTags.HOME_START_PRACTICE),
                        height = 54.dp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.dailyFill)
                        .border(
                            1.dp,
                            palette.dailyBorder,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable(onClick = onPlayDaily)
                        .padding(horizontal = 21.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.play_daily),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$dateText · ${stringResource(R.string.daily_today_suffix)}",
                            fontSize = 13.sp,
                            color = palette.secondaryText
                        )
                        Text(
                            text = dailyMeta,
                            fontSize = 13.sp,
                            color = palette.secondaryText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.selectedFill)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (dailyDone) R.string.daily_finished else R.string.daily_unfinished
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 22.sp,
                        color = palette.secondaryText,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                if (showQuickTest) {
                    Spacer(modifier = Modifier.height(12.dp))
                    PaiggyOutlineButton(
                        label = stringResource(R.string.home_quick_test),
                        onClick = onQuickTest,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onStats)
                .padding(top = 12.dp, bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeStatValue(
                    value = stats.puzzlesCompleted.toString(),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.hairline)
                )
                HomeStatValue(
                    value = stringResource(R.string.stat_days_fmt, stats.currentStreak),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.hairline)
                )
                HomeStatValue(
                    value = avgText,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                HomeStatLabel(
                    label = stringResource(R.string.home_stat_completed),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(1.dp))
                HomeStatLabel(
                    label = stringResource(R.string.stat_current_streak),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(1.dp))
                HomeStatLabel(
                    label = stringResource(R.string.stat_average_time),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.home_view_stats),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun HomeIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(LocalPaiggyPalette.current.iconButtonFill, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun RowScope.HomeStatValue(
    value: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = value,
        modifier = modifier
            .alignByBaseline()
            .fillMaxWidth(),
        fontSize = 22.sp,
        lineHeight = 32.sp,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        maxLines = 2
    )
}

@Composable
private fun HomeStatLabel(
    label: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = label,
        modifier = modifier.fillMaxWidth(),
        fontSize = 12.sp,
        color = LocalPaiggyPalette.current.secondaryText,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun DifficultyDropdown(
    selected: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val palette = LocalPaiggyPalette.current
    val triggerShape = RoundedCornerShape(14.dp)
    val triggerBorder = if (expanded) {
        palette.dropdownTriggerBorderOpen
    } else {
        palette.dropdownTriggerBorder
    }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .onGloballyPositioned { triggerWidthPx = it.size.width }
                .clip(triggerShape)
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, triggerBorder, triggerShape)
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_difficulty),
                color = palette.secondaryText,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = difficultyLabel(selected),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = palette.secondaryText,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        if (expanded && triggerWidthPx > 0) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, with(density) { 56.dp.roundToPx() }),
                onDismissRequest = onDismiss,
                properties = PopupProperties(focusable = true)
            ) {
                // Popup creates a new window and drops the in-app locale.
                ProvideAppLocale {
                    Column(
                        modifier = Modifier
                            .width(with(density) { triggerWidthPx.toDp() })
                            .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = palette.hairline)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.dropdownSurface)
                            .border(
                                1.dp,
                                palette.dropdownMenuBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(9.dp)
                    ) {
                        DifficultyKeys.all.forEach { key ->
                            val selectedItem = key == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(61.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (selectedItem) palette.selectedFill else palette.dropdownSurface)
                                    .clickable { onSelect(key) }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = difficultyLabel(key),
                                        fontWeight = if (selectedItem) FontWeight.Medium else FontWeight.Normal,
                                        color = if (selectedItem) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onBackground
                                        }
                                    )
                                    Text(
                                        text = stringResource(difficultyDescRes(key)),
                                        fontSize = 12.sp,
                                        color = palette.secondaryText
                                    )
                                }
                                if (selectedItem) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun difficultyDescRes(key: String): Int = when (key) {
    DifficultyKeys.Easy -> R.string.difficulty_easy_desc
    DifficultyKeys.Hard -> R.string.difficulty_hard_desc
    else -> R.string.difficulty_medium_desc
}
