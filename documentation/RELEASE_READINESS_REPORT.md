# Release-Readiness Report — Tamil Bible Android (MVP)

**Date:** November 30, 2026  
**Build Version:** `0.1.0` (`versionCode = 1`)  
**Release Status:** **NOT READY FOR PUBLIC PLAY STORE RELEASE** (Blocked on Bible content licensing, live TTS provider PoC, and physical device testing)

---

## 1. Completed Requirements (Implemented & Verified in Code)

- **Foundation & Architecture (M1):** Multi-module Kotlin + Jetpack Compose + Material 3 + Hilt + Room + DataStore + Navigation Compose shell (`Home`, `Bible`, `Listen`, `Search`, `My Library`) with Tamil (`values-ta`) and English (`values`) localization.
- **Offline Bible Engine (M2):** Room schema with `bible_versions`, `bible_books`, `bible_book_aliases`, `bible_chapters`, `bible_verses`, `bible_verses_fts` (`@Fts4`), OT/NT book & chapter picker, previous/next chapter navigation, last-read position persistence, and `TEST FIXTURE ONLY` banner.
- **Tamil/English Voice Navigation (M3):** Centralized 66-book Tamil/English alias dictionary, Tamil/English number normalizer (`௧..௯`, cardinals, ordinals), `VoiceReferenceParser`, `ReferenceValidator`, `AndroidSpeechRecognitionAdapter`, `VoiceSheet` with just-in-time `RECORD_AUDIO` permission, medium-confidence confirmation, and offline manual search fallback.
- **AI Tamil Audio & Media3 (M4):** `AudioApiService` (Retrofit + OkHttp + Kotlinx Serialization), `AudioRepositoryImpl` with caching, `TamilBiblePlaybackService` (`MediaSessionService` with speech audio attributes & focus), `ListenScreen` (play/pause/stop, seek, speed `0.75x–1.5x`, sleep timer), and Spring Boot `backend/` with `SpeechProvider`, `MockSpeechProvider`, and SHA-256 cached `AudioGenerationService`.
- **Personal Reading Features (M5):** Local Bookmarks, 4-color Highlights, Private Notes, Reading History, Daily Verse card, 3-day Gospel Reading Plan, Copy/Share verse with attribution, and Light/Dark/Sepia themes + `14sp–28sp` font size controls.
- **Security Hardening (M6):** `network_security_config.xml` (`cleartextTrafficPermitted="false"`), zero embedded API keys in APK.

---

## 2. Incomplete Requirements (Deferred / Pending Blockers)

1. **Licensed 66-Book Tamil Bible Content:** Currently seeded with a clearly labeled synthetic `TestFixtureSeeder` (`[TEST DATA]`).
2. **Production AI TTS Provider Adapter:** Backend currently uses `MockSpeechProvider`; production adapter (Sarvam AI / ElevenLabs / Azure / Google Cloud) awaits PoC evaluation.
3. **200-Utterance Voice Test Corpus & Real-Device STT Evaluation:** Current unit suite covers 27 curated parser cases + 3 invalid cases; full 200-utterance audio/device corpus is pending.
4. **Verse Image Generator Templates & Daily Reminder Notifications (WorkManager):** Deferred to post-alpha polish.
5. **Physical Device / Instrumented UI Tests (`connectedDebugAndroidTest`):** Not yet executed (no physical device or emulator attached in this environment).

---

## 3. Observed Build, Lint & Test Results

| Check | Command | Result |
| :--- | :--- | :--- |
| **Android Unit Tests + Lint + Debug APK** | `.\gradlew.bat testDebugUnitTest :app:lintDebug assembleDebug --no-daemon` | **PASSED** (`BUILD SUCCESSFUL in 1m 6s`, exit code 0; `:core:common`, `:data:bible`, `:data:audio`, `:data:user`, `:domain`, `:feature:bible` unit tests passed; `lintDebug` report generated) |
| **Backend Tests** | `gradle test --no-daemon` (in `backend/`) | **PASSED** (`AudioGenerationServiceTest` passed, exit code 0) |
| **Instrumented UI Tests** | `connectedDebugAndroidTest` | **NOT RUN** (no attached Android device or emulator) |

---

## 4. Known Limitations

- Audio playback points to placeholder base URL `https://api.tamilbible.example/` until the Spring Boot backend is deployed.
- Verse-level audio highlighting is disabled (`verseTimingsAvailable = false`) until validated `audio_verse_timings` metadata is generated.
- Tamil `ta-IN` offline speech recognition depends on OEM/Google Voice Typing offline packs; devices without it require internet or manual search fallback.

---

## 5. Privacy & Licensing Blockers (Must Resolve Before Distribution)

1. **Bible Edition Licensing (`R1`):** Obtain written commercial distribution rights for the target contemporary Tamil Bible edition (text + AI TTS audio generation).
2. **AI TTS Provider Rights & PoC (`R2`):** Run blind listening tests with native Tamil reviewers across Sarvam AI, ElevenLabs, Azure, and Google Cloud TTS, and confirm commercial redistribution terms.
3. **Play Store Compliance:** Host public Privacy Policy URL, complete Play Console Data Safety declarations (`RECORD_AUDIO`), and include publisher copyright notices.

---

## 6. Device Compatibility Results

- **Not yet tested on hardware:** No physical devices or Android emulators were connected during Milestone 6. Recommend testing across Samsung, Xiaomi, Pixel, and Android Go devices (API 26–35) for Tamil font shaping, TalkBack, `ta-IN` `SpeechRecognizer`, and Media3 background playback.

---

## 7. Recommended Next Steps

1. Confirm written Tamil Bible edition licensing and replace `TestFixtureSeeder` with the verified pre-packaged SQLite database.
2. Execute the 4-provider Tamil TTS PoC and implement the chosen `SpeechProvider` in `backend/`.
3. Connect a physical Android device (or launch an Android Studio emulator) and run `.\gradlew.bat installDebug connectedDebugAndroidTest` to verify UI, Media3 background playback, and `ta-IN` voice navigation end-to-end.
4. Expand `VoiceReferenceParserTest` to the full 200-utterance reviewed corpus before starting Play Store Closed Testing.
