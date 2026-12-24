package com.paiggysudoku.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paiggysudoku.R
import com.paiggysudoku.ui.theme.LocalPaiggyPalette

@Composable
fun CompletionDialog(
    timeText: String,
    mistakes: Int,
    newAchievements: List<String>,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 400),
        label = "dialogAlpha"
    )
    val palette = LocalPaiggyPalette.current
    val accent = MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        visible = true
    }

    PaiggyDialog(onDismissRequest = onFinished) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 332.dp)
                .alpha(alpha)
                .paiggyCard(
                    shape = RoundedCornerShape(20.dp),
                    fill = palette.cardSurface
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = palette.cardSurface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.completed),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = accent
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.completion_summary_fmt, timeText, mistakes),
                    fontSize = 15.sp,
                    color = palette.secondaryText
                )

                if (newAchievements.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.10f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            stringResource(R.string.new_achievements),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                        newAchievements.forEach { title ->
                            Text(
                                "· $title",
                                fontSize = 13.sp,
                                color = accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PaiggyPrimaryButton(
                    label = stringResource(R.string.back_to_home),
                    onClick = onFinished,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 274.dp),
                    height = 48.dp
                )
            }
        }
    }
}
