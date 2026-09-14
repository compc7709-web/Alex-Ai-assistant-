package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechManager(private val context: Context) {

    private val tag = "AlexSpeechManager"

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _lastRecognizedText = MutableStateFlow("")
    val lastRecognizedText: StateFlow<String> = _lastRecognizedText.asStateFlow()

    private val _speechStatus = MutableStateFlow("Ready")
    val speechStatus: StateFlow<String> = _speechStatus.asStateFlow()

    var onSpeechResultCallback: ((String) -> Unit)? = null
    var onSpeechErrorCallback: ((String) -> Unit)? = null

    init {
        initTts()
    }

    private fun initTts() {
        try {
            textToSpeech = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsInitialized = true
                    textToSpeech?.language = Locale.US
                    textToSpeech?.setSpeechRate(1.0f)
                    textToSpeech?.setPitch(1.05f) // Slightly higher, friendly tone
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                        }
                    })
                } else {
                    Log.w(tag, "TextToSpeech init failed with status: $status")
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Exception initializing TTS", e)
        }
    }

    fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun startListening(language: String = "English") {
        try {
            stopSpeaking()

            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _speechStatus.value = "Speech recognition service unavailable on this system."
                onSpeechErrorCallback?.invoke("Voice recognition engine not available on this device.")
                return
            }

            // Ensure previous instance is cleared on main thread
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)

                val localeStr = if (language.contains("বাংলা", ignoreCase = true) || language.contains("bengali", ignoreCase = true)) {
                    "bn-BD"
                } else if (language.contains("hindi", ignoreCase = true) || language.contains("हिन्दी", ignoreCase = true)) {
                    "hi-IN"
                } else {
                    "en-US"
                }
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeStr)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeStr)
                putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf("bn-BD", "en-US", "hi-IN"))
            }

            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                    _speechStatus.value = "Listening... Speak now"
                }

                override fun onBeginningOfSpeech() {
                    _speechStatus.value = "Capturing voice..."
                }

                override fun onRmsChanged(rmsdB: Float) {
                    _rmsLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _isListening.value = false
                    _speechStatus.value = "Processing speech..."
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    val errorMsg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                        SpeechRecognizer.ERROR_NETWORK -> "Network connection error"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Please try again."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                        SpeechRecognizer.ERROR_SERVER -> "Server error"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected within time limit"
                        else -> "Speech recognition error ($error)"
                    }
                    _speechStatus.value = errorMsg
                    Log.w(tag, "Speech recognition error: $errorMsg ($error)")
                    onSpeechErrorCallback?.invoke(errorMsg)
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull()?.trim()
                    if (!text.isNullOrBlank()) {
                        _lastRecognizedText.value = text
                        _speechStatus.value = "Recognized: $text"
                        onSpeechResultCallback?.invoke(text)
                    } else {
                        _speechStatus.value = "No speech detected"
                        onSpeechErrorCallback?.invoke("No speech detected.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull()
                    if (!text.isNullOrBlank()) {
                        _lastRecognizedText.value = text
                        _speechStatus.value = text
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            speechRecognizer?.startListening(intent)
            _isListening.value = true
            _speechStatus.value = "Connecting to speech engine..."
        } catch (e: Exception) {
            _isListening.value = false
            _speechStatus.value = "Failed to start listening: ${e.localizedMessage}"
            Log.e(tag, "startListening exception", e)
            onSpeechErrorCallback?.invoke("Could not start speech listening: ${e.localizedMessage}")
        }
    }

    fun stopListening() {
        try {
            _isListening.value = false
            speechRecognizer?.stopListening()
            _speechStatus.value = "Stopped listening"
        } catch (e: Exception) {
            Log.e(tag, "stopListening exception", e)
        }
    }

    fun speak(text: String, language: String = "English") {
        try {
            if (!isTtsInitialized || textToSpeech == null) {
                initTts()
            }
            val locale = if (language.contains("বাংলা", ignoreCase = true) || language.contains("bengali", ignoreCase = true)) {
                Locale("bn", "BD")
            } else {
                Locale.US
            }

            // Test if language is supported, fallback to US if not available on current TTS engine
            val langResult = textToSpeech?.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                textToSpeech?.language = Locale.US
            }

            val cleanText = text
                .replace(Regex("[*#_`~]"), "") // Strip markdown formatting
                .trim()

            val utteranceId = "alex_tts_${System.currentTimeMillis()}"
            _isSpeaking.value = true
            textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (e: Exception) {
            _isSpeaking.value = false
            Log.e(tag, "speak exception", e)
        }
    }

    fun stopSpeaking() {
        try {
            _isSpeaking.value = false
            textToSpeech?.stop()
        } catch (e: Exception) {
            Log.e(tag, "stopSpeaking exception", e)
        }
    }

    fun destroy() {
        try {
            stopListening()
            speechRecognizer?.destroy()
            speechRecognizer = null
            stopSpeaking()
            textToSpeech?.shutdown()
            textToSpeech = null
        } catch (e: Exception) {
            Log.e(tag, "destroy exception", e)
        }
    }
}
