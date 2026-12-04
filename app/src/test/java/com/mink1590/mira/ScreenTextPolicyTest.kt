package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenTextPolicyTest {
    @Test
    fun excludesInvisiblePasswordAndEditableNodes() {
        assertFalse(ScreenTextPolicy.shouldTraverseNode(false, false, false, 0))
        assertFalse(ScreenTextPolicy.shouldTraverseNode(true, true, false, 0))
        assertFalse(ScreenTextPolicy.shouldTraverseNode(true, false, true, 0))
        assertTrue(ScreenTextPolicy.shouldTraverseNode(true, false, false, 0))
    }

    @Test
    fun enforcesMaximumTraversalDepth() {
        assertTrue(ScreenTextPolicy.shouldTraverseNode(true, false, false, 20))
        assertFalse(ScreenTextPolicy.shouldTraverseNode(true, false, false, 21))
    }

    @Test
    fun trimsDeduplicatesAndPreservesLineBreaks() {
        val output = mutableListOf<String>()
        ScreenTextPolicy.appendText("  Settings  ", output)
        ScreenTextPolicy.appendText("Wi-Fi", output)
        ScreenTextPolicy.appendText("Settings", output)
        assertEquals("Settings\nWi-Fi", ScreenTextPolicy.format(output))
    }

    @Test
    fun ignoresBlankTextAndCapsLineAndCharacterCounts() {
        val output = mutableListOf<String>()
        ScreenTextPolicy.appendText("  ", output)
        repeat(70) { ScreenTextPolicy.appendText("line-$it", output) }
        assertEquals(ScreenTextPolicy.MAX_LINES, output.size)
        assertEquals(ScreenTextPolicy.MAX_CHARS,
            ScreenTextPolicy.format(listOf("x".repeat(1_000))).length)
    }
}
