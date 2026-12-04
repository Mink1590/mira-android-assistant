package com.mink1590.mira

import android.speech.SpeechRecognizer

/**
 * Keeps platform speech error policy deterministic and independently testable.
 * Recovery recreates the recognizer but never starts listening automatically.
 */
internal object SpeechErrorPolicy {
    fun shouldRecreateRecognizer(error: Int): Boolean =
        error == SpeechRecognizer.ERROR_CLIENT ||
            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY

    fun userMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please try again."
        SpeechRecognizer.ERROR_CLIENT -> "Speech service was interrupted. Please try again."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network problem during speech recognition."
        SpeechRecognizer.ERROR_NO_MATCH,
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I didn't catch that. Tap Start talking and try again."
        else -> "Speech recognition failed (code $error)."
    }
}
