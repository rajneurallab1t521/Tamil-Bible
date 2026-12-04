package com.tamilbible.feature.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class SpeechEvent {
    data object Idle : SpeechEvent()
    data object Listening : SpeechEvent()
    data class Partial(val text: String) : SpeechEvent()
    data class Result(val text: String, val confidence: Float?) : SpeechEvent()
    data class Error(val message: String, val isServiceUnavailable: Boolean = false) : SpeechEvent()
}

interface SpeechRecognitionAdapter {
    val events: Flow<SpeechEvent>
    fun isAvailable(): Boolean
    fun isOnDeviceAvailable(): Boolean
    fun startListening(languageTag: String = "ta-IN")
    fun stopListening()
    fun cancel()
}

@Singleton
class AndroidSpeechRecognitionAdapter @Inject constructor(
    @ApplicationContext private val context: Context,
) : SpeechRecognitionAdapter {

    private val _events = MutableStateFlow<SpeechEvent>(SpeechEvent.Idle)
    override val events: Flow<SpeechEvent> = _events

    private var recognizer: SpeechRecognizer? = null

    override fun isAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    override fun isOnDeviceAvailable(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        } else {
            false
        }

    override fun startListening(languageTag: String) {
        if (!isAvailable()) {
            _events.value = SpeechEvent.Error(
                message = "Speech recognition service is not available on this device.",
                isServiceUnavailable = true,
            )
            return
        }

        recognizer?.destroy()
        val instance = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = instance
        instance.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _events.value = SpeechEvent.Listening
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Please try again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Network required for Tamil speech recognition on this device."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "Microphone permission is required."
                    else -> "Speech recognition error ($error)."
                }
                _events.value = SpeechEvent.Error(message)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                val best = matches?.firstOrNull().orEmpty()
                val confidence = scores?.firstOrNull()?.takeIf { it in 0f..1f }
                if (best.isBlank()) {
                    _events.value = SpeechEvent.Error("No speech recognized.")
                } else {
                    _events.value = SpeechEvent.Result(best, confidence)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    _events.value = SpeechEvent.Partial(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        _events.value = SpeechEvent.Listening
        instance.startListening(intent)
    }

    override fun stopListening() {
        recognizer?.stopListening()
    }

    override fun cancel() {
        recognizer?.cancel()
        _events.value = SpeechEvent.Idle
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class VoiceModule {
    @Binds
    @Singleton
    abstract fun bindSpeechAdapter(impl: AndroidSpeechRecognitionAdapter): SpeechRecognitionAdapter
}
