package com.paiggysudoku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = QuietPurple,
    onPrimary = CreamBackground,
    background = CreamBackground,
    onBackground = DeepPurpleText,
    surface = CreamBackground,
    onSurface = DeepPurpleText,
    secondary = QuietPurple,
    onSecondary = CreamBackground
)

@Composable
fun PaiggySudokuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
