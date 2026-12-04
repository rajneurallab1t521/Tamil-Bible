package com.tamilbible.data.audio

import com.tamilbible.core.network.AudioApiService
import com.tamilbible.core.network.AudioGenerateRequestDto
import com.tamilbible.domain.audio.AudioAsset
import com.tamilbible.domain.audio.AudioRepository
import com.tamilbible.domain.audio.AudioStatus
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val audioApiService: AudioApiService,
) : AudioRepository {

    private val memoryCache = ConcurrentHashMap<String, AudioAsset>()

    override suspend fun requestChapterAudio(
        bibleVersion: String,
        bookId: Int,
        osisId: String,
        chapter: Int,
        voiceId: String,
        speed: Float,
    ): Result<AudioAsset> {
        val cacheKey = "${bibleVersion}_${osisId}_${chapter}_${voiceId}_$speed"
        memoryCache[cacheKey]?.let { return Result.success(it) }

        return runCatching {
            val response = audioApiService.generateAudio(
                AudioGenerateRequestDto(
                    bibleVersion = bibleVersion,
                    bookId = osisId,
                    chapter = chapter,
                    voiceId = voiceId,
                    speed = speed,
                ),
            )
            val asset = AudioAsset(
                audioId = response.audioId,
                bibleVersion = bibleVersion,
                bookId = bookId,
                osisId = osisId,
                chapter = chapter,
                voiceId = voiceId,
                speed = speed,
                audioUrl = response.audioUrl,
                durationMs = response.durationMs,
                format = response.format,
                status = runCatching { AudioStatus.valueOf(response.status) }.getOrDefault(AudioStatus.READY),
                verseTimingsAvailable = response.verseTimingsAvailable,
            )
            if (asset.status == AudioStatus.READY || asset.status == AudioStatus.CACHED) {
                memoryCache[cacheKey] = asset
            }
            asset
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioDataModule {
    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository
}
