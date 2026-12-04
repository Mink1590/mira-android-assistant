package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScreenContextStoreTest {
    @Test
    fun returnsOnlyActualCapturedScreenText() {
        val original = ScreenContextStore.visibleText.value
        try {
            ScreenContextStore.visibleText.value = "Settings\nWi-Fi"
            assertEquals("Settings\nWi-Fi", ScreenContextStore.readableSnapshot())

            listOf(
                "",
                "   ",
                "No screen text captured yet.",
                "No readable screen text found.",
                "Screen access enabled. Waiting for visible content.",
                "Screen text cleared.",
                "Screen reading interrupted."
            ).forEach { emptyState ->
                ScreenContextStore.visibleText.value = emptyState
                assertNull(ScreenContextStore.readableSnapshot())
            }
        } finally {
            ScreenContextStore.visibleText.value = original
        }
    }

    @Test
    fun trimsCapturedTextWithoutFlatteningLineBreaks() {
        val original = ScreenContextStore.visibleText.value
        try {
            ScreenContextStore.visibleText.value = "  Settings\nWi-Fi\n  "
            assertEquals("Settings\nWi-Fi", ScreenContextStore.readableSnapshot())
        } finally {
            ScreenContextStore.visibleText.value = original
        }
    }

    @Test
    fun treatsWhitespaceOnlySnapshotsAsEmpty() {
        val original = ScreenContextStore.visibleText.value
        try {
            ScreenContextStore.visibleText.value = " \n\t  "
            assertNull(ScreenContextStore.readableSnapshot())
        } finally {
            ScreenContextStore.visibleText.value = original
        }
    }
}
