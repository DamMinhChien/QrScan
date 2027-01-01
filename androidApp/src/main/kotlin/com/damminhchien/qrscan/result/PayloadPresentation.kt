package com.damminhchien.qrscan.result

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.ui.Palette
import java.text.NumberFormat
import java.util.Locale

private val VIETNAM_LOCALE: Locale = Locale.forLanguageTag("vi-VN")

private val FORMAT_LABEL_RES = mapOf(
    "QR_CODE" to R.string.format_qr_code,
    "EAN_13" to R.string.format_ean_13,
    "EAN_8" to R.string.format_ean_8,
    "UPC_A" to R.string.format_upc_a,
    "UPC_E" to R.string.format_upc_e,
    "CODE_128" to R.string.format_code_128,
    "CODE_39" to R.string.format_code_39,
    "CODE_93" to R.string.format_code_93,
    "CODABAR" to R.string.format_codabar,
    "ITF" to R.string.format_itf,
    "DATA_MATRIX" to R.string.format_data_matrix,
    "AZTEC" to R.string.format_aztec,
    "PDF417" to R.string.format_pdf417,
)

internal fun formatLabelRes(format: String): Int = FORMAT_LABEL_RES[format] ?: R.string.format_unknown

internal fun payloadIcon(payload: ScanPayload): ImageVector = when (payload) {
    is ScanPayload.Url -> Icons.Default.Link
    is ScanPayload.Phone -> Icons.Default.Phone
    is ScanPayload.Email -> Icons.Default.Email
    is ScanPayload.Sms -> Icons.AutoMirrored.Filled.Send
    is ScanPayload.Geo -> Icons.Default.LocationOn
    is ScanPayload.Contact -> Icons.Default.Person
    is ScanPayload.Wifi -> Icons.Default.Wifi
    is ScanPayload.VietQr -> Icons.Default.AccountBalance
    is ScanPayload.Barcode -> Icons.Default.ViewWeek
    is ScanPayload.Text -> Icons.Default.Description
}

internal fun payloadTitleRes(payload: ScanPayload): Int = when (payload) {
    is ScanPayload.Url -> R.string.payload_type_url
    is ScanPayload.Phone -> R.string.payload_type_phone
    is ScanPayload.Email -> R.string.payload_type_email
    is ScanPayload.Sms -> R.string.payload_type_sms
    is ScanPayload.Geo -> R.string.payload_type_geo
    is ScanPayload.Contact -> R.string.payload_type_contact
    is ScanPayload.Wifi -> R.string.payload_type_wifi
    is ScanPayload.VietQr -> R.string.payload_type_vietqr
    is ScanPayload.Barcode -> R.string.payload_type_barcode
    is ScanPayload.Text -> R.string.payload_type_text
}

internal fun actionLabelRes(action: PayloadAction): Int = when (action) {
    PayloadAction.Open -> R.string.action_open
    PayloadAction.SearchWeb -> R.string.action_search_web
    PayloadAction.Copy -> R.string.action_copy
    PayloadAction.CopyPassword -> R.string.action_copy_password
    PayloadAction.ConnectWifi -> R.string.action_connect_wifi
    PayloadAction.Call -> R.string.action_call
    PayloadAction.Email -> R.string.action_email
    PayloadAction.Sms -> R.string.action_sms
    PayloadAction.AddContact -> R.string.action_add_contact
    PayloadAction.OpenMap -> R.string.action_open_map
    PayloadAction.CopyAccount -> R.string.action_copy_account
    PayloadAction.Share -> R.string.action_share
}

internal fun actionIcon(action: PayloadAction): ImageVector = when (action) {
    PayloadAction.Open -> Icons.AutoMirrored.Filled.OpenInNew
    PayloadAction.SearchWeb -> Icons.Default.Search
    PayloadAction.Copy -> Icons.Default.ContentCopy
    PayloadAction.CopyPassword -> Icons.Default.Lock
    PayloadAction.ConnectWifi -> Icons.Default.Wifi
    PayloadAction.Call -> Icons.Default.Phone
    PayloadAction.Email -> Icons.Default.Email
    PayloadAction.Sms -> Icons.AutoMirrored.Filled.Send
    PayloadAction.AddContact -> Icons.Default.Person
    PayloadAction.OpenMap -> Icons.Default.Map
    PayloadAction.CopyAccount -> Icons.Default.AccountBalance
    PayloadAction.Share -> Icons.Default.Share
}

internal fun wifiSecurityRes(security: WifiSecurity): Int = when (security) {
    WifiSecurity.Open -> R.string.wifi_security_open
    WifiSecurity.Wpa -> R.string.wifi_security_wpa
    WifiSecurity.Wep -> R.string.wifi_security_wep
}

/** Số tiền VNĐ theo kiểu Việt Nam (dấu chấm ngăn nghìn, ký hiệu ₫), không phụ thuộc ngôn ngữ máy. */
internal fun formatVnd(amount: Long): String = NumberFormat.getCurrencyInstance(VIETNAM_LOCALE).format(amount)

/** Màu nhấn của từng loại mã (ô biểu tượng, nhãn loại); tự đổi sắc độ theo sáng/tối. */
@Composable
internal fun payloadTint(payload: ScanPayload): Color = when (payload) {
    is ScanPayload.Wifi -> Palette.Blue
    is ScanPayload.VietQr -> Palette.Green
    is ScanPayload.Url, is ScanPayload.Geo -> Palette.Teal
    is ScanPayload.Barcode, is ScanPayload.Text -> Palette.Slate
    is ScanPayload.Contact, is ScanPayload.Email -> Palette.Violet
    is ScanPayload.Phone, is ScanPayload.Sms -> Palette.Orange
}.current()

/** Dòng chữ lớn ở đầu thẻ kết quả (tên mạng, số tiền, tên liên hệ); null nếu loại mã không có ý chính nào nổi bật. */
internal fun payloadHeadline(payload: ScanPayload): String? = when (payload) {
    is ScanPayload.Wifi -> payload.ssid
    is ScanPayload.VietQr -> payload.info.amount?.let(::formatVnd)
    is ScanPayload.Contact -> payload.name
    else -> null
}
