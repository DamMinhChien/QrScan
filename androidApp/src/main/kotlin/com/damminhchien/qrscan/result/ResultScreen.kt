package com.damminhchien.qrscan.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.classify

private val ScreenPadding = 16.dp
private val ItemSpacing = 12.dp
private val ButtonIconSize = 20.dp
private val HeaderIconSize = 36.dp

/** Kết quả của một mã: loại, nội dung chi tiết và các hành động phù hợp (xem [actionsFor]). */
data class ResultScreen(val raw: String) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current
        val payload = remember(raw) { classify(raw) }
        val actions = remember(payload) { actionsFor(payload) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.result_title)) },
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
                    .verticalScroll(rememberScrollState())
                    .padding(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            ) {
                PayloadCard(payload)
                ActionButtons(actions = actions, onAction = { performAction(context, it, payload) })
            }
        }
    }
}

@Composable
private fun PayloadCard(payload: ScanPayload, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(ScreenPadding), verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
            ) {
                Icon(
                    imageVector = payloadIcon(payload),
                    contentDescription = null,
                    modifier = Modifier.size(HeaderIconSize),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(stringResource(payloadTitleRes(payload)), style = MaterialTheme.typography.titleMedium)
            }
            HorizontalDivider()
            PayloadDetails(payload)
        }
    }
}

/** Hành động đầu tiên là nút chính, các hành động sau là nút viền. */
@Composable
private fun ActionButtons(
    actions: List<PayloadAction>,
    onAction: (PayloadAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        actions.forEachIndexed { index, action ->
            val content: @Composable () -> Unit = {
                Icon(actionIcon(action), contentDescription = null, modifier = Modifier.size(ButtonIconSize))
                Spacer(Modifier.width(ItemSpacing))
                Text(stringResource(actionLabelRes(action)))
            }
            if (index == 0) {
                Button(onClick = { onAction(action) }, modifier = Modifier.fillMaxWidth()) { content() }
            } else {
                OutlinedButton(onClick = { onAction(action) }, modifier = Modifier.fillMaxWidth()) { content() }
            }
        }
    }
}
