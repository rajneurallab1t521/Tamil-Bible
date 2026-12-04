package com.tamilbible.backend.audio;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AudioGenerationController {

    public record GenerateAudioPayload(
        @NotBlank String bibleVersion,
        @NotBlank String bookId,
        @Min(1) int chapter,
        Integer verseNumber,
        String voiceId,
        @DecimalMin("0.75") @DecimalMax("1.5") float speed,
        String format
    ) {}

    private final AudioGenerationService audioService;

    public AudioGenerationController(AudioGenerationService audioService) {
        this.audioService = audioService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @PostMapping("/audio/generate")
    public ResponseEntity<AudioGenerationService.AudioResponse> generate(@RequestBody GenerateAudioPayload payload) {
        String voiceId = payload.voiceId() != null ? payload.voiceId() : "ta_voice_default";
        String format = payload.format() != null ? payload.format() : "mp3";
        float speed = payload.speed() > 0f ? payload.speed() : 1.0f;

        // Placeholder Scripture lookup; production will load licensed text from PostgreSQL
        String text = payload.bookId() + " " + payload.chapter();

        var response = audioService.generateOrGetCached(
            new AudioGenerationService.AudioRequest(
                payload.bibleVersion(),
                payload.bookId(),
                payload.chapter(),
                payload.verseNumber(),
                voiceId,
                speed,
                format,
                text
            )
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audio/{audioId}")
    public ResponseEntity<AudioGenerationService.AudioResponse> status(@PathVariable String audioId) {
        var found = audioService.getById(audioId);
        return found != null ? ResponseEntity.ok(found) : ResponseEntity.notFound().build();
    }
}
