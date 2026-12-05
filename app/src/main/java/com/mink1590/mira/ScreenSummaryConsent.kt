package com.mink1590.mira

import androidx.compose.runtime.mutableStateOf

/**
 * Holds a screen snapshot only while an explicit user decision is pending.
 * A confirmed snapshot is consumed exactly once; cancellation discards it.
 */
internal class ScreenSummaryConsent {
    private val pending = mutableStateOf<String?>(null)

    val pendingSnapshot: String?
        get() = pending.value

    fun stage(snapshot: String): Boolean {
        if (snapshot.isBlank()) return false
        pending.value = snapshot
        return true
    }

    fun consumeForConfirmation(): String? {
        val snapshot = pending.value ?: return null
        pending.value = null
        return snapshot
    }

    fun cancel() {
        pending.value = null
    }
}
