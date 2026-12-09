package com.paiggysudoku.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object StatsRepository {
    private val _stats = MutableStateFlow(Stats())
    val stats: StateFlow<Stats> = _stats

    fun onPuzzleCompleted(timeSeconds: Long, isHard: Boolean = false) {
        val current = _stats.value
        _stats.value = current.copy(
            puzzlesCompleted = current.puzzlesCompleted + 1,
            currentStreak = current.currentStreak + 1,
            bestStreak = maxOf(current.bestStreak, current.currentStreak + 1),
            totalTimeSeconds = current.totalTimeSeconds + timeSeconds,
            lastTimeSeconds = timeSeconds,
            hardCompleted = current.hardCompleted + if (isHard) 1 else 0
        )
    }

    fun resetStreak() {
        _stats.value = _stats.value.copy(currentStreak = 0)
    }
}
