package com.damminhchien.qrscan.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.result.wifiSecurityRes
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.PrimaryButton
import com.damminhchien.qrscan.ui.SecondaryButton
import com.damminhchien.qrscan.ui.SegmentedControl
import com.damminhchien.qrscan.vietqr.VietQrBank
import com.damminhchien.qrscan.vietqr.vietQrBankList

private val FieldSpacing = 12.dp
private val ChipSpacing = 8.dp
private val TypeTileHeight = 76.dp
private val TypeTileMinWidth = 76.dp
private val TypeTileBorder = 2.dp
private val TypeTilePadding = 8.dp
private val TypeTileGap = 6.dp

/** Các biểu mẫu nhập liệu; mỗi biểu mẫu gọi [onGenerate] với nội dung đã dựng khi người dùng bấm Tạo mã. */
@Composable
internal fun TextForm(onGenerate: (String) -> Unit, modifier: Modifier = Modifier) {
    var text by rememberSaveable { mutableStateOf("") }
    FormColumn(modifier) {
        Field(text, { text = it }, R.string.create_field_text, singleLine = false)
        GenerateButton(buildContent(CreateInput.Text(text)), onGenerate)
    }
}

@Composable
internal fun WifiForm(onGenerate: (String) -> Unit, modifier: Modifier = Modifier) {
    var ssid by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var security by rememberSaveable { mutableStateOf(WifiSecurity.Wpa) }
    var hidden by rememberSaveable { mutableStateOf(false) }
    FormColumn(modifier) {
        Field(ssid, { ssid = it }, R.string.wifi_ssid)
        SegmentedControl(
            options = WifiSecurity.entries.map { stringResource(wifiSecurityRes(it)) },
            selectedIndex = WifiSecurity.entries.indexOf(security),
            onSelect = { security = WifiSecurity.entries[it] },
        )
        if (security != WifiSecurity.Open) Field(password, { password = it }, R.string.wifi_password)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = hidden, onCheckedChange = { hidden = it })
            Text(stringResource(R.string.create_wifi_hidden))
        }
        GenerateButton(buildContent(CreateInput.Wifi(ssid, password, security, hidden)), onGenerate)
    }
}

@Composable
internal fun ContactForm(onGenerate: (String) -> Unit, modifier: Modifier = Modifier) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    FormColumn(modifier) {
        Field(name, { name = it }, R.string.create_field_name)
        Field(phone, { phone = it }, R.string.create_field_phone, KeyboardType.Phone)
        Field(email, { email = it }, R.string.create_field_email, KeyboardType.Email)
        GenerateButton(buildContent(CreateInput.Contact(name, phone, email)), onGenerate)
    }
}

@Composable
internal fun VietQrForm(onGenerate: (String) -> Unit, modifier: Modifier = Modifier) {
    var bank by rememberSaveable { mutableStateOf("") }
    var account by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var memo by rememberSaveable { mutableStateOf("") }
    FormColumn(modifier) {
        BankPicker(selectedBin = bank, onSelect = { bank = it })
        Field(account, { account = it.filter(Char::isDigit) }, R.string.bank_account, KeyboardType.Number)
        Field(amount, { amount = it.filter(Char::isDigit) }, R.string.create_field_amount, KeyboardType.Number)
        Field(memo, { memo = toBankMemo(it).take(MAX_MEMO_LENGTH) }, R.string.memo)
        GenerateButton(buildContent(CreateInput.VietQr(bank, account, amount, memo)), onGenerate)
    }
}

@Composable
internal fun BarcodeForm(onGenerate: (content: String, format: String) -> Unit, modifier: Modifier = Modifier) {
    var format by rememberSaveable { mutableStateOf(BarcodeFormatOption.Code128) }
    var value by rememberSaveable { mutableStateOf("") }
    FormColumn(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
        ) {
            BarcodeFormatOption.entries.forEach { option ->
                FilterChip(
                    selected = format == option,
                    onClick = { format = option },
                    label = { Text(stringResource(option.labelRes)) },
                )
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = { next -> value = if (format.isNumericOnly) next.filter(Char::isDigit) else next },
            label = { Text(stringResource(R.string.create_field_barcode_value)) },
            supportingText = { Text(stringResource(format.hintRes)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = if (format.isNumericOnly) KeyboardType.Number else KeyboardType.Ascii),
            shape = RoundedCornerShape(Dimens.FieldRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        GenerateButton(buildContent(CreateInput.Barcode(value, format)), { onGenerate(it, format.formatName) })
    }
}

@Composable
private fun BankPicker(selectedBin: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    val banks = vietQrBankList()
    val selected: VietQrBank? = banks.firstOrNull { it.bin == selectedBin }
    Column(modifier) {
        SecondaryButton(
            text = selected?.name ?: stringResource(R.string.create_pick_bank),
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            banks.forEach { bank ->
                DropdownMenuItem(
                    text = { Text(bank.name) },
                    onClick = {
                        onSelect(bank.bin)
                        open = false
                    },
                )
            }
        }
    }
}

/** Hàng chọn loại mã: Văn bản/Link, Wi-Fi, Danh bạ, VietQR, Mã vạch. */
@Composable
internal fun TypeChips(selected: ContentType, onSelect: (ContentType) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
    ) {
        ContentType.entries.forEach { type ->
            TypeTileButton(type, selected = selected == type, onClick = { onSelect(type) })
        }
    }
}

@Composable
private fun TypeTileButton(type: ContentType, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Dimens.TileRadius)
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .widthIn(min = TypeTileMinWidth)
            .heightIn(min = TypeTileHeight)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(TypeTileBorder, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = TypeTilePadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TypeTileGap, Alignment.CenterVertically),
    ) {
        Icon(type.icon, contentDescription = null, tint = color)
        Text(
            text = stringResource(type.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun FormColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FieldSpacing)) {
        content()
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(Dimens.FieldRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun GenerateButton(content: String?, onGenerate: (String) -> Unit) {
    PrimaryButton(
        text = stringResource(R.string.create_generate),
        onClick = { content?.let(onGenerate) },
        enabled = content != null,
    )
}
