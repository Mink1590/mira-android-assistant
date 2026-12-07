package com.mink1590.mira

/**
 * Runs the supplied cancellation action only when speech recognition is active.
 * Returns true when a background transition actually stopped an active session.
 */
internal fun stopSpeechRecognitionForBackground(
    isRecognitionInProgress: Boolean,
    stopRecognition: () -> Unit
): Boolean {
    if (!isRecognitionInProgress) return false
    stopRecognition()
    return true
}
