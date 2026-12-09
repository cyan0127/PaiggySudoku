package com.paiggysudoku.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Context
import com.paiggysudoku.BuildConfig
import com.paiggysudoku.R
import com.paiggysudoku.data.AppPrefs
import com.paiggysudoku.data.PrefsStore
import com.paiggysudoku.ui.theme.QuietPurple
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

object Settings {
    var showConflicts by mutableStateOf(true)
        private set
    var autoClearPencil by mutableStateOf(true)
        private set
    var hapticFeedback by mutableStateOf(true)
        private set
    var discardProgressOnExit by mutableStateOf(false)
        private set
    var testMode by mutableStateOf(false)
        private set

    private var store: PrefsStore? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefsStore = PrefsStore(context.applicationContext)
        store = prefsStore
        runBlocking {
            val loaded = prefsStore.load()
            showConflicts = loaded.showConflicts
            autoClearPencil = loaded.autoClearPencil
            hapticFeedback = loaded.hapticFeedback
            discardProgressOnExit = loaded.discardProgressOnExit
            testMode = loaded.testMode
        }
    }

    fun updateShowConflicts(value: Boolean) {
        if (showConflicts == value) return
        showConflicts = value
        persist()
    }

    fun updateAutoClearPencil(value: Boolean) {
        if (autoClearPencil == value) return
        autoClearPencil = value
        persist()
    }

    fun updateHapticFeedback(value: Boolean) {
        if (hapticFeedback == value) return
        hapticFeedback = value
        persist()
    }

    fun updateDiscardProgressOnExit(value: Boolean) {
        if (discardProgressOnExit == value) return
        discardProgressOnExit = value
        persist()
    }

    fun updateTestMode(value: Boolean) {
        if (testMode == value) return
        testMode = value
        persist()
    }

    private fun persist() {
        val prefsStore = store ?: return
        val value = AppPrefs(
            showConflicts = showConflicts,
            autoClearPencil = autoClearPencil,
            hapticFeedback = hapticFeedback,
            discardProgressOnExit = discardProgressOnExit,
            testMode = testMode
        )
        scope.launch { prefsStore.save(value) }
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenLanguage: () -> Unit
) {
    HandleSystemBack(onBack = onBack)
    val haptics = rememberAppHaptics()
    var versionTaps by remember { mutableIntStateOf(0) }
    var lastTapAt by remember { mutableLongStateOf(0L) }
    var showDebugPanel by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeScreenPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        ScreenTopBar(title = stringResource(R.string.settings), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SettingNavRow(
                title = stringResource(R.string.setting_appearance),
                subtitle = themeModeDisplayName(AppThemeController.mode),
                onClick = onOpenAppearance
            )
            SettingRow(
                title = stringResource(R.string.setting_conflicts),
                subtitle = stringResource(R.string.setting_conflicts_sub),
                checked = Settings.showConflicts,
                onCheckedChange = { Settings.updateShowConflicts(it) }
            )
            SettingRow(
                title = stringResource(R.string.setting_auto_clear),
                subtitle = stringResource(R.string.setting_auto_clear_sub),
                checked = Settings.autoClearPencil,
                onCheckedChange = { Settings.updateAutoClearPencil(it) }
            )
            SettingRow(
                title = stringResource(R.string.setting_haptic),
                subtitle = stringResource(R.string.setting_haptic_sub),
                checked = Settings.hapticFeedback,
                onCheckedChange = { Settings.updateHapticFeedback(it) }
            )
            SettingRow(
                title = stringResource(R.string.setting_discard_progress),
                subtitle = stringResource(R.string.setting_discard_progress_sub),
                checked = Settings.discardProgressOnExit,
                onCheckedChange = { Settings.updateDiscardProgressOnExit(it) }
            )
            SettingRow(
                title = stringResource(R.string.setting_test_mode),
                subtitle = stringResource(R.string.setting_test_mode_sub),
                checked = Settings.testMode,
                onCheckedChange = { Settings.updateTestMode(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val was = Settings.hapticFeedback
                    Settings.updateHapticFeedback(true)
                    haptics.testTick()
                    Settings.updateHapticFeedback(was)
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.test_haptic))
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingNavRow(
                title = stringResource(R.string.setting_language),
                subtitle = languageDisplayName(AppLocaleController.language),
                onClick = onOpenLanguage
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.settings_version_fmt, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val now = System.currentTimeMillis()
                        versionTaps = if (now - lastTapAt > 2500L) 1 else versionTaps + 1
                        lastTapAt = now
                        if (versionTaps >= 5) {
                            versionTaps = 0
                            showDebugPanel = true
                        }
                    }
                    .padding(vertical = 12.dp)
            )
        }
    }

    if (showDebugPanel) {
        DebugPanelDialog(onDismiss = { showDebugPanel = false })
    }
}

@Composable
private fun SettingNavRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = QuietPurple.copy(alpha = 0.06f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = QuietPurple.copy(alpha = 0.06f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
