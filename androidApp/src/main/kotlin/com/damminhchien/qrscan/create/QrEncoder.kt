package com.damminhchien.qrscan.create

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

private const val QUIET_ZONE_MODULES = 2

/**
 * Dựng ma trận QR (ZXing) cho [content], mức sửa lỗi M, lề [QUIET_ZONE_MODULES] module, UTF-8.
 * Ném [IllegalArgumentException] khi nội dung rỗng; [com.google.zxing.WriterException] khi quá dài cho một mã QR.
 */
fun encodeQrMatrix(content: String, size: Int): BitMatrix {
    require(content.isNotEmpty()) { "Nội dung mã QR không được rỗng" }
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to QUIET_ZONE_MODULES,
        EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
    )
    return QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
}

/** Vẽ mã QR đen trên nền trắng (luôn tương phản cao, kể cả khi app đang ở giao diện tối). */
fun renderQr(content: String, sizePx: Int): Bitmap {
    val matrix = encodeQrMatrix(content, sizePx)
    val pixels = IntArray(matrix.width * matrix.height) { index ->
        if (matrix[index % matrix.width, index / matrix.width]) Color.BLACK else Color.WHITE
    }
    return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
}
