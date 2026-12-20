package com.paiggysudoku.ui

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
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
    }

    /**
     * Apply before the first frame so splash resources follow the in-app theme.
     */
    fun applyLaunchNightMode(context: Context) {
        applyAppCompatNightMode()
        applySystemSplashNightMode(context)
    }

    /**
     * Dark theme forces night mode so the cold-start splash stays dark when the
     * system is light. Light theme follows the system instead of forcing a light
     * uiMode: on the OnePlus QA phone, that override makes the system force-dark
     * the light Compose UI.
     */
    private fun applyAppCompatNightMode() {
        val nightMode = if (mode == AppThemeMode.Dark) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }

    private fun applySystemSplashNightMode(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val uiModeManager = context.getSystemService(UiModeManager::class.java) ?: return
        val nightMode = if (mode == AppThemeMode.Dark) {
            UiModeManager.MODE_NIGHT_YES
        } else {
            UiModeManager.MODE_NIGHT_AUTO
        }
        uiModeManager.setApplicationNightMode(nightMode)
    }

    fun set(context: Context, mode: AppThemeMode) {
        if (this.mode == mode) return
        this.mode = mode
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, mode.storageKey)
            .apply()
        // Persist night mode for the next cold-start splash. Light theme follows
        // the system so OEM force-dark does not recolor the light UI. MainActivity
        // handles uiMode itself so this does not drop the current screen.
        applyAppCompatNightMode()
        applySystemSplashNightMode(context)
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
