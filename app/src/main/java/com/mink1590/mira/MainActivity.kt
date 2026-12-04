package com.mink1590.mira

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity(), RecognitionListener {
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private val transcript = mutableStateOf("Nothing heard yet.")
    private val status = mutableStateOf("Ready")
    private var ttsReady = false

    private val microphonePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else status.value = "Microphone permission is required for voice input."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).also {
                it.setRecognitionListener(this)
            }
        } else {
            status.value = "Speech recognition is not available on this device."
        }

        textToSpeech = TextToSpeech(this) { result ->
            ttsReady = result == TextToSpeech.SUCCESS
            if (ttsReady) textToSpeech?.language = Locale.US
        }

        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                MiraHome(
                    transcript = transcript.value,
                    status = status.value,
                    onStartListening = ::requestMicrophoneAndListen
                )
            }
        }
    }

    private fun requestMicrophoneAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startListening()
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            status.value = "Speech recognition is unavailable."
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Mira")
        }
        transcript.value = "Listening…"
        status.value = "Listening"
        try {
            recognizer.startListening(intent)
        } catch (exception: Exception) {
            status.value = "Could not start listening: ${exception.localizedMessage ?: "unknown error"}"
        }
    }

    private fun speak(message: String) {
        if (ttsReady) {
            textToSpeech?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "mira-response")
        }
    }

    override fun onReadyForSpeech(params: Bundle?) { status.value = "Listening — go ahead." }
    override fun onBeginningOfSpeech() { status.value = "Hearing you…" }
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() { status.value = "Processing speech…" }
    override fun onError(error: Int) {
        status.value = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please try again."
            SpeechRecognizer.ERROR_CLIENT -> "Speech service was interrupted. Please try again."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network problem during speech recognition."
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I didn't catch that. Tap Start talking and try again."
            else -> "Speech recognition failed (code $error)."
        }
    }
    override fun onResults(results: Bundle?) {
        val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (words.isNullOrBlank()) {
            transcript.value = "I didn't catch that. Please try again."
            status.value = "No speech detected"
        } else {
            transcript.value = words
            status.value = "Voice input received"
            speak("I heard: $words")
        }
    }
    override fun onPartialResults(partialResults: Bundle?) {
        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (!partial.isNullOrBlank()) transcript.value = partial
    }
    override fun onEvent(eventType: Int, params: Bundle?) {}

    override fun onDestroy() {
        speechRecognizer?.destroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun MiraHome(
    transcript: String,
    status: String,
    onStartListening: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("Mira AI", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Your personal phone assistant",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Talk to Mira", style = MaterialTheme.typography.titleLarge)
                    Text(status, style = MaterialTheme.typography.labelMedium)
                    Button(onClick = onStartListening) {
                        Text("Start talking")
                    }
                    Text("Mira heard:", style = MaterialTheme.typography.titleSmall)
                    Text(transcript, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "For now, Mira transcribes your speech and reads it back. Understanding commands comes next.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Next capabilities", style = MaterialTheme.typography.titleLarge)
            CapabilityRow("Apps", "Open and navigate supported apps", "Planned")
            CapabilityRow("Screen", "Understand visible content with consent", "Planned")
            CapabilityRow("Calls", "User-controlled calling workflows", "Planned")
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "Mira asks before sensitive actions and keeps you in control.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CapabilityRow(title: String, detail: String, status: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall)
            }
            Text(status, style = MaterialTheme.typography.labelMedium)
        }
    }
}
