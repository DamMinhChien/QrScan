package com.damminhchien.qrscan.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import com.damminhchien.qrscan.AppInfo
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.ui.AppCard
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.Palette
import com.damminhchien.qrscan.ui.PrimaryButton
import com.damminhchien.qrscan.ui.ScreenTitle
import com.damminhchien.qrscan.ui.TypeTile
import com.damminhchien.qrscan.update.UpdateMonitor
import com.damminhchien.qrscan.update.UpdateResult
import com.damminhchien.qrscan.update.UpdateStore
import com.damminhchien.qrscan.whatsnew.WhatsNewDialog
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val LinkRowMinHeight = 64.dp

/** Trạng thái lần bấm "Kiểm tra cập nhật" gần nhất. */
private enum class CheckState { Idle, Checking, UpToDate, Failed, Available }

/** Phiên bản app, kiểm tra cập nhật, "Có gì mới" và các đường dẫn của dự án. */
object SettingsScreen : Screen {

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val version = remember(context) { AppInfo.version(context) }
        var showWhatsNew by rememberSaveable { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.GapLarge),
        ) {
            ScreenTitle(stringResource(R.string.tab_settings))
            UpdateCard(version)
            AppCard(Modifier.fillMaxWidth()) {
                LinkRow(Icons.Filled.NewReleases, stringResource(R.string.settings_whats_new), onClick = { showWhatsNew = true })
                RowDivider()
                LinkRow(
                    icon = Icons.Filled.Language,
                    text = stringResource(R.string.settings_website),
                    onClick = { openUrl(context, AppInfo.WEBSITE_URL) },
                )
                RowDivider()
                LinkRow(
                    icon = Icons.Filled.Code,
                    text = stringResource(R.string.settings_source),
                    onClick = { openUrl(context, AppInfo.SOURCE_URL) },
                )
                RowDivider()
                LinkRow(
                    icon = Icons.Filled.PrivacyTip,
                    text = stringResource(R.string.settings_privacy),
                    onClick = { openUrl(context, AppInfo.PRIVACY_URL) },
                )
            }
        }

        if (showWhatsNew) WhatsNewDialog(version, onDismiss = { showWhatsNew = false })
    }
}

/** Có bản mới thì [UpdateMonitor] báo cho hộp thoại ở gốc giao diện; ở đây chỉ hiện dòng trạng thái và công tắc. */
@Composable
private fun UpdateCard(version: String, modifier: Modifier = Modifier) {
    val monitor: UpdateMonitor = koinInject()
    val store: UpdateStore = koinInject()
    val autoCheck by store.autoCheckEnabledFlow.collectAsState()
    val notifyOnUpdate by store.notifyOnUpdateFlow.collectAsState()
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(CheckState.Idle) }

    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Dimens.CardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium)) {
            Text(stringResource(R.string.settings_version, version), style = MaterialTheme.typography.titleMedium)
            Text(
                text = checkStatus(state),
                style = MaterialTheme.typography.bodyMedium,
                color = if (state == CheckState.Failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryButton(
                text = stringResource(R.string.settings_check_update),
                onClick = {
                    state = CheckState.Checking
                    scope.launch {
                        state = when (monitor.checkNow()) {
                            is UpdateResult.Available -> CheckState.Available
                            UpdateResult.UpToDate -> CheckState.UpToDate
                            UpdateResult.Failed -> CheckState.Failed
                        }
                    }
                },
                icon = Icons.Filled.SystemUpdate,
                enabled = state != CheckState.Checking,
            )
        }
        RowDivider()
        SwitchRow(
            icon = Icons.Filled.Sync,
            text = stringResource(R.string.settings_auto_check),
            checked = autoCheck,
            onCheckedChange = { store.autoCheckEnabled = it },
        )
        RowDivider()
        SwitchRow(
            icon = Icons.Filled.NotificationsActive,
            text = stringResource(R.string.settings_notify_update),
            checked = notifyOnUpdate,
            onCheckedChange = { store.notifyOnUpdate = it },
        )
    }
}

@Composable
private fun checkStatus(state: CheckState): String = when (state) {
    CheckState.Idle -> stringResource(R.string.settings_update_hint)
    CheckState.Checking -> stringResource(R.string.settings_checking)
    CheckState.UpToDate -> stringResource(R.string.settings_up_to_date)
    CheckState.Failed -> stringResource(R.string.settings_check_failed)
    CheckState.Available -> stringResource(R.string.settings_update_available)
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .heightIn(min = LinkRowMinHeight)
            .padding(horizontal = Dimens.GapLarge, vertical = Dimens.GapSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
    ) {
        TypeTile(
            icon = icon,
            tint = Palette.Blue.current(),
            size = Dimens.RowTileSize,
            radius = Dimens.RowTileRadius,
            iconSize = Dimens.RowTileIcon,
        )
        Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LinkRow(icon: ImageVector, text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = LinkRowMinHeight)
            .padding(horizontal = Dimens.GapLarge, vertical = Dimens.GapSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
    ) {
        TypeTile(
            icon = icon,
            tint = Palette.Blue.current(),
            size = Dimens.RowTileSize,
            radius = Dimens.RowTileRadius,
            iconSize = Dimens.RowTileIcon,
        )
        Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = Dimens.GapLarge),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}
