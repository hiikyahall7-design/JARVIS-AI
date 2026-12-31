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
            speechRecognizer =
                SpeechRecognizer.createSpeechRecognizer(this)

            speechRecognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {
                        status = "শুনছি..."
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}

                    override fun onError(error: Int) {
                        status = "আবার চেষ্টা করো।"
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        val command = matches?.firstOrNull() ?: ""
                        heardText = command

                        handleCommand(command)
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
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "JARVIS AI",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Spacer(modifier = Modifier.height(25.dp))

                        Text(status)

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(heardText)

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

private fun handleCommand(command: String) {
    val text = command.lowercase(Locale.ROOT)

    fun openApp(packageName: String, appName: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            speak("$appName খুলে দিচ্ছি।")
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } else {
            speak("$appName পাওয়া যাচ্ছে না।")
        }
    }

    when {
        text.contains("youtube") || text.contains("ইউটিউব") -> {
            val intent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.youtube.com")
            )
            speak("ইউটিউব খুলে দিচ্ছি।")
            startActivity(intent)
        }

        text.contains("google") || text.contains("গুগল") -> {
            val intent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.google.com")
            )
            speak("গুগল খুলে দিচ্ছি।")
            startActivity(intent)
        }

        text.contains("chrome") || text.contains("ক্রোম") -> {
            openApp("com.android.chrome", "Chrome")
        }

        text.contains("whatsapp") || text.contains("হোয়াটসঅ্যাপ") -> {
            openApp("com.whatsapp", "WhatsApp")
        }

        text.contains("play store") || text.contains("প্লে স্টোর") -> {
            openApp("com.android.vending", "Play Store")
        }

        text.contains("free fire max") -> {
            openApp("com.dts.freefiremax", "Free Fire MAX")
        }

        text.contains("free fire") || text.contains("ফ্রি ফায়ার") -> {
            openApp("com.garena.game.ffi", "Free Fire India")
        }

        text.contains("camera") || text.contains("ক্যামেরা") -> {
            val intent = Intent("android.media.action.IMAGE_CAPTURE")
            speak("ক্যামেরা খুলে দিচ্ছি।")
            startActivity(intent)
        }
text.contains("time") ||
text.contains("সময়") ||
text.contains("সময়") -> {
    val currentTime = java.text.SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(java.util.Date())

    speak("এখন সময় $currentTime")
}
        else -> {
            speak("তোমার কথা বুঝতে পারিনি।")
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
