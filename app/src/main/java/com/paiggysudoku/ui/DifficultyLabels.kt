package com.paiggysudoku.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.paiggysudoku.R

object DifficultyKeys {
    const val Easy = "Easy"
    const val Medium = "Medium"
    const val Hard = "Hard"

    val all = listOf(Easy, Medium, Hard)
}

@StringRes
fun difficultyLabelRes(key: String): Int = when (key) {
    DifficultyKeys.Easy -> R.string.difficulty_easy
    DifficultyKeys.Hard -> R.string.difficulty_hard
    else -> R.string.difficulty_medium
}

@Composable
fun difficultyLabel(key: String): String = stringResource(difficultyLabelRes(key))
