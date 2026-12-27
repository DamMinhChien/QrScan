package com.damminhchien.qrscan.create

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

internal const val DEFAULT_FORMAT = "QR_CODE"
private const val QUIET_ZONE_MODULES = 2
private const val BARCODE_MARGIN_PX = 24
private const val BARCODE_ASPECT_DIVISOR = 2

private val LINEAR_BARCODE_FORMATS = mapOf(
    "CODE_128" to BarcodeFormat.CODE_128,
    "EAN_13" to BarcodeFormat.EAN_13,
    "EAN_8" to BarcodeFormat.EAN_8,
    "UPC_A" to BarcodeFormat.UPC_A,
    "UPC_E" to BarcodeFormat.UPC_E,
    "CODE_39" to BarcodeFormat.CODE_39,
    "CODE_93" to BarcodeFormat.CODE_93,
    "CODABAR" to BarcodeFormat.CODABAR,
    "ITF" to BarcodeFormat.ITF,
)

private val ALL_BARCODE_FORMATS = LINEAR_BARCODE_FORMATS + mapOf(
    "QR_CODE" to BarcodeFormat.QR_CODE,
    "DATA_MATRIX" to BarcodeFormat.DATA_MATRIX,
    "AZTEC" to BarcodeFormat.AZTEC,
    "PDF417" to BarcodeFormat.PDF_417,
)

internal fun isLinearBarcodeFormat(format: String): Boolean = format in LINEAR_BARCODE_FORMATS

/**
 * Dựng ma trận QR (ZXing) cho [content], mức sửa lỗi M, lề [QUIET_ZONE_MODULES] module, UTF-8.
 * Ném [IllegalArgumentException] khi nội dung rỗng; [com.google.zxing.WriterException] khi quá dài cho một mã QR.
 */
fun encodeQrMatrix(content: String, size: Int): BitMatrix =
    encodeBarcodeMatrix(content, BarcodeFormat.QR_CODE, size, size)

/** Dựng ma trận mã QR hoặc mã vạch 1D bằng ZXing [MultiFormatWriter]. */
fun encodeBarcodeMatrix(content: String, format: BarcodeFormat, width: Int, height: Int): BitMatrix {
    require(content.isNotEmpty()) { "Nội dung mã không được rỗng" }
    val hints = buildMap<EncodeHintType, Any> {
        put(EncodeHintType.CHARACTER_SET, Charsets.UTF_8.name())
        if (format == BarcodeFormat.QR_CODE) {
            put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M)
            put(EncodeHintType.MARGIN, QUIET_ZONE_MODULES)
        } else {
            put(EncodeHintType.MARGIN, BARCODE_MARGIN_PX)
        }
    }
    return MultiFormatWriter().encode(content, format, width, height, hints)
}

/** Vẽ mã QR đen trên nền trắng (luôn tương phản cao, kể cả khi app đang ở giao diện tối). */
fun renderQr(content: String, sizePx: Int): Bitmap = renderBarcode(content, DEFAULT_FORMAT, sizePx)

/** Vẽ mã QR (vuông) hoặc mã vạch 1D (chữ nhật ngang) đen trên nền trắng. */
fun renderBarcode(content: String, format: String, sizePx: Int): Bitmap {
    val barcodeFormat = ALL_BARCODE_FORMATS[format] ?: BarcodeFormat.QR_CODE
    val width = sizePx
    val height = if (isLinearBarcodeFormat(format)) sizePx / BARCODE_ASPECT_DIVISOR else sizePx
    val matrix = encodeBarcodeMatrix(content, barcodeFormat, width, height)
    val pixels = IntArray(matrix.width * matrix.height) { index ->
        if (matrix[index % matrix.width, index / matrix.width]) Color.BLACK else Color.WHITE
    }
    return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
}
