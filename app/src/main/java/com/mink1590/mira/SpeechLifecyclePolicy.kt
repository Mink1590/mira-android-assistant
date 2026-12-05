package com.mink1590.mira

/** Voice capture is foreground-only; leaving the app ends the active microphone session. */
internal object SpeechLifecyclePolicy {
    fun canStartCapture(activityDestroyed: Boolean, activityInForeground: Boolean): Boolean =
        !activityDestroyed && activityInForeground

    fun shouldCancelCapture(activityStopped: Boolean, recognitionInProgress: Boolean): Boolean =
        activityStopped && recognitionInProgress
}
