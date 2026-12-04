# Test Strategy & Quality Gates — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026

---

## 1. Automated Test Pyramid

| Layer | Scope | Tools | Target / Gate |
| :--- | :--- | :--- | :--- |
| **Unit Tests** | `BibleReferenceParser`, `TranscriptNormalizer`, `ReferenceValidator`, UseCases, ViewModels | JUnit, MockK, Turbine, Coroutines Test | 100% pass; ≥ 95% exact-match on 200-utterance voice corpus; 100% invalid-ref rejection |
| **Database & Integrity Tests** | Room DAOs, FTS search, migrations, 66-book/chapter/verse count & Unicode NFC checks | Room Testing, AndroidJUnit4 | 0 missing/duplicate/reordered verses; FTS search < 150ms |
| **Backend Tests** | `AudioGenerationService`, cache-key hashing, rate limiting, mock `SpeechProvider` | JUnit 5, Spring Boot Test, MockMvc | 100% pass; cache hit skips TTS provider call |
| **UI & Accessibility Tests** | 5-tab navigation, reader theme/font scaling, voice confirmation sheet, TalkBack semantics | Compose UI Test (`createComposeRule`) | Critical flows verified on Light/Dark/Sepia & small/large screens |

---

## 2. Specialized Verification Suites

### 2.1 Voice Navigation Matrix
- Test on real Android devices (including budget/mid-range OEMs) across:
  - Tamil-only, English-only, and mixed Tamil-English speech.
  - Quiet room vs. moderate background noise.
  - Airplane mode (verify `isOnDeviceRecognitionAvailable()` fallback & manual search prompt).
  - Permission denied & STT service unavailable states.

### 2.2 AI Audio & Media3 Playback Matrix
- Native Tamil speaker evaluation of PoC and generated chapters (pronunciation, pacing, Biblical names).
- Verify cache hits prevent duplicate TTS API charges.
- Background playback with screen locked, incoming phone call (audio focus duck/pause), Bluetooth/headphone disconnect, speed changes (`0.75x–1.5x`), and network loss recovery.

### 2.3 Offline Resilience Suite
- Fresh install → Airplane Mode → Read chapters, FTS search, create bookmarks/highlights/notes, restart app → verify last-read position & personal data persist.

---

## 3. Exact Build & Verification Commands (Target)

*(To be wired into Milestone 1 Gradle/CI setup)*
- Android Lint & Formatting: `./gradlew ktlintCheck lintDebug`
- Android Unit & Corpus Tests: `./gradlew testDebugUnitTest`
- Android Instrumented Tests: `./gradlew connectedDebugAndroidTest`
- Backend Tests: `./gradlew :backend:test` (or `mvn test`)
