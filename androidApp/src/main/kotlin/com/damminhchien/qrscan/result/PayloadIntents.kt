package com.damminhchien.qrscan.result

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import com.damminhchien.qrscan.payload.ScanPayload

private const val SMS_BODY_EXTRA = "sms_body"

internal fun viewIntent(url: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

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
