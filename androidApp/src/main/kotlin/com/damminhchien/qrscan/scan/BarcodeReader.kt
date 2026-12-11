package com.damminhchien.qrscan.scan

import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.io.Closeable

private const val UNKNOWN_FORMAT = "UNKNOWN"

private val FORMAT_NAMES = mapOf(
    Barcode.FORMAT_QR_CODE to "QR_CODE",
    Barcode.FORMAT_EAN_13 to "EAN_13",
    Barcode.FORMAT_EAN_8 to "EAN_8",
    Barcode.FORMAT_UPC_A to "UPC_A",
    Barcode.FORMAT_UPC_E to "UPC_E",
    Barcode.FORMAT_CODE_39 to "CODE_39",
    Barcode.FORMAT_CODE_93 to "CODE_93",
    Barcode.FORMAT_CODE_128 to "CODE_128",
    Barcode.FORMAT_CODABAR to "CODABAR",
    Barcode.FORMAT_DATA_MATRIX to "DATA_MATRIX",
    Barcode.FORMAT_AZTEC to "AZTEC",
    Barcode.FORMAT_PDF417 to "PDF417",
    Barcode.FORMAT_ITF to "ITF",
)

/** Một mã đọc được: nội dung thô và tên định dạng (`QR_CODE`, `EAN_13`...). */
data class ScannedCode(val raw: String, val format: String)

/** Bọc ML Kit (bản bundled, chạy offline). Dùng chung cho camera và ảnh chọn từ thư viện; nhớ [close]. */
class BarcodeReader : Closeable {
    private val scanner = BarcodeScanning.getClient()

    /**
     * Đọc [image]; [onResult] nhận mã đầu tiên có nội dung hoặc `null` nếu không thấy mã/lỗi,
     * rồi [onComplete] luôn được gọi sau cùng (nơi đóng khung hình).
     */
    fun read(image: InputImage, onResult: (ScannedCode?) -> Unit, onComplete: () -> Unit = {}) {
        scanner.process(image)
            .addOnSuccessListener { barcodes -> onResult(barcodes.firstNotNullOfOrNull(::toScannedCode)) }
            .addOnFailureListener { onResult(null) }
            .addOnCompleteListener { onComplete() }
    }

    override fun close() = scanner.close()
}

private fun toScannedCode(barcode: Barcode): ScannedCode? {
    val raw = barcode.rawValue
    return if (raw.isNullOrEmpty()) null else ScannedCode(raw, FORMAT_NAMES[barcode.format] ?: UNKNOWN_FORMAT)
}
