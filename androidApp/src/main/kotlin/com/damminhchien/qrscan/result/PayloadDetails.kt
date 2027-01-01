package com.damminhchien.qrscan.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload

private val DetailSpacing = 8.dp
private const val TEXT_PREVIEW_LIMIT = 200
private const val PASSWORD_MASK = "••••••••"

/** Có gì để hiện dưới phần đầu thẻ không (Wi-Fi mở không có mật khẩu thì không còn gì). */
internal fun hasDetails(payload: ScanPayload): Boolean = payload !is ScanPayload.Wifi || payload.password != null

/** Nội dung chi tiết của một mã đã nhận diện, mỗi loại một khối. */
@Composable
internal fun PayloadDetails(payload: ScanPayload, onOpenLink: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        when (payload) {
            is ScanPayload.Url -> UrlDetails(payload, onOpenLink)
            is ScanPayload.Phone -> Value(payload.number)
            is ScanPayload.Email -> EmailDetails(payload)
            is ScanPayload.Sms -> SmsDetails(payload)
            is ScanPayload.Geo -> Value("${payload.lat}, ${payload.lon}")
            is ScanPayload.Contact -> ContactDetails(payload)
            is ScanPayload.Wifi -> WifiDetails(payload)
            is ScanPayload.VietQr -> VietQrDetails(payload)
            is ScanPayload.Barcode -> BarcodeDetails(payload)
            is ScanPayload.Text -> TextDetails(payload.raw)
        }
    }
}

@Composable
private fun UrlDetails(url: ScanPayload.Url, onOpenLink: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        if (url.isSafeToOpen) LinkValue(url.url, onOpenLink) else Value(url.url)
        if (!url.isSafeToOpen) Warning(stringResource(R.string.unsafe_link_warning))
    }
}

@Composable
private fun EmailDetails(email: ScanPayload.Email) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        Value(email.address)
        email.subject?.let { Secondary(it) }
        email.body?.let { Secondary(it) }
    }
}

@Composable
private fun SmsDetails(sms: ScanPayload.Sms) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        Value(sms.number)
        sms.message?.let { Secondary(it) }
    }
}

@Composable
private fun ContactDetails(contact: ScanPayload.Contact) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        if (contact.phones.isNotEmpty()) Value(contact.phones.joinToString("\n"))
        if (contact.emails.isNotEmpty()) Secondary(contact.emails.joinToString("\n"))
    }
}

@Composable
private fun WifiDetails(wifi: ScanPayload.Wifi) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        var showPassword by rememberSaveable { mutableStateOf(false) }
        wifi.password?.let { password ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DetailRow(
                    label = stringResource(R.string.wifi_password),
                    value = if (showPassword) password else PASSWORD_MASK,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = stringResource(R.string.wifi_toggle_password),
                    )
                }
            }
        }
    }
}

@Composable
private fun VietQrDetails(qr: ScanPayload.VietQr) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        val info = qr.info
        DetailRow(stringResource(R.string.bank_name), info.bankName ?: info.bankBin)
        DetailRow(stringResource(R.string.bank_account), info.account)
        info.memo?.let { DetailRow(stringResource(R.string.memo), it) }
        if (!info.crcValid) Warning(stringResource(R.string.vietqr_crc_warning))
    }
}

@Composable
private fun TextDetails(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        var expanded by rememberSaveable { mutableStateOf(false) }
        val isLong = text.length > TEXT_PREVIEW_LIMIT
        Value(if (isLong && !expanded) text.take(TEXT_PREVIEW_LIMIT) + "…" else text)
        if (isLong) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(if (expanded) R.string.show_less else R.string.show_more))
            }
        }
    }
}

@Composable
private fun BarcodeDetails(barcode: ScanPayload.Barcode) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
        DetailRow(stringResource(R.string.barcode_format_label), stringResource(formatLabelRes(barcode.format)))
        DetailRow(stringResource(R.string.barcode_value_label), barcode.raw)
    }
}
