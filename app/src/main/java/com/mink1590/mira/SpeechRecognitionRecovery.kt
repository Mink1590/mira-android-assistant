package com.mink1590.mira

/**
 * Some recognizer failures leave the platform service unusable for another session.
 * Recreate the recognizer after client, busy, or server-disconnected errors.
 */
internal fun shouldRecreateSpeechRecognizer(
    errorCode: Int,
    clientErrorCode: Int,
    busyErrorCode: Int,
    serverDisconnectedErrorCode: Int
): Boolean = errorCode == clientErrorCode ||
    errorCode == busyErrorCode ||
    errorCode == serverDisconnectedErrorCode

/**
 * SpeechRecognizer.cancel() can throw when the platform recognition service
 * has already disconnected. Keep lifecycle callbacks safe in that case.
 */
internal fun cancelSpeechRecognizerSafely(cancel: () -> Unit): Boolean = try {
    cancel()
    true
} catch (_: Exception) {
    false
}

/**
 * Lifecycle cleanup must continue even if a platform speech component has
 * already shut down or disconnected.
 */
internal fun runSpeechCleanupSafely(cleanup: () -> Unit): Boolean = try {
    cleanup()
    true
} catch (_: Exception) {
    false
}

/**
 * Re-attempt recognizer creation when a previous platform-service recovery
 * left no recognizer instance available.
 */
internal fun <T : Any> recoverMissingSpeechRecognizer(
    current: T?,
    recreate: () -> T?
): T? = current ?: recreate()
