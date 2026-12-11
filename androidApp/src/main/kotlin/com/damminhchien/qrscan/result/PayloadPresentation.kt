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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import java.text.NumberFormat
import java.util.Locale

private val VIETNAM_LOCALE: Locale = Locale.forLanguageTag("vi-VN")

internal fun payloadIcon(payload: ScanPayload): ImageVector = when (payload) {
    is ScanPayload.Url -> Icons.Default.Link
    is ScanPayload.Phone -> Icons.Default.Phone
    is ScanPayload.Email -> Icons.Default.Email
    is ScanPayload.Sms -> Icons.AutoMirrored.Filled.Send
    is ScanPayload.Geo -> Icons.Default.LocationOn
    is ScanPayload.Contact -> Icons.Default.Person
    is ScanPayload.Wifi -> Icons.Default.Wifi
    is ScanPayload.VietQr -> Icons.Default.AccountBalance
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
    is ScanPayload.Text -> R.string.payload_type_text
}

internal fun actionLabelRes(action: PayloadAction): Int = when (action) {
    PayloadAction.Open -> R.string.action_open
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
