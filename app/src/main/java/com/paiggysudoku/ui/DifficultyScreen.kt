package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
fun DifficultyScreen(
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    HandleSystemBack(onBack = onBack)

    val menuButtonModifier = Modifier
        .widthIn(max = 280.dp)
        .fillMaxWidth()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 32.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(title = stringResource(R.string.choose_difficulty), onBack = onBack)

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DifficultyKeys.all.forEachIndexed { index, key ->
                if (index > 0) Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onSelect(key) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = menuButtonModifier
                ) {
                    Text(
                        text = difficultyLabel(key),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
