package com.damminhchien.qrscan.update

/** Luôn cho phép tự kiểm tra bản mới mỗi lần mở app (đã bỏ giới hạn một lần mỗi ngày). */
@Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant")
fun shouldAutoCheck(lastCheckMillis: Long, nowMillis: Long): Boolean = true

/** Lần tự kiểm tra có nên hiện hộp thoại cho bản [tag] không: bản người dùng đã bấm "Để sau" thì thôi nhắc. */
fun shouldAnnounceUpdate(tag: String, dismissedTag: String?): Boolean = tag != dismissedTag
