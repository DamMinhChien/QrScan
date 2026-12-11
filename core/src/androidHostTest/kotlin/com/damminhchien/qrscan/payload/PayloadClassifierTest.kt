package com.damminhchien.qrscan.payload

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PayloadClassifierTest {
    @Test
    fun `https la url an toan`() {
        assertEquals(
            ScanPayload.Url("https://example.com", "https://example.com", isSafeToOpen = true),
            classify("https://example.com"),
        )
    }

    @Test
    fun `scheme http hoa thuong va khoang trang thua van an toan`() {
        val payload = classify("  HTTPS://Example.com/a?b=1 \n")
        assertEquals("HTTPS://Example.com/a?b=1", assertIs<ScanPayload.Url>(payload).url)
        assertEquals(true, payload.isSafeToOpen)
    }

    @Test
    fun `javascript va intent la url khong an toan`() {
        assertEquals(false, assertIs<ScanPayload.Url>(classify("javascript:alert(1)")).isSafeToOpen)
        assertEquals(false, assertIs<ScanPayload.Url>(classify("JavaScript:alert(1)")).isSafeToOpen)
        assertEquals(false, assertIs<ScanPayload.Url>(classify("intent://x")).isSafeToOpen)
    }

    @Test
    fun `tel la so dien thoai`() {
        assertEquals(ScanPayload.Phone("tel:+84901234567", "+84901234567"), classify("tel:+84901234567"))
    }

    @Test
    fun `mailto co tieu de`() {
        assertEquals(
            ScanPayload.Email("mailto:a@b.vn?subject=Hi", "a@b.vn", subject = "Hi", body = null),
            classify("mailto:a@b.vn?subject=Hi"),
        )
    }

    @Test
    fun `mailto giai ma phan tram va doc noi dung`() {
        val payload = assertIs<ScanPayload.Email>(
            classify("MAILTO:a@b.vn?subject=Xin%20ch%C3%A0o&body=N%E1%BB%99i%20dung"),
        )
        assertEquals("a@b.vn", payload.address)
        assertEquals("Xin chào", payload.subject)
        assertEquals("Nội dung", payload.body)
    }

    @Test
    fun `smsto co noi dung tin nhan`() {
        assertEquals(
            ScanPayload.Sms("SMSTO:0901234567:xin chao", "0901234567", "xin chao"),
            classify("SMSTO:0901234567:xin chao"),
        )
    }

    @Test
    fun `sms dang query body`() {
        val payload = assertIs<ScanPayload.Sms>(classify("sms:+84901234567?body=a:b%20c"))
        assertEquals("+84901234567", payload.number)
        assertEquals("a:b c", payload.message)
    }

    @Test
    fun `sms khong co noi dung`() {
        assertEquals(null, assertIs<ScanPayload.Sms>(classify("smsto:0901234567")).message)
    }

    @Test
    fun `geo co vi do kinh do`() {
        assertEquals(ScanPayload.Geo("geo:21.03,105.85", 21.03, 105.85), classify("geo:21.03,105.85"))
    }

    @Test
    fun `geo ngoai khoang hoac sai dinh dang la text`() {
        assertIs<ScanPayload.Text>(classify("geo:91,105"))
        assertIs<ScanPayload.Text>(classify("geo:abc,def"))
        assertIs<ScanPayload.Text>(classify("geo:21.03"))
    }

    @Test
    fun `vcard doc ten so dien thoai va email`() {
        val crlf = listOf('\r', '\n').joinToString("")
        val raw = listOf(
            "BEGIN:VCARD",
            "VERSION:3.0",
            "FN:Nguyen Van A",
            "TEL;TYPE=CELL:0901234567",
            "TEL:0281234567",
            "item1.EMAIL;TYPE=INTERNET:a@b.vn",
            "END:VCARD",
        ).joinToString(crlf)
        assertEquals(
            ScanPayload.Contact(raw, "Nguyen Van A", listOf("0901234567", "0281234567"), listOf("a@b.vn")),
            classify(raw),
        )
    }

    @Test
    fun `vcard noi dong gap va lay ten tu truong N`() {
        val raw = """
            BEGIN:VCARD
            N:Nguyen;Van A;;;
            EMAIL:van.a
             @example.com
            END:VCARD
        """.trimIndent()
        val payload = assertIs<ScanPayload.Contact>(classify(raw))
        assertEquals("Van A Nguyen", payload.name)
        assertEquals(listOf("van.a@example.com"), payload.emails)
        assertEquals(emptyList(), payload.phones)
    }

    @Test
    fun `chuoi bat ky la text`() {
        assertEquals(ScanPayload.Text("hello world"), classify("hello world"))
        assertEquals(ScanPayload.Text("Ghi chu: mua sua"), classify("Ghi chu: mua sua"))
    }

    @Test
    fun `text giu nguyen chuoi goc`() {
        assertEquals("  hello \n", classify("  hello \n").raw)
    }

    @Test
    fun `chuoi rong la text rong`() {
        assertEquals(ScanPayload.Text(""), classify(""))
    }

    @Test
    fun `chuoi 100000 ky tu khong nem loi`() {
        assertIs<ScanPayload.Text>(classify("a".repeat(100_000)))
        assertIs<ScanPayload.Url>(classify("http://" + "a".repeat(100_000)))
        assertIs<ScanPayload.Text>(classify("a ".repeat(50_000)))
    }
}
