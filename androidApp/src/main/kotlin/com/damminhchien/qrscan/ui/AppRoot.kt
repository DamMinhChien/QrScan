package com.damminhchien.qrscan.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.damminhchien.qrscan.AppInfo
import com.damminhchien.qrscan.create.CreateTab
import com.damminhchien.qrscan.history.HistoryTab
import com.damminhchien.qrscan.scan.ScanTab
import com.damminhchien.qrscan.settings.SettingsTab
import com.damminhchien.qrscan.settings.openUrl
import com.damminhchien.qrscan.update.UpdateDialog
import com.damminhchien.qrscan.update.UpdateMonitor
import com.damminhchien.qrscan.whatsnew.WhatsNewDialog
import com.damminhchien.qrscan.whatsnew.WhatsNewStore
import org.koin.compose.koinInject

/**
 * Gốc giao diện: bốn tab (Quét mặc định, Lịch sử, Tạo mã, Cài đặt) và theme sáng/tối.
 * Màn hình con (kết quả quét...) mở bằng Navigator của Voyager bên trong từng tab.
 */
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    QrScanTheme {
        TabNavigator(ScanTab) {
            Scaffold(
                modifier = modifier,
                // Mỗi màn tự chừa chỗ cho thanh trạng thái (camera cần tràn lên sát mép trên).
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    NavigationBar {
                        TabItem(ScanTab)
                        TabItem(HistoryTab)
                        TabItem(CreateTab)
                        TabItem(SettingsTab)
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding)) { CurrentTab() }
            }
        }
        StartupDialogs()
    }
}

/** Hộp thoại lúc mở app: "Có gì mới" một lần sau khi cập nhật, rồi mới đến báo có bản mới (nếu có). */
@Composable
private fun StartupDialogs() {
    val context = LocalContext.current
    val whatsNewStore: WhatsNewStore = koinInject()
    val monitor: UpdateMonitor = koinInject()
    val version = remember(context) { AppInfo.version(context) }
    var showWhatsNew by rememberSaveable { mutableStateOf(whatsNewStore.shouldShow(version)) }
    val available by monitor.available.collectAsState()
    val release = available

    LaunchedEffect(monitor) { monitor.autoCheck() }

    if (showWhatsNew) {
        WhatsNewDialog(
            version = version,
            onDismiss = {
                whatsNewStore.markSeen(version)
                showWhatsNew = false
            },
        )
    } else if (release != null) {
        UpdateDialog(release = release, onDownload = { openUrl(context, it) }, onDismiss = monitor::dismiss)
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
