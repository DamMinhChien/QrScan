package com.damminhchien.qrscan.result

import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.vietqr.VietQrInfo
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PayloadHeadlineTest {

    @Test
    fun `wifi lay ten mang lam dong chinh`() {
        assertEquals("Cafe", payloadHeadline(ScanPayload.Wifi("WIFI:", "Cafe", "pw", WifiSecurity.Wpa, hidden = false)))
    }

    @Test
    fun `vietqr co so tien thi hien so tien, khong co thi bo trong`() {
        val withAmount = VietQrInfo("970415", "VietinBank", "123", 150_000L, null, crcValid = true)
        val noAmount = VietQrInfo("970415", "VietinBank", "123", null, null, crcValid = true)
        assertEquals(formatVnd(150_000L), payloadHeadline(ScanPayload.VietQr("000201", withAmount)))
        assertNull(payloadHeadline(ScanPayload.VietQr("000201", noAmount)))
    }

    @Test
    fun `danh ba lay ten, cac loai con lai khong co dong chinh`() {
        assertEquals("An", payloadHeadline(ScanPayload.Contact("x", "An", emptyList(), emptyList())))
        assertNull(payloadHeadline(classify("https://a.vn")))
        assertNull(payloadHeadline(classify("tel:0901234567")))
    }

    @Test
    fun `wifi mo khong mat khau thi khong con chi tiet de hien`() {
        val open = ScanPayload.Wifi("WIFI:", "Cafe", null, WifiSecurity.Open, hidden = false)
        val secured = ScanPayload.Wifi("WIFI:", "Cafe", "pw", WifiSecurity.Wpa, hidden = false)
        assertEquals(false, hasDetails(open))
        assertEquals(true, hasDetails(secured))
        assertEquals(true, hasDetails(classify("https://a.vn")))
    }
}
