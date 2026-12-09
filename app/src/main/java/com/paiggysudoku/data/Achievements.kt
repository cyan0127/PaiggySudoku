package com.paiggysudoku.data

import androidx.annotation.StringRes
import com.paiggysudoku.R

data class Achievement(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val unlocked: Boolean = false
)

object Achievements {
    val all = listOf(
        Achievement("first", R.string.ach_first_title, R.string.ach_first_desc),
        Achievement("streak3", R.string.ach_streak3_title, R.string.ach_streak3_desc),
        Achievement("streak7", R.string.ach_streak7_title, R.string.ach_streak7_desc),
        Achievement("streak14", R.string.ach_streak14_title, R.string.ach_streak14_desc),
        Achievement("ten", R.string.ach_ten_title, R.string.ach_ten_desc),
        Achievement("twentyfive", R.string.ach_twentyfive_title, R.string.ach_twentyfive_desc),
        Achievement("fifty", R.string.ach_fifty_title, R.string.ach_fifty_desc),
        Achievement("hundred", R.string.ach_hundred_title, R.string.ach_hundred_desc),
        Achievement("fast", R.string.ach_fast_title, R.string.ach_fast_desc),
        Achievement("hour", R.string.ach_hour_title, R.string.ach_hour_desc),
        Achievement("hard1", R.string.ach_hard1_title, R.string.ach_hard1_desc),
        Achievement("hard5", R.string.ach_hard5_title, R.string.ach_hard5_desc)
    )

    fun check(stats: Stats): List<Achievement> {
        return all.map { ach ->
            val unlocked = when (ach.id) {
                "first" -> stats.puzzlesCompleted >= 1
                "streak3" -> stats.bestStreak >= 3
                "streak7" -> stats.bestStreak >= 7
                "streak14" -> stats.bestStreak >= 14
                "ten" -> stats.puzzlesCompleted >= 10
                "twentyfive" -> stats.puzzlesCompleted >= 25
                "fifty" -> stats.puzzlesCompleted >= 50
                "hundred" -> stats.puzzlesCompleted >= 100
                "fast" -> stats.lastTimeSeconds in 1..299
                "hour" -> stats.totalTimeSeconds >= 3600
                "hard1" -> stats.hardCompleted >= 1
                "hard5" -> stats.hardCompleted >= 5
                else -> false
            }
            ach.copy(unlocked = unlocked)
        }
    }
}
