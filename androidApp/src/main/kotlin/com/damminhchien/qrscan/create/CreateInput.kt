package com.damminhchien.qrscan.create

import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.payload.buildUrlOrText
import com.damminhchien.qrscan.payload.buildVCard
import com.damminhchien.qrscan.payload.buildWifiPayload
import com.damminhchien.qrscan.vietqr.buildVietQr
import java.text.Normalizer

const val MAX_MEMO_LENGTH = 25
private const val MAX_AMOUNT_DIGITS = 13
private val BANK_BIN = Regex("""\d{6}""")
private val BANK_ACCOUNT = Regex("""\d{4,19}""")
private val DIACRITICS = Regex("""\p{Mn}+""")
private val PRINTABLE_ASCII = 32..126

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
}

/** Nội dung mã QR dựng từ [input], hoặc `null` nếu dữ liệu chưa hợp lệ (UI dùng để bật/tắt nút Tạo mã). */
fun buildContent(input: CreateInput): String? = when (input) {
    is CreateInput.Text -> input.value.trim().takeIf { it.isNotEmpty() }?.let(::buildUrlOrText)
    is CreateInput.Wifi -> buildWifi(input)
    is CreateInput.Contact -> buildContact(input)
    is CreateInput.VietQr -> buildBankTransfer(input)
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

/**
 * Nội dung chuyển khoản VietQR chỉ nên gồm ASCII (độ dài TLV tính theo ký tự và nhiều ứng dụng ngân hàng không nhận
 * dấu): bỏ dấu tiếng Việt, đổi đ/Đ thành d/D, bỏ ký tự còn lại ngoài ASCII in được.
 */
fun toBankMemo(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
    .replace(DIACRITICS, "")
    .replace('đ', 'd')
    .replace('Đ', 'D')
    .filter { it.code in PRINTABLE_ASCII }
