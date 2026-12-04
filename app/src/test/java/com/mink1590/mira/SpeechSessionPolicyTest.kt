package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechSessionPolicyTest {
    @Test
    fun acceptsActiveCallbacksOnlyDuringAnActiveUserSession() {
        assertTrue(SpeechSessionPolicy.acceptsActiveCallback(false, true, false))
        assertFalse(SpeechSessionPolicy.acceptsActiveCallback(true, true, false))
        assertFalse(SpeechSessionPolicy.acceptsActiveCallback(false, false, false))
        assertFalse(SpeechSessionPolicy.acceptsActiveCallback(false, true, true))
    }

    @Test
    fun acceptsTerminalCallbackOnlyForActiveOrExplicitlyStoppedSession() {
        assertTrue(SpeechSessionPolicy.acceptsTerminalCallback(false, true, false))
        assertTrue(SpeechSessionPolicy.acceptsTerminalCallback(false, false, true))
        assertFalse(SpeechSessionPolicy.acceptsTerminalCallback(false, false, false))
        assertFalse(SpeechSessionPolicy.acceptsTerminalCallback(true, true, false))
    }
}
