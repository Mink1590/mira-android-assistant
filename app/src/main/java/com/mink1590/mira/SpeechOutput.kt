package com.mink1590.mira

internal enum class SpeechQueueResult {
    NOT_READY,
    QUEUED,
    FAILED
}

/**
 * Queues speech only when the text-to-speech engine is initialized.
 * Engine errors are converted to a result so voice output cannot crash command handling.
 */
internal fun queueSpeechIfReady(
    isReady: Boolean,
    enqueue: () -> Unit
): SpeechQueueResult {
    if (!isReady) return SpeechQueueResult.NOT_READY
    return try {
        enqueue()
        SpeechQueueResult.QUEUED
    } catch (_: Exception) {
        SpeechQueueResult.FAILED
    }
}
