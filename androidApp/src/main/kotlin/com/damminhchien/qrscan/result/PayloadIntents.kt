package com.damminhchien.qrscan.result

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import com.damminhchien.qrscan.payload.ScanPayload

private const val SMS_BODY_EXTRA = "sms_body"
private const val GOOGLE_SEARCH = "https://www.google.com/search?q="
private const val SEARCH_QUERY_LIMIT = 500

internal fun viewIntent(url: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(url).normalizeScheme())

/** Tìm [text] trên Google bằng trình duyệt của máy (app không tự gọi mạng). */
internal fun searchIntent(text: String): Intent =
    viewIntent(GOOGLE_SEARCH + Uri.encode(text.trim().take(SEARCH_QUERY_LIMIT)))

internal fun dialIntent(number: String): Intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))

internal fun emailIntent(email: ScanPayload.Email): Intent =
    Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email.address, null)).apply {
        email.subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
        email.body?.let { putExtra(Intent.EXTRA_TEXT, it) }
    }

internal fun smsIntent(sms: ScanPayload.Sms): Intent =
    Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", sms.number, null)).apply {
        sms.message?.let { putExtra(SMS_BODY_EXTRA, it) }
    }

/** Mở bản đồ có ghim đúng toạ độ (`q=` để các app bản đồ đặt điểm đánh dấu). */
internal fun mapIntent(geo: ScanPayload.Geo): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("geo:${geo.lat},${geo.lon}?q=${geo.lat},${geo.lon}"))

internal fun contactIntent(contact: ScanPayload.Contact): Intent =
    Intent(Intent.ACTION_INSERT).apply {
        type = ContactsContract.Contacts.CONTENT_TYPE
        contact.name?.let { putExtra(ContactsContract.Intents.Insert.NAME, it) }
        contact.phones.getOrNull(0)?.let { putExtra(ContactsContract.Intents.Insert.PHONE, it) }
        contact.phones.getOrNull(1)?.let { putExtra(ContactsContract.Intents.Insert.SECONDARY_PHONE, it) }
        contact.emails.getOrNull(0)?.let { putExtra(ContactsContract.Intents.Insert.EMAIL, it) }
        contact.emails.getOrNull(1)?.let { putExtra(ContactsContract.Intents.Insert.SECONDARY_EMAIL, it) }
    }

internal fun shareIntent(text: String): Intent = Intent.createChooser(
    Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    },
    null,
)
