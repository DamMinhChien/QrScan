@file:Suppress("MatchingDeclarationName", "Filename") // Tệp chứa enum WifiSecurity cùng các hàm Wi-Fi

package com.damminhchien.qrscan.payload

enum class WifiSecurity { Open, Wpa, Wep }

private const val PREFIX = "WIFI:"
private const val ESCAPE = '\\'
private const val FIELD_END = ';'
private const val KEY_VALUE_SEPARATOR = ':'
private val SPECIAL_CHARS = setOf(ESCAPE, FIELD_END, ',', KEY_VALUE_SEPARATOR, '"')

/**
 * Đọc chuỗi `WIFI:T:...;S:...;P:...;H:...;;`. Trả `null` nếu không phải mã Wi-Fi hoặc thiếu SSID.
 * Mật khẩu rỗng coi như không có (`null`).
 */
fun parseWifi(raw: String): ScanPayload.Wifi? {
    val trimmed = raw.trim()
    if (!trimmed.startsWith(PREFIX, ignoreCase = true)) return null
    val fields = mutableMapOf<String, String>()
    for (field in splitFields(trimmed.substring(PREFIX.length))) {
        val colon = field.indexOf(KEY_VALUE_SEPARATOR)
        if (colon > 0) fields[field.substring(0, colon).uppercase()] = unescape(field.substring(colon + 1))
    }
    val ssid = fields["S"]?.takeIf { it.isNotEmpty() } ?: return null
    return ScanPayload.Wifi(
        raw = raw,
        ssid = ssid,
        password = fields["P"]?.takeIf { it.isNotEmpty() },
        security = securityOf(fields["T"]),
        hidden = fields["H"].equals("true", ignoreCase = true),
    )
}

/** Dựng chuỗi Wi-Fi chuẩn, thoát `\ ; , : "` trong SSID và mật khẩu. */
fun buildWifiPayload(ssid: String, password: String?, security: WifiSecurity, hidden: Boolean): String =
    buildString {
        append(PREFIX)
        append("T:").append(tokenOf(security)).append(FIELD_END)
        append("S:").append(escape(ssid)).append(FIELD_END)
        if (security != WifiSecurity.Open && !password.isNullOrEmpty()) {
            append("P:").append(escape(password)).append(FIELD_END)
        }
        if (hidden) append("H:true").append(FIELD_END)
        append(FIELD_END)
    }

private fun tokenOf(security: WifiSecurity): String = when (security) {
    WifiSecurity.Open -> "nopass"
    WifiSecurity.Wpa -> "WPA"
    WifiSecurity.Wep -> "WEP"
}

private fun securityOf(token: String?): WifiSecurity {
    val upper = token?.uppercase().orEmpty()
    return when {
        upper.startsWith("WEP") -> WifiSecurity.Wep
        upper.startsWith("WPA") || upper == "SAE" -> WifiSecurity.Wpa
        else -> WifiSecurity.Open
    }
}

/** Tách theo `;` chưa bị thoát; giữ nguyên các dấu `\` để bước sau bỏ thoát. */
private fun splitFields(body: String): List<String> {
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var escaped = false
    for (char in body) {
        when {
            escaped -> {
                current.append(char)
                escaped = false
            }
            char == ESCAPE -> {
                current.append(char)
                escaped = true
            }
            char == FIELD_END -> {
                fields.add(current.toString())
                current.clear()
            }
            else -> current.append(char)
        }
    }
    if (current.isNotEmpty()) fields.add(current.toString())
    return fields
}

private fun unescape(value: String): String = buildString {
    var escaped = false
    for (char in value) {
        if (!escaped && char == ESCAPE) {
            escaped = true
        } else {
            append(char)
            escaped = false
        }
    }
    if (escaped) append(ESCAPE)
}

private fun escape(value: String): String = buildString {
    for (char in value) {
        if (char in SPECIAL_CHARS) append(ESCAPE)
        append(char)
    }
}
