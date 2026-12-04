package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderRecordPolicyTest {
    @Test
    fun acceptsOnlyWellFormedReminderRecords() {
        assertTrue(ReminderRecordPolicy.isValid(ReminderRecord(1, "take medicine", 100L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(0, "take medicine", 100L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(1, "x", 100L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(1, "x".repeat(121), 100L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(1, " ".repeat(500) + "ok", 100L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(1, "take medicine", -1L, 50L)))
        assertFalse(ReminderRecordPolicy.isValid(ReminderRecord(1, "take medicine", 100L, -1L)))
    }

    @Test
    fun keepsLatestRecordWhenStoredIdsAreDuplicated() {
        val older = ReminderRecord(7, "old reminder", 100L, 100L)
        val newer = ReminderRecord(7, "updated reminder", 200L, 200L)
        assertEquals(listOf(newer), ReminderRecordPolicy.retainRecent(listOf(older, newer)))
    }

    @Test
    fun retainsOnlyMostRecentFiftyValidRecords() {
        val records = (1..60).map { ReminderRecord(it, "reminder $it", it.toLong(), it.toLong()) } +
            listOf(ReminderRecord(-1, "invalid", 1L, 1L))
        val retained = ReminderRecordPolicy.retainRecent(records)
        assertEquals(50, retained.size)
        assertEquals(11, retained.first().id)
        assertEquals(60, retained.last().id)
    }
}
