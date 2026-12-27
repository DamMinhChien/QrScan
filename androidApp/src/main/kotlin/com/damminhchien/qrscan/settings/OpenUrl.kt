package com.damminhchien.qrscan.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import com.damminhchien.qrscan.R

/** Mở [url] bằng trình duyệt; máy không có trình duyệt thì báo ngắn. */
internal fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.toast_no_app, Toast.LENGTH_SHORT).show()
    }
}
