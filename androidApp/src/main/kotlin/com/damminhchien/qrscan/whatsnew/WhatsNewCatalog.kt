package com.damminhchien.qrscan.whatsnew

import com.damminhchien.qrscan.R

/**
 * Ghi chú thay đổi theo từng phiên bản (khóa là `versionName`). Phát hành bản mới thì thêm một mục ở đây kèm chuỗi
 * `whats_new_<phiên bản>_<n>` trong `values/whats_new.xml` và `values-en/whats_new.xml`.
 */
private val Catalog: Map<String, List<Int>> = mapOf(
    "1.0.0" to listOf(
        R.string.whats_new_1_0_0_1,
        R.string.whats_new_1_0_0_2,
        R.string.whats_new_1_0_0_3,
        R.string.whats_new_1_0_0_4,
    ),
    "1.0.1" to listOf(
        R.string.whats_new_1_0_1_1,
        R.string.whats_new_1_0_1_2,
        R.string.whats_new_1_0_1_3,
        R.string.whats_new_1_0_1_4,
    ),
    "1.0.2" to listOf(
        R.string.whats_new_1_0_2_1,
    ),
    "1.0.3" to listOf(
        R.string.whats_new_1_0_3_1,
        R.string.whats_new_1_0_3_2,
    ),
)

/** Các dòng ghi chú (id chuỗi) của [version]; rỗng nếu bản đó không có ghi chú. */
internal fun whatsNewFor(version: String): List<Int> = Catalog[version].orEmpty()
