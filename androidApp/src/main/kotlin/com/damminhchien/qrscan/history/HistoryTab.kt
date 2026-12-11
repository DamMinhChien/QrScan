package com.damminhchien.qrscan.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.qrscan.R

/** Tab Lịch sử: Navigator riêng để mở màn Kết quả mà vẫn giữ thanh tab bên dưới. */
object HistoryTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 1u,
            title = stringResource(R.string.tab_history),
            icon = rememberVectorPainter(Icons.Filled.History),
        )

    @Composable
    override fun Content() {
        Navigator(HistoryScreen)
    }
}
