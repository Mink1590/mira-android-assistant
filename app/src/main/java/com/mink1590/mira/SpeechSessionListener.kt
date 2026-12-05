package com.mink1590.mira

import android.os.Bundle
import android.speech.RecognitionListener

/** Binds callbacks to the recognizer generation that created this listener. */
internal class SpeechSessionListener(
    private val callbackGeneration: Long,
    private val currentGeneration: () -> Long,
    private val activityDestroyed: () -> Boolean,
    private val callbacks: SpeechSessionCallbacks
) : RecognitionListener {
    private fun dispatchIfCurrent(action: () -> Unit) {
        if (SpeechSessionPolicy.acceptsCallback(
                activityDestroyed(),
                callbackGeneration,
                currentGeneration()
            )
        ) {
            action()
        }
    }

    override fun onReadyForSpeech(params: Bundle?) =
        dispatchIfCurrent { callbacks.onReadyForSpeech(params) }

    override fun onBeginningOfSpeech() =
        dispatchIfCurrent { callbacks.onBeginningOfSpeech() }

    override fun onRmsChanged(rmsdB: Float) = Unit

    override fun onBufferReceived(buffer: ByteArray?) = Unit

    override fun onEndOfSpeech() =
        dispatchIfCurrent { callbacks.onEndOfSpeech() }

    override fun onError(error: Int) =
        dispatchIfCurrent { callbacks.onError(error) }

    override fun onResults(results: Bundle?) =
        dispatchIfCurrent { callbacks.onResults(results) }

    override fun onPartialResults(partialResults: Bundle?) =
        dispatchIfCurrent { callbacks.onPartialResults(partialResults) }

    override fun onEvent(eventType: Int, params: Bundle?) = Unit
}

internal interface SpeechSessionCallbacks {
    fun onReadyForSpeech(params: Bundle?)
    fun onBeginningOfSpeech()
    fun onEndOfSpeech()
    fun onError(error: Int)
    fun onResults(results: Bundle?)
    fun onPartialResults(partialResults: Bundle?)
}
