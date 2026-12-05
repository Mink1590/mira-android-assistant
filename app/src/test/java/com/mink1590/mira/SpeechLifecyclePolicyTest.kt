package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechLifecyclePolicyTest {
    @Test
    fun startsCaptureOnlyWhileActivityIsAliveAndForegrounded() {
        assertTrue(SpeechLifecyclePolicy.canStartCapture(false, true))
        assertFalse(SpeechLifecyclePolicy.canStartCapture(true, true))
        assertFalse(SpeechLifecyclePolicy.canStartCapture(false, false))
        assertFalse(SpeechLifecyclePolicy.canStartCapture(true, false))
    }

    @Test
    fun cancelsCaptureOnlyWhenActivityStopsDuringAnActiveSession() {
        assertTrue(SpeechLifecyclePolicy.shouldCancelCapture(true, true))
        assertFalse(SpeechLifecyclePolicy.shouldCancelCapture(false, true))
        assertFalse(SpeechLifecyclePolicy.shouldCancelCapture(true, false))
        assertFalse(SpeechLifecyclePolicy.shouldCancelCapture(false, false))
    }
}
