package com.damminhchien.qrscan.create

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val ScreenPadding = 16.dp

/** Hai mục: tạo mã mới và danh sách "Của tôi" (mã đã lưu, mở lại bất cứ lúc nào, offline). */
object CreateScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var section by rememberSaveable { mutableIntStateOf(0) }
        val stateHolder = rememberSaveableStateHolder()
        val titles = listOf(R.string.create_section_new, R.string.create_section_mine)

        Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_create)) }) }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                PrimaryTabRow(selectedTabIndex = section) {
                    titles.forEachIndexed { index, title ->
                        Tab(selected = section == index, onClick = { section = index }, text = { Text(stringResource(title)) })
                    }
                }
                // Giữ nội dung đang nhập khi người dùng xem thử mục "Của tôi" rồi quay lại.
                stateHolder.SaveableStateProvider(section) {
                    if (section == 0) {
                        NewCodeSection()
                    } else {
                        SavedCodesSection(onOpen = { navigator.push(QrViewScreen(it.title, it.raw)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NewCodeSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository: CodeRepository = koinInject()
    val scope = rememberCoroutineScope()
    var type by rememberSaveable { mutableStateOf(ContentType.Text) }
    var content by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ScreenPadding),
    ) {
        TypeChips(selected = type, onSelect = {
            type = it
            content = null
        })
        when (type) {
            ContentType.Text -> TextForm(onGenerate = { content = it })
            ContentType.Wifi -> WifiForm(onGenerate = { content = it })
            ContentType.Contact -> ContactForm(onGenerate = { content = it })
            ContentType.VietQr -> VietQrForm(onGenerate = { content = it })
        }
        content?.let { raw ->
            QrPreview(
                content = raw,
                onSaveMine = { title ->
                    scope.launch {
                        repository.save(title, raw)
                        Toast.makeText(context, R.string.create_saved_toast, Toast.LENGTH_SHORT).show()
                    }
                },
            )
        }
    }
}
