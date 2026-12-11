package com.damminhchien.qrscan.history

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.ScanRecord
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.result.payloadIcon
import com.damminhchien.qrscan.result.payloadSummary
import com.damminhchien.qrscan.result.payloadTitleRes

private const val SUMMARY_MAX_LINES = 2

/** Một dòng lịch sử: biểu tượng theo loại, tóm tắt nội dung, loại + thời gian tương đối, nút xoá. */
@Composable
internal fun HistoryRow(
    record: ScanRecord,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val payload = remember(record.raw) { classify(record.raw) }
    val ago = DateUtils.getRelativeTimeSpanString(
        record.scannedAtMs,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
    )
    ListItem(
        modifier = modifier.clickable(onClick = onOpen),
        leadingContent = { Icon(payloadIcon(payload), contentDescription = null) },
        supportingContent = { Text("${stringResource(payloadTitleRes(payload))} · $ago") },
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.history_delete))
            }
        },
    ) {
        Text(payloadSummary(payload), maxLines = SUMMARY_MAX_LINES, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun ConfirmClearDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.history_clear_title)) },
        text = { Text(stringResource(R.string.history_clear_message)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.history_clear_all)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_cancel)) } },
    )
}
