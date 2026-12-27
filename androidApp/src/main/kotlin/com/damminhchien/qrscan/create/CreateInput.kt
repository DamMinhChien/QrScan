package com.damminhchien.qrscan.create

import androidx.annotation.StringRes
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.payload.buildUrlOrText
import com.damminhchien.qrscan.payload.buildVCard
import com.damminhchien.qrscan.payload.buildWifiPayload
import com.damminhchien.qrscan.vietqr.buildVietQr
import java.text.Normalizer

const val MAX_MEMO_LENGTH = 25
private const val MAX_AMOUNT_DIGITS = 13
private const val MAX_BARCODE_LENGTH = 80
private val BANK_BIN = Regex("""\d{6}""")
private val BANK_ACCOUNT = Regex("""\d{4,19}""")
private val EAN13_REGEX = Regex("""\d{12,13}""")
private val EAN8_REGEX = Regex("""\d{7,8}""")
private val UPCA_REGEX = Regex("""\d{11,12}""")
private val CODE39_REGEX = Regex("""[0-9A-Z\-. $/+%]+""")
private val DIACRITICS = Regex("""\p{Mn}+""")
private val PRINTABLE_ASCII = 32..126

/** Các định dạng mã vạch 1D hỗ trợ tạo mới. */
enum class BarcodeFormatOption(
    val formatName: String,
    @StringRes val labelRes: Int,
    @StringRes val hintRes: Int,
    val isNumericOnly: Boolean,
) {
    Code128("CODE_128", R.string.format_code_128, R.string.barcode_hint_code_128, isNumericOnly = false),
    Ean13("EAN_13", R.string.format_ean_13, R.string.barcode_hint_ean_13, isNumericOnly = true),
    Ean8("EAN_8", R.string.format_ean_8, R.string.barcode_hint_ean_8, isNumericOnly = true),
    UpcA("UPC_A", R.string.format_upc_a, R.string.barcode_hint_upc_a, isNumericOnly = true),
    Code39("CODE_39", R.string.format_code_39, R.string.barcode_hint_code_39, isNumericOnly = false),
}

/** Dữ liệu người dùng nhập ở từng biểu mẫu tạo mã, chưa kiểm tra. */
sealed interface CreateInput {
    data class Text(val value: String) : CreateInput

    data class Wifi(
        val ssid: String,
        val password: String,
        val security: WifiSecurity,
        val hidden: Boolean,
    ) : CreateInput

    data class Contact(val name: String, val phone: String, val email: String) : CreateInput

    data class VietQr(val bankBin: String, val account: String, val amount: String, val memo: String) : CreateInput

    data class Barcode(val value: String, val format: BarcodeFormatOption) : CreateInput
}

/** Nội dung mã dựng từ [input], hoặc `null` nếu dữ liệu chưa hợp lệ (UI dùng để bật/tắt nút Tạo mã). */
fun buildContent(input: CreateInput): String? = when (input) {
    is CreateInput.Text -> input.value.trim().takeIf { it.isNotEmpty() }?.let(::buildUrlOrText)
    is CreateInput.Wifi -> buildWifi(input)
    is CreateInput.Contact -> buildContact(input)
    is CreateInput.VietQr -> buildBankTransfer(input)
    is CreateInput.Barcode -> buildBarcode(input)
}

private fun buildWifi(input: CreateInput.Wifi): String? {
    val ssid = input.ssid.trim()
    val needsPassword = input.security != WifiSecurity.Open
    return when {
        ssid.isEmpty() -> null
        needsPassword && input.password.isEmpty() -> null
        else -> buildWifiPayload(ssid, input.password.takeIf { needsPassword }, input.security, input.hidden)
    }
}

private fun buildContact(input: CreateInput.Contact): String? {
    val name = input.name.trim()
    return if (name.isEmpty()) {
        null
    } else {
        buildVCard(name, input.phone.trim().ifEmpty { null }, input.email.trim().ifEmpty { null })
    }
}

private fun buildBankTransfer(input: CreateInput.VietQr): String? {
    val amountText = input.amount.trim()
    val amount = amountText.toLongOrNull()
    val amountValid = amountText.isEmpty() || (amount != null && amount > 0 && amountText.length <= MAX_AMOUNT_DIGITS)
    val valid = BANK_BIN.matches(input.bankBin) && BANK_ACCOUNT.matches(input.account.trim()) &&
        amountValid && input.memo.length <= MAX_MEMO_LENGTH && input.memo.all { it.code in PRINTABLE_ASCII }
    return if (valid) buildVietQr(input.bankBin, input.account.trim(), amount, input.memo.trim().ifEmpty { null }) else null
}

private fun buildBarcode(input: CreateInput.Barcode): String? {
    val value = input.value.trim()
    val valid = when (input.format) {
        BarcodeFormatOption.Code128 -> value.isNotEmpty() && value.length <= MAX_BARCODE_LENGTH && value.all { it.code in PRINTABLE_ASCII }
        BarcodeFormatOption.Ean13 -> EAN13_REGEX.matches(value)
        BarcodeFormatOption.Ean8 -> EAN8_REGEX.matches(value)
        BarcodeFormatOption.UpcA -> UPCA_REGEX.matches(value)
        BarcodeFormatOption.Code39 -> value.length <= MAX_BARCODE_LENGTH && CODE39_REGEX.matches(value)
    }
    return if (valid) value else null
}

/**
 * Nội dung chuyển khoản VietQR chỉ nên gồm ASCII (độ dài TLV tính theo ký tự và nhiều ứng dụng ngân hàng không nhận
 * dấu): bỏ dấu tiếng Việt, đổi đ/Đ thành d/D, bỏ ký tự còn lại ngoài ASCII in được.
 */
fun toBankMemo(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
    .replace(DIACRITICS, "")
    .replace('đ', 'd')
    .replace('Đ', 'D')
    .filter { it.code in PRINTABLE_ASCII }
