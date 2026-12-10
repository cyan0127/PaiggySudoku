package com.paiggysudoku.ui

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.paiggysudoku.R

enum class AppThemeMode(val storageKey: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    companion object {
        fun fromStorage(value: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == value } ?: System
    }
}

object AppThemeController {
    private const val PREFS = "app_theme"
    private const val KEY = "mode"

    var mode by mutableStateOf(AppThemeMode.System)
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        mode = AppThemeMode.fromStorage(prefs.getString(KEY, AppThemeMode.System.storageKey))
        applyNightMode()
    }

    fun set(context: Context, mode: AppThemeMode) {
        if (this.mode == mode) return
        this.mode = mode
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, mode.storageKey)
            .apply()
        applyNightMode()
    }

    /** In-game sun/moon: flip between explicit Light and Dark. */
    fun toggleLightDark(context: Context) {
        val next = if (resolveDark(context)) AppThemeMode.Light else AppThemeMode.Dark
        set(context, next)
    }

    fun resolveDark(context: Context): Boolean = when (mode) {
        AppThemeMode.System -> {
            val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            night == Configuration.UI_MODE_NIGHT_YES
        }
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }

    /**
     * Keeps Android resource night qualifiers (splash, launcher adaptive icon) aligned
     * with in-app Appearance. Launcher icons still only refresh when the system/launcher
     * reloads them — usually after a dark-mode change or reinstall/reboot.
     */
    private fun applyNightMode() {
        val nightMode = when (mode) {
            AppThemeMode.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            AppThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
            AppThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
        }
        if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }
}

@Composable
fun resolveAppDarkTheme(): Boolean = when (AppThemeController.mode) {
    AppThemeMode.System -> isSystemInDarkTheme()
    AppThemeMode.Light -> false
    AppThemeMode.Dark -> true
}

@Composable
fun themeModeDisplayName(mode: AppThemeMode): String = when (mode) {
    AppThemeMode.System -> stringResource(R.string.theme_system)
    AppThemeMode.Light -> stringResource(R.string.theme_light)
    AppThemeMode.Dark -> stringResource(R.string.theme_dark)
}
