package com.damminhchien.qrscan.result

import com.damminhchien.qrscan.payload.ScanPayload

private const val SUMMARY_LIMIT = 120
private val WHITESPACE = Regex("""\s+""")

/** Một dòng tóm tắt ngắn của mã, dùng cho danh sách (lịch sử, "Của tôi"): giá trị chính của từng loại. */
fun payloadSummary(payload: ScanPayload): String {
    val text = when (payload) {
        is ScanPayload.Url -> payload.url
        is ScanPayload.Phone -> payload.number
        is ScanPayload.Email -> payload.address
        is ScanPayload.Sms -> payload.number
        is ScanPayload.Geo -> "${payload.lat}, ${payload.lon}"
        is ScanPayload.Contact -> payload.name ?: payload.phones.firstOrNull() ?: payload.emails.firstOrNull() ?: payload.raw
        is ScanPayload.Wifi -> payload.ssid
        is ScanPayload.VietQr -> listOfNotNull(payload.info.bankName, payload.info.account).joinToString(" · ")
        is ScanPayload.Barcode -> payload.raw
        is ScanPayload.Text -> payload.raw
    }
    return text.replace(WHITESPACE, " ").trim().take(SUMMARY_LIMIT)
}
