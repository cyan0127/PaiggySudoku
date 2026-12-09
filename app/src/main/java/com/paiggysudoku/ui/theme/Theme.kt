package com.paiggysudoku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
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

private val DarkColorScheme = darkColorScheme(
    primary = DarkPurple,
    onPrimary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    secondary = DarkPurple,
    onSecondary = DarkBackground
)

@Composable
fun PaiggySudokuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
