package com.damminhchien.qrscan.create

import androidx.annotation.StringRes
import com.damminhchien.qrscan.R

/** Các loại mã có thể tạo, theo thứ tự hiển thị. */
enum class ContentType(@StringRes val labelRes: Int) {
    Text(R.string.create_type_text),
    Wifi(R.string.payload_type_wifi),
    Contact(R.string.payload_type_contact),
    VietQr(R.string.create_type_vietqr),
}
