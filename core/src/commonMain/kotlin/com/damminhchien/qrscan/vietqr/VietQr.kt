@file:Suppress("MatchingDeclarationName", "Filename") // Tạm: Task 4 thay thân hàm

package com.damminhchien.qrscan.vietqr

data class VietQrInfo(
    val bankBin: String,
    val bankName: String?,
    val account: String,
    val amount: Long?,
    val memo: String?,
    val crcValid: Boolean,
)

// TODO(Task 4): thay thân hàm bằng bộ phân tích chuỗi EMVCo/VietQR (tiền tố 000201).
@Suppress("UnusedParameter", "UNUSED_PARAMETER", "FunctionOnlyReturningConstant") // Tạm: Task 4 thay thân hàm
fun parseVietQr(raw: String): VietQrInfo? = null
