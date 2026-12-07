package com.mink1590.mira

internal enum class SpeechQueueResult {
    NOT_READY,
    QUEUED,
    FAILED
}

/**
 * Queues speech only when the text-to-speech engine is initialized.
 * Both thrown exceptions and non-success engine result codes are reported safely.
 */
internal fun queueSpeechIfReady(
    isReady: Boolean,
    successCode: Int = 0,
    enqueue: () -> Int
): SpeechQueueResult {
    if (!isReady) return SpeechQueueResult.NOT_READY
    return try {
        if (enqueue() == successCode) SpeechQueueResult.QUEUED else SpeechQueueResult.FAILED
    } catch (_: Exception) {
        SpeechQueueResult.FAILED
    }
}
