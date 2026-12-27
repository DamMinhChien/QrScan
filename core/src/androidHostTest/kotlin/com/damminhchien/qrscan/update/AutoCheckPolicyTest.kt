package com.damminhchien.qrscan.update

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoCheckPolicyTest {
    private val now = 1_800_000_000_000L

    @Test
    fun `luôn cho phép tự kiểm tra mỗi lần mở app`() {
        assertTrue(shouldAutoCheck(0, now))
        assertTrue(shouldAutoCheck(now, now))
        assertTrue(shouldAutoCheck(now - 1_000L, now))
        assertTrue(shouldAutoCheck(now + 1, now))
    }

    @Test
    fun `bản đã bỏ qua thì không nhắc lại nhưng bản khác thì có`() {
        assertFalse(shouldAnnounceUpdate("v1.1.0", "v1.1.0"))
        assertTrue(shouldAnnounceUpdate("v1.2.0", "v1.1.0"))
        assertTrue(shouldAnnounceUpdate("v1.1.0", null))
    }
}
