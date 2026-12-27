package com.damminhchien.qrscan.update

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Giữ bản mới đang cần báo cho cả app: hộp thoại ở gốc giao diện chỉ đọc [available], xoay màn hình không mất. */
internal class UpdateMonitor(private val checker: UpdateChecker, private val store: UpdateStore) {
    private val _available = MutableStateFlow<ReleaseInfo?>(null)
    val available: StateFlow<ReleaseInfo?> = _available.asStateFlow()

    /** Tự kiểm tra khi mở app: tối đa một lần mỗi ngày, lỗi mạng thì im lặng và thử lại ở lần mở sau. */
    suspend fun autoCheck() {
        if (!shouldAutoCheck(store.lastCheckMillis, System.currentTimeMillis())) return
        val result = check()
        if (result is UpdateResult.Available && shouldAnnounceUpdate(result.release.tag, store.dismissedTag)) {
            _available.value = result.release
        }
    }

    /** Người dùng tự bấm kiểm tra: luôn hỏi mạng và luôn báo, kể cả bản đã bấm "Để sau". */
    suspend fun checkNow(): UpdateResult {
        val result = check()
        if (result is UpdateResult.Available) _available.value = result.release
        return result
    }

    fun dismiss() {
        _available.value?.let { store.dismissedTag = it.tag }
        _available.value = null
    }

    private suspend fun check(): UpdateResult {
        val result = checker.check()
        if (result != UpdateResult.Failed) store.lastCheckMillis = System.currentTimeMillis()
        return result
    }
}
