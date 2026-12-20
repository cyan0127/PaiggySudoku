package com.paiggysudoku.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.paiggysudoku.R

@Composable
fun LanguageScreen(onBack: () -> Unit) {
    HandleSystemBack(onBack = onBack)
    val context = LocalContext.current
    val selected = AppLocaleController.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(title = stringResource(R.string.setting_language), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            AppLanguage.entries.forEach { language ->
                PaiggySelectRow(
                    label = languageDisplayName(language),
                    selected = language == selected,
                    onClick = { AppLocaleController.set(context, language) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun languageDisplayName(language: AppLanguage): String = when (language) {
    AppLanguage.System -> stringResource(R.string.language_system)
    AppLanguage.English -> stringResource(R.string.language_english)
    AppLanguage.TraditionalChinese -> stringResource(R.string.language_zh_tw)
    AppLanguage.Japanese -> stringResource(R.string.language_japanese)
    AppLanguage.Korean -> stringResource(R.string.language_korean)
}
