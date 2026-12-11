package com.damminhchien.qrscan.payload

private const val CRLF = "\r\n"

/** Tên miền trần: nhãn chữ số/gạch ngang cách nhau bằng dấu chấm, TLD từ 2 chữ cái, tuỳ chọn cổng và đường dẫn. */
private const val DOMAIN_LABEL = """[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"""
private val BARE_DOMAIN = Regex("""$DOMAIN_LABEL(?:\.$DOMAIN_LABEL)*\.[A-Za-z]{2,}(?::\d+)?(?:[/?#]\S*)?""")

/** Dựng vCard 3.0 (xuống dòng CRLF); bỏ dòng TEL/EMAIL khi giá trị null hoặc trống. */
fun buildVCard(name: String, phone: String?, email: String?): String {
    val lines = buildList {
        add("BEGIN:VCARD")
        add("VERSION:3.0")
        add("FN:${escapeVCardValue(name.trim())}")
        add("N:;${escapeVCardValue(name.trim())};;;")
        phone?.trim()?.takeIf { it.isNotEmpty() }?.let { add("TEL:${escapeVCardValue(it)}") }
        email?.trim()?.takeIf { it.isNotEmpty() }?.let { add("EMAIL:${escapeVCardValue(it)}") }
        add("END:VCARD")
    }
    return lines.joinToString(CRLF) + CRLF
}

/** Thoát dấu gạch chéo ngược, chấm phẩy, dấu phẩy và xuống dòng theo RFC 6350 để giá trị không phá cấu trúc dòng. */
private fun escapeVCardValue(value: String): String = value
    .replace("\\", "\\\\")
    .replace(";", "\\;")
    .replace(",", "\\,")
    .replace("\r\n", "\\n")
    .replace("\n", "\\n")
    .replace("\r", "\\n")

/** Cắt khoảng trắng; nếu trông như tên miền trần thì thêm `https://`, còn lại giữ nguyên. */
fun buildUrlOrText(input: String): String {
    val text = input.trim()
    return if (BARE_DOMAIN.matches(text)) "https://$text" else text
}
