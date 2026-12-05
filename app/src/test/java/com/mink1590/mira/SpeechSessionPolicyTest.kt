package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechSessionPolicyTest {
    @Test
    fun acceptsCallbacksOnlyForTheCurrentLiveSession() {
        assertTrue(SpeechSessionPolicy.acceptsCallback(false, 7L, 7L))
        assertFalse(SpeechSessionPolicy.acceptsCallback(false, 6L, 7L))
        assertFalse(SpeechSessionPolicy.acceptsCallback(false, 7L, 8L))
        assertFalse(SpeechSessionPolicy.acceptsCallback(true, 7L, 7L))
    }

    @Test
    fun invalidatingASessionRejectsEveryCallbackFromItsGeneration() {
        val oldGeneration = 12L
        val activeGenerationAfterStop = oldGeneration + 1
        assertFalse(
            SpeechSessionPolicy.acceptsCallback(
                activityDestroyed = false,
                callbackGeneration = oldGeneration,
                activeGeneration = activeGenerationAfterStop
            )
        )
    }

    @Test
    fun callbackFromPreviousSessionCannotUpdateNewSession() {
        val firstSession = 20L
        val secondSession = 21L
        assertFalse(SpeechSessionPolicy.acceptsCallback(false, firstSession, secondSession))
        assertTrue(SpeechSessionPolicy.acceptsCallback(false, secondSession, secondSession))
    }
}
