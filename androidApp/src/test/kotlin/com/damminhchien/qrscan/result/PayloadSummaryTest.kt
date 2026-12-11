package com.damminhchien.qrscan.result

import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.payload.classify
import com.damminhchien.qrscan.vietqr.VietQrInfo
import org.junit.Test
import kotlin.test.assertEquals

class PayloadSummaryTest {

    @Test
    fun `tom tat lay gia tri chinh cua tung loai`() {
        assertEquals("https://a.vn", payloadSummary(classify("https://a.vn")))
        assertEquals("0901234567", payloadSummary(classify("tel:0901234567")))
        assertEquals("Cafe", payloadSummary(ScanPayload.Wifi("WIFI:", "Cafe", "pw", WifiSecurity.Wpa, hidden = false)))
        assertEquals("21.03, 105.85", payloadSummary(classify("geo:21.03,105.85")))
    }

    @Test
    fun `vietqr hien ngan hang va so tai khoan`() {
        val info = VietQrInfo("970415", "VietinBank", "123", null, null, crcValid = true)
        assertEquals("VietinBank · 123", payloadSummary(ScanPayload.VietQr("000201", info)))
    }

    @Test
    fun `danh ba uu tien ten roi so dien thoai`() {
        assertEquals("An", payloadSummary(ScanPayload.Contact("x", "An", listOf("1"), emptyList())))
        assertEquals("1", payloadSummary(ScanPayload.Contact("x", null, listOf("1"), emptyList())))
    }

    @Test
    fun `van ban dai bi cat va xuong dong thanh khoang trang`() {
        val summary = payloadSummary(ScanPayload.Text("dong 1\n\n  dong 2 " + "x".repeat(500)))
        assertEquals("dong 1 dong 2 ", summary.take(14))
        assertEquals(120, summary.length)
    }
}
