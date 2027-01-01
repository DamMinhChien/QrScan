package com.damminhchien.qrscan.result

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import android.os.PersistableBundle
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity

/** Thực hiện [action] cho [payload]; hành động không khớp loại mã thì bỏ qua. */
internal fun performAction(context: Context, action: PayloadAction, payload: ScanPayload) {
    when {
        action == PayloadAction.Copy -> copyText(context, payload.raw, R.string.toast_copied)
        action == PayloadAction.Share -> launch(context, shareIntent(payload.raw))
        action == PayloadAction.SearchWeb -> launch(context, searchIntent(payload.raw))
        payload is ScanPayload.Url && action == PayloadAction.Open -> {
            // actionsFor đã không đưa nút Mở cho link không an toàn; chặn thêm một lần ở đây.
            if (payload.isSafeToOpen) launch(context, viewIntent(payload.url))
        }
        payload is ScanPayload.Phone -> launch(context, dialIntent(payload.number))
        payload is ScanPayload.Email -> launch(context, emailIntent(payload))
        payload is ScanPayload.Sms -> launch(context, smsIntent(payload))
        payload is ScanPayload.Geo -> launch(context, mapIntent(payload))
        payload is ScanPayload.Contact -> launch(context, contactIntent(payload))
        payload is ScanPayload.VietQr -> copyText(context, payload.info.account, R.string.toast_account_copied)
        payload is ScanPayload.Wifi -> performWifiAction(context, action, payload)
    }
}

private fun performWifiAction(context: Context, action: PayloadAction, wifi: ScanPayload.Wifi) {
    when (action) {
        PayloadAction.CopyPassword -> wifi.password?.let {
            copyText(context, it, R.string.toast_password_copied, sensitive = true)
        }
        PayloadAction.ConnectWifi -> connectWifi(context, wifi)
        else -> Unit
    }
}

/**
 * Android 11+ hiện hộp thoại hệ thống "Lưu mạng này?" (không cần quyền). Máy cũ hơn hoặc mạng WEP không có
 * đường chính thức, nên chép mật khẩu rồi mở Cài đặt Wi-Fi để người dùng dán vào.
 */
private fun connectWifi(context: Context, wifi: ScanPayload.Wifi) {
    val suggestion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) wifiSuggestion(wifi) else null
    if (suggestion != null) {
        val intent = Intent(Settings.ACTION_WIFI_ADD_NETWORKS)
            .putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, arrayListOf(suggestion))
        launch(context, intent)
    } else {
        wifi.password?.let { copyText(context, it, R.string.toast_password_copied, sensitive = true) }
        launch(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun wifiSuggestion(wifi: ScanPayload.Wifi): WifiNetworkSuggestion? {
    val password = wifi.password
    val builder = WifiNetworkSuggestion.Builder().setSsid(wifi.ssid).setIsHiddenSsid(wifi.hidden)
    return when {
        wifi.security == WifiSecurity.Open -> builder.build()
        wifi.security == WifiSecurity.Wpa && password != null -> builder.setWpa2Passphrase(password).build()
        else -> null
    }
}

private fun copyText(context: Context, text: String, @StringRes toast: Int, sensitive: Boolean = false) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(null, text)
    if (sensitive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    clipboard.setPrimaryClip(clip)
    // Từ Android 13 hệ thống tự báo "đã sao chép"; chỉ báo thêm ở máy cũ.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(context, toast, Toast.LENGTH_SHORT).show()
    }
}

private fun launch(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.toast_no_app, Toast.LENGTH_SHORT).show()
    }
}
