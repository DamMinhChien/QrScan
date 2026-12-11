package com.damminhchien.qrscan.scan

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage

/** Nhận từng khung hình từ CameraX, đưa cho [reader] và báo mã đầu tiên đọc được. */
class BarcodeAnalyzer(
    private val reader: BarcodeReader,
    private val onScanResult: (ScannedCode) -> Unit,
) : ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        reader.read(
            image = image,
            onResult = { code -> code?.let(onScanResult) },
            onComplete = imageProxy::close,
        )
    }
}
