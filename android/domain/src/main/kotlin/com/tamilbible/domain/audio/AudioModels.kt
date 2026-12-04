package com.tamilbible.domain.audio

enum class AudioStatus {
    READY,
    PROCESSING,
    CACHED,
    FAILED,
}

data class AudioAsset(
    val audioId: String,
    val bibleVersion: String,
    val bookId: Int,
    val osisId: String,
    val chapter: Int,
    val voiceId: String,
    val speed: Float,
    val audioUrl: String,
    val localFilePath: String? = null,
    val durationMs: Long,
    val format: String,
    val status: AudioStatus,
    val verseTimingsAvailable: Boolean = false,
)

interface AudioRepository {
    suspend fun requestChapterAudio(
        bibleVersion: String,
        bookId: Int,
        osisId: String,
        chapter: Int,
        voiceId: String = "ta_voice_default",
        speed: Float = 1.0f,
    ): Result<AudioAsset>
}
