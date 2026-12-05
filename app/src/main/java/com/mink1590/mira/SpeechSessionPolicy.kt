package com.mink1590.mira

/** Rejects callbacks unless they belong to the currently active recognizer session. */
internal object SpeechSessionPolicy {
    fun acceptsCallback(
        activityDestroyed: Boolean,
        callbackGeneration: Long,
        activeGeneration: Long
    ): Boolean = !activityDestroyed && callbackGeneration == activeGeneration
}
