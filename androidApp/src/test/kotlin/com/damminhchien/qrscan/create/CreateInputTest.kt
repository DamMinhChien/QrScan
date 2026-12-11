package com.damminhchien.qrscan.create

import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.payload.classify
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

private const val BANK = "970415"
private const val ACCOUNT = "10987654321"

/** Dựng nội dung rồi đọc lại bằng bộ phân loại, giống đường đi thật khi quét. */
private fun scanned(input: CreateInput): ScanPayload = classify(requireNotNull(buildContent(input)))

class CreateInputTest {

    @Test
    fun `van ban rong hoac chi khoang trang la khong hop le`() {
        assertNull(buildContent(CreateInput.Text("   ")))
        assertEquals("xin chao", buildContent(CreateInput.Text(" xin chao ")))
        assertEquals("https://example.com", buildContent(CreateInput.Text("example.com")))
    }

    @Test
    fun `wifi can ten va mat khau tru khi mang mo`() {
        assertNull(buildContent(CreateInput.Wifi("", "x", WifiSecurity.Wpa, hidden = false)))
        assertNull(buildContent(CreateInput.Wifi("Cafe", "", WifiSecurity.Wpa, hidden = false)))
        val open = assertIs<ScanPayload.Wifi>(scanned(CreateInput.Wifi("Cafe", "bo qua", WifiSecurity.Open, false)))
        assertNull(open.password)
        val wpa = assertIs<ScanPayload.Wifi>(scanned(CreateInput.Wifi("Cafe", "mk12345", WifiSecurity.Wpa, true)))
        assertEquals("mk12345", wpa.password)
        assertEquals(true, wpa.hidden)
    }

    @Test
    fun `danh ba can ten, so va email la tuy chon`() {
        assertNull(buildContent(CreateInput.Contact(" ", "0901234567", "")))
        val contact = assertIs<ScanPayload.Contact>(scanned(CreateInput.Contact("An", "0901234567", "")))
        assertEquals("An", contact.name)
        assertEquals(listOf("0901234567"), contact.phones)
        assertEquals(emptyList(), contact.emails)
    }

    @Test
    fun `vietqr doc lai dung ngan hang so tai khoan so tien va noi dung`() {
        val qr = assertIs<ScanPayload.VietQr>(scanned(CreateInput.VietQr(BANK, ACCOUNT, "150000", "ung ho")))
        assertEquals(ACCOUNT, qr.info.account)
        assertEquals(150_000L, qr.info.amount)
        assertEquals("ung ho", qr.info.memo)
        assertEquals(true, qr.info.crcValid)
    }

    @Test
    fun `vietqr tinh khong co so tien`() {
        val qr = assertIs<ScanPayload.VietQr>(scanned(CreateInput.VietQr(BANK, ACCOUNT, "", "")))
        assertNull(qr.info.amount)
        assertNull(qr.info.memo)
    }

    @Test
    fun `vietqr tu choi du lieu sai`() {
        assertNull(buildContent(CreateInput.VietQr("", ACCOUNT, "", "")))
        assertNull(buildContent(CreateInput.VietQr("97041", ACCOUNT, "", "")))
        assertNull(buildContent(CreateInput.VietQr(BANK, "12ab", "", "")))
        assertNull(buildContent(CreateInput.VietQr(BANK, ACCOUNT, "-5", "")))
        assertNull(buildContent(CreateInput.VietQr(BANK, ACCOUNT, "0", "")))
        assertNull(buildContent(CreateInput.VietQr(BANK, ACCOUNT, "12abc", "")))
        assertNull(buildContent(CreateInput.VietQr(BANK, ACCOUNT, "", "x".repeat(MAX_MEMO_LENGTH + 1))))
    }

    @Test
    fun `noi dung chuyen khoan bo dau tieng Viet`() {
        assertEquals("Ung ho dong bao", toBankMemo("Ủng hộ đồng bào"))
        assertEquals("Dao 5 ", toBankMemo("Đào 5 \uD83D\uDE00"))
    }

    @Test
    fun `vietqr tu choi noi dung co dau`() {
        assertNull(buildContent(CreateInput.VietQr(BANK, ACCOUNT, "", "ủng hộ")))
    }
}
