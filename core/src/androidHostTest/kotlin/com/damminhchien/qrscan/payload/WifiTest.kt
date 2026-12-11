package com.damminhchien.qrscan.payload

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WifiTest {
    @Test
    fun `doc mang WPA co mat khau`() {
        val raw = "WIFI:T:WPA;S:Nha Chien;P:12345678;;"
        assertEquals(
            ScanPayload.Wifi(raw, "Nha Chien", "12345678", WifiSecurity.Wpa, hidden = false),
            parseWifi(raw),
        )
    }

    @Test
    fun `nopass la mang mo khong mat khau`() {
        val payload = parseWifi("WIFI:T:nopass;S:Cafe;;")
        assertEquals(WifiSecurity.Open, payload?.security)
        assertEquals("Cafe", payload?.ssid)
        assertNull(payload?.password)
    }

    @Test
    fun `thieu truong T la mang mo`() {
        assertEquals(WifiSecurity.Open, parseWifi("WIFI:S:Cafe;;")?.security)
    }

    @Test
    fun `bo thoat cho dau cham phay hai cham va gach cheo nguoc`() {
        val payload = parseWifi("WIFI:S:a\\;b;P:c\\:d;T:WPA;H:true;;")
        assertEquals("a;b", payload?.ssid)
        assertEquals("c:d", payload?.password)
        assertEquals(true, payload?.hidden)

        val backslash = parseWifi("WIFI:S:x\\\\y;T:WPA;P:p;;")
        assertEquals("x\\y", backslash?.ssid)
    }

    @Test
    fun `loai bao mat khong phan biet hoa thuong`() {
        assertEquals(WifiSecurity.Wpa, parseWifi("WIFI:T:WPA2;S:a;;")?.security)
        assertEquals(WifiSecurity.Wpa, parseWifi("WIFI:T:wpa2-eap;S:a;;")?.security)
        assertEquals(WifiSecurity.Wpa, parseWifi("WIFI:T:SAE;S:a;;")?.security)
        assertEquals(WifiSecurity.Wep, parseWifi("WIFI:T:WEP;S:a;;")?.security)
        assertEquals(WifiSecurity.Wep, parseWifi("WIFI:T:wep;S:a;;")?.security)
        assertEquals(WifiSecurity.Open, parseWifi("WIFI:T:NOPASS;S:a;;")?.security)
    }

    @Test
    fun `mat khau rong la null`() {
        assertNull(parseWifi("WIFI:T:WPA;S:a;P:;;")?.password)
    }

    @Test
    fun `thieu ssid tra ve null`() {
        assertNull(parseWifi("WIFI:T:WPA;P:12345678;;"))
        assertNull(parseWifi("WIFI:T:WPA;S:;P:12345678;;"))
    }

    @Test
    fun `khong phai ma wifi tra ve null`() {
        assertNull(parseWifi("https://example.com"))
        assertNull(parseWifi(""))
    }

    @Test
    fun `thieu dau ket thuc van doc duoc`() {
        assertEquals("a", parseWifi("WIFI:T:WPA;S:a;P:b")?.ssid)
        assertEquals("b", parseWifi("WIFI:T:WPA;S:a;P:b;")?.password)
        assertEquals("b", parseWifi("WIFI:T:WPA;S:a;P:b;;;;")?.password)
    }

    @Test
    fun `H khac true la khong an`() {
        assertEquals(false, parseWifi("WIFI:S:a;H:false;;")?.hidden)
        assertEquals(true, parseWifi("WIFI:S:a;H:TRUE;;")?.hidden)
    }

    @Test
    fun `dung chuoi co thoat va truong an`() {
        assertEquals(
            "WIFI:T:WPA;S:Nha;P:12345678;;",
            buildWifiPayload("Nha", "12345678", WifiSecurity.Wpa, hidden = false),
        )
        assertEquals(
            "WIFI:T:nopass;S:Cafe;H:true;;",
            buildWifiPayload("Cafe", null, WifiSecurity.Open, hidden = true),
        )
        assertEquals(
            "WIFI:T:WEP;S:a\\;b;P:c\\:d;;",
            buildWifiPayload("a;b", "c:d", WifiSecurity.Wep, hidden = false),
        )
    }

    @Test
    fun `dung roi doc lai giu nguyen ssid va mat khau co ky tu dac biet`() {
        val special = "a\\b;c,d:e\"f"
        val raw = buildWifiPayload(special, special, WifiSecurity.Wpa, hidden = true)
        val payload = parseWifi(raw)
        assertEquals(special, payload?.ssid)
        assertEquals(special, payload?.password)
        assertEquals(WifiSecurity.Wpa, payload?.security)
        assertEquals(true, payload?.hidden)
        assertEquals(raw, payload?.raw)
    }
}
