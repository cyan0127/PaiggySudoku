package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.paiggysudoku.R
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun HomeScreen(
    onPlay: () -> Unit,
    onStats: () -> Unit,
    onAchievements: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "PaiggySudoku",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.slogan),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onPlay,
            colors = ButtonDefaults.buttonColors(containerColor = QuietPurple)
        ) {
            Text("Play Daily")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onStats) {
            Text("Statistics")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onAchievements) {
            Text("Achievements")
        }
    }
}
