package com.damminhchien.qrscan.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.ui.AppCard
import com.damminhchien.qrscan.ui.AppTopBar
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.InfoChip
import com.damminhchien.qrscan.ui.Palette
import com.damminhchien.qrscan.ui.PrimaryButton
import com.damminhchien.qrscan.ui.SecondaryButton
import com.damminhchien.qrscan.ui.TypeTile

private val ScrollBottom = 24.dp
private const val SECONDARY_PER_ROW = 2
private const val DEFAULT_FORMAT = "QR_CODE"

/** Kết quả của một mã: loại, nội dung chi tiết và các hành động phù hợp (xem [actionsFor]). */
data class ResultScreen(val raw: String, val format: String = DEFAULT_FORMAT) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current
        val payload = remember(raw, format) { classify(raw, format) }
        val actions = remember(payload) { actionsFor(payload) }

        Column(Modifier.fillMaxSize()) {
            AppTopBar(title = stringResource(R.string.result_title), onBack = { navigator.pop() })
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, bottom = ScrollBottom),
                verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
            ) {
                PayloadCard(payload, format, onOpenLink = { performAction(context, PayloadAction.Open, payload) })
                ActionButtons(actions = actions, onAction = { performAction(context, it, payload) })
            }
        }
    }
}

@Composable
private fun PayloadCard(
    payload: ScanPayload,
    format: String,
    onOpenLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = payloadTint(payload)
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.GapLarge)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium)) {
                TypeTile(icon = payloadIcon(payload), tint = tint)
                Column {
                    Text(
                        text = stringResource(payloadTitleRes(payload)).uppercase(),
                        color = tint,
                        fontSize = Dimens.EyebrowSize,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = Dimens.EyebrowTracking,
                    )
                    payloadHeadline(payload)?.let { Text(it, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                }
            }
            PayloadChips(payload, format)
            if (hasDetails(payload)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PayloadDetails(payload, onOpenLink)
            }
        }
    }
}

@Composable
private fun PayloadChips(payload: ScanPayload, format: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
        InfoChip(stringResource(formatLabelRes(format)), MaterialTheme.colorScheme.onSurfaceVariant)
        when {
            payload is ScanPayload.Wifi ->
                InfoChip(stringResource(wifiSecurityRes(payload.security)), MaterialTheme.colorScheme.onSurfaceVariant)
            payload is ScanPayload.VietQr && payload.info.crcValid ->
                InfoChip(stringResource(R.string.result_valid), Palette.Green.current())
        }
    }
}

/** Hành động đầu tiên là nút chính; các hành động còn lại là nút phụ xếp hai nút một hàng. */
@Composable
private fun ActionButtons(
    actions: List<PayloadAction>,
    onAction: (PayloadAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium)) {
        actions.firstOrNull()?.let { primary ->
            PrimaryButton(
                text = stringResource(actionLabelRes(primary)),
                icon = actionIcon(primary),
                onClick = { onAction(primary) },
            )
        }
        actions.drop(1).chunked(SECONDARY_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium)) {
                row.forEach { action ->
                    SecondaryButton(
                        text = stringResource(actionLabelRes(action)),
                        icon = actionIcon(action),
                        onClick = { onAction(action) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
