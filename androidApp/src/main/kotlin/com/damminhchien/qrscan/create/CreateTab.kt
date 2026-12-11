package com.damminhchien.qrscan.create

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.qrscan.R

/** Tab Tạo mã: Navigator riêng để mở màn xem mã đã lưu mà vẫn giữ thanh tab bên dưới. */
object CreateTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 2u,
            title = stringResource(R.string.tab_create),
            icon = rememberVectorPainter(Icons.Filled.QrCode),
        )

    @Composable
    override fun Content() {
        Navigator(CreateScreen)
    }
}
