# AI Tamil Audio & Playback Specification

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Audio Architecture:** Backend-Mediated AI TTS + Object Storage/CDN + AndroidX Media3

---

## 1. End-to-End Audio Flow

```text
Licensed Bible Text (DB)
  → Backend AudioGenerationService (Check Cache / Hash)
  → SpeechProvider Interface (Selected AI TTS Provider)
  → Audio Validation (Format, Duration > 0, Non-empty)
  → S3 Object Storage + Signed URL
  → Android AudioRepository (Local Cache + Streaming)
  → AndroidX Media3 ExoPlayer + MediaSessionService
```

**Security Rule:** TTS provider API keys live exclusively on the Spring Boot backend. The Android client only communicates with `/api/v1/audio/*`.

---

## 2. TTS Provider Evaluation & PoC Plan

Based on market research (Nov 2026), four providers must be evaluated in a **Milestone 0/4 Proof of Concept** before locking in a production provider:

1. **Sarvam AI (Bulbul):** Strongest native Indian cadence and Tamil-English pronunciation; ~₹20/10K chars; commercial rights on paid API.
2. **ElevenLabs (Multilingual v2 / Flash v2.5):** Expressive narration; $0.04–$0.08/1K chars; commercial rights on Starter ($6/mo)+.
3. **Microsoft Azure AI Speech (`ta-IN-PallaviNeural`, `ta-IN-ValluvarNeural`):** ~$16/1M chars; strong SSML control and enterprise terms.
4. **Google Cloud TTS (Neural2/WaveNet):** ~$4–$16/1M chars; high reliability and GCP integration.

### PoC Pronunciation Test Set
Generate samples for all 4 providers using:
- All 66 Tamil book names.
- Difficult Biblical proper nouns (e.g., நெபுகாத்நேச்சார், மெல்கிசேதேக்கு, இயேசு கிறிஸ்து, கப்பர்நகூம்).
- Long compound Tamil words, numbers, quotations, and Psalms/Gospels passages.
- **Acceptance Gate:** Native Tamil reviewers score naturalness, clarity, pace, and proper-noun accuracy ≥ 4.0/5.0.

---

## 3. Generation & Caching Strategy

- **MVP Strategy:** **On-demand chapter generation + aggressive caching** (avoid pre-generating all 1,189 chapters until voice quality, licensing, and unit economics are proven).
- **Cache Key:** `SHA-256(bibleVersion + bookId + chapter + verseNumber + voiceId + speed + format + generationVersion + exactTextHash)`.
- **Verse vs. Chapter Playback:**
  - Primary: Generate complete chapter audio for natural continuous narration.
  - Direct verse request: Support single-verse generation on demand.
  - **Verse Highlighting Rule:** Highlight the active verse during playback **only** when validated `audio_verse_timings` exist for that `audioId`. Never fake or estimate timestamps.

---

## 4. AndroidX Media3 Player Requirements

- **Playback Controls:** Play, pause, resume, stop, seek bar, playback speed (`0.75x`, `1.0x`, `1.25x`, `1.5x`), previous/next chapter.
- **Background & System Integration:**
  - `MediaSessionService` with foreground notification, lock-screen controls, and Bluetooth/headphone media button handling.
  - Proper `AudioAttributes` (`CONTENT_TYPE_SPEECH`, `USAGE_MEDIA`) and automatic audio focus ducking/pausing on incoming calls.
- **Resilience:**
  - Sleep timer (15m, 30m, 60m, end of chapter).
  - Exponential backoff retry on transient network errors during streaming.
  - Local LRU disk cache management with user-visible cache size & clear action in Library/Settings.
  - Persist and restore last audio position across app restarts.
