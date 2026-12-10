package com.paiggysudoku

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.paiggysudoku.data.GameSnapshotRepository
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.AchievementsScreen
import com.paiggysudoku.ui.AppLocaleController
import com.paiggysudoku.ui.AppThemeController
import com.paiggysudoku.ui.DifficultyKeys
import com.paiggysudoku.ui.DifficultyScreen
import com.paiggysudoku.ui.GameScreen
import com.paiggysudoku.ui.HomeScreen
import com.paiggysudoku.ui.LanguageScreen
import com.paiggysudoku.ui.ProvideAppLocale
import com.paiggysudoku.ui.Settings
import com.paiggysudoku.ui.SettingsScreen
import com.paiggysudoku.ui.StatsScreen
import com.paiggysudoku.ui.ThemeScreen
import com.paiggysudoku.ui.resolveAppDarkTheme
import com.paiggysudoku.ui.theme.PaiggySudokuTheme

enum class Screen { Home, Difficulty, Game, Stats, Achievements, Settings, Language, Appearance }

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        AppLocaleController.init(this)
        AppThemeController.init(this)
        Settings.init(this)
        StatsRepository.init(this)
        GameSnapshotRepository.init(this)
        super.onCreate(savedInstanceState)
        syncWindowBackground()
        enableEdgeToEdge()
        setContent {
            var screen by remember { mutableStateOf(Screen.Home) }
            var isDaily by remember { mutableStateOf(true) }
            var difficulty by remember { mutableStateOf(DifficultyKeys.Medium) }
            val darkTheme = resolveAppDarkTheme()
            SideEffect { syncWindowBackground() }

            PaiggySudokuTheme(darkTheme = darkTheme) {
                ProvideAppLocale {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (screen) {
                            Screen.Home -> HomeScreen(
                                onPlayDaily = {
                                    isDaily = true
                                    screen = Screen.Game
                                },
                                onPractice = {
                                    isDaily = false
                                    screen = Screen.Difficulty
                                },
                                onQuickTest = {
                                    isDaily = false
                                    difficulty = DifficultyKeys.Easy
                                    screen = Screen.Game
                                },
                                onStats = { screen = Screen.Stats },
                                onAchievements = { screen = Screen.Achievements },
                                onSettings = { screen = Screen.Settings }
                            )
                            Screen.Difficulty -> DifficultyScreen(
                                onSelect = { diff ->
                                    difficulty = diff
                                    screen = Screen.Game
                                },
                                onBack = { screen = Screen.Home }
                            )
                            Screen.Game -> GameScreen(
                                isDaily = isDaily,
                                difficulty = difficulty,
                                onBack = { screen = Screen.Home }
                            )
                            Screen.Stats -> StatsScreen(onBack = { screen = Screen.Home })
                            Screen.Achievements -> AchievementsScreen(onBack = { screen = Screen.Home })
                            Screen.Settings -> SettingsScreen(
                                onBack = { screen = Screen.Home },
                                onOpenAppearance = { screen = Screen.Appearance },
                                onOpenLanguage = { screen = Screen.Language }
                            )
                            Screen.Language -> LanguageScreen(
                                onBack = { screen = Screen.Settings }
                            )
                            Screen.Appearance -> ThemeScreen(
                                onBack = { screen = Screen.Settings }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        syncWindowBackground()
    }

    private fun syncWindowBackground() {
        val color = if (AppThemeController.resolveDark(this)) {
            Color.parseColor("#1C1820")
        } else {
            Color.parseColor("#F7F3EB")
        }
        window.setBackgroundDrawable(ColorDrawable(color))
    }
}
