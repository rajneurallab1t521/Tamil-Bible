package com.tamilbible.backend.audio;

import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AudioGenerationService {

    public record AudioRequest(
        String bibleVersion,
        String bookId,
        int chapter,
        Integer verseNumber,
        String voiceId,
        float speed,
        String format,
        String scriptureText
    ) {}

    public record AudioResponse(
        String status,
        String audioId,
        String audioUrl,
        long durationMs,
        String format,
        boolean verseTimingsAvailable
    ) {}

    private static final String GENERATION_VERSION = "v1";
    private final SpeechProvider speechProvider;
    private final Map<String, AudioResponse> cache = new ConcurrentHashMap<>();

    public AudioGenerationService(SpeechProvider speechProvider) {
        this.speechProvider = speechProvider;
    }

    public AudioResponse generateOrGetCached(AudioRequest request) {
        String cacheKey = buildCacheKey(request);
        return cache.computeIfAbsent(cacheKey, key -> {
            SpeechProvider.GeneratedSpeech speech = speechProvider.synthesize(
                request.scriptureText(),
                request.voiceId(),
                request.speed(),
                request.format()
            );
            String audioId = "audio_" + key.substring(0, 12);
            return new AudioResponse(
                "READY",
                audioId,
                "https://cdn.tamilbible.example/audio/" + audioId + "." + speech.format(),
                speech.durationMs(),
                speech.format(),
                false
            );
        });
    }

    public AudioResponse getById(String audioId) {
        return cache.values().stream()
            .filter(r -> r.audioId().equals(audioId))
            .findFirst()
            .orElse(null);
    }

    private String buildCacheKey(AudioRequest r) {
        String raw = String.join("|",
            r.bibleVersion(),
            r.bookId(),
            String.valueOf(r.chapter()),
            String.valueOf(r.verseNumber()),
            r.voiceId(),
            String.valueOf(r.speed()),
            r.format(),
            GENERATION_VERSION,
            r.scriptureText()
        );
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
