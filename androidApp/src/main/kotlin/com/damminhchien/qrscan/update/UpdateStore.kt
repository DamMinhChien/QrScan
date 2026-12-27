package com.damminhchien.qrscan.update

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lưu tuỳ chọn kiểm tra cập nhật và bản người dùng đã bấm "Để sau". */
internal class UpdateStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _autoCheckEnabled = MutableStateFlow(prefs.getBoolean(KEY_AUTO_CHECK, true))
    val autoCheckEnabledFlow: StateFlow<Boolean> = _autoCheckEnabled.asStateFlow()

    private val _notifyOnUpdate = MutableStateFlow(prefs.getBoolean(KEY_NOTIFY_UPDATE, false))
    val notifyOnUpdateFlow: StateFlow<Boolean> = _notifyOnUpdate.asStateFlow()

    var autoCheckEnabled: Boolean
        get() = _autoCheckEnabled.value
        set(value) {
            prefs.edit { putBoolean(KEY_AUTO_CHECK, value) }
            _autoCheckEnabled.value = value
        }

    var notifyOnUpdate: Boolean
        get() = _notifyOnUpdate.value
        set(value) {
            prefs.edit { putBoolean(KEY_NOTIFY_UPDATE, value) }
            _notifyOnUpdate.value = value
        }

    var dismissedTag: String?
        get() = prefs.getString(KEY_DISMISSED, null)
        set(value) = prefs.edit { putString(KEY_DISMISSED, value) }

    private companion object {
        const val PREFS = "update"
        const val KEY_AUTO_CHECK = "auto_check_enabled"
        const val KEY_NOTIFY_UPDATE = "notify_on_update"
        const val KEY_DISMISSED = "dismissed_tag"
    }
}
