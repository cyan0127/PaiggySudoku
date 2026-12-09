package com.paiggysudoku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.prefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

data class AppPrefs(
    val schemaVersion: Int = PrefsStore.SCHEMA_VERSION,
    val showConflicts: Boolean = true,
    val autoClearPencil: Boolean = true,
    val hapticFeedback: Boolean = true
)

class PrefsStore(context: Context) {
    private val dataStore = context.applicationContext.prefsDataStore

    private val schemaKey = intPreferencesKey("schema_version")
    private val conflictsKey = booleanPreferencesKey("show_conflicts")
    private val autoClearKey = booleanPreferencesKey("auto_clear_pencil")
    private val hapticKey = booleanPreferencesKey("haptic_feedback")

    val prefs = dataStore.data.map { p ->
        AppPrefs(
            schemaVersion = p[schemaKey] ?: SCHEMA_VERSION,
            showConflicts = p[conflictsKey] ?: true,
            autoClearPencil = p[autoClearKey] ?: true,
            hapticFeedback = p[hapticKey] ?: true
        )
    }

    suspend fun load(): AppPrefs = prefs.first()

    suspend fun save(value: AppPrefs) {
        dataStore.edit { p ->
            p[schemaKey] = SCHEMA_VERSION
            p[conflictsKey] = value.showConflicts
            p[autoClearKey] = value.autoClearPencil
            p[hapticKey] = value.hapticFeedback
        }
    }

    companion object {
        const val SCHEMA_VERSION = 1
    }
}
