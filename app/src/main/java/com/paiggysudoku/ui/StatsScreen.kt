package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.paiggysudoku.R
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun StatsScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        StatsRepository.refreshStreakForDisplay()
    }
    val stats by StatsRepository.stats.collectAsState()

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
            StatCard(
                stringResource(R.string.stat_puzzles_completed),
                stats.puzzlesCompleted.toString()
            )
            StatCard(
                stringResource(R.string.stat_hard_completed),
                stats.hardCompleted.toString()
            )
            StatCard(
                stringResource(R.string.stat_current_streak),
                stringResource(R.string.stat_days_fmt, stats.currentStreak)
            )
            StatCard(
                stringResource(R.string.stat_best_streak),
                stringResource(R.string.stat_days_fmt, stats.bestStreak)
            )
            StatCard(
                stringResource(R.string.stat_total_time),
                stringResource(R.string.stat_min_fmt, (stats.totalTimeSeconds / 60).toInt())
            )
            StatCard(stringResource(R.string.stat_average_time), avgText)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = QuietPurple.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = QuietPurple
            )
        }
    }
}
