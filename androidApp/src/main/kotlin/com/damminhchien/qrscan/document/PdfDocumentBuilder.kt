@file:Suppress("TooManyFunctions")

package com.damminhchien.qrscan.document

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val TAG = "PdfDocumentBuilder"
private const val DOCUMENTS_DIR = "documents"
private const val DEFAULT_FILE_NAME = "document"
private const val PDF_EXTENSION = ".pdf"
private const val A4_WIDTH_PT = 595
private const val A4_HEIGHT_PT = 842
private const val PAGE_MARGIN_PT = 24f
private const val MAX_DECODE_DIMENSION = 2048
private const val PREVIEW_DIMENSION = 640
private const val FULL_CIRCLE_DEGREES = 360
private const val ENHANCE_CONTRAST = 1.6f
private const val ENHANCE_OFFSET = -55f
private const val CENTER_DIVISOR = 2f

internal data class DocumentPage(
    val id: Long,
    val uri: Uri,
    val rotationDegrees: Int = 0,
)

internal fun documentsCacheDir(context: Context): File = File(context.cacheDir, DOCUMENTS_DIR).apply { mkdirs() }

internal fun createTempPhotoUri(context: Context): Uri? {
    val file = File(documentsCacheDir(context), "page_${System.currentTimeMillis()}.jpg")
    return try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (e: IllegalArgumentException) {
        Log.w(TAG, "Cannot create FileProvider URI for temp photo", e)
        null
    }
}

internal fun sanitizePdfFileName(rawName: String): String {
    val trimmed = rawName.trim().removeSuffix(PDF_EXTENSION)
    val cleaned = trimmed.replace(Regex("[^a-zA-Z0-9._-]"), "_").trim('_')
    return cleaned.ifEmpty { DEFAULT_FILE_NAME }
}

internal fun loadPreviewBitmap(context: Context, page: DocumentPage, enhanceContrast: Boolean): Bitmap? =
    loadPageBitmap(context, page.uri, page.rotationDegrees, enhanceContrast, PREVIEW_DIMENSION)

internal fun loadPageBitmap(
    context: Context,
    uri: Uri,
    rotationDegrees: Int,
    enhanceContrast: Boolean,
    maxDimension: Int = MAX_DECODE_DIMENSION,
): Bitmap? {
    val decoded = decodeScaledBitmap(context, uri, maxDimension) ?: return null
    val rotated = rotateBitmapIfNeeded(decoded, rotationDegrees)
    if (rotated !== decoded) decoded.recycle()
    if (!enhanceContrast) return rotated
    val enhanced = applyDocumentContrast(rotated)
    rotated.recycle()
    return enhanced
}

private fun decodeScaledBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? =
    try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = max(info.size.width, info.size.height)
            if (longest > maxDimension && longest > 0) {
                val scale = maxDimension.toFloat() / longest.toFloat()
                decoder.setTargetSize(
                    max(1, (info.size.width * scale).roundToInt()),
                    max(1, (info.size.height * scale).roundToInt()),
                )
            }
        }
    } catch (e: IOException) {
        Log.w(TAG, "Failed to decode bitmap from $uri", e)
        null
    } catch (e: SecurityException) {
        Log.w(TAG, "Missing permission to read $uri", e)
        null
    }

private fun rotateBitmapIfNeeded(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
    val normalized = ((rotationDegrees % FULL_CIRCLE_DEGREES) + FULL_CIRCLE_DEGREES) % FULL_CIRCLE_DEGREES
    if (normalized == 0) return bitmap
    val matrix = Matrix().apply { postRotate(normalized.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun applyDocumentContrast(source: Bitmap): Bitmap {
    val grayscale = ColorMatrix().apply { setSaturation(0f) }
    val contrast = ColorMatrix(
        floatArrayOf(
            ENHANCE_CONTRAST, 0f, 0f, 0f, ENHANCE_OFFSET,
            0f, ENHANCE_CONTRAST, 0f, 0f, ENHANCE_OFFSET,
            0f, 0f, ENHANCE_CONTRAST, 0f, ENHANCE_OFFSET,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    grayscale.postConcat(contrast)
    val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(grayscale) }
    Canvas(output).drawBitmap(source, 0f, 0f, paint)
    return output
}

internal fun buildPdfFile(
    context: Context,
    pages: List<DocumentPage>,
    fileName: String,
    enhanceContrast: Boolean,
): File? {
    if (pages.isEmpty()) return null
    val safeName = sanitizePdfFileName(fileName)
    val outputFile = File(documentsCacheDir(context), "$safeName$PDF_EXTENSION")
    val document = PdfDocument()
    var drawnCount = 0
    try {
        pages.forEachIndexed { index, page ->
            val bitmap = loadPageBitmap(context, page.uri, page.rotationDegrees, enhanceContrast) ?: return@forEachIndexed
            try {
                drawBitmapPage(document, index + 1, bitmap)
                drawnCount++
            } finally {
                bitmap.recycle()
            }
        }
        if (drawnCount == 0) return null
        FileOutputStream(outputFile).use { stream -> document.writeTo(stream) }
        return outputFile
    } catch (e: IOException) {
        Log.e(TAG, "Failed to write PDF file", e)
        return null
    } finally {
        document.close()
    }
}

private fun drawBitmapPage(document: PdfDocument, pageNumber: Int, bitmap: Bitmap) {
    val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, pageNumber).create()
    val page = document.startPage(pageInfo)
    val canvas = page.canvas
    canvas.drawColor(Color.WHITE)

    val availableWidth = A4_WIDTH_PT - PAGE_MARGIN_PT * CENTER_DIVISOR
    val availableHeight = A4_HEIGHT_PT - PAGE_MARGIN_PT * CENTER_DIVISOR
    val scale = min(availableWidth / bitmap.width.toFloat(), availableHeight / bitmap.height.toFloat())
    val targetWidth = bitmap.width * scale
    val targetHeight = bitmap.height * scale
    val left = (A4_WIDTH_PT - targetWidth) / CENTER_DIVISOR
    val top = (A4_HEIGHT_PT - targetHeight) / CENTER_DIVISOR
    val dest = RectF(left, top, left + targetWidth, top + targetHeight)

    canvas.drawBitmap(bitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
    document.finishPage(page)
}

internal fun sharePdfFile(context: Context, pdfFile: File): Boolean {
    val uri = try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
    } catch (e: IllegalArgumentException) {
        Log.w(TAG, "Cannot share PDF via FileProvider", e)
        return false
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
    return true
}

internal fun copyPdfToUri(context: Context, pdfFile: File, targetUri: Uri): Boolean =
    try {
        context.contentResolver.openOutputStream(targetUri)?.use { output ->
            pdfFile.inputStream().use { input -> input.copyTo(output) }
        } != null
    } catch (e: IOException) {
        Log.e(TAG, "Failed to copy PDF to $targetUri", e)
        false
    } catch (e: SecurityException) {
        Log.e(TAG, "Missing permission to write $targetUri", e)
        false
    }
