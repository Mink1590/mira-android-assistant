package com.mink1590.mira

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenWindowPolicyTest {
    @Test
    fun rejectsMiraForegroundEvent() {
        assertFalse(ScreenWindowPolicy.shouldCapture("com.mink1590.mira", "other.app", "com.mink1590.mira"))
    }

    @Test
    fun rejectsMiraActiveWindowDuringTransition() {
        assertFalse(ScreenWindowPolicy.shouldCapture("other.app", "com.mink1590.mira", "com.mink1590.mira"))
    }

    @Test
    fun allowsExternalWindowWhenNeitherPackageIsMira() {
        assertTrue(ScreenWindowPolicy.shouldCapture("other.app", "other.app", "com.mink1590.mira"))
    }
}
