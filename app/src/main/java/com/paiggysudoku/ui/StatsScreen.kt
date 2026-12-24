package com.paiggysudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paiggysudoku.R
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.theme.LocalPaiggyPalette

@Composable
fun StatsScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        StatsRepository.refreshStreakForDisplay()
    }
    val stats by StatsRepository.stats.collectAsState()
    val palette = LocalPaiggyPalette.current

    val avgSeconds = if (stats.puzzlesCompleted > 0)
        stats.totalTimeSeconds / stats.puzzlesCompleted else 0L
    val avgText = "%02d:%02d".format(avgSeconds / 60, avgSeconds % 60)

    HandleSystemBack(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(title = stringResource(R.string.statistics), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 89.dp)
                    .paiggyCard(shape = RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryValue(
                        value = stats.puzzlesCompleted.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(palette.hairline)
                    )
                    SummaryValue(
                        value = stringResource(R.string.stat_days_fmt, stats.currentStreak),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(palette.hairline)
                    )
                    SummaryValue(
                        value = avgText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryLabel(
                        label = stringResource(R.string.stat_puzzles_completed),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(1.dp))
                    SummaryLabel(
                        label = stringResource(R.string.stat_current_streak),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(1.dp))
                    SummaryLabel(
                        label = stringResource(R.string.stat_average_time),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.stats_details),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.secondaryText,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val rows = listOf(
                stringResource(R.string.stat_puzzles_completed) to stats.puzzlesCompleted.toString(),
                stringResource(R.string.stat_hard_completed) to stats.hardCompleted.toString(),
                stringResource(R.string.stat_current_streak) to stringResource(R.string.stat_days_fmt, stats.currentStreak),
                stringResource(R.string.stat_best_streak) to stringResource(R.string.stat_days_fmt, stats.bestStreak),
                stringResource(R.string.stat_total_time) to stringResource(
                    R.string.stat_min_fmt,
                    (stats.totalTimeSeconds / 60).toInt()
                ),
                stringResource(R.string.stat_average_time) to avgText
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .paiggyCard(shape = RoundedCornerShape(16.dp))
            ) {
                rows.forEachIndexed { index, (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            value,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (index != rows.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(palette.hairline)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.SummaryValue(
    value: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = value,
        modifier = modifier
            .alignByBaseline()
            .fillMaxWidth(),
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

@Composable
private fun SummaryLabel(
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
