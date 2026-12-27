package com.damminhchien.qrscan.update

/** Khoảng cách tối thiểu giữa hai lần tự kiểm tra bản mới: một ngày. */
const val AUTO_CHECK_INTERVAL_MILLIS = 24L * 60 * 60 * 1000

/**
 * Đã đến lúc tự kiểm tra bản mới chưa. [lastCheckMillis] là lần kiểm tra thành công gần nhất (0 nếu chưa từng);
 * đồng hồ máy bị chỉnh lùi thì coi như đã đến lúc, để không kẹt mãi.
 */
fun shouldAutoCheck(lastCheckMillis: Long, nowMillis: Long): Boolean =
    lastCheckMillis <= 0 || nowMillis < lastCheckMillis || nowMillis - lastCheckMillis >= AUTO_CHECK_INTERVAL_MILLIS

/** Lần tự kiểm tra có nên hiện hộp thoại cho bản [tag] không: bản người dùng đã bấm "Để sau" thì thôi nhắc. */
fun shouldAnnounceUpdate(tag: String, dismissedTag: String?): Boolean = tag != dismissedTag
