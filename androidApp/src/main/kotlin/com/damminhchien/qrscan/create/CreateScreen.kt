package com.damminhchien.qrscan.create

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.ScreenTitle
import com.damminhchien.qrscan.ui.SegmentedControl
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** Hai mục: tạo mã mới và danh sách "Của tôi" (mã đã lưu, mở lại bất cứ lúc nào, offline). */
object CreateScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var section by rememberSaveable { mutableIntStateOf(0) }
        val stateHolder = rememberSaveableStateHolder()
        val titles = listOf(stringResource(R.string.create_section_new), stringResource(R.string.create_section_mine))

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            ScreenTitle(
                text = stringResource(R.string.tab_create),
                modifier = Modifier.padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = Dimens.ScreenPadding),
            )
            SegmentedControl(
                options = titles,
                selectedIndex = section,
                onSelect = { section = it },
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.GapLarge),
            )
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

@Composable
private fun NewCodeSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository: CodeRepository = koinInject()
    val scope = rememberCoroutineScope()
    var type by rememberSaveable { mutableStateOf(ContentType.Text) }
    var content by rememberSaveable { mutableStateOf<String?>(null) }
    var format by rememberSaveable { mutableStateOf(DEFAULT_FORMAT) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, bottom = Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.GapLarge),
    ) {
        TypeChips(selected = type, onSelect = {
            type = it
            content = null
            format = DEFAULT_FORMAT
        })
        when (type) {
            ContentType.Text -> TextForm(onGenerate = { content = it; format = DEFAULT_FORMAT })
            ContentType.Wifi -> WifiForm(onGenerate = { content = it; format = DEFAULT_FORMAT })
            ContentType.Contact -> ContactForm(onGenerate = { content = it; format = DEFAULT_FORMAT })
            ContentType.VietQr -> VietQrForm(onGenerate = { content = it; format = DEFAULT_FORMAT })
            ContentType.Barcode -> BarcodeForm(onGenerate = { raw, fmt -> content = raw; format = fmt })
        }
        content?.let { raw ->
            QrPreview(
                content = raw,
                format = format,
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
