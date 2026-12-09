package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.paiggysudoku.R
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun HomeScreen(
    onPlayDaily: () -> Unit,
    onPractice: () -> Unit,
    onStats: () -> Unit,
    onAchievements: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape),
                color = QuietPurple.copy(alpha = 0.08f)
            ) {}
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                color = QuietPurple.copy(alpha = 0.18f)
            ) {}
        }

        Spacer(modifier = Modifier.height(28.dp))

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
            modifier = Modifier.padding(top = 10.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onPlayDaily,
            colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Play Daily", modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onPractice,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Practice", modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onStats,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Statistics", modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onAchievements,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Achievements", modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onSettings,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Settings", modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
        }
    }
}
