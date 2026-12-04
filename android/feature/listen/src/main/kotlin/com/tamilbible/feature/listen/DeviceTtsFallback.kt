package com.tamilbible.feature.listen

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.tamilbible.data.preferences.VoiceGender
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * On-device Android TextToSpeech fallback for Tamil ("ta-IN") with chunk-level
 * pause/resume and stop-reset support.
 */
@Singleton
class DeviceTtsFallback @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeak: (() -> Unit)? = null

    private var activeChunks: List<String> = emptyList()
    private var activeSessionId: Long = 0L
    private var currentChunkIndex: Int = 0
    private var lastSpeed: Float = 1.0f
    private var lastGender: VoiceGender = VoiceGender.MALE

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private fun ensureInitialized(onReady: () -> Unit, onError: (String) -> Unit) {
        if (isReady && tts != null) {
            onReady()
            return
        }
        pendingSpeak = onReady
        tts?.shutdown()
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val taLocale = Locale("ta", "IN")
                val langResult = engine.setLanguage(taLocale)
                if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    isReady = false
                    _isSpeaking.value = false
                    onError("Tamil voice data (ta-IN) is not installed on this device.")
                    return@TextToSpeech
                }
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val parts = utteranceId?.split("_") ?: return
                        val session = parts.getOrNull(1)?.toLongOrNull() ?: return
                        if (session != activeSessionId) return
                        val idx = parts.getOrNull(2)?.toIntOrNull()
                        if (idx != null) {
                            currentChunkIndex = idx
                        }
                        _isSpeaking.value = true
                        _isPaused.value = false
                    }

                    override fun onDone(utteranceId: String?) {
                        val parts = utteranceId?.split("_") ?: return
                        val session = parts.getOrNull(1)?.toLongOrNull() ?: return
                        if (session != activeSessionId) return
                        if (parts.getOrNull(3) == "last") {
                            _isSpeaking.value = false
                            _isPaused.value = false
                            currentChunkIndex = 0
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
                isReady = true
                pendingSpeak?.invoke()
                pendingSpeak = null
            } else {
                isReady = false
                _isSpeaking.value = false
                onError("Device Text-to-Speech engine failed to initialize.")
            }
        }
    }

    private fun applyVoiceGender(engine: TextToSpeech, gender: VoiceGender) {
        val taVoices = runCatching {
            engine.voices?.filter { it.locale.language == "ta" }.orEmpty()
        }.getOrDefault(emptyList())

        val preferred = when (gender) {
            VoiceGender.FEMALE -> taVoices.firstOrNull {
                val n = it.name.lowercase()
                n.contains("female") || n.contains("ta-in-x-tac") || n.contains("ta-in-x-taf")
            }
            VoiceGender.MALE -> taVoices.firstOrNull {
                val n = it.name.lowercase()
                n.contains("male") || n.contains("ta-in-x-tad") || n.contains("ta-in-x-tam")
            }
        }
        if (preferred != null) {
            engine.voice = preferred
        }
        engine.setPitch(if (gender == VoiceGender.MALE) 0.85f else 1.05f)
    }

    fun speakChunks(
        chunks: List<String>,
        speed: Float = 1.0f,
        gender: VoiceGender = VoiceGender.MALE,
        startIndex: Int = 0,
        onError: (String) -> Unit = {},
    ) {
        if (chunks.isEmpty()) return
        activeChunks = chunks
        lastSpeed = speed
        lastGender = gender
        val safeStart = startIndex.coerceIn(0, chunks.lastIndex)
        currentChunkIndex = safeStart
        _isPaused.value = false

        ensureInitialized(
            onReady = {
                val engine = tts ?: return@ensureInitialized
                applyVoiceGender(engine, gender)
                engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
                val session = System.currentTimeMillis()
                activeSessionId = session
                for (i in safeStart..chunks.lastIndex) {
                    val queueMode = if (i == safeStart) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    val suffix = if (i == chunks.lastIndex) "_last" else ""
                    engine.speak(chunks[i], queueMode, null, "tb_${session}_$i$suffix")
                }
            },
            onError = onError,
        )
    }

    fun pause() {
        if (!_isSpeaking.value) return
        activeSessionId = System.currentTimeMillis() // ignore onDone from flushed queue
        pendingSpeak = null
        tts?.stop()
        _isSpeaking.value = false
        _isPaused.value = true
    }

    fun resume(speed: Float = lastSpeed, gender: VoiceGender = lastGender, onError: (String) -> Unit = {}) {
        if (activeChunks.isEmpty()) return
        speakChunks(
            chunks = activeChunks,
            speed = speed,
            gender = gender,
            startIndex = currentChunkIndex,
            onError = onError,
        )
    }

    fun stop() {
        activeSessionId = System.currentTimeMillis()
        pendingSpeak = null
        tts?.stop()
        currentChunkIndex = 0
        _isSpeaking.value = false
        _isPaused.value = false
    }
}
