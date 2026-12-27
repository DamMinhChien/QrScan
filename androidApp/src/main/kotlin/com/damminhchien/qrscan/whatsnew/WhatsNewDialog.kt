package com.damminhchien.qrscan.whatsnew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.ui.Dimens

private val ChangesMaxHeight = 360.dp

/** Bảng "Có gì mới" của [version]: tự hiện một lần sau khi cập nhật, mở lại được trong Cài đặt. */
@Composable
internal fun WhatsNewDialog(version: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val changes = whatsNewFor(version)
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.whats_new_title, version)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = ChangesMaxHeight).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
            ) {
                if (changes.isEmpty()) {
                    Text(stringResource(R.string.whats_new_empty), style = MaterialTheme.typography.bodyMedium)
                }
                changes.forEach { change ->
                    Text("• ${stringResource(change)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.whats_new_close)) } },
    )
}
