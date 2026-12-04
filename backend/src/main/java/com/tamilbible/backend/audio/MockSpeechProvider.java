package com.tamilbible.backend.audio;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

/**
 * Deterministic mock TTS provider used for automated tests and local development
 * before a production TTS provider is configured.
 */
@Component
public class MockSpeechProvider implements SpeechProvider {
    @Override
    public GeneratedSpeech synthesize(String text, String voiceId, float speed, String format) {
        byte[] dummyPayload = ("MOCK_AUDIO:" + voiceId + ":" + text.length()).getBytes(StandardCharsets.UTF_8);
        long estimatedDurationMs = Math.max(1000L, text.length() * 65L);
        return new GeneratedSpeech(dummyPayload, estimatedDurationMs, format);
    }
}
