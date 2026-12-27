package com.damminhchien.qrscan.create

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.damminhchien.qrscan.R

/** Các loại mã có thể tạo, theo thứ tự hiển thị. */
enum class ContentType(@StringRes val labelRes: Int, val icon: ImageVector) {
    Text(R.string.create_type_text, Icons.Default.TextFields),
    Wifi(R.string.payload_type_wifi, Icons.Default.Wifi),
    Contact(R.string.payload_type_contact, Icons.Default.Person),
    VietQr(R.string.create_type_vietqr, Icons.Default.AccountBalance),
    Barcode(R.string.create_type_barcode, Icons.Default.ViewWeek),
}
