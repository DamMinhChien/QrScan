package com.damminhchien.qrscan.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.data.SavedCode
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.result.payloadIcon
import com.damminhchien.qrscan.result.payloadSummary
import com.damminhchien.qrscan.result.payloadTint
import com.damminhchien.qrscan.ui.AppTopBar
import com.damminhchien.qrscan.ui.CodeRow
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.EmptyState
import com.damminhchien.qrscan.ui.groupedShape
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** Mục "Của tôi": các mã đã lưu, mới nhất trước; chạm để xem lại mã, nút thùng rác để xoá. */
@Composable
internal fun SavedCodesSection(onOpen: (SavedCode) -> Unit, modifier: Modifier = Modifier) {
    val repository: CodeRepository = koinInject()
    val scope = rememberCoroutineScope()
    val codes by remember { repository.saved() }.collectAsState(initial = emptyList())

    if (codes.isEmpty()) {
        EmptyState(message = stringResource(R.string.create_mine_empty), modifier = modifier)
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, bottom = Dimens.ScreenPadding),
    ) {
        itemsIndexed(codes, key = { _, code -> code.id }) { index, code ->
            val payload = remember(code.raw) { classify(code.raw) }
            CodeRow(
                icon = payloadIcon(payload),
                tint = payloadTint(payload),
                title = code.title,
                subtitle = payloadSummary(payload),
                deleteDescription = stringResource(R.string.history_delete),
                onClick = { onOpen(code) },
                onDelete = { scope.launch { repository.deleteSaved(code.id) } },
                shape = groupedShape(index, codes.size),
                showDivider = index < codes.lastIndex,
            )
        }
    }
}

/** Xem lại một mã đã lưu: mã lớn cùng nút Lưu ảnh và Chia sẻ. */
data class QrViewScreen(val title: String, val raw: String, val format: String = DEFAULT_FORMAT) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Column(Modifier.fillMaxSize()) {
            AppTopBar(title = title, onBack = { navigator.pop() })
            Column(
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                QrPreview(content = raw, format = format)
            }
        }
    }
}
