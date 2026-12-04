package com.tamilbible.data.audio

import com.tamilbible.core.network.AudioApiService
import com.tamilbible.core.network.AudioGenerateResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioRepositoryImplTest {

    private val api: AudioApiService = mockk()
    private val repository = AudioRepositoryImpl(api)

    @Test
    fun `requestChapterAudio caches READY responses and avoids duplicate API calls`() = runTest {
        coEvery { api.generateAudio(any()) } returns AudioGenerateResponseDto(
            status = "READY",
            audioId = "audio_jhn_3",
            audioUrl = "https://cdn.tamilbible.example/audio/jhn_3.mp3",
            durationMs = 120_000L,
            format = "mp3",
        )

        val first = repository.requestChapterAudio("TAMIL_CONTEMPORARY", 43, "JHN", 3)
        val second = repository.requestChapterAudio("TAMIL_CONTEMPORARY", 43, "JHN", 3)

        assertTrue(first.isSuccess)
        assertEquals("audio_jhn_3", second.getOrThrow().audioId)
        coVerify(exactly = 1) { api.generateAudio(any()) }
    }
}
