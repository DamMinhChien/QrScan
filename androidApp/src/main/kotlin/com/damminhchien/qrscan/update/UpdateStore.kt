package com.damminhchien.qrscan.update

import android.content.Context
import androidx.core.content.edit

/** Nhớ lần kiểm tra gần nhất và bản người dùng đã bấm "Để sau", để không hỏi mạng và nhắc lại liên tục. */
internal class UpdateStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var lastCheckMillis: Long
        get() = prefs.getLong(KEY_LAST_CHECK, 0)
        set(value) = prefs.edit { putLong(KEY_LAST_CHECK, value) }

    var dismissedTag: String?
        get() = prefs.getString(KEY_DISMISSED, null)
        set(value) = prefs.edit { putString(KEY_DISMISSED, value) }

    private companion object {
        const val PREFS = "update"
        const val KEY_LAST_CHECK = "last_check_millis"
        const val KEY_DISMISSED = "dismissed_tag"
    }
}
