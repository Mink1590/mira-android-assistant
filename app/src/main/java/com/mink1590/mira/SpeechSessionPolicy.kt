package com.mink1590.mira

/** Filters late SpeechRecognizer callbacks after a session has ended or the activity is gone. */
internal object SpeechSessionPolicy {
    fun acceptsActiveCallback(
        activityDestroyed: Boolean,
        recognitionInProgress: Boolean,
        userRequestedStop: Boolean
    ): Boolean = !activityDestroyed && recognitionInProgress && !userRequestedStop

    fun acceptsTerminalCallback(
        activityDestroyed: Boolean,
        recognitionInProgress: Boolean,
        userRequestedStop: Boolean
    ): Boolean = !activityDestroyed && (recognitionInProgress || userRequestedStop)
}
