package com.paiggysudoku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "game_snapshot")

class GameSnapshotStore(context: Context) : SnapshotDiskStore {
    private val dataStore = context.applicationContext.gameDataStore

    private val schemaKey = intPreferencesKey("schema_version")
    private val hasKey = booleanPreferencesKey("has_snapshot")
    private val isDailyKey = booleanPreferencesKey("is_daily")
    private val dailyDateKey = stringPreferencesKey("daily_date")
    private val difficultyKey = stringPreferencesKey("difficulty")
    private val seedKey = longPreferencesKey("seed")
    private val boardKey = stringPreferencesKey("board")
    private val marksKey = stringPreferencesKey("marks")
    private val elapsedKey = longPreferencesKey("elapsed")
    private val mistakesKey = intPreferencesKey("mistakes")

    suspend fun load(): GameSnapshot? {
        val prefs = dataStore.data.first()
        if (prefs[hasKey] != true) return null
        val board = prefs[boardKey] ?: return null
        // Untagged legacy dumps are the first supported layout (v1), not "whatever
        // SCHEMA_VERSION is today" — that stays correct when we bump past 1.
        val raw = GameSnapshot(
            schemaVersion = prefs[schemaKey] ?: GameSnapshotValidator.MIN_SUPPORTED_SCHEMA,
            isDaily = prefs[isDailyKey] ?: false,
            dailyDate = prefs[dailyDateKey],
            difficulty = prefs[difficultyKey] ?: "Medium",
            seed = prefs[seedKey] ?: 0L,
            board = board,
            marks = prefs[marksKey] ?: "",
            elapsedSeconds = prefs[elapsedKey] ?: 0L,
            mistakes = prefs[mistakesKey] ?: 0
        )
        val migrated = GameSnapshotMigrations.migrateToCurrent(raw) ?: return null
        return migrated.takeIf { GameSnapshotValidator.isStructurallyValid(it) }
    }

    override suspend fun save(snapshot: GameSnapshot) {
        dataStore.edit { prefs ->
            prefs[schemaKey] = SCHEMA_VERSION
            prefs[hasKey] = true
            prefs[isDailyKey] = snapshot.isDaily
            if (snapshot.dailyDate != null) {
                prefs[dailyDateKey] = snapshot.dailyDate
            } else {
                prefs.remove(dailyDateKey)
            }
            prefs[difficultyKey] = snapshot.difficulty
            prefs[seedKey] = snapshot.seed
            prefs[boardKey] = snapshot.board
            prefs[marksKey] = snapshot.marks
            prefs[elapsedKey] = snapshot.elapsedSeconds
            prefs[mistakesKey] = snapshot.mistakes
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    companion object {
        const val SCHEMA_VERSION = 1
    }
}
