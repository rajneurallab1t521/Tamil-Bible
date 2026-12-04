package com.tamilbible.feature.listen

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.tamilbible.data.preferences.UserPreferencesRepository
import com.tamilbible.data.preferences.VoiceGender
import com.tamilbible.domain.audio.AudioRepository
import com.tamilbible.domain.repository.BibleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListenUiState(
    val title: String = "தமிழ் வேதாகமம் ஒலி",
    val subtitle: String = "Tap any verse or Read Chapter to listen",
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val voiceGender: VoiceGender = VoiceGender.MALE,
    val allowBackgroundAudio: Boolean = false,
    val sleepTimerMinutes: Int? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class ListenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRepository: AudioRepository,
    private val bibleRepository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val deviceTts: DeviceTtsFallback,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListenUiState())
    val uiState: StateFlow<ListenUiState> = _uiState.asStateFlow()

    private var controller: MediaController? = null
    private var sleepJob: Job? = null
    private var progressJob: Job? = null
    private var usingDeviceTts = false
    private var lastChunks: List<String> = emptyList()

    init {
        connectMediaController()
        viewModelScope.launch {
            deviceTts.isSpeaking.collect { speaking ->
                if (usingDeviceTts) {
                    _uiState.value = _uiState.value.copy(isPlaying = speaking, isBuffering = false)
                }
            }
        }
        viewModelScope.launch {
            deviceTts.isPaused.collect { paused ->
                if (usingDeviceTts) {
                    _uiState.value = _uiState.value.copy(isPaused = paused)
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.userPreferences.collect { prefs ->
                controller?.setPlaybackSpeed(prefs.playbackSpeed)
                _uiState.value = _uiState.value.copy(
                    voiceGender = prefs.voiceGender,
                    allowBackgroundAudio = prefs.allowBackgroundAudio,
                    playbackSpeed = prefs.playbackSpeed,
                )
            }
        }
    }

    private fun connectMediaController() {
        val token = SessionToken(context, ComponentName(context, TamilBiblePlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            val mc = runCatching { future.get() }.getOrNull() ?: return@addListener
            controller = mc
            mc.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (!usingDeviceTts) {
                        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
                        if (isPlaying) startProgressPolling() else progressJob?.cancel()
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (!usingDeviceTts) {
                        _uiState.value = _uiState.value.copy(
                            isBuffering = playbackState == Player.STATE_BUFFERING,
                            durationMs = mc.duration.coerceAtLeast(0L),
                        )
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    if (!usingDeviceTts) {
                        _uiState.value = _uiState.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = error.localizedMessage ?: "Playback failed.",
                        )
                    }
                }
            })
        }, ContextCompat.getMainExecutor(context))
    }

    fun setVoiceGender(gender: VoiceGender) {
        viewModelScope.launch { preferencesRepository.setVoiceGender(gender) }
    }

    fun playVerse(
        bookDisplayName: String,
        chapter: Int,
        verseNumber: Int,
        verseText: String,
    ) {
        controller?.pause()
        usingDeviceTts = true
        val chunks = listOf("$bookDisplayName அதிகாரம் $chapter வசனம் $verseNumber. $verseText")
        lastChunks = chunks
        _uiState.value = _uiState.value.copy(
            title = "$bookDisplayName $chapter:$verseNumber",
            subtitle = "On-device Tamil Voice (${_uiState.value.voiceGender.displayName})",
            isBuffering = false,
            errorMessage = null,
        )
        deviceTts.speakChunks(
            chunks = chunks,
            speed = _uiState.value.playbackSpeed,
            gender = _uiState.value.voiceGender,
            onError = { err ->
                _uiState.value = _uiState.value.copy(isPlaying = false, errorMessage = err)
            },
        )
    }

    fun playFromReference(bookId: Int, chapter: Int, verseNumber: Int?) {
        viewModelScope.launch {
            val book = bibleRepository.getBookById(bookId) ?: return@launch
            if (verseNumber != null) {
                val verses = bibleRepository.observeChapterVerses(1, bookId, chapter).first()
                val target = verses.find { it.verseNumber == verseNumber }
                if (target != null) {
                    playVerse(book.nameTa, chapter, verseNumber, target.verseText)
                    return@launch
                }
            }
            playChapter(
                bibleVersion = "TAMIL_OV_1957",
                bookId = bookId,
                osisId = book.osisId,
                bookDisplayName = book.nameTa,
                chapter = chapter,
            )
        }
    }

    fun playChapter(
        bibleVersion: String,
        bookId: Int,
        osisId: String,
        bookDisplayName: String,
        chapter: Int,
    ) {
        viewModelScope.launch {
            usingDeviceTts = false
            deviceTts.stop()
            _uiState.value = _uiState.value.copy(
                title = "$bookDisplayName $chapter",
                subtitle = "Preparing Tamil audio…",
                isBuffering = true,
                errorMessage = null,
            )
            val voiceId = if (_uiState.value.voiceGender == VoiceGender.MALE) "ta_voice_male" else "ta_voice_female"
            audioRepository.requestChapterAudio(
                bibleVersion = bibleVersion,
                bookId = bookId,
                osisId = osisId,
                chapter = chapter,
                voiceId = voiceId,
                speed = _uiState.value.playbackSpeed,
            ).onSuccess { asset ->
                val mediaItem = MediaItem.Builder()
                    .setMediaId(asset.audioId)
                    .setUri(asset.audioUrl)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("$bookDisplayName $chapter")
                            .setArtist("Tamil Bible Audio")
                            .build(),
                    )
                    .build()
                controller?.apply {
                    setMediaItem(mediaItem)
                    prepare()
                    play()
                }
                _uiState.value = _uiState.value.copy(
                    subtitle = "AI Tamil Voice",
                    durationMs = asset.durationMs,
                    isBuffering = false,
                )
            }.onFailure {
                val verses = bibleRepository.observeChapterVerses(1, bookId, chapter).first()
                if (verses.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isBuffering = false,
                        errorMessage = "No verses found for $bookDisplayName $chapter.",
                    )
                    return@onFailure
                }
                val chunks = listOf("$bookDisplayName அதிகாரம் $chapter.") +
                    verses.map { "வசனம் ${it.verseNumber}. ${it.verseText}" }
                usingDeviceTts = true
                lastChunks = chunks
                _uiState.value = _uiState.value.copy(
                    subtitle = "On-device Tamil Voice (${_uiState.value.voiceGender.displayName})",
                    isBuffering = false,
                    errorMessage = null,
                )
                deviceTts.speakChunks(
                    chunks = chunks,
                    speed = _uiState.value.playbackSpeed,
                    gender = _uiState.value.voiceGender,
                    onError = { err ->
                        _uiState.value = _uiState.value.copy(isPlaying = false, errorMessage = err)
                    },
                )
            }
        }
    }

    fun togglePlayPause() {
        if (usingDeviceTts) {
            if (_uiState.value.isPlaying) {
                deviceTts.pause()
            } else if (_uiState.value.isPaused) {
                deviceTts.resume(
                    speed = _uiState.value.playbackSpeed,
                    gender = _uiState.value.voiceGender,
                ) { err ->
                    _uiState.value = _uiState.value.copy(errorMessage = err)
                }
            } else if (lastChunks.isNotEmpty()) {
                deviceTts.speakChunks(
                    chunks = lastChunks,
                    speed = _uiState.value.playbackSpeed,
                    gender = _uiState.value.voiceGender,
                ) { err ->
                    _uiState.value = _uiState.value.copy(errorMessage = err)
                }
            }
            return
        }
        val mc = controller ?: return
        if (mc.isPlaying) mc.pause() else mc.play()
    }

    fun pause() {
        if (usingDeviceTts) {
            deviceTts.pause()
        } else {
            controller?.pause()
            _uiState.value = _uiState.value.copy(isPaused = true)
        }
    }

    fun resume() {
        if (usingDeviceTts) {
            deviceTts.resume(_uiState.value.playbackSpeed, _uiState.value.voiceGender)
        } else {
            controller?.play()
            _uiState.value = _uiState.value.copy(isPaused = false)
        }
    }

    fun stop() {
        deviceTts.stop()
        controller?.stop()
        controller?.seekTo(0L)
        _uiState.value = _uiState.value.copy(isPlaying = false, isPaused = false, currentPositionMs = 0L)
    }

    fun seekTo(positionMs: Long) {
        if (!usingDeviceTts) {
            controller?.seekTo(positionMs)
            _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        controller?.setPlaybackSpeed(speed)
        _uiState.value = _uiState.value.copy(playbackSpeed = speed)
        viewModelScope.launch { preferencesRepository.setPlaybackSpeed(speed) }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        _uiState.value = _uiState.value.copy(sleepTimerMinutes = minutes)
        if (minutes != null && minutes > 0) {
            sleepJob = viewModelScope.launch {
                delay(minutes * 60_000L)
                pause()
                _uiState.value = _uiState.value.copy(sleepTimerMinutes = null)
            }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                val mc = controller ?: break
                _uiState.value = _uiState.value.copy(
                    currentPositionMs = mc.currentPosition.coerceAtLeast(0L),
                    durationMs = mc.duration.coerceAtLeast(0L),
                )
                delay(500L)
            }
        }
    }

    override fun onCleared() {
        sleepJob?.cancel()
        progressJob?.cancel()
        deviceTts.stop()
        controller?.release()
        super.onCleared()
    }
}
