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
import com.paiggysudoku.ui.GameScreen
import com.paiggysudoku.ui.HomeScreen
import com.paiggysudoku.ui.theme.PaiggySudokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var showGame by remember { mutableStateOf(false) }

            PaiggySudokuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (showGame) {
                        GameScreen(onBack = { showGame = false })
                    } else {
                        HomeScreen(onPlay = { showGame = true })
                    }
                }
            }
        }
    }
}
