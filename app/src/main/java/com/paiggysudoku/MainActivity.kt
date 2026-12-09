package com.paiggysudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.paiggysudoku.ui.AchievementsScreen
import com.paiggysudoku.ui.GameScreen
import com.paiggysudoku.ui.HomeScreen
import com.paiggysudoku.ui.StatsScreen
import com.paiggysudoku.ui.theme.PaiggySudokuTheme

enum class Screen { Home, Game, Stats, Achievements }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var screen by remember { mutableStateOf(Screen.Home) }
            var isDaily by remember { mutableStateOf(true) }

            PaiggySudokuTheme {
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
                                screen = Screen.Game
                            },
                            onStats = { screen = Screen.Stats },
                            onAchievements = { screen = Screen.Achievements }
                        )
                        Screen.Game -> GameScreen(
                            isDaily = isDaily,
                            onBack = { screen = Screen.Home }
                        )
                        Screen.Stats -> StatsScreen(onBack = { screen = Screen.Home })
                        Screen.Achievements -> AchievementsScreen(onBack = { screen = Screen.Home })
                    }
                }
            }
        }
    }
}
