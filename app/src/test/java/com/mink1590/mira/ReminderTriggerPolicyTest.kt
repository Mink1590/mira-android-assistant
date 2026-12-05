package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTriggerPolicyTest {
    @Test
    fun preservesFutureReminderDeadline() {
        assertEquals(20_000L, ReminderTriggerPolicy.effectiveTriggerAtMillis(20_000L, 10_000L))
    }

    @Test
    fun schedulesOverdueReminderAsCatchUpAfterRestore() {
        assertEquals(11_000L, ReminderTriggerPolicy.effectiveTriggerAtMillis(5_000L, 10_000L))
    }

    @Test
    fun schedulesDueNowReminderWithSmallSafetyDelay() {
        assertEquals(11_000L, ReminderTriggerPolicy.effectiveTriggerAtMillis(10_000L, 10_000L))
    }
}
