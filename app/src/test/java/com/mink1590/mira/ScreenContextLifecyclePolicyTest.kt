package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenContextLifecyclePolicyTest {
    @Test
    fun clearsWhenEventOrActiveWindowIsUnavailable() {
        assertTrue(ScreenContextLifecyclePolicy.shouldClear(false, false, false, false))
        assertTrue(ScreenContextLifecyclePolicy.shouldClear(true, false, false, false))
    }

    @Test
    fun clearsForOwnWindowAndInterruptedService() {
        assertTrue(ScreenContextLifecyclePolicy.shouldClear(true, true, true, false))
        assertTrue(ScreenContextLifecyclePolicy.shouldClear(true, true, false, true))
    }

    @Test
    fun clearsWhenServiceIsDisconnected() {
        assertTrue(ScreenContextLifecyclePolicy.shouldClear(true, true, false, false, serviceActive = false))
    }

    @Test
    fun retainsSnapshotOnlyForActiveExternalWindow() {
        assertFalse(ScreenContextLifecyclePolicy.shouldClear(true, true, false, false))
    }
}
