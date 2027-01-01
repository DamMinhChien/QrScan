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
    fun `scheme khong an toan chi la url khi co hai dau gach cheo`() {
        assertEquals(false, assertIs<ScanPayload.Url>(classify("intent://x")).isSafeToOpen)
        assertEquals(false, assertIs<ScanPayload.Url>(classify("file:///x")).isSafeToOpen)
        assertIs<ScanPayload.Text>(classify("Total:100"))
        assertIs<ScanPayload.Text>(classify("a:b"))
        assertIs<ScanPayload.Text>(classify("javascript:alert(1)"))
        assertIs<ScanPayload.Text>(classify("file:///x y"))
    }

    @Test
    fun `tel giai ma phan tram va ho tro chu thuong`() {
        assertEquals(ScanPayload.Phone("tel:+84901234567", "+84901234567"), classify("tel:+84901234567"))
        assertEquals(ScanPayload.Phone("tel:%2B84901234567", "+84901234567"), classify("tel:%2B84901234567"))
    }

    @Test
    fun `mailto khong query`() {
        assertEquals(
            ScanPayload.Email("mailto:a@b.vn", "a@b.vn", subject = null, body = null),
            classify("mailto:a@b.vn"),
        )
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
    fun `smsto co noi dung tin nhan va ho tro SMS viet hoa`() {
        assertEquals(
            ScanPayload.Sms("SMSTO:0901234567:xin chao", "0901234567", "xin chao"),
            classify("SMSTO:0901234567:xin chao"),
        )
        assertEquals(
            ScanPayload.Sms("SMS:0901234567:xin chao", "0901234567", "xin chao"),
            classify("SMS:0901234567:xin chao"),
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
    fun `geo co vi do kinh do va tham so phu`() {
        assertEquals(ScanPayload.Geo("geo:21.03,105.85", 21.03, 105.85), classify("geo:21.03,105.85"))
        assertEquals(ScanPayload.Geo("geo:21.03,105.85;u=35", 21.03, 105.85), classify("geo:21.03,105.85;u=35"))
        assertEquals(ScanPayload.Geo("geo:0,0?q=21.03,105.85(x)", 0.0, 0.0), classify("geo:0,0?q=21.03,105.85(x)"))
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
    fun `vcard bo escape ky tu dac biet va round trip voi buildVCard`() {
        val built = buildVCard("A;B, C", "0901234567", "a@b.vn")
        val payload = assertIs<ScanPayload.Contact>(classify(built))
        assertEquals("A;B, C", payload.name)
        assertEquals(listOf("0901234567"), payload.phones)
        assertEquals(listOf("a@b.vn"), payload.emails)
    }

    @Test
    fun `ten mien thieu scheme la link https`() {
        for (text in listOf("google.com", "www.abc.de", "Shopee.vn/san-pham?id=1", "abc.com.vn:8080")) {
            assertEquals(ScanPayload.Url(text, "https://$text", isSafeToOpen = true), classify(text))
        }
        for (text in listOf("bao-cao.pdf", "3.14", "a@b.com", "google.com la trang web", "x.company")) {
            assertIs<ScanPayload.Text>(classify(text))
        }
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

    @Test
    fun `ma vach 1D tra ve Barcode voi dinh dang tuong ung`() {
        val formats = listOf("EAN_13", "EAN_8", "UPC_A", "UPC_E", "CODE_128", "CODE_39", "CODE_93", "CODABAR", "ITF")
        for (format in formats) {
            assertEquals(ScanPayload.Barcode("1234567890128", format), classify("  1234567890128 \n", format))
        }
    }

    @Test
    fun `ma vach 1D chuoi rong van tra ve Text`() {
        assertEquals(ScanPayload.Text("   "), classify("   ", "CODE_128"))
        assertEquals(ScanPayload.Text(""), classify("", "EAN_13"))
    }

    @Test
    fun `format null hoac QR_CODE hoac ma 2D khac giu nguyen phan loai`() {
        assertIs<ScanPayload.Url>(classify("https://example.com", null))
        assertIs<ScanPayload.Url>(classify("https://example.com", "QR_CODE"))
        assertIs<ScanPayload.Url>(classify("https://example.com", "AZTEC"))
        assertIs<ScanPayload.Text>(classify("1234567890128", "QR_CODE"))
    }
}
