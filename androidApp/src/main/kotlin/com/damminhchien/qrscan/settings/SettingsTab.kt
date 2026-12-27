package com.damminhchien.qrscan.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.qrscan.R

/** Tab Cài đặt: phiên bản, kiểm tra cập nhật và các đường dẫn của dự án. */
object SettingsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 3u,
            title = stringResource(R.string.tab_settings),
            icon = rememberVectorPainter(Icons.Filled.Settings),
        )

    @Composable
    override fun Content() {
        Navigator(SettingsScreen)
    }
}
