package com.paiggysudoku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(name = "stats")

class StatsStore(context: Context) {
    private val dataStore = context.applicationContext.statsDataStore

    private val schemaKey = intPreferencesKey("schema_version")
    private val puzzlesKey = intPreferencesKey("puzzles")
    private val streakKey = intPreferencesKey("streak")
    private val bestKey = intPreferencesKey("best")
    private val timeKey = longPreferencesKey("time")
    private val lastTimeKey = longPreferencesKey("last_time")
    private val hardKey = intPreferencesKey("hard_completed")
    private val lastStreakDayKey = longPreferencesKey("last_streak_day")

    val stats: Flow<Stats> = dataStore.data.map { prefs ->
        Stats(
            puzzlesCompleted = prefs[puzzlesKey] ?: 0,
            currentStreak = prefs[streakKey] ?: 0,
            bestStreak = prefs[bestKey] ?: 0,
            totalTimeSeconds = prefs[timeKey] ?: 0L,
            lastTimeSeconds = prefs[lastTimeKey] ?: 0L,
            hardCompleted = prefs[hardKey] ?: 0,
            lastStreakEpochDay = prefs[lastStreakDayKey]
        )
    }

    suspend fun load(): Stats = stats.first()

    suspend fun update(stats: Stats) {
        dataStore.edit { prefs ->
            prefs[schemaKey] = SCHEMA_VERSION
            prefs[puzzlesKey] = stats.puzzlesCompleted
            prefs[streakKey] = stats.currentStreak
            prefs[bestKey] = stats.bestStreak
            prefs[timeKey] = stats.totalTimeSeconds
            prefs[lastTimeKey] = stats.lastTimeSeconds
            prefs[hardKey] = stats.hardCompleted
            val lastDay = stats.lastStreakEpochDay
            if (lastDay != null) {
                prefs[lastStreakDayKey] = lastDay
            } else {
                prefs.remove(lastStreakDayKey)
            }
        }
    }

    companion object {
        const val SCHEMA_VERSION = 2
    }
}
