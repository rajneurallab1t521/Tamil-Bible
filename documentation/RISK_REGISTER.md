# Risk Register — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026

---

| ID | Risk | Likelihood | Impact | Mitigation / Contingency |
| :--- | :--- | :--- | :--- | :--- |
| **R1** | **Tamil Bible edition licensing unavailable or delayed** | Medium | **Critical (Blocker)** | Identify exact edition and obtain written commercial rights (text + TTS audio) in M0 before importing full text; use clearly labeled test fixtures in M1–M2. |
| **R2** | **AI Tamil TTS mispronounces Biblical names or sounds unnatural** | Medium | High | Run 4-provider blind PoC (Sarvam AI, ElevenLabs, Azure, Google) with native Tamil reviewers before selecting provider; keep `SpeechProvider` swappable. |
| **R3** | **Android `ta-IN` SpeechRecognizer varies by OEM / lacks offline pack** | High | High | Check `isOnDeviceRecognitionAvailable()`; support online STT with clear disclosure; build robust alias/phonetic dictionary + confirmation UI + manual search fallback. |
| **R4** | **AI TTS generation costs escalate rapidly** | Medium | High | On-demand generation + content-hash caching in S3/DB; per-IP/device rate limits; avoid bulk pre-generation of all 1,189 chapters until unit economics are proven. |
| **R5** | **Chapter audio lacks verse-level timestamps** | High | Medium | Do not fake verse highlighting; display chapter-level progress by default and enable verse highlighting only when validated `audio_verse_timings` exist. |
| **R6** | **Tamil Unicode vowel signs clip on certain fonts/OEMs** | Medium | Medium | Bundle OFL-licensed Tamil font (e.g., Noto Sans Tamil), enforce `1.5x–1.7x` line height, and test long verses across Android API levels. |
| **R7** | **TTS provider changes pricing or terms** | Low | Medium | Backend `SpeechProvider` abstraction + cached audio in our own S3 storage insulates the Android client from provider swaps. |
| **R8** | **Network unavailable during voice/audio use** | High | Medium | Keep 100% of Bible reading, FTS search, and personal library offline; show clear offline state for uncached audio and online-only STT. |
