package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendRequestPolicyTest {
    @Test
    fun acceptsOnlyTheLatestRequestWhileActivityIsAvailable() {
        assertTrue(BackendRequestPolicy.acceptsCallback(false, 8L, 8L))
        assertFalse(BackendRequestPolicy.acceptsCallback(false, 7L, 8L))
        assertFalse(BackendRequestPolicy.acceptsCallback(false, 9L, 8L))
        assertFalse(BackendRequestPolicy.acceptsCallback(true, 8L, 8L))
    }

    @Test
    fun clearingConversationInvalidatesAnOutstandingResponse() {
        val requestGeneration = 12L
        val generationAfterClear = requestGeneration + 1
        assertFalse(
            BackendRequestPolicy.acceptsCallback(
                activityUnavailable = false,
                callbackGeneration = requestGeneration,
                activeGeneration = generationAfterClear
            )
        )
    }

    @Test
    fun newerRequestSupersedesOlderRequest() {
        assertFalse(BackendRequestPolicy.acceptsCallback(false, 20L, 21L))
        assertTrue(BackendRequestPolicy.acceptsCallback(false, 21L, 21L))
    }
}
