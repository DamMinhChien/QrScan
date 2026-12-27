package com.damminhchien.qrscan.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.data.ScanRecord
import com.damminhchien.qrscan.result.ResultScreen
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.EmptyState
import com.damminhchien.qrscan.ui.ScreenTitle
import com.damminhchien.qrscan.ui.groupedShape
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val HeaderEnd = 12.dp
private val HeaderBottom = 8.dp
private val DayLabelTop = 20.dp
private val DayLabelBottom = 8.dp
private val ListBottom = 24.dp

/** Danh sách các mã đã quét, mới nhất trước, gom theo ngày: chạm để mở lại, xoá từng mục hoặc xoá tất cả (có xác nhận). */
object HistoryScreen : Screen {

    @Composable
    override fun Content() {
        val repository: CodeRepository = koinInject()
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val records by remember { repository.history() }.collectAsState(initial = null)
        var askClear by rememberSaveable { mutableStateOf(false) }
        val list = records

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            HistoryHeader(showClear = !list.isNullOrEmpty(), onClear = { askClear = true })
            when {
                list == null -> Box(Modifier.fillMaxSize())
                list.isEmpty() -> EmptyState(
                    title = stringResource(R.string.history_empty),
                    message = stringResource(R.string.history_empty_hint),
                )
                else -> HistoryList(
                    records = list,
                    onOpen = { navigator.push(ResultScreen(it.raw, it.format)) },
                    onDelete = { scope.launch { repository.deleteScan(it.id) } },
                )
            }
        }

        if (askClear) {
            ConfirmClearDialog(
                onConfirm = {
                    askClear = false
                    scope.launch { repository.clearHistory() }
                },
                onDismiss = { askClear = false },
            )
        }
    }
}

@Composable
private fun HistoryHeader(showClear: Boolean, onClear: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Dimens.ScreenPadding, end = HeaderEnd, top = Dimens.ScreenPadding, bottom = HeaderBottom),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ScreenTitle(stringResource(R.string.tab_history))
        if (showClear) TextButton(onClick = onClear) { Text(stringResource(R.string.history_clear_all)) }
    }
}

@Composable
private fun HistoryList(
    records: List<ScanRecord>,
    onOpen: (ScanRecord) -> Unit,
    onDelete: (ScanRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(records) { groupByDay(records) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, bottom = ListBottom),
    ) {
        groups.forEach { group ->
            item(key = "day-${group.day}") { DayLabel(group.day) }
            itemsIndexed(group.records, key = { _, record -> record.id }) { index, record ->
                HistoryRow(
                    record = record,
                    shape = groupedShape(index, group.records.size),
                    showDivider = index < group.records.lastIndex,
                    onOpen = { onOpen(record) },
                    onDelete = { onDelete(record) },
                )
            }
        }
    }
}

@Composable
private fun DayLabel(day: LocalDate, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val text = when (day) {
        today -> stringResource(R.string.history_today)
        today.minusDays(1) -> stringResource(R.string.history_yesterday)
        else -> day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = DayLabelTop, bottom = DayLabelBottom),
    )
}
