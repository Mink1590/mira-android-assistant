package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingConfirmationTest {
    @Test
    fun requestIsPendingUntilExplicitlyConsumed() {
        val confirmation = PendingConfirmation<String>()
        confirmation.stage("+15551234567")

        assertEquals("+15551234567", confirmation.pendingValue)
        assertEquals("+15551234567", confirmation.consume())
        assertNull(confirmation.pendingValue)
        assertNull(confirmation.consume())
    }

    @Test
    fun cancellationDiscardsRequestWithoutConsumingIt() {
        val confirmation = PendingConfirmation<String>()
        confirmation.stage("+15551234567")

        confirmation.cancel()

        assertNull(confirmation.pendingValue)
        assertNull(confirmation.consume())
    }

    @Test
    fun latestUnconfirmedRequestReplacesPreviousRequest() {
        val confirmation = PendingConfirmation<String>()
        confirmation.stage("+15550000001")
        confirmation.stage("+15550000002")

        assertEquals("+15550000002", confirmation.consume())
    }
}
