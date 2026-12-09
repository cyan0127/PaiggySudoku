package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paiggysudoku.data.StatsRepository

@Composable
fun StatsScreen(onBack: () -> Unit) {
    val stats by StatsRepository.stats.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)

        Text("Puzzles completed: ${stats.puzzlesCompleted}")
        Text("Current streak: ${stats.currentStreak}")
        Text("Best streak: ${stats.bestStreak}")
        Text("Total time: ${stats.totalTimeSeconds / 60} min")

        Button(onClick = onBack) { Text("Back") }
    }
}
