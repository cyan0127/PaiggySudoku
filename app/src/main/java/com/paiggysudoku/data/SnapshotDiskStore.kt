package com.paiggysudoku.data

interface SnapshotDiskStore {
    suspend fun save(snapshot: GameSnapshot)
    suspend fun clear()
}
