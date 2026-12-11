package com.damminhchien.qrscan.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.damminhchien.qrscan.create.CreateTab
import com.damminhchien.qrscan.history.HistoryTab
import com.damminhchien.qrscan.scan.ScanTab

/**
 * Gốc giao diện: ba tab (Quét mặc định, Lịch sử, Tạo mã) và theme sáng/tối.
 * Màn hình con (kết quả quét...) mở bằng Navigator của Voyager bên trong từng tab.
 */
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = colors) {
        TabNavigator(ScanTab) {
            Scaffold(
                modifier = modifier,
                bottomBar = {
                    NavigationBar {
                        TabItem(ScanTab)
                        TabItem(HistoryTab)
                        TabItem(CreateTab)
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding)) { CurrentTab() }
            }
        }
    }
}

@Composable
private fun RowScope.TabItem(tab: Tab) {
    val tabNavigator = LocalTabNavigator.current
    val options = tab.options
    NavigationBarItem(
        selected = tabNavigator.current == tab,
        onClick = { tabNavigator.current = tab },
        icon = { options.icon?.let { Icon(it, contentDescription = options.title) } },
        label = { Text(options.title) },
    )
}
