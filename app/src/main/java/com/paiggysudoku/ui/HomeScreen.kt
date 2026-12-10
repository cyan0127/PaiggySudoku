package com.paiggysudoku.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.paiggysudoku.R
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun HomeScreen(
    onPlayDaily: () -> Unit,
    onPractice: () -> Unit,
    onQuickTest: () -> Unit = {},
    onStats: () -> Unit,
    onAchievements: () -> Unit,
    onSettings: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val menuButtonModifier = Modifier
        .widthIn(max = 280.dp)
        .fillMaxWidth()
    val showQuickTest = Settings.testMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                if (resolveAppDarkTheme()) R.drawable.logo_paiggy_dark else R.drawable.logo_paiggy
            ),
            contentDescription = stringResource(R.string.logo_cd),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.app_name),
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

        HomeMenuButton(
            label = stringResource(R.string.play_daily),
            onClick = onPlayDaily,
            modifier = menuButtonModifier,
            containerColor = accent,
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        HomeMenuButton(
            label = stringResource(R.string.practice),
            onClick = onPractice,
            modifier = menuButtonModifier
        )
        if (showQuickTest) {
            Spacer(modifier = Modifier.height(10.dp))
            HomeMenuButton(
                label = stringResource(R.string.home_quick_test),
                onClick = onQuickTest,
                modifier = menuButtonModifier
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HomeMenuButton(
            label = stringResource(R.string.statistics),
            onClick = onStats,
            modifier = menuButtonModifier
        )
        Spacer(modifier = Modifier.height(10.dp))
        HomeMenuButton(
            label = stringResource(R.string.achievements),
            onClick = onAchievements,
            modifier = menuButtonModifier
        )
        Spacer(modifier = Modifier.height(10.dp))
        HomeMenuButton(
            label = stringResource(R.string.settings),
            onClick = onSettings,
            modifier = menuButtonModifier
        )
    }
}

@Composable
private fun HomeMenuButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = QuietPurple,
    shape: RoundedCornerShape = RoundedCornerShape(14.dp)
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = shape
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
    }
}
