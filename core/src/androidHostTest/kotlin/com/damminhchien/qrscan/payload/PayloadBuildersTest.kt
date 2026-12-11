package com.damminhchien.qrscan.payload

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PayloadBuildersTest {
    @Test
    fun `vcard day du di vong qua classify ra Contact dung`() {
        val vcard = buildVCard("An", "0901", "a@b.vn")
        val contact = assertIs<ScanPayload.Contact>(classify(vcard))
        assertEquals("An", contact.name)
        assertEquals(listOf("0901"), contact.phones)
        assertEquals(listOf("a@b.vn"), contact.emails)
    }

    @Test
    fun `vcard dung CRLF va co khung BEGIN VERSION END`() {
        val lines = buildVCard("An", "0901", "a@b.vn").split("\r\n")
        assertEquals(
            listOf("BEGIN:VCARD", "VERSION:3.0", "FN:An", "N:;An;;;", "TEL:0901", "EMAIL:a@b.vn", "END:VCARD"),
            lines.filter { it.isNotEmpty() },
        )
        assertFalse(buildVCard("An", null, null).replace("\r\n", "").contains('\n'))
    }

    @Test
    fun `vcard thoat dau cham phay phay va gach cheo trong ten`() {
        val vcard = buildVCard("""A;B, C\D""", null, null)
        assertTrue(vcard.contains("""FN:A\;B\, C\\D"""))
        val contact = assertIs<ScanPayload.Contact>(classify(vcard))
        assertEquals(emptyList(), contact.phones)
    }

    @Test
    fun `vcard thoat xuong dong thanh backslash n`() {
        val vcard = buildVCard("A\r\nB\nC", null, null)
        assertTrue(vcard.contains("""FN:A\nB\nC"""))
        assertFalse(vcard.contains("FN:A\r\nB"))
    }

    @Test
    fun `vcard bo dong TEL va EMAIL khi null hoac trong`() {
        val withNull = buildVCard("An", null, null)
        assertFalse(withNull.contains("TEL"))
        assertFalse(withNull.contains("EMAIL"))
        val withBlank = buildVCard("An", "  ", "")
        assertFalse(withBlank.contains("TEL"))
        assertFalse(withBlank.contains("EMAIL"))
        val contact = assertIs<ScanPayload.Contact>(classify(withBlank))
        assertEquals("An", contact.name)
        assertEquals(emptyList(), contact.phones)
        assertEquals(emptyList(), contact.emails)
    }

    @Test
    fun `vcard chi co so dien thoai hoac chi co email`() {
        val phoneOnly = assertIs<ScanPayload.Contact>(classify(buildVCard("An", "0901", null)))
        assertEquals(listOf("0901"), phoneOnly.phones)
        assertEquals(emptyList(), phoneOnly.emails)
        val emailOnly = assertIs<ScanPayload.Contact>(classify(buildVCard("An", null, "a@b.vn")))
        assertEquals(emptyList(), emailOnly.phones)
        assertEquals(listOf("a@b.vn"), emailOnly.emails)
    }

    @Test
    fun `ten mien tran them https`() {
        assertEquals("https://example.com", buildUrlOrText("example.com"))
        assertEquals("https://www.x.vn/path?q=1", buildUrlOrText("www.x.vn/path?q=1"))
        assertEquals("https://sub.example.co.uk", buildUrlOrText("  sub.example.co.uk \n"))
    }

    @Test
    fun `da co scheme thi giu nguyen`() {
        assertEquals("https://example.com", buildUrlOrText("https://example.com"))
        assertEquals("http://example.com/a", buildUrlOrText("http://example.com/a"))
        assertEquals("mailto:a@b.vn", buildUrlOrText("mailto:a@b.vn"))
        assertEquals("tel:+84901234567", buildUrlOrText("tel:+84901234567"))
    }

    @Test
    fun `van ban thuong giu nguyen sau khi cat khoang trang`() {
        assertEquals("xin chao", buildUrlOrText("xin chao"))
        assertEquals("xin chao", buildUrlOrText("  xin chao  "))
        assertEquals("1.5 kg", buildUrlOrText("1.5 kg"))
        assertEquals("1.5", buildUrlOrText("1.5"))
        assertEquals("hello.", buildUrlOrText("hello."))
        assertEquals("a.b c.com", buildUrlOrText("a.b c.com"))
    }

    @Test
    fun `chuoi rong hoac toan khoang trang tra ve rong`() {
        assertEquals("", buildUrlOrText(""))
        assertEquals("", buildUrlOrText("   \n "))
    }
}
