package com.paiggysudoku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stats")

class StatsStore(private val context: Context) {
    private val puzzlesKey = intPreferencesKey("puzzles")
    private val streakKey = intPreferencesKey("streak")
    private val bestKey = intPreferencesKey("best")
    private val timeKey = longPreferencesKey("time")

    val stats: Flow<Stats> = context.dataStore.data.map { prefs ->
        Stats(
            puzzlesCompleted = prefs[puzzlesKey] ?: 0,
            currentStreak = prefs[streakKey] ?: 0,
            bestStreak = prefs[bestKey] ?: 0,
            totalTimeSeconds = prefs[timeKey] ?: 0L
        )
    }

    suspend fun update(stats: Stats) {
        context.dataStore.edit { prefs ->
            prefs[puzzlesKey] = stats.puzzlesCompleted
            prefs[streakKey] = stats.currentStreak
            prefs[bestKey] = stats.bestStreak
            prefs[timeKey] = stats.totalTimeSeconds
        }
    }
}
