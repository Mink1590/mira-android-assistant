package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenSummaryConsentTest {
    @Test
    fun stagedSnapshotIsVisibleButNotConsumedUntilConfirmation() {
        val consent = ScreenSummaryConsent()
        val captured = "Account balance: private value"

        assertTrue(consent.stage(captured))
        assertEquals(captured, consent.pendingSnapshot)
    }

    @Test
    fun confirmationConsumesSnapshotExactlyOnce() {
        val consent = ScreenSummaryConsent()
        consent.stage("Visible screen text")

        assertEquals("Visible screen text", consent.consumeForConfirmation())
        assertNull(consent.pendingSnapshot)
        assertNull(consent.consumeForConfirmation())
    }

    @Test
    fun cancellationDiscardsSnapshotAndPreventsLaterConfirmation() {
        val consent = ScreenSummaryConsent()
        consent.stage("Sensitive screen text")

        consent.cancel()

        assertNull(consent.pendingSnapshot)
        assertNull(consent.consumeForConfirmation())
    }

    @Test
    fun refusesBlankSnapshots() {
        val consent = ScreenSummaryConsent()

        assertFalse(consent.stage("  \n\t"))
        assertNull(consent.pendingSnapshot)
        assertNull(consent.consumeForConfirmation())
    }

    @Test
    fun aNewSnapshotReplacesAnOlderUnconfirmedSnapshot() {
        val consent = ScreenSummaryConsent()
        consent.stage("Old snapshot")
        consent.stage("New snapshot")

        assertEquals("New snapshot", consent.consumeForConfirmation())
        assertNull(consent.pendingSnapshot)
    }
}
