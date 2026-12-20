package com.paiggysudoku.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import java.util.Locale

enum class AppLanguage(val storageKey: String) {
    System("system"),
    English("en"),
    TraditionalChinese("zh-TW"),
    Japanese("ja"),
    Korean("ko");

    companion object {
        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { it.storageKey == value } ?: System
    }
}

/**
 * In-app locale (LocalSend-style): update state → Compose rebuilds with a
 * localized Context. No Activity recreate, no flash.
 */
object AppLocaleController {
    private const val PREFS = "app_locale"
    private const val KEY = "language"

    var language by mutableStateOf(AppLanguage.System)
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY, null)
        language = if (stored != null) {
            AppLanguage.fromStorage(stored)
        } else {
            // One-time migrate from older AppCompat application-locales builds.
            migrateFromAppCompat().also {
                prefs.edit().putString(KEY, it.storageKey).apply()
            }
        }
        // Do not call AppCompatDelegate.setApplicationLocales — that recreates the Activity.
    }

    fun set(context: Context, language: AppLanguage) {
        if (this.language == language) return
        this.language = language
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, language.storageKey)
            .apply()
    }

    private fun migrateFromAppCompat(): AppLanguage {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (tags.isBlank()) return AppLanguage.System
        return when {
            tags.startsWith("zh-TW", ignoreCase = true) ||
                tags.startsWith("zh-Hant", ignoreCase = true) -> AppLanguage.TraditionalChinese
            tags.startsWith("ja", ignoreCase = true) -> AppLanguage.Japanese
            tags.startsWith("ko", ignoreCase = true) -> AppLanguage.Korean
            tags.startsWith("en", ignoreCase = true) -> AppLanguage.English
            else -> AppLanguage.System
        }
    }
}

fun AppLanguage.wrapContext(base: Context): Context {
    val locales = when (this) {
        AppLanguage.System -> Resources.getSystem().configuration.locales
        AppLanguage.English -> LocaleList(Locale.forLanguageTag("en"))
        AppLanguage.TraditionalChinese -> LocaleList(Locale.forLanguageTag("zh-TW"))
        AppLanguage.Japanese -> LocaleList(Locale.forLanguageTag("ja"))
        AppLanguage.Korean -> LocaleList(Locale.forLanguageTag("ko"))
    }
    val config = Configuration(base.resources.configuration)
    config.setLocales(locales)
    return base.createConfigurationContext(config)
}

@Composable
fun ProvideAppLocale(content: @Composable () -> Unit) {
    val language = AppLocaleController.language
    val base = LocalContext.current
    val localized = remember(language, base) { language.wrapContext(base) }

    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.resources.configuration
    ) {
        // Force a clean subtree rebuild when locale changes (like TranslationProvider).
        key(language) {
            content()
        }
    }
}

/**
 * Dialog and Popup windows reset LocalContext to the Activity, so in-app
 * language would otherwise fall back to the system locale.
 */
@Composable
fun PaiggyDialog(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ProvideAppLocale(content)
    }
}
