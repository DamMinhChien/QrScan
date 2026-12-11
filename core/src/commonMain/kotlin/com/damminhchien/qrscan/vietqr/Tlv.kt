package com.damminhchien.qrscan.vietqr

private const val TAG_LENGTH = 2
private const val LENGTH_DIGITS = 2
private const val HEADER_LENGTH = TAG_LENGTH + LENGTH_DIGITS
private const val MAX_VALUE_LENGTH = 99

/**
 * Tách chuỗi TLV của EMVCo (tag 2 ký tự, độ dài 2 chữ số thập phân, giá trị) thành map tag → giá trị.
 * Trả null nếu chuỗi cụt, độ dài không phải chữ số hoặc vượt phần còn lại. Tag trùng: giá trị cuối thắng.
 */
internal fun parseTlv(source: String): Map<String, String>? {
    val fields = LinkedHashMap<String, String>()
    var pos = 0
    var valid = true
    while (valid && pos < source.length) {
        val lengthText = source.drop(pos + TAG_LENGTH).take(LENGTH_DIGITS)
        val length = if (lengthText.length == LENGTH_DIGITS && lengthText.all { it in '0'..'9' }) lengthText.toInt() else -1
        val end = pos + HEADER_LENGTH + length
        if (length < 0 || end > source.length) {
            valid = false
        } else {
            fields[source.substring(pos, pos + TAG_LENGTH)] = source.substring(pos + HEADER_LENGTH, end)
            pos = end
        }
    }
    return if (valid) fields else null
}

/** Dựng một trường TLV; giá trị dài hơn 99 ký tự không biểu diễn được nên ném [IllegalArgumentException]. */
internal fun tlv(tag: String, value: String): String {
    require(value.length <= MAX_VALUE_LENGTH) { "Giá trị TLV tag $tag dài quá $MAX_VALUE_LENGTH ký tự" }
    return tag + value.length.toString().padStart(LENGTH_DIGITS, '0') + value
}
