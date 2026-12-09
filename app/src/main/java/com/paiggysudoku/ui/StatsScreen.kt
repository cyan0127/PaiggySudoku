package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun StatsScreen(onBack: () -> Unit) {
    val stats by StatsRepository.stats.collectAsState()

    val avgSeconds = if (stats.puzzlesCompleted > 0)
        stats.totalTimeSeconds / stats.puzzlesCompleted else 0L
    val avgText = "%02d:%02d".format(avgSeconds / 60, avgSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Statistics",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        StatCard("Puzzles completed", stats.puzzlesCompleted.toString())
        StatCard("Hard completed", stats.hardCompleted.toString())
        StatCard("Current streak", "${stats.currentStreak} days")
        StatCard("Best streak", "${stats.bestStreak} days")
        StatCard("Total time", "${stats.totalTimeSeconds / 60} min")
        StatCard("Average time", avgText)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack) {
            Text("Back")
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
