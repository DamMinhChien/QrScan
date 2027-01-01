package com.damminhchien.qrscan.payload

import com.damminhchien.qrscan.vietqr.parseVietQr

private const val WIFI_PREFIX = "WIFI:"
private const val VIETQR_PREFIX = "000201"

private val SAFE_SCHEMES = setOf("http", "https")

/**
 * Địa chỉ web viết thiếu `https://` (`www.abc.vn`, `shopee.vn/abc`). Đuôi tên miền giới hạn trong danh sách phổ biến
 * để tên tệp kiểu `bao-cao.pdf` không bị coi là link.
 */
private val BARE_WEB_ADDRESS = Regex(
    """(www\.([a-z0-9-]+\.)+[a-z]{2,}|([a-z0-9-]+\.)+(com|net|org|vn|io|me|co|info|biz|app|dev|edu|gov|ai|shop|xyz|online|site|store))""" +
        """(:\d{1,5})?([/?#]\S*)?""",
    RegexOption.IGNORE_CASE,
)

private const val MAX_LATITUDE = 90.0
private const val MAX_LONGITUDE = 180.0

private val BARCODE_1D_FORMATS = setOf(
    "EAN_13",
    "EAN_8",
    "UPC_A",
    "UPC_E",
    "CODE_128",
    "CODE_39",
    "CODE_93",
    "CODABAR",
    "ITF",
)

/**
 * Phân loại chuỗi đọc được từ mã QR/mã vạch. Không bao giờ ném lỗi: chuỗi không nhận ra được trả về [ScanPayload.Text].
 * [ScanPayload.raw] giữ nguyên chuỗi gốc; việc nhận dạng thì bỏ khoảng trắng hai đầu và không phân biệt hoa thường ở scheme.
 */
fun classify(raw: String, format: String? = null): ScanPayload {
    val text = raw.trim()
    if (format != null && format in BARCODE_1D_FORMATS && text.isNotEmpty()) {
        return ScanPayload.Barcode(text, format)
    }
    return when {
        text.startsWith(WIFI_PREFIX, ignoreCase = true) -> parseWifi(text)?.copy(raw = raw)
        text.startsWith(VIETQR_PREFIX) -> parseVietQr(text)?.let { ScanPayload.VietQr(raw, it) }
        text.startsWith(VCARD_BEGIN, ignoreCase = true) -> parseVCard(raw, text)
        else -> classifyUri(raw, text) ?: classifyBareAddress(raw, text)
    } ?: ScanPayload.Text(raw)
}

private fun classifyBareAddress(raw: String, text: String): ScanPayload.Url? =
    if (BARE_WEB_ADDRESS.matches(text)) ScanPayload.Url(raw, "https://$text", isSafeToOpen = true) else null

private fun classifyUri(raw: String, text: String): ScanPayload? {
    val scheme = uriScheme(text) ?: return null
    val rest = text.substring(scheme.length + 1)
    return when (val lowerScheme = scheme.lowercase()) {
        "tel" -> ScanPayload.Phone(raw, percentDecode(rest).trim())
        "mailto" -> parseMailto(raw, rest)
        "sms", "smsto" -> parseSms(raw, rest)
        "geo" -> parseGeo(raw, rest)
        else -> {
            val isSafeScheme = lowerScheme in SAFE_SCHEMES
            val hasSlashSlash = rest.startsWith("//")
            if (text.none { it.isWhitespace() } && (isSafeScheme || hasSlashSlash)) {
                ScanPayload.Url(raw, text, isSafeScheme)
            } else {
                null
            }
        }
    }
}

/** Trả về scheme nếu [text] có dạng `scheme:phần-còn-lại` (scheme theo RFC 3986, phần còn lại không rỗng). */
private fun uriScheme(text: String): String? {
    val colon = text.indexOf(':')
    val valid = colon > 0 &&
        colon < text.length - 1 &&
        text[0].isAsciiLetter() &&
        text.substring(0, colon).all { it.isAsciiLetter() || it in '0'..'9' || it == '+' || it == '-' || it == '.' }
    return if (valid) text.substring(0, colon) else null
}

private fun Char.isAsciiLetter(): Boolean = this in 'a'..'z' || this in 'A'..'Z'

private fun parseMailto(raw: String, rest: String): ScanPayload.Email {
    val query = parseQuery(rest.substringAfter('?', ""))
    return ScanPayload.Email(
        raw = raw,
        address = percentDecode(rest.substringBefore('?')).trim(),
        subject = query["subject"],
        body = query["body"],
    )
}

/** Hỗ trợ cả `smsto:số:nội dung` lẫn `sms:số?body=nội dung`. */
private fun parseSms(raw: String, rest: String): ScanPayload.Sms {
    val colon = rest.indexOf(':')
    val question = rest.indexOf('?')
    return if (colon >= 0 && (question < 0 || colon < question)) {
        ScanPayload.Sms(raw, rest.substring(0, colon).trim(), rest.substring(colon + 1).ifBlank { null })
    } else {
        val body = parseQuery(rest.substringAfter('?', ""))["body"]
        ScanPayload.Sms(raw, rest.substringBefore('?').trim(), body?.ifBlank { null })
    }
}

private fun parseGeo(raw: String, rest: String): ScanPayload.Geo? {
    val coordinates = rest.substringBefore('?').substringBefore(';').split(',')
    val lat = coordinates.getOrNull(0)?.trim()?.toDoubleOrNull()
    val lon = coordinates.getOrNull(1)?.trim()?.toDoubleOrNull()
    return if (lat != null && lon != null && isValidCoordinate(lat, lon)) ScanPayload.Geo(raw, lat, lon) else null
}

private fun isValidCoordinate(lat: Double, lon: Double): Boolean =
    lat in -MAX_LATITUDE..MAX_LATITUDE && lon in -MAX_LONGITUDE..MAX_LONGITUDE

/** Tên tham số đổi sang chữ thường; giá trị đã giải mã phần trăm. */
private fun parseQuery(query: String): Map<String, String> =
    query.split('&')
        .filter { it.isNotEmpty() }
        .associate { it.substringBefore('=').lowercase() to percentDecode(it.substringAfter('=', "")) }
