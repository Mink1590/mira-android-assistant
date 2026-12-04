package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderNotificationPolicyTest {
    @Test
    fun preAndroid13DoesNotRequireRuntimeNotificationPermission() {
        assertTrue(ReminderNotificationPolicy.shouldPostNotification(32, false))
    }

    @Test
    fun android13AndLaterRequireGrantedNotificationPermission() {
        assertTrue(ReminderNotificationPolicy.shouldPostNotification(33, true))
        assertTrue(ReminderNotificationPolicy.shouldPostNotification(35, true))
        assertFalse(ReminderNotificationPolicy.shouldPostNotification(33, false))
        assertFalse(ReminderNotificationPolicy.shouldPostNotification(35, false))
    }
}
