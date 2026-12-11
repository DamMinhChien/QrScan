package com.damminhchien.qrscan.result

import android.content.Intent
import android.provider.ContactsContract
import com.damminhchien.qrscan.payload.ScanPayload
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class PayloadIntentsTest {

    @Test
    fun `quay so dung scheme tel va giu dau cong`() {
        val intent = dialIntent("+84901234567")
        assertEquals(Intent.ACTION_DIAL, intent.action)
        assertEquals("tel", intent.data?.scheme)
        assertEquals("+84901234567", intent.data?.schemeSpecificPart)
    }

    @Test
    fun `email mang tieu de va noi dung`() {
        val intent = emailIntent(ScanPayload.Email("mailto:a@b.vn", "a@b.vn", "Chao", "Noi dung"))
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto", intent.data?.scheme)
        assertEquals("a@b.vn", intent.data?.schemeSpecificPart)
        assertEquals("Chao", intent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals("Noi dung", intent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun `email khong tieu de thi khong them extra`() {
        val intent = emailIntent(ScanPayload.Email("mailto:a@b.vn", "a@b.vn", null, null))
        assertNull(intent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertNull(intent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun `sms mang noi dung tin nhan`() {
        val intent = smsIntent(ScanPayload.Sms("SMSTO:0901234567:xin chao", "0901234567", "xin chao"))
        assertEquals("smsto", intent.data?.scheme)
        assertEquals("0901234567", intent.data?.schemeSpecificPart)
        assertEquals("xin chao", intent.getStringExtra("sms_body"))
    }

    @Test
    fun `ban do ghim dung toa do`() {
        val intent = mapIntent(ScanPayload.Geo("geo:21.03,105.85", 21.03, 105.85))
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("geo:21.03,105.85?q=21.03,105.85", intent.dataString)
    }

    @Test
    fun `danh ba lay toi da hai so va hai email`() {
        val contact = ScanPayload.Contact("BEGIN:VCARD", "An", listOf("1", "2", "3"), listOf("a@x.vn"))
        val intent = contactIntent(contact)
        assertEquals(Intent.ACTION_INSERT, intent.action)
        assertEquals("An", intent.getStringExtra(ContactsContract.Intents.Insert.NAME))
        assertEquals("1", intent.getStringExtra(ContactsContract.Intents.Insert.PHONE))
        assertEquals("2", intent.getStringExtra(ContactsContract.Intents.Insert.SECONDARY_PHONE))
        assertEquals("a@x.vn", intent.getStringExtra(ContactsContract.Intents.Insert.EMAIL))
        assertNull(intent.getStringExtra(ContactsContract.Intents.Insert.SECONDARY_EMAIL))
    }

    @Test
    fun `so tien VND dung dinh dang Viet Nam`() {
        val text = formatVnd(100_000L)
        assertTrue(text.startsWith("100.000"), text)
        assertTrue(text.endsWith("₫"), text)
    }
}
