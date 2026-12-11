package com.damminhchien.qrscan.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.data.ScanRecord
import com.damminhchien.qrscan.result.ResultScreen
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val EmptyPadding = 32.dp
private val EmptySpacing = 8.dp

/** Danh sách các mã đã quét, mới nhất trước: chạm để mở lại, xoá từng mục hoặc xoá tất cả (có xác nhận). */
object HistoryScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val repository: CodeRepository = koinInject()
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val records by remember { repository.history() }.collectAsState(initial = null)
        var askClear by rememberSaveable { mutableStateOf(false) }
        val list = records

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.tab_history)) },
                    actions = {
                        if (!list.isNullOrEmpty()) {
                            IconButton(onClick = { askClear = true }) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = stringResource(R.string.history_clear_all))
                            }
                        }
                    },
                )
            },
        ) { padding ->
            when {
                list == null -> Box(Modifier.fillMaxSize().padding(padding))
                list.isEmpty() -> EmptyHistory(Modifier.padding(padding))
                else -> HistoryList(
                    records = list,
                    onOpen = { navigator.push(ResultScreen(it.raw)) },
                    onDelete = { scope.launch { repository.deleteScan(it.id) } },
                    modifier = Modifier.padding(padding),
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
private fun HistoryList(
    records: List<ScanRecord>,
    onOpen: (ScanRecord) -> Unit,
    onDelete: (ScanRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(records, key = { it.id }) { record ->
            HistoryRow(record = record, onOpen = { onOpen(record) }, onDelete = { onDelete(record) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(EmptyPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EmptySpacing, Alignment.CenterVertically),
    ) {
        Text(stringResource(R.string.history_empty), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.history_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
