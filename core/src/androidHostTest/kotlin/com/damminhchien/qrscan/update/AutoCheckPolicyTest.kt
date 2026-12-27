package com.damminhchien.qrscan.update

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoCheckPolicyTest {
    private val now = 1_800_000_000_000L

    @Test
    fun `chưa từng kiểm tra thì kiểm tra ngay`() = assertTrue(shouldAutoCheck(0, now))

    @Test
    fun `trong vòng một ngày thì không kiểm tra lại`() {
        assertFalse(shouldAutoCheck(now, now))
        assertFalse(shouldAutoCheck(now - AUTO_CHECK_INTERVAL_MILLIS + 1, now))
    }

    @Test
    fun `đủ một ngày hoặc đồng hồ bị chỉnh lùi thì kiểm tra`() {
        assertTrue(shouldAutoCheck(now - AUTO_CHECK_INTERVAL_MILLIS, now))
        assertTrue(shouldAutoCheck(now + 1, now))
    }

    @Test
    fun `bản đã bỏ qua thì không nhắc lại nhưng bản khác thì có`() {
        assertFalse(shouldAnnounceUpdate("v1.1.0", "v1.1.0"))
        assertTrue(shouldAnnounceUpdate("v1.2.0", "v1.1.0"))
        assertTrue(shouldAnnounceUpdate("v1.1.0", null))
    }
}
