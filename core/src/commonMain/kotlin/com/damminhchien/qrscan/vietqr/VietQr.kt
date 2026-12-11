package com.damminhchien.qrscan.vietqr

private const val PREFIX = "000201"
private const val NAPAS_GUID = "A000000727"
private const val SERVICE_TO_ACCOUNT = "QRIBFTTA"
private const val CRC_TAG_HEADER = "6304"
private const val CRC_FIELD_LENGTH = 8
private const val CRC_VALUE_LENGTH = 4
private const val INITIATION_STATIC = "11"
private const val INITIATION_DYNAMIC = "12"
private const val CURRENCY_VND = "704"
private const val COUNTRY_VN = "VN"

data class VietQrInfo(
    val bankBin: String,
    val bankName: String?,
    val account: String,
    val amount: Long?,
    val memo: String?,
    val crcValid: Boolean,
)

/**
 * Đọc chuỗi VietQR (EMV-QR, tag 38 của NAPAS). Trả null nếu không phải VietQR hoặc TLV hỏng;
 * CRC sai vẫn trả thông tin với `crcValid = false`.
 */
fun parseVietQr(raw: String): VietQrInfo? {
    val top = if (raw.startsWith(PREFIX)) parseTlv(raw) else null
    val napas = top?.get("38")?.let { parseTlv(it) }
    val receiver = if (napas?.get("00") == NAPAS_GUID) napas["01"]?.let { parseTlv(it) } else null
    val bin = receiver?.get("00")
    val account = receiver?.get("01")
    return if (top == null || bin == null || account == null) {
        null
    } else {
        VietQrInfo(
            bankBin = bin,
            bankName = VIETQR_BANKS[bin],
            account = account,
            amount = top["54"]?.substringBefore('.')?.takeIf { it.isNotEmpty() && it.all { c -> c in '0'..'9' } }?.toLongOrNull(),
            memo = top["62"]?.let { parseTlv(it) }?.get("08"),
            crcValid = isCrcValid(raw),
        )
    }
}

/** Dựng chuỗi VietQR tĩnh (không số tiền) hoặc động (có [amount]) kèm CRC. */
fun buildVietQr(bankBin: String, account: String, amount: Long?, memo: String?): String {
    val receiver = tlv("00", bankBin) + tlv("01", account)
    val napas = tlv("00", NAPAS_GUID) + tlv("01", receiver) + tlv("02", SERVICE_TO_ACCOUNT)
    val body = buildString {
        append(tlv("00", "01"))
        append(tlv("01", if (amount != null) INITIATION_DYNAMIC else INITIATION_STATIC))
        append(tlv("38", napas))
        append(tlv("53", CURRENCY_VND))
        if (amount != null) append(tlv("54", amount.toString()))
        append(tlv("58", COUNTRY_VN))
        if (!memo.isNullOrEmpty()) append(tlv("62", tlv("08", memo)))
        append(CRC_TAG_HEADER)
    }
    return body + crc16Ccitt(body)
}

private fun isCrcValid(raw: String): Boolean {
    val headerAt = raw.length - CRC_FIELD_LENGTH
    return headerAt >= 0 &&
        raw.regionMatches(headerAt, CRC_TAG_HEADER, 0, CRC_TAG_HEADER.length) &&
        crc16Ccitt(raw.dropLast(CRC_VALUE_LENGTH)).equals(raw.takeLast(CRC_VALUE_LENGTH), ignoreCase = true)
}
