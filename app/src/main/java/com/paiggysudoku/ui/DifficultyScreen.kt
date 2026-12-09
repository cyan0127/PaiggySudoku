package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun DifficultyScreen(
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Choose Difficulty",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        listOf("Easy", "Medium", "Hard").forEach { diff ->
            Button(
                onClick = { onSelect(diff) },
                colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(diff, modifier = Modifier.padding(horizontal = 32.dp, vertical = 6.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
            Text("Back")
        }
    }
}
