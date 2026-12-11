package com.damminhchien.qrscan.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.damminhchien.qrscan.data.SavedCode
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.result.payloadIcon
import com.damminhchien.qrscan.result.payloadSummary
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val EmptyPadding = 32.dp
private val ViewPadding = 16.dp

/** Mục "Của tôi": các mã đã lưu, mới nhất trước; chạm để xem lại mã, nút thùng rác để xoá. */
@Composable
internal fun SavedCodesSection(onOpen: (SavedCode) -> Unit, modifier: Modifier = Modifier) {
    val repository: CodeRepository = koinInject()
    val scope = rememberCoroutineScope()
    val codes by remember { repository.saved() }.collectAsState(initial = emptyList())

    if (codes.isEmpty()) {
        Text(
            text = stringResource(R.string.create_mine_empty),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(EmptyPadding),
        )
        return
    }
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(codes, key = { it.id }) { code ->
            ListItem(
                modifier = Modifier.clickable { onOpen(code) },
                leadingContent = { Icon(payloadIcon(classify(code.raw)), contentDescription = null) },
                supportingContent = { Text(payloadSummary(classify(code.raw))) },
                trailingContent = {
                    IconButton(onClick = { scope.launch { repository.deleteSaved(code.id) } }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.history_delete))
                    }
                },
            ) { Text(code.title) }
            HorizontalDivider()
        }
    }
}

/** Xem lại một mã đã lưu: mã QR lớn cùng nút Lưu ảnh và Chia sẻ. */
data class QrViewScreen(val title: String, val raw: String) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(ViewPadding),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                QrPreview(content = raw)
            }
        }
    }
}
