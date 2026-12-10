package com.paiggysudoku.data

data class Stats(
    val puzzlesCompleted: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalTimeSeconds: Long = 0,
    val lastTimeSeconds: Long = 0,
    val hardCompleted: Int = 0,
    /** Epoch day of the last daily-challenge completion that advanced the streak, or null. */
    val lastStreakEpochDay: Long? = null
)
