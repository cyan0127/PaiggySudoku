package com.paiggysudoku

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.paiggysudoku.data.GameSnapshotRepository
import com.paiggysudoku.data.StatsRepository
import com.paiggysudoku.ui.AchievementsScreen
import com.paiggysudoku.ui.AppLocaleController
import com.paiggysudoku.ui.AppThemeController
import com.paiggysudoku.ui.DifficultyKeys
import com.paiggysudoku.ui.GameScreen
import com.paiggysudoku.ui.HomeScreen
import com.paiggysudoku.ui.LanguageScreen
import com.paiggysudoku.ui.ProvideAppLocale
import com.paiggysudoku.ui.Settings
import com.paiggysudoku.ui.SettingsScreen
import com.paiggysudoku.ui.SplashScreen
import com.paiggysudoku.ui.StatsScreen
import com.paiggysudoku.ui.ThemeScreen
import com.paiggysudoku.ui.rememberReduceMotion
import com.paiggysudoku.ui.resolveAppDarkTheme
import com.paiggysudoku.ui.theme.PaiggySudokuTheme
import kotlinx.coroutines.delay

enum class Screen { Home, Game, Stats, Achievements, Settings, Language, Appearance }

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AppLocaleController.init(this)
        AppThemeController.init(this)
        AppThemeController.applyLaunchNightMode(this)
        Settings.init(this)
        StatsRepository.init(this)
        GameSnapshotRepository.init(this)
        installSplashScreen()
        super.onCreate(savedInstanceState)
        disableOemForceDark()
        syncWindowBackground()
        enableEdgeToEdge()
        setContent {
            disableOemForceDark()
            var screen by remember { mutableStateOf(Screen.Home) }
            var isDaily by remember { mutableStateOf(true) }
            var difficulty by remember { mutableStateOf(DifficultyKeys.Easy) }
            var testSession by remember { mutableStateOf(false) }
            var showSplash by rememberSaveable { mutableStateOf(true) }
            val darkTheme = resolveAppDarkTheme()
            val reduceMotion = rememberReduceMotion()
            SideEffect { syncWindowBackground() }

            PaiggySudokuTheme(darkTheme = darkTheme) {
                ProvideAppLocale {
                    LaunchedEffect(Unit) {
                        if (showSplash) {
                            delay(if (reduceMotion) 0 else 700)
                            showSplash = false
                        }
                    }
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = if (reduceMotion) snap() else tween(700),
                        label = "splash"
                    ) { splashVisible ->
                        if (splashVisible) {
                            SplashScreen(dark = darkTheme)
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                when (screen) {
                                    Screen.Home -> HomeScreen(
                                        onPlayDaily = {
                                            isDaily = true
                                            testSession = false
                                            screen = Screen.Game
                                        },
                                        onPractice = { selected ->
                                            isDaily = false
                                            difficulty = selected
                                            testSession = false
                                            screen = Screen.Game
                                        },
                                        onQuickTest = {
                                            isDaily = false
                                            difficulty = DifficultyKeys.Easy
                                            testSession = true
                                            screen = Screen.Game
                                        },
                                        onStats = { screen = Screen.Stats },
                                        onAchievements = { screen = Screen.Achievements },
                                        onSettings = { screen = Screen.Settings }
                                    )
                                    Screen.Game -> GameScreen(
                                        isDaily = isDaily,
                                        difficulty = difficulty,
                                        testMode = testSession,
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
        }
    }

    override fun onResume() {
        super.onResume()
        disableOemForceDark()
        syncWindowBackground()
    }

    private fun disableOemForceDark() {
        // OnePlus can still darken a light Compose theme while the system is in
        // night mode, even when the theme sets forceDarkAllowed=false.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }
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
