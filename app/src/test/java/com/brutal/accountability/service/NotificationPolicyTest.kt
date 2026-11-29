package com.brutal.accountability.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {
    @Test
    fun olderAndroidDoesNotRequireRuntimeGrant() {
        assertTrue(notificationAllowed(true, true, false, false))
    }

    @Test
    fun newerAndroidRequiresRuntimeGrant() {
        assertFalse(notificationAllowed(true, true, true, false))
        assertTrue(notificationAllowed(true, true, true, true))
    }

    @Test
    fun disabledAppOrChannelPreventsDelivery() {
        assertFalse(notificationAllowed(false, true, true, true))
        assertFalse(notificationAllowed(true, false, true, true))
    }
}
