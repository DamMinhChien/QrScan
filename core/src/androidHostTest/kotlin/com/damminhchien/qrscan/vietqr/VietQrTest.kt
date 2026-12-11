package com.damminhchien.qrscan.vietqr

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VietQrTest {
    @Test
    fun `crc16 chuan CCITT-FALSE cua 123456789 la 29B1`() {
        assertEquals("29B1", crc16Ccitt("123456789"))
    }

    @Test
    fun `parse chuoi hop le doc du thong tin`() {
        val raw = buildVietQr("970436", "0011001234567", 50_000L, "Chuyen khoan")
        val info = assertNotNull(parseVietQr(raw))
        assertEquals("970436", info.bankBin)
        assertEquals("Vietcombank", info.bankName)
        assertEquals("0011001234567", info.account)
        assertEquals(50_000L, info.amount)
        assertEquals("Chuyen khoan", info.memo)
        assertTrue(info.crcValid)
    }

    @Test
    fun `round trip build roi parse`() {
        val info = assertNotNull(parseVietQr(buildVietQr("970422", "123456789", null, null)))
        assertEquals(VietQrInfo("970422", "MB", "123456789", null, null, crcValid = true), info)
    }

    @Test
    fun `chuoi thuc te viet san duoc doc dung`() {
        // CRC 8417 do Python song song với thuật toán trong code tính, sau khi kiểm 29B1; không tính tay.
        val raw = "00020101021238570010A00000072701270006970436011300110012345670208QRIBFTTA" +
            "53037045405500005802VN62160812Chuyen khoan63048417"
        val info = assertNotNull(parseVietQr(raw))
        assertTrue(info.crcValid)
        assertEquals("0011001234567", info.account)
        assertEquals(50_000L, info.amount)
        assertEquals("Chuyen khoan", info.memo)
        assertEquals(raw, buildVietQr("970436", "0011001234567", 50_000L, "Chuyen khoan"))
    }

    @Test
    fun `sua mot ky tu thi crc sai nhung van tra thong tin`() {
        val raw = buildVietQr("970436", "0011001234567", 50_000L, null)
        val tampered = raw.replace("0011001234567", "0011001234568")
        val info = assertNotNull(parseVietQr(tampered))
        assertFalse(info.crcValid)
        assertEquals("0011001234568", info.account)
    }

    @Test
    fun `so tien co phan thap phan duoc cat ve dong`() {
        val body = buildVietQr("970436", "1", 1L, null).replace("54011", "540850000.00")
        assertEquals(50_000L, assertNotNull(parseVietQr(body)).amount)
    }

    @Test
    fun `bin la co ten ngan hang null`() {
        assertNull(assertNotNull(parseVietQr(buildVietQr("999999", "1", null, null))).bankName)
    }

    @Test
    fun `chuoi cut hoac tlv vuot do dai tra null khong nem loi`() {
        assertNull(parseVietQr("000201"))
        assertNull(parseVietQr("00020101"))
        assertNull(parseVietQr("0002010102"))
        assertNull(parseVietQr("000201" + "38" + "99" + "0010A000000727"))
        assertNull(parseVietQr("000201" + "38" + "xx" + "ab"))
    }

    @Test
    fun `khong phai emv qr tra null`() {
        assertNull(parseVietQr(""))
        assertNull(parseVietQr("https://example.com"))
        assertNull(parseVietQr("000201" + "0102" + "12" + "5802VN"))
    }

    @Test
    fun `tag 38 sai guid tra null`() {
        val napas = "0010A000000999" + "01" + "10" + "0006970436"
        val raw = "000201" + "38" + napas.length.toString().padStart(2, '0') + napas
        assertNull(parseVietQr(raw))
    }

    @Test
    fun `danh sach ngan hang sap theo ten va moi bin la 6 chu so`() {
        val banks = vietQrBankList()
        assertTrue(banks.isNotEmpty())
        assertEquals(banks.map { it.name }.sorted(), banks.map { it.name })
        assertTrue(banks.all { it.bin.length == 6 && it.bin.all(Char::isDigit) })
        assertEquals(banks.size, banks.map { it.bin }.toSet().size)
    }
}
