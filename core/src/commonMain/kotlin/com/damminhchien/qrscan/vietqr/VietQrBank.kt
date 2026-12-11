package com.damminhchien.qrscan.vietqr

/** Một ngân hàng để người dùng chọn khi tạo VietQR cá nhân. */
data class VietQrBank(val bin: String, val name: String)

/** Các ngân hàng đã biết (mã BIN NAPAS + tên), sắp theo tên để hiển thị trong danh sách chọn. */
fun vietQrBankList(): List<VietQrBank> =
    VIETQR_BANKS.map { (bin, name) -> VietQrBank(bin, name) }.sortedBy { it.name }
