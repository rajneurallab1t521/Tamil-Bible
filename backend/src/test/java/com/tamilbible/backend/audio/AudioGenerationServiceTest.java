package com.tamilbible.backend.audio;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AudioGenerationServiceTest {

    @Test
    void identicalRequestsHitCacheWithoutCallingProviderTwice() {
        AtomicInteger calls = new AtomicInteger(0);
        SpeechProvider countingProvider = (text, voiceId, speed, format) -> {
            calls.incrementAndGet();
            return new SpeechProvider.GeneratedSpeech(new byte[]{1, 2, 3}, 5000L, format);
        };

        var service = new AudioGenerationService(countingProvider);
        var req = new AudioGenerationService.AudioRequest(
            "TAMIL_CONTEMPORARY", "JHN", 3, null, "ta_voice_default", 1.0f, "mp3", "Test"
        );

        var first = service.generateOrGetCached(req);
        var second = service.generateOrGetCached(req);

        assertEquals(1, calls.get());
        assertEquals(first.audioId(), second.audioId());
    }
}
