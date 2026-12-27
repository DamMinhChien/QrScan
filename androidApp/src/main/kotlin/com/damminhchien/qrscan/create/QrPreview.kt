package com.damminhchien.qrscan.create

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.result.payloadSummary
import com.damminhchien.qrscan.ui.AppCard
import com.damminhchien.qrscan.ui.PrimaryButton
import com.damminhchien.qrscan.ui.SecondaryButton
import com.google.zxing.WriterException

private const val QR_SIZE_PX = 1024
private const val TAG = "QrPreview"
private val QrDisplaySize = 248.dp
private val QrCardPadding = 24.dp
private val QrCorner = 16.dp
private val BlockSpacing = 12.dp

/**
 * Mã QR hoặc mã vạch của [content] kèm nút Lưu ảnh, Chia sẻ và (nếu [onSaveMine] khác null) Lưu vào "Của tôi".
 * Hiển thị bằng `FilterQuality.None` để các vạch/ô vuông luôn nét khi phóng to.
 */
@Composable
internal fun QrPreview(
    content: String,
    modifier: Modifier = Modifier,
    format: String = DEFAULT_FORMAT,
    onSaveMine: ((title: String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isLinear = isLinearBarcodeFormat(format)
    val bitmap = remember(content, format) {
        try {
            renderBarcode(content, format, QR_SIZE_PX)
        } catch (e: WriterException) {
            Log.w(TAG, "Không tạo được mã", e)
            null
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Nội dung không hợp lệ cho định dạng $format", e)
            null
        }
    }
    var askTitle by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BlockSpacing),
    ) {
        if (bitmap == null) {
            val errorRes = if (isLinear) R.string.create_invalid_barcode else R.string.create_too_long
            Text(stringResource(errorRes), color = MaterialTheme.colorScheme.error)
            return@Column
        }
        AppCard(modifier = Modifier.fillMaxWidth()) {
            val imageModifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(QrCardPadding)
                .then(
                    if (isLinear) {
                        Modifier.fillMaxWidth().aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat())
                    } else {
                        Modifier.size(QrDisplaySize)
                    },
                )
                .clip(RoundedCornerShape(QrCorner))
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(if (isLinear) R.string.create_barcode_description else R.string.create_qr_description),
                filterQuality = FilterQuality.None,
                contentScale = if (isLinear) ContentScale.FillWidth else ContentScale.Fit,
                modifier = imageModifier,
            )
        }
        if (onSaveMine != null) {
            PrimaryButton(
                text = stringResource(R.string.create_save_mine),
                icon = Icons.Default.Bookmark,
                onClick = { askTitle = true },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(BlockSpacing)) {
            if (canSaveToGallery()) {
                SecondaryButton(
                    text = stringResource(R.string.create_save_image),
                    onClick = {
                        val saved = saveQrToGallery(context, bitmap)
                        val message = if (saved) R.string.create_image_saved else R.string.create_image_failed
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            SecondaryButton(
                text = stringResource(R.string.action_share),
                onClick = {
                    if (!shareQrImage(context, bitmap)) {
                        Toast.makeText(context, R.string.create_image_failed, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (askTitle && onSaveMine != null) {
        SaveTitleDialog(
            initialTitle = remember(content, format) { payloadSummary(classify(content, format)) },
            onConfirm = { title ->
                askTitle = false
                onSaveMine(title)
            },
            onDismiss = { askTitle = false },
        )
    }
}

@Composable
private fun SaveTitleDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_save_mine)) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.create_title_label)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title.trim().ifEmpty { initialTitle }) }) {
                Text(stringResource(R.string.create_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_cancel)) } },
    )
}
