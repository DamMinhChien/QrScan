package com.damminhchien.qrscan.result

import com.damminhchien.qrscan.payload.ScanPayload
import com.damminhchien.qrscan.payload.WifiSecurity
import com.damminhchien.qrscan.vietqr.VietQrInfo
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PayloadActionsTest {

    @Test
    fun safeUrlHasOpenAction() {
        val payload = ScanPayload.Url("https://example.com", "https://example.com", isSafeToOpen = true)
        val expected = listOf(PayloadAction.Open, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun unsafeUrlHasNoOpenAction() {
        val payload = ScanPayload.Url("http://example.com", "http://example.com", isSafeToOpen = false)
        val actions = actionsFor(payload)
        val expected = listOf(PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actions)
        assertFalse(actions.contains(PayloadAction.Open))
    }

    @Test
    fun wifiWithPasswordHasCopyPasswordAction() {
        val payload = ScanPayload.Wifi("WIFI:...", "MyNet", "secret123", WifiSecurity.Wpa, hidden = false)
        val expected = listOf(
            PayloadAction.ConnectWifi,
            PayloadAction.CopyPassword,
            PayloadAction.Copy,
            PayloadAction.Share,
        )
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun wifiWithoutPasswordHasNoCopyPasswordAction() {
        val payload = ScanPayload.Wifi("WIFI:...", "FreeNet", null, WifiSecurity.Open, hidden = false)
        val expected = listOf(PayloadAction.ConnectWifi, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun vietQrHasCopyAccountAction() {
        val info = VietQrInfo(
            bankBin = "970415",
            bankName = "VietinBank",
            account = "10987654321",
            amount = 100000L,
            memo = "Tra tien cafe",
            crcValid = true,
        )
        val payload = ScanPayload.VietQr("000201...", info)
        val expected = listOf(PayloadAction.CopyAccount, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun phonePayloadActions() {
        val payload = ScanPayload.Phone("tel:0901234567", "0901234567")
        val expected = listOf(PayloadAction.Call, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun emailPayloadActions() {
        val payload = ScanPayload.Email("mailto:user@example.com", "user@example.com", "Subject", "Body")
        val expected = listOf(PayloadAction.Email, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun smsPayloadActions() {
        val payload = ScanPayload.Sms("sms:0901234567", "0901234567", "Hello")
        val expected = listOf(PayloadAction.Sms, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun geoPayloadActions() {
        val payload = ScanPayload.Geo("geo:10.7769,106.7009", 10.7769, 106.7009)
        val expected = listOf(PayloadAction.OpenMap, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun contactPayloadActions() {
        val payload = ScanPayload.Contact(
            raw = "BEGIN:VCARD...",
            name = "Nguyen Van A",
            phones = listOf("0901234567"),
            emails = listOf("a@example.com"),
        )
        val expected = listOf(PayloadAction.AddContact, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }

    @Test
    fun textPayloadActions() {
        val payload = ScanPayload.Text("Plain text content")
        val expected = listOf(PayloadAction.SearchWeb, PayloadAction.Copy, PayloadAction.Share)
        assertEquals(expected, actionsFor(payload))
    }
}
