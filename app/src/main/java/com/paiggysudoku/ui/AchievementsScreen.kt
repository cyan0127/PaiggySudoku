package com.paiggysudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paiggysudoku.R
import com.paiggysudoku.data.Achievements
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.theme.LocalPaiggyPalette

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val stats by StatsRepository.stats.collectAsState()
    val achievements = Achievements.check(stats)
    val unlockedCount = achievements.count { it.unlocked }
    val palette = LocalPaiggyPalette.current

    HandleSystemBack(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(
            title = stringResource(R.string.achievements),
            onBack = onBack,
            trailing = {
                Text(
                    text = stringResource(
                        R.string.achievements_unlocked_fmt,
                        unlockedCount,
                        achievements.size
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            achievements.forEach { ach ->
                val shape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .height(65.dp)
                        .clip(shape)
                        .background(
                            if (ach.unlocked) palette.cardSurface else palette.unlockedLockedFill
                        )
                        .border(
                            1.dp,
                            if (ach.unlocked) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                            } else {
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f)
                            },
                            shape
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .then(
                                if (ach.unlocked) {
                                    Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                } else {
                                    Modifier.border(1.dp, palette.secondaryText.copy(alpha = 0.45f), CircleShape)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ach.unlocked) {
                            Text(
                                text = "✓",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Column {
                        Text(
                            stringResource(ach.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ach.unlocked) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                palette.secondaryText
                            }
                        )
                        Text(
                            stringResource(ach.descriptionRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryText
                        )
                    }
                }
            }
        }
    }
}
