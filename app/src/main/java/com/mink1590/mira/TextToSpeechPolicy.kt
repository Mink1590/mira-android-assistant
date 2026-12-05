package com.mink1590.mira

import android.speech.tts.TextToSpeech

/** Pure guards for asynchronous text-to-speech initialization and output. */
internal object TextToSpeechPolicy {
    fun acceptsInitialization(activityDestroyed: Boolean, result: Int): Boolean =
        !activityDestroyed && result == TextToSpeech.SUCCESS

    fun isLanguageSupported(result: Int?): Boolean =
        result != null && result >= TextToSpeech.LANG_AVAILABLE

    fun shouldSpeak(
        activityDestroyed: Boolean,
        activityInForeground: Boolean,
        engineReady: Boolean,
        message: String
    ): Boolean = !activityDestroyed && activityInForeground && engineReady && message.isNotBlank()
}
