# Technical Architecture — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Architecture Style:** Clean Architecture + MVVM (Offline-First)

---

## 1. System Overview

```text
                 ANDROID APPLICATION
                 Kotlin + Jetpack Compose
                            |
       +--------------------+--------------------+
       |                    |                    |
   Bible Reader          Voice Engine        Audio Player
       |                    |                    |
   Local Bible DB      Speech Recognition    Android Media3
       |                    |                    |
   Search Index       Reference Parser       Audio Cache
       |                    |
       +--------------------+
                            |
                      Repository Layer
                            |
                  Remote API (when needed)
                            |
                     Spring Boot Backend
                            |
        +-------------------+-------------------+
        |                   |                   |
   Config/Audio APIs    Audio Service        Future AI Study
        |                   |                   |
   PostgreSQL          AI TTS Provider       Scripture Retrieval
                            |
                       Object Storage
```

---

## 2. Non-Negotiable Architectural Rules

1. **Strict Layering:** UI (Compose) observes ViewModel `StateFlow` only; UI never accesses Room DAOs, DataStore, or Retrofit directly.
2. **Use-Case Driven:** ViewModels invoke domain use cases; repositories abstract local and remote data sources.
3. **Offline-First Scripture:** Local Room database is the sole source of truth for displayed Scripture. Backend outages must never block opening or reading an installed Bible chapter.
4. **Testable Voice Pipeline:** Speech recognition (`SpeechRecognitionAdapter`), transcript normalization, reference parsing (`BibleReferenceParser`), validation (`ReferenceValidator`), and navigation are decoupled pure/domain components.
5. **Provider Abstraction:** AI TTS providers live behind a backend `SpeechProvider` interface. No TTS or AI API keys may ever be embedded in the Android APK.
6. **Dependency Inversion:** Domain layer defines repository and service interfaces; `data` and `backend` modules provide concrete implementations via Hilt / Spring DI.

---

## 3. Android Technology Stack

| Layer | Choice | Purpose |
| :--- | :--- | :--- |
| Language | Kotlin | Primary Android language |
| UI | Jetpack Compose + Material 3 | Declarative UI, Light/Dark/Sepia themes |
| Navigation | Navigation Compose | 5-destination bottom bar + deep links |
| DI | Hilt | Compile-time dependency injection |
| Local DB | Room + SQLite FTS4/FTS5 | Offline Bible text, search index, personal library |
| Preferences | Jetpack DataStore | Theme, font size, language, last-read position |
| Networking | Retrofit + OkHttp + Kotlinx Serialization | Backend audio & config APIs |
| Async | Coroutines + Flow | Structured concurrency & reactive streams |
| Audio | AndroidX Media3 (ExoPlayer + MediaSession) | Playback, background service, lock-screen controls |
| Speech Input | Android `SpeechRecognizer` (behind adapter) | Tamil (`ta-IN`) & English (`en-US`/`en-IN`) STT |
| Background Work | WorkManager | Audio cache cleanup, daily verse reminders |
| Security | Android Keystore / Encrypted storage | Secure token/cache metadata if needed |
| Testing | JUnit 5/4, MockK, Turbine, Compose UI Test | Unit, parser corpus, DB migration, UI tests |

---

## 4. Android Modular Structure

```text
android/
├── app/                      # Application class, Hilt setup, MainActivity, NavHost
├── core/
│   ├── common/               # Result wrappers, dispatchers, Unicode/Tamil utils
│   ├── designsystem/         # Material 3 theme, Tamil typography, shared components
│   ├── database/             # Room DB, DAOs, FTS, pre-packaged DB validation
│   ├── network/              # Retrofit/OkHttp client, interceptors, DTOs
│   ├── navigation/           # Route definitions & deep link contracts
│   └── testing/              # Shared test rules, fake repositories, fixtures
├── domain/
│   ├── model/                # Book, Chapter, Verse, BibleReference, AudioAsset, Note
│   ├── repository/           # Repository interfaces
│   └── usecase/              # GetChapter, SearchBible, ParseVoiceReference, PlayAudio
├── data/
│   ├── bible/                # BibleRepositoryImpl, AliasDictionaryLoader
│   ├── preferences/          # UserPreferencesRepositoryImpl (DataStore)
│   ├── audio/                # AudioRepositoryImpl, local file cache
│   └── user/                 # Bookmarks, Highlights, Notes, History, ReadingPlans
└── feature/
    ├── home/                 # Home dashboard, Verse of the Day, Continue Reading
    ├── bible/                # Book/Chapter selector, Verse reader, selection actions
    ├── search/               # Reference + keyword search UI
    ├── voice/                # Mic permission, listening sheet, confirmation dialog
    ├── audio/                # Media3 PlaybackService, mini-player, full Listen screen
    ├── library/              # Bookmarks, Highlights, Notes, History, Audio Cache
    ├── readingplan/          # Basic reading plans & daily progress
    └── settings/             # Language, theme, font size, privacy, attribution
```

---

## 5. Backend Architecture (Spring Boot)

- **Stack:** Java 21+, Spring Boot 3.x, PostgreSQL, AWS S3 (or S3-compatible object storage), OpenAPI/Swagger.
- **MVP Scope:** Backend is strictly limited to `/health`, `/config`, `/audio/generate`, `/audio/{audioId}`, `/audio/{audioId}/stream`, `/daily-verse`, and `/reading-plans`.
- **Deferred:** User authentication, `/sync`, and subscriptions are **not** built in MVP until accounts are approved for Release 2.
- **Key Backend Components:**
  - `AudioGenerationController` → REST API with rate limiting & input validation.
  - `AudioGenerationService` → Orchestrates cache lookup, hashing, queueing, and storage.
  - `SpeechProvider` (interface) → Adapters for Sarvam AI / ElevenLabs / Azure / Google TTS.
  - `AudioStorageService` → Uploads validated MP3/AAC files and issues short-lived signed URLs.

---

## 6. Build & CI/CD Strategy

- **VCS:** Git (`tamil-bible-android`), feature branches merged via review.
- **CI (GitLab CI/CD):**
  - Android: `ktlint`/`detekt`, `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, `./gradlew assembleDebug`.
  - Backend: `./gradlew test` / `mvn test`, Checkstyle/Spotless, OpenAPI schema validation.
  - Secrets: Stored exclusively in CI/CD variables / secret manager; release keystore never committed.
