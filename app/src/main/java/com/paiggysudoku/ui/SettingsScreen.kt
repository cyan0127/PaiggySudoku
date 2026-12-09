package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paiggysudoku.ui.theme.QuietPurple

object Settings {
    var showConflicts by mutableStateOf(true)
    var autoClearPencil by mutableStateOf(true)
    var darkMode by mutableStateOf(false)
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var showConflicts by remember { mutableStateOf(Settings.showConflicts) }
    var autoClear by remember { mutableStateOf(Settings.autoClearPencil) }
    var darkMode by remember { mutableStateOf(Settings.darkMode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingRow(
            title = "Dark mode",
            subtitle = "Quiet dark theme for nighttime",
            checked = darkMode,
            onCheckedChange = {
                darkMode = it
                Settings.darkMode = it
            }
        )

        SettingRow(
            title = "Show conflicts",
            subtitle = "Highlight cells with conflicting numbers",
            checked = showConflicts,
            onCheckedChange = {
                showConflicts = it
                Settings.showConflicts = it
            }
        )

        SettingRow(
            title = "Auto-clear pencil",
            subtitle = "Remove pencil marks when placing a number",
            checked = autoClear,
            onCheckedChange = {
                autoClear = it
                Settings.autoClearPencil = it
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
            Text("Back")
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = QuietPurple.copy(alpha = 0.06f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
