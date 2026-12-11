package com.damminhchien.qrscan.payload

private const val HEX_RADIX = 16
private const val HEX_BITS = 4
private const val HEX_ESCAPE_LENGTH = 3

internal fun percentDecode(value: String): String {
    if ('%' !in value) return value
    val bytes = ArrayList<Byte>(value.length)
    var i = 0
    while (i < value.length) {
        val decoded = if (value[i] == '%') hexByteAt(value, i + 1) else null
        if (decoded != null) {
            bytes.add(decoded)
            i += HEX_ESCAPE_LENGTH
        } else {
            val end = if (value[i].isHighSurrogate() && i + 1 < value.length) i + 2 else i + 1
            bytes.addAll(value.substring(i, end).encodeToByteArray().asList())
            i = end
        }
    }
    return bytes.toByteArray().decodeToString()
}

private fun hexByteAt(value: String, start: Int): Byte? {
    val high = value.getOrNull(start)?.digitToIntOrNull(HEX_RADIX)
    val low = value.getOrNull(start + 1)?.digitToIntOrNull(HEX_RADIX)
    return if (high != null && low != null) ((high shl HEX_BITS) or low).toByte() else null
}
