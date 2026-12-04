package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderPermissionHandoffTest {
    @Test
    fun restoresConfirmedReminderAfterActivityRecreation() {
        assertEquals(
            ReminderRequest(15, "take medicine"),
            ReminderPermissionHandoff.restore(15, " take medicine ")
        )
    }

    @Test
    fun rejectsMissingOrOutOfRangeDelay() {
        assertNull(ReminderPermissionHandoff.restore(null, "take medicine"))
        assertNull(ReminderPermissionHandoff.restore(0, "take medicine"))
        assertNull(ReminderPermissionHandoff.restore(10081, "take medicine"))
    }

    @Test
    fun rejectsMissingOrInvalidMessage() {
        assertNull(ReminderPermissionHandoff.restore(15, null))
        assertNull(ReminderPermissionHandoff.restore(15, " "))
        assertNull(ReminderPermissionHandoff.restore(15, "x"))
        assertNull(ReminderPermissionHandoff.restore(15, "x".repeat(121)))
    }
}
