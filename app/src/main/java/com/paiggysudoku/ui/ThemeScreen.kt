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
fun ThemeScreen(onBack: () -> Unit) {
    HandleSystemBack(onBack = onBack)
    val context = LocalContext.current
    val selected = AppThemeController.mode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(title = stringResource(R.string.setting_appearance), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            AppThemeMode.entries.forEach { mode ->
                PaiggySelectRow(
                    label = themeModeDisplayName(mode),
                    selected = mode == selected,
                    onClick = { AppThemeController.set(context, mode) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }
        }
    }
}
