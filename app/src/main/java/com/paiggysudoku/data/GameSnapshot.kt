package com.paiggysudoku.data

data class GameSnapshot(
    val schemaVersion: Int = GameSnapshotStore.SCHEMA_VERSION,
    val isDaily: Boolean,
    val dailyDate: String?,
    val difficulty: String,
    val seed: Long,
    val board: String,
    val marks: String,
    val elapsedSeconds: Long,
    val mistakes: Int
)
