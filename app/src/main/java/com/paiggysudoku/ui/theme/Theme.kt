package com.paiggysudoku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView

data class PaiggyPalette(
    val cardSurface: Color,
    val dropdownSurface: Color,
    val pauseOverlay: Color,
    val pauseBorder: Color,
    val playerDigit: Color,
    val givenDigit: Color,
    val noteDigit: Color,
    val secondaryText: Color,
    val hairline: Color,
    val conflictText: Color,
    val slogan: Color,
    val iconButtonFill: Color,
    val selectedFill: Color,
    val unlockedLockedFill: Color,
    val dailyFill: Color,
    val dailyBorder: Color,
    val dropdownTriggerBorder: Color,
    val dropdownTriggerBorderOpen: Color,
    val dropdownMenuBorder: Color,
    val outlineStroke: Color
)

val LightPaiggyPalette = PaiggyPalette(
    cardSurface = LightCardSurface,
    dropdownSurface = LightDropdownSurface,
    pauseOverlay = LightPauseOverlay,
    pauseBorder = QuietPurple.copy(alpha = 0.22f),
    playerDigit = LightPrimary,
    givenDigit = DeepPurpleText,
    noteDigit = LightNoteDigit,
    secondaryText = LightSecondaryText,
    hairline = QuietPurple.copy(alpha = 0.20f),
    conflictText = ConflictText,
    slogan = QuietPurple,
    iconButtonFill = QuietPurple.copy(alpha = 0.08f),
    selectedFill = LightPrimary.copy(alpha = 0.11f),
    unlockedLockedFill = LightUnlockedCard.copy(alpha = 0.72f),
    dailyFill = QuietPurple.copy(alpha = 0.06f),
    dailyBorder = QuietPurple.copy(alpha = 0.26f),
    dropdownTriggerBorder = QuietPurple.copy(alpha = 0.34f),
    dropdownTriggerBorderOpen = LightPrimary.copy(alpha = 0.50f),
    dropdownMenuBorder = DeepPurpleText.copy(alpha = 0.14f),
    outlineStroke = QuietPurple.copy(alpha = 0.38f)
)

val DarkPaiggyPalette = PaiggyPalette(
    cardSurface = DarkSurface,
    dropdownSurface = DarkDropdownSurface,
    pauseOverlay = DarkSurface,
    pauseBorder = DarkPurple.copy(alpha = 0.26f),
    playerDigit = DarkAccent,
    givenDigit = DarkGivenDigit,
    noteDigit = DarkNoteDigit,
    secondaryText = DarkSecondaryText,
    hairline = DarkPurple.copy(alpha = 0.22f),
    conflictText = DarkConflictText,
    slogan = DarkPurple,
    iconButtonFill = DarkText.copy(alpha = 0.07f),
    selectedFill = DarkPurple.copy(alpha = 0.17f),
    unlockedLockedFill = Color(0xFF211C26),
    dailyFill = DarkPurple.copy(alpha = 0.08f),
    dailyBorder = DarkPurple.copy(alpha = 0.30f),
    dropdownTriggerBorder = DarkPurple.copy(alpha = 0.40f),
    dropdownTriggerBorderOpen = DarkAccent.copy(alpha = 0.55f),
    dropdownMenuBorder = DarkPurple.copy(alpha = 0.28f),
    outlineStroke = DarkPurple.copy(alpha = 0.38f)
)

val LocalPaiggyPalette = staticCompositionLocalOf { LightPaiggyPalette }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = CreamBackground,
    background = CreamBackground,
    onBackground = DeepPurpleText,
    surface = LightCardSurface,
    onSurface = DeepPurpleText,
    onSurfaceVariant = LightSecondaryText,
    secondary = LightPrimary,
    onSecondary = CreamBackground,
    outline = QuietPurple
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPurple,
    onPrimary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    onSurfaceVariant = DarkSecondaryText,
    secondary = DarkAccent,
    onSecondary = DarkBackground,
    outline = DarkPurple
)

@Composable
fun PaiggySudokuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    SideEffect {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            view.isForceDarkAllowed = false
        }
    }
    CompositionLocalProvider(
        LocalPaiggyPalette provides if (darkTheme) DarkPaiggyPalette else LightPaiggyPalette
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
