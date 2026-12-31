package com.jarvis.ai

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null

    private var heardText by mutableStateOf("আমি JARVIS।")
    private var status by mutableStateOf("তোমার কমান্ডের অপেক্ষায় আছি।")

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                startListening()
            } else {
                status = "Microphone permission প্রয়োজন।"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                tts?.language = Locale("bn", "IN")
            }
        }

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

            speechRecognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {
                        status = "শুনছি..."
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        status = "কমান্ড বুঝছি..."
                    }

                    override fun onError(error: Int) {
                        status = "আবার চেষ্টা করো।"
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        val command = matches?.firstOrNull() ?: ""

                        heardText = command
                        status = "কমান্ড পাওয়া গেছে।"

                        if (command.isNotBlank()) {
                            speak("তোমার কথা শুনেছি।")
                        }
                    
if (command.isNotBlank()) {

    val text = command.lowercase()

    when {
        text.contains("youtube") ||
        text.contains("ইউটিউব") -> {

            val launchIntent =
                packageManager.getLaunchIntentForPackage(
                    "com.google.android.youtube"
                )

            if (launchIntent != null) {
                speak("ঠিক আছে, ইউটিউব খুলে দিচ্ছি।")
                startActivity(launchIntent)
            } else {
                speak("ইউটিউব পাওয়া যাচ্ছে না।")
            }
        }

        else -> {
            speak("তোমার কথা শুনেছি।")
        }
    }
}


                    override fun onPartialResults(
                        partialResults: Bundle?
                    ) {}

                    override fun onEvent(
                        eventType: Int,
                        params: Bundle?
                    ) {}
                }
            )
        } else {
            status = "Speech Recognition পাওয়া যাচ্ছে না।"
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "JARVIS AI",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Spacer(modifier = Modifier.height(25.dp))

                        Text(text = status)

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = heardText,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.RECORD_AUDIO
                                )
                            }
                        ) {
                            Text("TALK TO JARVIS")
                        }

                        Spacer(modifier = Modifier.height(15.dp))

                        Button(
                            onClick = {
                                speak("হ্যালো! আমি তোমার JARVIS।")
                            }
                        ) {
                            Text("TEST VOICE")
                        }
                    }
                }
            }
        }
    }

    private fun startListening() {
        val recognizer = speechRecognizer ?: return

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "bn-IN"
            )
        }

        recognizer.startListening(intent)
    }

    private fun speak(message: String) {
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "JARVIS_REPLY"
        )
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
