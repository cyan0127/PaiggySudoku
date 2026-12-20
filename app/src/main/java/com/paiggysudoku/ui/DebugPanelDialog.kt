package com.paiggysudoku.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.paiggysudoku.BuildConfig
import com.paiggysudoku.R
import com.paiggysudoku.data.DebugExport
import com.paiggysudoku.ui.theme.LocalPaiggyPalette

@Composable
fun DebugPanelDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val hasSnapshot = DebugExport.hasActiveSnapshot()
    val palette = LocalPaiggyPalette.current

    PaiggyDialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .paiggyCard(shape = RoundedCornerShape(18.dp), fill = palette.cardSurface),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = palette.cardSurface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.debug_panel_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    stringResource(
                        R.string.debug_version_fmt,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.secondaryText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.setting_test_mode),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            stringResource(R.string.setting_test_mode_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryText
                        )
                    }
                    Switch(
                        checked = Settings.testMode,
                        onCheckedChange = { Settings.updateTestMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                PaiggyOutlineButton(
                    label = stringResource(R.string.debug_copy_seed),
                    onClick = {
                        val text = DebugExport.seedSummary()
                        if (text.isBlank()) {
                            toast(context, context.getString(R.string.debug_no_snapshot))
                        } else {
                            copyText(context, "PaiggySudoku seed", text)
                            toast(context, context.getString(R.string.debug_copied))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = hasSnapshot
                )

                PaiggyOutlineButton(
                    label = stringResource(R.string.debug_copy_board),
                    onClick = {
                        val text = DebugExport.boardString()
                        if (text.isBlank()) {
                            toast(context, context.getString(R.string.debug_no_snapshot))
                        } else {
                            copyText(context, "PaiggySudoku board", text)
                            toast(context, context.getString(R.string.debug_copied))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = hasSnapshot
                )

                PaiggyPrimaryButton(
                    label = stringResource(R.string.debug_export_json),
                    onClick = {
                        val json = DebugExport.exportJson()
                        copyText(context, "PaiggySudoku save", json)
                        toast(context, context.getString(R.string.debug_copied))
                        shareText(context, json)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp
                )

                PaiggyOutlineButton(
                    label = stringResource(R.string.debug_close),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, "PaiggySudoku save ${BuildConfig.VERSION_NAME}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.debug_export_json))
    )
}

private fun toast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
