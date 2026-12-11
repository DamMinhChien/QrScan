package com.damminhchien.qrscan.vietqr

private const val CRC_INIT = 0xFFFF
private const val CRC_POLY = 0x1021
private const val CRC_MASK = 0xFFFF
private const val CRC_TOP_BIT = 0x8000
private const val BYTE_BITS = 8
private const val BYTE_MASK = 0xFF
private const val CRC_HEX_DIGITS = 4
private const val HEX_RADIX = 16

/** CRC16/CCITT-FALSE (poly 0x1021, init 0xFFFF) trên byte UTF-8 của [data]; trả 4 ký tự hex hoa. */
fun crc16Ccitt(data: String): String {
    var crc = CRC_INIT
    for (byte in data.encodeToByteArray()) {
        crc = crc xor ((byte.toInt() and BYTE_MASK) shl BYTE_BITS)
        repeat(BYTE_BITS) {
            crc = if (crc and CRC_TOP_BIT != 0) (crc shl 1) xor CRC_POLY else crc shl 1
            crc = crc and CRC_MASK
        }
    }
    return crc.toString(HEX_RADIX).uppercase().padStart(CRC_HEX_DIGITS, '0')
}
