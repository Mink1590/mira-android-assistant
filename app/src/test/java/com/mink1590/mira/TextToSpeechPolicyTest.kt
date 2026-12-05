package com.mink1590.mira

import android.speech.tts.TextToSpeech
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextToSpeechPolicyTest {
    @Test
    fun rejectsInitializationFailureAndCallbacksAfterDestroy() {
        assertTrue(TextToSpeechPolicy.acceptsInitialization(false, TextToSpeech.SUCCESS))
        assertFalse(TextToSpeechPolicy.acceptsInitialization(true, TextToSpeech.SUCCESS))
        assertFalse(TextToSpeechPolicy.acceptsInitialization(false, TextToSpeech.ERROR))
    }

    @Test
    fun acceptsOnlyAvailableLanguageResults() {
        assertTrue(TextToSpeechPolicy.isLanguageSupported(TextToSpeech.LANG_AVAILABLE))
        assertTrue(TextToSpeechPolicy.isLanguageSupported(TextToSpeech.LANG_COUNTRY_AVAILABLE))
        assertFalse(TextToSpeechPolicy.isLanguageSupported(TextToSpeech.LANG_MISSING_DATA))
        assertFalse(TextToSpeechPolicy.isLanguageSupported(TextToSpeech.LANG_NOT_SUPPORTED))
        assertFalse(TextToSpeechPolicy.isLanguageSupported(null))
    }

    @Test
    fun speaksOnlyWithLiveReadyEngineAndNonBlankMessage() {
        assertTrue(TextToSpeechPolicy.shouldSpeak(false, true, true, "Hello"))
        assertFalse(TextToSpeechPolicy.shouldSpeak(true, true, true, "Hello"))
        assertFalse(TextToSpeechPolicy.shouldSpeak(false, true, false, "Hello"))
        assertFalse(TextToSpeechPolicy.shouldSpeak(false, true, true, "  "))
        assertFalse(TextToSpeechPolicy.shouldSpeak(false, false, true, "Hello"))
    }
}
