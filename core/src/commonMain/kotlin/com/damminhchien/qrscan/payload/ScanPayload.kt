package com.damminhchien.qrscan.payload

import com.damminhchien.qrscan.vietqr.VietQrInfo

/** Nội dung đã phân loại của một mã quét. [raw] luôn là chuỗi gốc đọc được từ mã. */
sealed interface ScanPayload {
    val raw: String

    data class Url(override val raw: String, val url: String, val isSafeToOpen: Boolean) : ScanPayload

    data class Phone(override val raw: String, val number: String) : ScanPayload

    data class Email(
        override val raw: String,
        val address: String,
        val subject: String? = null,
        val body: String? = null,
    ) : ScanPayload

    data class Sms(override val raw: String, val number: String, val message: String? = null) : ScanPayload

    data class Geo(override val raw: String, val lat: Double, val lon: Double) : ScanPayload

    data class Contact(
        override val raw: String,
        val name: String?,
        val phones: List<String>,
        val emails: List<String>,
    ) : ScanPayload

    data class Wifi(
        override val raw: String,
        val ssid: String,
        val password: String?,
        val security: WifiSecurity,
        val hidden: Boolean,
    ) : ScanPayload

    data class VietQr(override val raw: String, val info: VietQrInfo) : ScanPayload

    data class Barcode(override val raw: String, val format: String) : ScanPayload

    data class Text(override val raw: String) : ScanPayload
}
