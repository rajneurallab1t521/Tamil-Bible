package com.tamilbible.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Serializable
data class AudioGenerateRequestDto(
    val bibleVersion: String,
    val bookId: String,
    val chapter: Int,
    val verseNumber: Int? = null,
    val voiceId: String = "ta_voice_default",
    val speed: Float = 1.0f,
    val format: String = "mp3",
)

@Serializable
data class AudioGenerateResponseDto(
    val status: String,
    val audioId: String,
    val audioUrl: String,
    val durationMs: Long,
    val format: String,
    val verseTimingsAvailable: Boolean = false,
)

interface AudioApiService {
    @POST("api/v1/audio/generate")
    suspend fun generateAudio(@Body request: AudioGenerateRequestDto): AudioGenerateResponseDto

    @GET("api/v1/audio/{audioId}")
    suspend fun getAudioStatus(@Path("audioId") audioId: String): AudioGenerateResponseDto
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Default placeholder base URL; override via BuildConfig or remote config before production.
    private const val DEFAULT_BASE_URL = "https://api.tamilbible.example/"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(DEFAULT_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideAudioApiService(retrofit: Retrofit): AudioApiService =
        retrofit.create(AudioApiService::class.java)
}
