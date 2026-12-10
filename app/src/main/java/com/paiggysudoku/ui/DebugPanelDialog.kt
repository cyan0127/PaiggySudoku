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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.paiggysudoku.BuildConfig
import com.paiggysudoku.R
import com.paiggysudoku.data.DebugExport
import com.paiggysudoku.ui.theme.QuietPurple

@Composable
fun DebugPanelDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val hasSnapshot = DebugExport.hasActiveSnapshot()
    val accent = MaterialTheme.colorScheme.primary

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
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
                    color = accent
                )
                Text(
                    stringResource(
                        R.string.debug_version_fmt,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = Settings.testMode,
                        onCheckedChange = { Settings.updateTestMode(it) }
                    )
                }

                OutlinedButton(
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
                    shape = RoundedCornerShape(12.dp),
                    enabled = hasSnapshot
                ) {
                    Text(stringResource(R.string.debug_copy_seed))
                }

                OutlinedButton(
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
                    shape = RoundedCornerShape(12.dp),
                    enabled = hasSnapshot
                ) {
                    Text(stringResource(R.string.debug_copy_board))
                }

                Button(
                    onClick = {
                        val json = DebugExport.exportJson()
                        copyText(context, "PaiggySudoku save", json)
                        toast(context, context.getString(R.string.debug_copied))
                        shareText(context, json)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = QuietPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.debug_export_json))
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.debug_close))
                }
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
