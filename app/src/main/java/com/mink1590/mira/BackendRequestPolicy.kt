package com.mink1590.mira

/** Prevents late backend responses from mutating a cleared or superseded screen state. */
internal object BackendRequestPolicy {
    fun acceptsCallback(
        activityUnavailable: Boolean,
        callbackGeneration: Long,
        activeGeneration: Long
    ): Boolean = !activityUnavailable && callbackGeneration == activeGeneration
}
