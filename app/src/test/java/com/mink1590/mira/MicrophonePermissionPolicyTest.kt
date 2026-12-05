package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MicrophonePermissionPolicyTest {
    @Test
    fun stopsOnlyWhenPermissionWasRevokedDuringAnActiveSession() {
        assertTrue(MicrophonePermissionPolicy.shouldStopActiveSession(false, true))
        assertFalse(MicrophonePermissionPolicy.shouldStopActiveSession(true, true))
        assertFalse(MicrophonePermissionPolicy.shouldStopActiveSession(false, false))
        assertFalse(MicrophonePermissionPolicy.shouldStopActiveSession(true, false))
    }
}
