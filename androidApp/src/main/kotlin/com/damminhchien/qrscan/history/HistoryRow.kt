package com.damminhchien.qrscan.history

import android.text.format.DateUtils
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.ScanRecord
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.result.formatLabelRes
import com.damminhchien.qrscan.result.payloadIcon
import com.damminhchien.qrscan.result.payloadSummary
import com.damminhchien.qrscan.result.payloadTint
import com.damminhchien.qrscan.result.payloadTitleRes
import com.damminhchien.qrscan.ui.CodeRow

/** Một dòng lịch sử: biểu tượng theo loại, tóm tắt nội dung, "loại · định dạng · giờ quét" và nút xoá. */
@Composable
internal fun HistoryRow(
    record: ScanRecord,
    shape: Shape,
    showDivider: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val payload = remember(record.raw, record.format) { classify(record.raw, record.format) }
    val time = DateUtils.formatDateTime(context, record.scannedAtMs, DateUtils.FORMAT_SHOW_TIME)
    val formatLabel = stringResource(formatLabelRes(record.format))
    val typeLabel = if (payload is ScanPayload.Barcode) {
        formatLabel
    } else {
        "${stringResource(payloadTitleRes(payload))} · $formatLabel"
    }
    CodeRow(
        icon = payloadIcon(payload),
        tint = payloadTint(payload),
        title = payloadSummary(payload),
        subtitle = "$typeLabel · $time",
        deleteDescription = stringResource(R.string.history_delete),
        onClick = onOpen,
        onDelete = onDelete,
        shape = shape,
        showDivider = showDivider,
        modifier = modifier,
    )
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
