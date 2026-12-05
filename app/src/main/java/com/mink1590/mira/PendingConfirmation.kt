package com.mink1590.mira

import androidx.compose.runtime.mutableStateOf

/**
 * Stores a side-effect request until the user confirms it.
 * A request can be consumed once or discarded without executing anything.
 */
internal class PendingConfirmation<T> {
    private val pending = mutableStateOf<T?>(null)

    val pendingValue: T?
        get() = pending.value

    fun stage(value: T) {
        pending.value = value
    }

    fun consume(): T? {
        val value = pending.value ?: return null
        pending.value = null
        return value
    }

    fun cancel() {
        pending.value = null
    }
}
