package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class VoiceEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<String>>(emptyList())
    val availableVoices: StateFlow<List<String>> = _availableVoices.asStateFlow()

    private val _voiceStatusMessage = MutableStateFlow<String?>(null)
    val voiceStatusMessage: StateFlow<String?> = _voiceStatusMessage.asStateFlow()

    private var onSpeakCompleteCallback: (() -> Unit)? = null

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                val engine = tts ?: return@TextToSpeech
                val hiLocale = Locale("hi", "IN")
                val res = engine.setLanguage(hiLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale("en", "IN"))
                }
                val voices = engine.voices
                    ?.filter { v ->
                        v.locale.language in listOf("hi", "en") && !v.isNetworkConnectionRequired
                    }
                    ?.sortedByDescending { v ->
                        val lower = v.name.lowercase()
                        "female" in lower || "-hin-" in lower || "-in-" in lower
                    }
                    ?.map { it.name }
                    .orEmpty()
                _availableVoices.value = voices

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        onSpeakCompleteCallback?.invoke()
                        onSpeakCompleteCallback = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        onSpeakCompleteCallback?.invoke()
                        onSpeakCompleteCallback = null
                    }
                })
            } else {
                _voiceStatusMessage.value = "Text-to-Speech engine unavailable on this device."
            }
        }
    }

    fun speak(
        text: String,
        localeTag: String = "hi-IN",
        pitch: Float = 1.05f,
        rate: Float = 1.0f,
        preferredVoiceName: String = "",
        onDone: (() -> Unit)? = null
    ) {
        val engine = tts
        if (!ttsReady || engine == null) {
            onDone?.invoke()
            return
        }
        val cleanText = text
            .replace("[Sample AI — Enable Firebase for live Gemini]", "")
            .replace("[Sample AI]", "")
            .trim()
        if (cleanText.isEmpty()) {
            onDone?.invoke()
            return
        }

        val locale = Locale.forLanguageTag(localeTag)
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale("en", "IN"))
        }

        if (preferredVoiceName.isNotBlank()) {
            engine.voices?.firstOrNull { it.name == preferredVoiceName }?.let { v: Voice ->
                engine.voice = v
            }
        } else {
            // Prefer a female Hindi/Indian voice automatically if available
            val femaleCandidate = engine.voices?.firstOrNull { v ->
                v.locale.language == locale.language &&
                    ("female" in v.name.lowercase() || "sfg" in v.name.lowercase() || "hin" in v.name.lowercase())
            }
            if (femaleCandidate != null) {
                engine.voice = femaleCandidate
            }
        }

        engine.setPitch(pitch.coerceIn(0.6f, 1.6f))
        engine.setSpeechRate(rate.coerceIn(0.6f, 1.6f))
        onSpeakCompleteCallback = onDone
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        onSpeakCompleteCallback = null
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        localeTag: String = "hi-IN",
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service device par available nahi hai. Kripya neeche text command type karein.")
            return
        }
        stopSpeaking()
        stopListening()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
                _partialTranscript.value = ""
                _voiceStatusMessage.value = null
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _rmsLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _isListening.value = false
                _rmsLevel.value = 0f
            }

            override fun onError(error: Int) {
                _isListening.value = false
                _rmsLevel.value = 0f
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Awaaz clear nahi mili, dobara bolein."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Koi awaaz nahi sunai di."
                    SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission chahiye."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Speech network unavailable."
                    else -> "Voice recognition error ($error)."
                }
                _voiceStatusMessage.value = msg
                onError(msg)
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                _rmsLevel.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty().trim()
                _partialTranscript.value = spoken
                if (spoken.isNotBlank()) {
                    onResult(spoken)
                } else {
                    onError("Koi shabd detect nahi hua.")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    _partialTranscript.value = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        _rmsLevel.value = 0f
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
    }

    fun release() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
