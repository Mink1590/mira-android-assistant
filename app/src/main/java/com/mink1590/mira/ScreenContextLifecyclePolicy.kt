package com.mink1590.mira

/** Decides when a previously captured screen snapshot must be invalidated. */
internal object ScreenContextLifecyclePolicy {
    fun shouldClear(
        eventAvailable: Boolean,
        rootAvailable: Boolean,
        ownWindow: Boolean,
        interrupted: Boolean,
        serviceActive: Boolean = true
    ): Boolean = !serviceActive || !eventAvailable || !rootAvailable || ownWindow || interrupted
}
