package com.mink1590.mira

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechErrorPolicyTest {
    @Test
    fun recreatesRecognizerForClientAndBusyErrorsOnly() {
        assertTrue(SpeechErrorPolicy.shouldRecreateRecognizer(SpeechRecognizer.ERROR_CLIENT))
        assertTrue(SpeechErrorPolicy.shouldRecreateRecognizer(SpeechRecognizer.ERROR_RECOGNIZER_BUSY))

        listOf(
            SpeechRecognizer.ERROR_AUDIO,
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS,
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT
        ).forEach { error ->
            assertFalse("Unexpected recovery for error $error", SpeechErrorPolicy.shouldRecreateRecognizer(error))
        }
    }

    @Test
    fun mapsCommonRecognitionErrorsToActionableMessages() {
        assertEquals(
            "Audio recording error. Please try again.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_AUDIO)
        )
        assertEquals(
            "Microphone permission is missing.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
        )
        assertEquals(
            "Network problem during speech recognition.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_NETWORK)
        )
        assertEquals(
            "Network problem during speech recognition.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_NETWORK_TIMEOUT)
        )
        assertEquals(
            "I didn't catch that. Tap Start talking and try again.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_NO_MATCH)
        )
        assertEquals(
            "I didn't catch that. Tap Start talking and try again.",
            SpeechErrorPolicy.userMessage(SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
        )
    }

    @Test
    fun preservesUnknownPlatformErrorCode() {
        assertEquals(
            "Speech recognition failed (code 999).",
            SpeechErrorPolicy.userMessage(999)
        )
    }
}
