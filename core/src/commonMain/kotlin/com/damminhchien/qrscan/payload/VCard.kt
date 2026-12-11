package com.damminhchien.qrscan.payload

internal const val VCARD_BEGIN = "BEGIN:VCARD"

internal fun parseVCard(raw: String, text: String): ScanPayload.Contact {
    val lines = unfoldLines(text).mapNotNull(::parseVCardLine)
    fun values(property: String) = lines.filter { it.first == property }.map { unescapeVCardValue(it.second) }
    val name = values("FN").firstOrNull() ?: lines.firstOrNull { it.first == "N" }?.second?.let(::structuredName)
    return ScanPayload.Contact(raw, name, values("TEL"), values("EMAIL"))
}

internal fun unescapeVCardValue(value: String): String {
    if (!value.contains('\\')) return value
    val sb = StringBuilder(value.length)
    var i = 0
    while (i < value.length) {
        val c = value[i]
        if (c == '\\' && i + 1 < value.length) {
            val next = value[i + 1]
            when (next) {
                ';' -> sb.append(';')
                ',' -> sb.append(',')
                '\\' -> sb.append('\\')
                'n', 'N' -> sb.append('\n')
                else -> {
                    sb.append(c)
                    sb.append(next)
                }
            }
            i += 2
        } else {
            sb.append(c)
            i++
        }
    }
    return sb.toString()
}

/** Nối các dòng gấp của vCard (dòng tiếp theo bắt đầu bằng khoảng trắng hoặc tab) về một dòng. */
private fun unfoldLines(text: String): List<String> {
    val result = mutableListOf<String>()
    for (line in text.lines()) {
        if (result.isNotEmpty() && (line.startsWith(' ') || line.startsWith('\t'))) {
            result[result.lastIndex] += line.substring(1)
        } else {
            result += line
        }
    }
    return result
}

/** Tách `[nhóm.]TÊN[;tham số]:giá trị`; bỏ qua dòng không có giá trị. */
private fun parseVCardLine(line: String): Pair<String, String>? {
    val colon = line.indexOf(':')
    val value = if (colon >= 0) line.substring(colon + 1).trim() else ""
    return if (value.isEmpty()) {
        null
    } else {
        line.substring(0, colon).substringBefore(';').substringAfterLast('.').trim().uppercase() to value
    }
}

/** Trường `N` có dạng `họ;tên;đệm;tiền tố;hậu tố`; ghép thành "tên họ". */
private fun structuredName(value: String): String? {
    val parts = splitVCardComponents(value).map(::unescapeVCardValue)
    return listOf(parts.getOrNull(1), parts.getOrNull(0))
        .mapNotNull { it?.trim()?.ifEmpty { null } }
        .joinToString(" ")
        .ifEmpty { null }
}

private fun splitVCardComponents(text: String): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c == '\\' && i + 1 < text.length) {
            current.append(c).append(text[i + 1])
            i += 2
        } else if (c == ';') {
            result.add(current.toString())
            current.clear()
            i++
        } else {
            current.append(c)
            i++
        }
    }
    result.add(current.toString())
    return result
}
