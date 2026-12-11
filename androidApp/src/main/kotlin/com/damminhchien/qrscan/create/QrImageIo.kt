package com.damminhchien.qrscan.create

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

private const val PNG_QUALITY = 100
private const val SHARE_DIR = "qr"
private const val ALBUM = "QrScan"

/** Android 9 (API 28) cần quyền ghi bộ nhớ để lưu ảnh; app không xin quyền đó nên ở máy này chỉ có Chia sẻ. */
internal fun canSaveToGallery(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

/** Lưu [bitmap] vào Ảnh (Pictures/QrScan) qua MediaStore, không cần quyền. Trả `false` nếu ghi lỗi. */
@RequiresApi(Build.VERSION_CODES.Q)
internal fun saveQrToGallery(context: Context, bitmap: Bitmap): Boolean {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "qrscan_${System.currentTimeMillis()}.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
    val written = try {
        resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) } == true
    } catch (_: IOException) {
        false
    }
    if (!written) {
        resolver.delete(uri, null, null)
        return false
    }
    values.clear()
    values.put(MediaStore.Images.Media.IS_PENDING, 0)
    resolver.update(uri, values, null, null)
    return true
}

/** Chia sẻ [bitmap] dạng PNG qua FileProvider (file tạm trong cache, không cấp quyền bộ nhớ). */
internal fun shareQrImage(context: Context, bitmap: Bitmap): Boolean {
    val file = File(File(context.cacheDir, SHARE_DIR).apply { mkdirs() }, "qr.png")
    val written = try {
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    } catch (_: IOException) {
        false
    }
    if (written) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, null))
    }
    return written
}
