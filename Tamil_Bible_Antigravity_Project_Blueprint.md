# Tamil Bible -- Android App

## Product Requirements, Technical Architecture & Antigravity Development Blueprint

**Document version:** 1.0\
**Date:** November 30, 2026\
**Initial platform:** Android\
**Primary language:** Tamil\
**Secondary language:** English\
**Primary Bible edition:** A commonly used contemporary Tamil Bible
edition (exact edition and distribution rights to be confirmed)\
**Audio strategy:** Natural AI-generated Tamil voice\
**Development environment:** Google Antigravity\
**Product direction:** Offline-first Tamil Bible, voice navigation,
audio reading, and Scripture study

------------------------------------------------------------------------

# 1. Executive Summary

Build a polished, reliable Android Tamil Bible application that makes
Scripture easy to read, find, listen to, study, and share.

The application must be more than a basic electronic Bible. Its defining
experience will be:

> **Speak a Bible reference in Tamil or English, open the correct
> passage, and listen to it in a natural Tamil voice.**

The first release will focus on a high-quality core Bible experience:

-   Complete licensed Tamil Bible content.
-   Tamil-first interface with optional English interface.
-   Offline Bible reading.
-   Book, chapter, and verse navigation.
-   Tamil and English Bible-reference search.
-   Tamil/English voice input for Bible navigation.
-   Natural AI-generated Tamil audio reading.
-   Verse and chapter playback.
-   Bookmarks, highlights, notes, and reading history.
-   Daily verse and basic reading plans.
-   Verse sharing and image creation.
-   Accessible typography, light/dark themes, and reliable playback.

Advanced AI study assistance, community features, cloud synchronization,
and premium creative tools should follow after the core application is
stable.

## 1.1 Product principles

1.  **Scripture accuracy first:** Bible text must come from a verified,
    licensed source---not an AI-generated response.
2.  **Offline-first reading:** Core Bible reading and saved personal
    content should work without an internet connection.
3.  **Tamil-first experience:** Tamil typography, book names, speech
    recognition, and voice output must be treated as primary
    requirements.
4.  **Voice must be dependable:** Recognize common Tamil and English
    ways of saying Bible references, validate the result, and ask for
    confirmation when uncertain.
5.  **Natural audio:** Use an approved AI Tamil voice with clear
    pronunciation and consistent reading style.
6.  **Privacy by design:** Do not retain voice recordings or personal
    notes unnecessarily.
7.  **Modular implementation:** Build and test one feature at a time in
    Antigravity.
8.  **No unlicensed content:** Confirm commercial distribution rights
    for Bible text and generated audio before release.

------------------------------------------------------------------------

# 2. Product Scope and Release Strategy

## 2.1 Platform scope

  Area                     Decision
  ------------------------ -------------------------------------------------------
  First release            Native Android application
  Primary UI language      Tamil
  Secondary UI language    English
  Android implementation   Kotlin
  UI framework             Jetpack Compose
  Future platform          iOS may be considered after Android validation
  Backend                  Introduce only where online features require it
  Bible access             Offline-first
  Audio                    AI-generated Tamil voice
  Voice input              Tamil and English
  Monetization             Free core experience; optional premium features later

Do not build an iOS application in the first release. Keep business
rules and APIs cleanly separated so a future iOS client can reuse
backend services.

## 2.2 Release 1 -- MVP

The first public release should include:

1.  Tamil Bible content for all 66 books, subject to licensing and
    verification.
2.  Tamil-first interface and English language option.
3.  Book, chapter, and verse navigation.
4.  Reference search, including Tamil and English book names.
5.  Offline Bible reading.
6.  Voice input for Tamil and English references.
7.  Reference validation and confirmation when needed.
8.  Natural AI-generated Tamil audio for a selected verse or chapter.
9.  Play, pause, resume, stop, seek, and playback speed controls.
10. Background audio playback and notification controls.
11. Bookmarks, highlights, and personal notes.
12. Reading history and last-read position.
13. Daily verse and basic reading plans.
14. Share/copy selected verses.
15. Light mode, dark mode, and adjustable font size.
16. Privacy policy, permissions explanation, and app settings.

## 2.3 Release 2 -- Enhanced Bible Experience

-   AI Bible study assistant grounded in licensed Scripture.
-   Chapter summaries and study questions.
-   Topic-based Scripture search.
-   Cross-references.
-   Advanced reading plans.
-   Verse image templates.
-   Cloud backup and synchronization.
-   More Tamil voice styles, if licensing and provider terms permit.
-   English audio, if desired and properly supported.

## 2.4 Release 3 -- Extended Features

-   Prayer journal.
-   Bible quizzes and memorization tools.
-   Bible character and timeline study.
-   Church mode and shared reading plans.
-   Premium subscription.
-   iOS client.
-   Additional licensed Bible translations.

------------------------------------------------------------------------

# 3. Market Benchmark and Feature Priorities

Study leading Bible applications for product patterns and
usability---not to copy their design or content.

Applications to benchmark:

-   YouVersion Bible: reading plans, audio, daily engagement, sharing,
    and synchronization.
-   Olive Tree Bible: parallel reading, study resources, notes, and
    cross-references.
-   Logos Bible: deeper study workflows and research tools.
-   Bible Gateway: Scripture search and translation discovery.
-   Existing Tamil Bible applications: Tamil book naming, offline
    reading, typography, audio expectations, and local user habits.

Before implementation, perform a current Play Store and App Store review
of relevant applications. Record the date, application version,
screenshots, user feedback themes, and features observed. Store findings
in `documentation/MARKET_RESEARCH.md`. Do not assume a feature is still
available based on an old review.

## 3.1 Feature priority

  Feature                            MVP priority Notes
  -------------------------------- -------------- -------------------------------------------
  Tamil Bible reading                          P0 Core product
  Offline reading                              P0 Core product
  Book/chapter/verse navigation                P0 Core product
  Tamil/English reference search               P0 Core product
  Voice navigation                             P0 Main differentiator
  AI Tamil audio                               P0 Main differentiator
  Audio background playback                    P0 Essential listening experience
  Bookmarks/highlights/notes                   P1 Important retention tools
  Daily verse                                  P1 Engagement
  Basic reading plans                          P1 Engagement
  Verse sharing                                P1 Organic discovery
  AI Bible assistant                           P2 Requires careful grounding and evaluation
  Cloud sync                                   P2 Account and backend complexity
  Prayer journal                               P2 Privacy-sensitive personal data
  Church/community features                    P3 Later expansion

P0 means required for MVP; P1 means desirable for the first release if
schedule permits; P2/P3 means later release.

------------------------------------------------------------------------

# 4. User Personas and Main User Journeys

## 4.1 Primary users

-   Tamil-speaking Christians who want to read Scripture daily.
-   Users who prefer listening to Bible passages.
-   Users who are more comfortable speaking a reference than typing it.
-   Bilingual Tamil/English readers.
-   Church members who need to find a passage quickly during a service.

## 4.2 Key user journeys

### Journey A: Open a passage manually

1.  User opens the Bible tab.
2.  Selects a Bible book.
3.  Selects a chapter.
4.  Selects or scrolls to a verse.
5.  Reads, bookmarks, highlights, copies, or shares it.

### Journey B: Speak a Tamil reference

1.  User taps the microphone.
2.  Application explains microphone/speech permission if needed.
3.  User says: "யோவான் மூன்றாம் அதிகாரம் பதினாறாம் வசனம்."
4.  Speech recognition produces a transcript.
5.  Reference parser resolves it to John 3:16.
6.  Resolver validates that the book, chapter, and verse exist in the
    selected Bible edition.
7.  If confidence is high, open the passage.
8.  If confidence is uncertain, show the interpreted reference for
    confirmation.
9.  User taps Listen to hear the verse.

### Journey C: Speak an English reference

Example: "Open Psalm twenty-three" or "Read John three sixteen."

The application resolves the reference, validates it, and opens the
passage.

### Journey D: Listen to a chapter

1.  User opens a chapter.
2.  Taps Listen.
3.  App requests or retrieves the generated audio.
4.  Audio player starts and highlights the current verse when timing
    metadata is available.
5.  User can pause, resume, seek, change speed, or continue in the
    background.

### Journey E: Offline reading

1.  User opens a previously installed Bible edition.
2.  Device has no internet connection.
3.  Books, chapters, verses, bookmarks, and notes remain accessible.
4.  Online-only AI features show a clear offline state rather than
    failing silently.

------------------------------------------------------------------------

# 5. Functional Requirements

## 5.1 Bible reading engine

-   Display all available books in canonical order.
-   Separate Old Testament and New Testament.
-   Navigate by book, chapter, and verse.
-   Support next/previous chapter.
-   Preserve last reading location.
-   Render Tamil Unicode correctly.
-   Support adjustable font size and line spacing.
-   Provide light, dark, and optional sepia themes.
-   Support verse selection and multi-verse selection.
-   Copy and share selected verses with reference and translation label.
-   Keep Scripture text visually distinct from commentary or generated
    content.
-   Support offline reading without sign-in.

## 5.2 Bible reference resolver

The resolver is a critical shared component used by manual search and
voice commands.

It must understand:

-   Canonical book names in Tamil.
-   Canonical book names in English.
-   Common Tamil abbreviations.
-   Common English abbreviations.
-   Alternative spoken forms and pronunciation variations.
-   Tamil numerals and Arabic numerals.
-   Spoken number words in Tamil and English.
-   Chapter-only references.
-   Single-verse references.
-   Verse ranges.

Examples:

  Input                                Expected reference
  ------------------------------------ --------------------
  யோவான் 3:16                           John 3:16
  யோவான் மூன்றாம் அதிகாரம்                 John 3
  யோவான் மூன்றாம் அதிகாரம் பதினாறாம் வசனம்   John 3:16
  சங்கீதம் 23                             Psalms 23
  ரோமர் 8:28                            Romans 8:28
  John 3:16                            John 3:16
  Psalm twenty-three                   Psalms 23
  Read Romans chapter eight            Romans 8
  John 3:16 to 21                      John 3:16--21

Maintain an editable alias dictionary. Do not scatter Tamil book-name
mappings throughout UI code.

## 5.3 Voice navigation

Voice pipeline:

`Microphone → Speech Recognition → Transcript Normalization → Intent Detection → Bible Reference Parsing → Reference Validation → Confidence Decision → Navigation`

Supported intents for MVP:

-   `OPEN_BOOK`
-   `OPEN_CHAPTER`
-   `OPEN_VERSE`
-   `OPEN_VERSE_RANGE`
-   `READ_CURRENT_VERSE`
-   `READ_CURRENT_CHAPTER`
-   `NEXT_CHAPTER`
-   `PREVIOUS_CHAPTER`
-   `NEXT_VERSE`
-   `PREVIOUS_VERSE`
-   `PAUSE_AUDIO`
-   `RESUME_AUDIO`
-   `STOP_AUDIO`

Tamil examples:

-   "யோவான் மூன்றாம் அதிகாரம்"
-   "யோவான் 3:16 வாசி"
-   "சங்கீதம் இருபத்தி மூன்று"
-   "அடுத்த அதிகாரம்"
-   "முந்தைய அதிகாரம்"
-   "இந்த அதிகாரத்தை வாசி"
-   "நிறுத்து"
-   "தொடர்ந்து வாசி"

English examples:

-   "Open John chapter three."
-   "Read John three sixteen."
-   "Read Psalm twenty-three."
-   "Next chapter."
-   "Pause reading."
-   "Resume reading."

### Voice error handling

-   Never open an invalid reference.
-   Show the transcript and interpreted reference when confidence is
    low.
-   Allow the user to correct the reference.
-   Handle speech recognition returning Tamil words, English words,
    digits, or mixed output.
-   Handle unavailable speech recognition services gracefully.
-   Provide manual search as a fallback.
-   Explain when network connectivity is required by the selected speech
    recognition service.
-   Do not assume all Android devices have identical Tamil speech
    recognition support.

### Voice privacy

-   Request microphone permission only when the user invokes voice
    input.
-   Explain whether recognition is processed on-device or by a remote
    service.
-   Do not save raw recordings by default.
-   Do not send voice data to an AI service unless required, disclosed,
    and consented to.
-   Provide a clear cancel action.

## 5.4 Natural AI-generated Tamil audio

The application will use an AI text-to-speech provider to generate
natural Tamil narration from the verified Bible text.

Recommended workflow:

1.  Retrieve the exact verse or chapter from the local licensed Bible
    database.
2.  Send only the required text and voice configuration to the approved
    speech service.
3.  Receive generated audio.
4.  Validate the response and audio format.
5.  Store or cache the audio securely.
6.  Play through the application audio engine.
7.  Reuse cached audio when the same text, edition, voice, and
    generation version are requested again.

### Audio generation architecture

`Licensed Bible Text → Backend Audio Service → AI TTS Provider → Audio Validation → Object Storage/CDN → Android Media3 Player`

Do not expose provider API keys in the Android application. Generate
audio through a protected backend service.

### Audio requirements

-   Natural Tamil pronunciation.
-   Consistent voice identity and reading style.
-   Clear punctuation and verse transitions.
-   Correct pronunciation of Bible names where supported.
-   Configurable speech rate.
-   Stable audio playback.
-   Retry and error handling.
-   Cache generated files to control cost and latency.
-   Respect provider commercial-use and generated-audio terms.

### Verse-level playback

There are two possible implementation approaches:

**Approach A -- Generate each verse separately** - Easy to request one
verse. - More generation requests and file-management overhead. - May
sound less natural when moving between verses.

**Approach B -- Generate a complete chapter** - More natural continuous
narration. - Efficient for chapter playback. - Individual verse playback
requires timestamps or separate verse generation.

**Recommended MVP:** Generate chapter audio and maintain verse timing
metadata where practical. Also support individual verse generation for
direct verse requests. Do not claim precise verse highlighting unless
timing data has been created and validated.

### AI voice quality validation

Create a Tamil pronunciation test set containing:

-   All 66 book names.
-   Common Biblical names.
-   Place names.
-   Long Tamil words.
-   Numbers and verse references.
-   Punctuation and quotations.
-   Frequently read passages.
-   Words that speech engines commonly mispronounce.

Have Tamil-speaking reviewers evaluate pronunciation, clarity, pace,
naturalness, and theological/name accuracy before launch.

### Provider evaluation

Evaluate current providers using a proof of concept rather than choosing
only by marketing claims. Compare:

-   Tamil language and voice support.
-   Naturalness and pronunciation.
-   Commercial application rights.
-   Data retention and privacy terms.
-   Audio format and quality.
-   API latency.
-   Cost per character or minute.
-   Rate limits.
-   Voice consistency.
-   Ability to cache and redistribute generated audio.
-   Whether generated audio may be stored and served to users.

Keep the TTS provider behind an interface so it can be replaced without
rewriting the Android player.

## 5.5 Audio player

Use AndroidX Media3/ExoPlayer.

Required:

-   Play, pause, resume, stop.
-   Seek.
-   Playback speed.
-   Previous/next verse where supported.
-   Previous/next chapter.
-   Background playback.
-   Media notification.
-   Lock-screen controls.
-   Audio focus handling.
-   Headphone/Bluetooth controls.
-   Sleep timer.
-   Network retry.
-   Cache management.
-   Playback state restoration.

## 5.6 Search

MVP search should support:

-   Bible reference search.
-   Tamil keyword search.
-   English keyword search.
-   Search within a selected book.
-   Search within Old or New Testament.
-   Exact phrase search where supported.
-   Search result snippets with references.
-   Offline search over the installed Bible edition.

Use indexed local search for offline content. Do not require an AI model
for basic Scripture search.

## 5.7 Personal library

-   Bookmarks.
-   Highlights with selectable colors.
-   Personal notes linked to a reference.
-   Reading history.
-   Last-read position.
-   Optional export/backup in a future release.

Keep notes private by default. If cloud backup is added, explain what is
synchronized and protect data in transit and at rest.

## 5.8 Daily engagement

-   Verse of the day.
-   User-configurable reminder.
-   Basic reading plans.
-   Reading progress.
-   Daily reading completion.
-   Notification controls.

Notifications must be opt-in or clearly configurable. Avoid excessive
reminders.

## 5.9 Verse sharing

-   Copy verse text and reference.
-   Share as plain text.
-   Generate a verse image using bundled templates.
-   Preserve exact Scripture text.
-   Include translation attribution where required by the license.
-   Use Tamil-compatible fonts with appropriate font licensing.

AI-generated backgrounds may be introduced later. The image-generation
process must never rewrite or paraphrase the Scripture text.

------------------------------------------------------------------------

# 6. UI/UX and Navigation

## 6.1 Main navigation

Use five primary destinations:

1.  **முகப்பு / Home**
2.  **வேதாகமம் / Bible**
3.  **கேட்க / Listen**
4.  **தேடல் / Search** or **ஆய்வு / Study**
5.  **எனது நூலகம் / My Library**

The exact Tamil labels should be reviewed by native Tamil users before
release.

A microphone action should be easy to access from Home and Bible
screens.

## 6.2 Home screen

Suggested content:

-   Greeting.
-   Verse of the Day.
-   Continue Reading.
-   Quick Bible reference search.
-   Voice command button.
-   Continue listening.
-   Today's reading plan.
-   Recently opened passages.

## 6.3 Bible screen

-   Old Testament and New Testament sections.
-   Book selector.
-   Chapter selector.
-   Clear reading typography.
-   Translation selector if more than one licensed edition is installed.
-   Audio action.
-   Verse selection actions.
-   Bookmark/highlight/note actions.

## 6.4 Listen screen

-   Current book and chapter.
-   Current verse, where known.
-   Play/pause.
-   Seek bar.
-   Playback speed.
-   Previous/next.
-   Sleep timer.
-   Download/cache state.

## 6.5 Study/Search screen

For MVP, focus on search. AI study assistant can be added in a later
release.

## 6.6 My Library screen

-   Bookmarks.
-   Highlights.
-   Notes.
-   Reading history.
-   Reading plans.
-   Audio downloads/cache.
-   Settings.

## 6.7 Accessibility and Tamil typography

-   Verify Tamil glyph shaping on supported Android versions.
-   Use properly licensed Tamil fonts where custom fonts are needed.
-   Support dynamic font sizing.
-   Maintain adequate contrast.
-   Support TalkBack semantics.
-   Use accessible touch targets.
-   Avoid clipping Tamil vowel signs and combining marks.
-   Test long verse wrapping and mixed Tamil/English text.
-   Test on small and large screens.

------------------------------------------------------------------------

# 7. Recommended Technology Stack

## 7.1 Android

  -----------------------------------------------------------------------
  Layer                               Technology
  ----------------------------------- -----------------------------------
  Language                            Kotlin

  UI                                  Jetpack Compose

  Design system                       Material 3

  Architecture                        Clean Architecture + MVVM

  Navigation                          Navigation Compose

  Dependency injection                Hilt

  Local database                      Room

  Preferences                         DataStore

  Networking                          Retrofit + OkHttp

  Async                               Coroutines + Flow

  Audio                               AndroidX Media3

  Speech input                        Android SpeechRecognizer, with a
                                      replaceable recognition adapter

  Text-to-speech                      Backend AI TTS for primary audio;
                                      Android TTS only as an optional
                                      fallback

  Background work                     WorkManager

  Secure local storage                Android Keystore-backed solution

  Testing                             JUnit, MockK, Compose UI tests,
                                      instrumented tests
  -----------------------------------------------------------------------

Do not assume Android's built-in TextToSpeech will provide the desired
natural Tamil voice on every device. The primary experience is the
selected AI-generated Tamil voice. Native Android TTS may be offered as
an optional fallback only after device and locale testing.

## 7.2 Backend

A backend is recommended for AI audio generation, user accounts, cloud
sync, remote configuration, and future AI study services.

  -----------------------------------------------------------------------
  Layer                               Technology
  ----------------------------------- -----------------------------------
  Language                            Java

  Framework                           Spring Boot

  API                                 REST

  Database                            PostgreSQL

  Cache                               Redis, only if justified

  Object storage                      AWS S3 or compatible storage

  Authentication                      Firebase Authentication or another
                                      selected identity provider

  Push notifications                  Firebase Cloud Messaging

  AI speech                           Provider adapter for selected Tamil
                                      TTS service

  API documentation                   OpenAPI/Swagger

  Observability                       Structured logs and error
                                      monitoring
  -----------------------------------------------------------------------

Keep the Bible reading engine independent of backend availability.

## 7.3 DevOps

-   Git repository.
-   GitLab CI/CD.
-   Automated formatting and linting.
-   Unit tests.
-   Android build pipeline.
-   Backend build and test pipeline.
-   Secret management through CI/CD variables or a secret manager.
-   Internal testing track before public Play Store release.
-   Release signing handled securely; never commit signing keys.

------------------------------------------------------------------------

# 8. High-Level Architecture

``` text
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
   User/Sync APIs       Audio Service        Future AI Study
        |                   |                   |
   PostgreSQL          AI TTS Provider       Scripture Retrieval
        |                   |
        |               Audio Storage
        |                   |
        +-------------------+-------------------+
```

## 8.1 Architectural rules

-   UI must not access Room or network clients directly.
-   ViewModels call domain use cases.
-   Repositories abstract local and remote data.
-   Local Bible content is the source for displayed Scripture.
-   Backend services must not become a runtime dependency for opening an
    installed Bible chapter.
-   Voice parsing must be a testable domain component.
-   Audio provider integration must be hidden behind an interface.
-   API keys and provider credentials must never be embedded in the APK.
-   Use dependency inversion so providers can be replaced.

------------------------------------------------------------------------

# 9. Suggested Android Project Structure

``` text
TamilBible/
├── android/
│   ├── app/
│   ├── core/
│   │   ├── common/
│   │   ├── designsystem/
│   │   ├── database/
│   │   ├── network/
│   │   ├── navigation/
│   │   └── testing/
│   ├── domain/
│   │   ├── model/
│   │   ├── repository/
│   │   └── usecase/
│   ├── data/
│   │   ├── bible/
│   │   ├── preferences/
│   │   ├── audio/
│   │   └── user/
│   └── feature/
│       ├── home/
│       ├── bible/
│       ├── search/
│       ├── voice/
│       ├── audio/
│       ├── library/
│       ├── readingplan/
│       └── settings/
│
├── backend/
│   ├── api/
│   ├── auth/
│   ├── audio/
│   ├── sync/
│   ├── notification/
│   └── common/
│
├── database/
│   ├── schema/
│   ├── migrations/
│   └── seed/
│
├── documentation/
│   ├── PRD.md
│   ├── MARKET_RESEARCH.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── API_SPECIFICATION.md
│   ├── VOICE_SPECIFICATION.md
│   ├── AUDIO_SPECIFICATION.md
│   ├── UI_UX.md
│   ├── SECURITY_PRIVACY.md
│   ├── TEST_STRATEGY.md
│   └── RELEASE_PLAN.md
│
├── .gitignore
└── README.md
```

This is a suggested modular structure. Antigravity should first validate
the module boundaries and Gradle configuration, then create the actual
project.

------------------------------------------------------------------------

# 10. Bible Content and Database Design

## 10.1 Content licensing is a release blocker

The phrase "common contemporary Tamil Bible edition" does not identify a
specific translation or grant distribution rights.

Before importing content, identify the exact edition and obtain written
confirmation that the intended use is permitted.

Confirm rights for:

-   Displaying the text in a commercial Android app.
-   Offline storage and redistribution.
-   Search indexing.
-   Verse copying and sharing.
-   Use as input to AI-generated speech.
-   Storing and distributing generated audio.
-   Use in promotional images.
-   Any AI study or retrieval workflow.

Do not scrape another Bible app, website, or database. Do not assume
that publicly viewable text is public domain.

Store the edition name, publisher, copyright notice, license terms, and
attribution requirements as metadata.

## 10.2 Bible data model

Suggested entities:

### `bible_versions`

-   `id`
-   `code`
-   `display_name_ta`
-   `display_name_en`
-   `publisher`
-   `copyright_notice`
-   `license_reference`
-   `is_default`
-   `created_at`

### `bible_books`

-   `id`
-   `canonical_order`
-   `osis_id` or stable canonical identifier
-   `name_ta`
-   `name_en`
-   `testament`
-   `chapter_count`

### `bible_book_aliases`

-   `id`
-   `book_id`
-   `alias`
-   `language`
-   `alias_type`

### `bible_chapters`

-   `id`
-   `version_id`
-   `book_id`
-   `chapter_number`
-   `verse_count`

### `bible_verses`

-   `id`
-   `version_id`
-   `book_id`
-   `chapter_number`
-   `verse_number`
-   `verse_text`

Add a unique constraint on
`(version_id, book_id, chapter_number, verse_number)`.

### `audio_assets`

-   `id`
-   `version_id`
-   `book_id`
-   `chapter_number`
-   `voice_id`
-   `generation_version`
-   `audio_uri`
-   `format`
-   `duration_ms`
-   `status`
-   `created_at`

### `audio_verse_timings`

-   `id`
-   `audio_asset_id`
-   `verse_number`
-   `start_ms`
-   `end_ms`

### User data tables

-   `user_profiles`
-   `user_bookmarks`
-   `user_highlights`
-   `user_notes`
-   `user_reading_history`
-   `reading_plans`
-   `user_reading_progress`
-   `user_audio_preferences`

Use stable canonical book identifiers so aliases and translations map to
the same book.

## 10.3 Offline packaging

-   Package the licensed Bible database or a signed content bundle with
    the app.
-   Validate database integrity on first launch.
-   Support future content updates through versioned migrations or
    signed content packs.
-   Do not download Bible content from an unverified endpoint.
-   Ensure a failed update cannot corrupt the currently installed Bible
    database.

------------------------------------------------------------------------

# 11. Voice Reference Parsing Design

## 11.1 Parsing stages

1.  Capture speech.
2.  Receive transcript.
3.  Normalize Unicode and whitespace.
4.  Normalize Tamil and Arabic numerals.
5.  Normalize known book aliases.
6.  Identify navigation intent.
7.  Parse book, chapter, verse, and range.
8.  Resolve canonical book identifier.
9.  Validate against installed Bible edition.
10. Determine confidence.
11. Navigate or ask for confirmation.

## 11.2 Suggested internal command model

``` json
{
  "intent": "OPEN_VERSE",
  "bookId": "JHN",
  "chapter": 3,
  "startVerse": 16,
  "endVerse": 16,
  "inputLanguage": "ta",
  "confidence": 0.96
}
```

This is an internal application model, not a requirement to expose raw
speech transcripts to a server.

## 11.3 Validation rules

-   Book must exist in the selected edition.
-   Chapter must be within the book's chapter count.
-   Verse must exist in that chapter.
-   End verse must not be less than start verse.
-   Verse ranges must not exceed chapter boundaries unless cross-chapter
    ranges are explicitly supported.
-   Ambiguous references require user confirmation.
-   Invalid references must return a helpful error and preserve the
    current reading position.

## 11.4 Voice test matrix

Test at minimum:

-   Tamil-only speech.
-   English-only speech.
-   Mixed Tamil and English.
-   Quiet room.
-   Moderate background noise.
-   Different speaking speeds.
-   Common regional pronunciation differences.
-   Tamil numbers.
-   Arabic numerals.
-   Book abbreviations.
-   Similar-sounding book names.
-   Incorrect chapter and verse numbers.
-   Speech recognition timeout.
-   Microphone permission denied.
-   Offline device.
-   No speech recognition service available.

Create a curated, reviewed test corpus of at least 200 spoken references
before release. Record expected parsed references and measure
exact-match accuracy.

------------------------------------------------------------------------

# 12. AI Audio Service Design

## 12.1 Provider abstraction

Create an interface such as:

``` kotlin
interface TamilSpeechService {
    suspend fun generateSpeech(
        text: String,
        voiceId: String,
        speed: Float,
        format: AudioFormat
    ): GeneratedAudio
}
```

The actual provider implementation belongs in the backend, not the
Android app. The Kotlin interface above represents the client/domain
contract only if the app requests audio through the backend.

Backend components:

-   `AudioGenerationController`
-   `AudioGenerationService`
-   `SpeechProvider`
-   `AudioCacheService`
-   `AudioStorageService`
-   `AudioMetadataRepository`

## 12.2 Audio API examples

### Request chapter audio

`POST /api/v1/audio/generate`

``` json
{
  "bibleVersion": "TAMIL_CONTEMPORARY",
  "bookId": "JHN",
  "chapter": 3,
  "voiceId": "ta_voice_default",
  "speed": 1.0
}
```

### Response

``` json
{
  "status": "READY",
  "audioId": "audio_12345",
  "audioUrl": "short-lived-or-protected-audio-url",
  "durationMs": 184000,
  "format": "mp3",
  "verseTimingsAvailable": false
}
```

The example voice ID and URL are placeholders. The selected provider and
storage approach must be configured later.

## 12.3 Cost and performance controls

-   Cache by Bible edition, exact text hash, voice ID, speed, format,
    and generation version.
-   Do not regenerate identical content unnecessarily.
-   Generate chapter audio on demand or through a controlled
    pre-generation process.
-   Track generation requests, failures, duration, and cost.
-   Apply user and IP rate limits.
-   Set maximum text length.
-   Use queueing for large generation tasks.
-   Support retry with backoff.
-   Avoid generating the entire Bible audio library until quality,
    licensing, storage, and cost are proven.
-   Consider pre-generating frequently requested chapters after a
    successful pilot.

------------------------------------------------------------------------

# 13. API Specification -- Initial Scope

The MVP can operate mostly offline. APIs should be introduced only for
features that require a server.

Suggested endpoints:

  Method   Endpoint                           Purpose
  -------- ---------------------------------- -------------------------------
  GET      `/api/v1/health`                   Service health
  GET      `/api/v1/config`                   Remote configuration
  POST     `/api/v1/audio/generate`           Request audio generation
  GET      `/api/v1/audio/{audioId}`          Get audio metadata/status
  GET      `/api/v1/audio/{audioId}/stream`   Stream or retrieve audio
  POST     `/api/v1/sync`                     Future user data sync
  GET      `/api/v1/reading-plans`            Retrieve reading plans
  GET      `/api/v1/daily-verse`              Retrieve daily verse metadata

Use OpenAPI to document request/response models, error responses,
authentication requirements, and rate limits.

Do not create account, sync, or subscription APIs until those features
are in scope.

------------------------------------------------------------------------

# 14. Security, Privacy, and Compliance

-   Use HTTPS for all network communication.
-   Keep AI provider keys on the backend.
-   Store authentication tokens securely.
-   Apply authorization checks to every user-specific endpoint.
-   Validate all request data.
-   Rate-limit audio generation and future AI endpoints.
-   Do not log full personal notes or prayer content.
-   Do not store raw voice recordings by default.
-   Clearly disclose remote speech and AI processing.
-   Provide a privacy policy and terms of use.
-   Provide an account/data deletion path if accounts are introduced.
-   Follow Google Play policies for microphone permissions, data safety
    declarations, subscriptions, and user data.
-   Use only properly licensed Bible text, fonts, images, and audio.
-   Maintain a third-party dependency inventory.
-   Keep secrets out of source control and build artifacts.

------------------------------------------------------------------------

# 15. Testing Strategy and Acceptance Criteria

## 15.1 Bible content tests

-   Verify all expected books are present.
-   Verify chapter counts.
-   Verify verse counts against the licensed source.
-   Compare imported verse text against the source.
-   Detect missing, duplicated, or reordered verses.
-   Test Tamil Unicode integrity.
-   Verify translation attribution is displayed where required.

## 15.2 Voice tests

-   At least 200 reviewed reference utterances.
-   Measure exact book/chapter/verse match.
-   Test Tamil and English separately and mixed.
-   Validate uncertain speech prompts confirmation.
-   Confirm invalid references never navigate.
-   Test permission denied and service unavailable states.

Set an MVP target of at least 95% exact-match resolution on the curated
test set in supported test conditions. Treat this as a measured target,
not a guaranteed result.

## 15.3 Audio tests

-   Tamil pronunciation review by native speakers.
-   Compare generated speech across repeated requests.
-   Verify cache hits prevent unnecessary regeneration.
-   Verify playback continues with screen locked.
-   Test incoming calls and audio focus changes.
-   Test Bluetooth/headphones.
-   Test network loss during streaming.
-   Test playback speed.
-   Verify verse highlighting only when timing metadata is valid.

## 15.4 Offline tests

-   Fresh install and initial content availability.
-   Airplane mode reading.
-   Search offline.
-   Bookmark/highlight/note creation offline.
-   App restart and reading position restoration.
-   Interrupted content update recovery.

## 15.5 UI tests

-   Small and large screens.
-   Light and dark themes.
-   Tamil font rendering.
-   Long verses.
-   Accessibility and TalkBack.
-   Navigation and back-stack behavior.
-   Rotation and process recreation where supported.

## 15.6 Release acceptance criteria

MVP is ready for closed testing only when:

-   Licensed Bible content is approved for distribution.
-   All 66 books and content integrity checks pass.
-   Core reading works offline.
-   Tamil and English reference search work.
-   Voice navigation passes the agreed test threshold.
-   Invalid references are safely rejected.
-   AI Tamil audio quality is approved by Tamil reviewers.
-   Background playback and media controls work.
-   No critical or high-severity defects remain.
-   Privacy policy and Play Store disclosures are complete.

------------------------------------------------------------------------

# 16. Antigravity Development Workflow

Antigravity should be treated as the project workspace and AI
development environment. Do not ask it to generate the entire product in
one prompt.

## 16.1 Repository-first workflow

1.  Create a new Git repository named `tamil-bible-android`.
2.  Open the repository in Antigravity.
3.  Add this blueprint as `documentation/MASTER_BLUEPRINT.md`.
4.  Ask Antigravity to inspect the requirements and identify unresolved
    decisions.
5.  Generate the PRD, architecture, UI inventory, database design, and
    test plan.
6.  Review and approve the documents.
7.  Scaffold the Android project.
8.  Implement one vertical feature slice at a time.
9.  Run builds and tests after every meaningful change.
10. Commit each completed milestone.
11. Use a separate branch for larger features.
12. Do not allow the agent to overwrite approved architecture without
    explaining the change.

## 16.2 Antigravity project instructions

Create an `AGENTS.md` or project instruction file at the repository
root, if supported by the chosen Antigravity workflow. Include:

-   Product purpose and MVP scope.
-   Technology choices.
-   Architecture boundaries.
-   Coding conventions.
-   Build and test commands.
-   Content licensing restrictions.
-   Tamil localization requirements.
-   Voice and audio quality requirements.
-   Security requirements.
-   Rule to work in small, reviewable tasks.
-   Rule not to claim completion without running relevant tests.

## 16.3 Implementation milestones

### Milestone 0 -- Discovery and design

Deliver: - Current market research. - Product requirements. - Exact
Bible edition/licensing decision. - TTS provider evaluation plan. -
Speech recognition feasibility test plan. - Architecture and module
map. - Screen inventory and user flows. - Risk register.

Do not start production feature development until content licensing and
the initial technical feasibility risks are understood.

### Milestone 1 -- Android foundation

-   Create Kotlin/Compose project.
-   Configure Gradle and dependency management.
-   Set up Material 3 theme.
-   Add Tamil and English localization.
-   Set up navigation.
-   Add Hilt.
-   Add Room and DataStore.
-   Add unit/UI test foundations.
-   Configure Git and CI build.

**Exit criteria:** App builds, launches, navigates between placeholder
screens, and renders Tamil correctly.

### Milestone 2 -- Bible data and reading

-   Import approved sample content.
-   Validate database structure.
-   Build book and chapter selectors.
-   Build verse reader.
-   Implement last-read position.
-   Implement offline search.
-   Add content integrity tests.

**Exit criteria:** A user can read installed sample Bible content fully
offline. Expand to the full licensed edition only after import
validation.

### Milestone 3 -- Voice navigation

-   Build voice input screen and permission flow.
-   Implement transcript normalization.
-   Create Tamil/English book alias dictionary.
-   Implement reference parser.
-   Implement validation against Bible database.
-   Add confirmation UI.
-   Add navigation intents.
-   Build the 200-utterance test corpus.

**Exit criteria:** Voice references navigate correctly, uncertain
references request confirmation, and invalid references are rejected.

### Milestone 4 -- AI Tamil audio

-   Run TTS provider proof of concept.
-   Review voice quality with Tamil speakers.
-   Implement backend provider adapter.
-   Implement secure audio generation endpoint.
-   Add audio cache and storage.
-   Implement Media3 playback.
-   Add background playback and media controls.
-   Add playback error states.

**Exit criteria:** A selected verse and chapter can be generated,
cached, and played in natural Tamil with reliable controls.

### Milestone 5 -- Personal reading features

-   Bookmarks.
-   Highlights.
-   Notes.
-   Reading history.
-   Daily verse.
-   Basic reading plan.
-   Verse sharing.
-   Themes and font controls.

**Exit criteria:** Personal reading tools persist locally and work
offline.

### Milestone 6 -- Stabilization and release

-   Full regression testing.
-   Device compatibility testing.
-   Performance and battery testing.
-   Security review.
-   Privacy policy and Play Console declarations.
-   App icon, screenshots, store listing, and support contact.
-   Internal/closed testing.
-   Resolve tester feedback.
-   Production rollout.

**Exit criteria:** All release acceptance criteria pass and Play Store
review materials are complete.

------------------------------------------------------------------------

# 17. Antigravity Master Prompt

Use this as the first instruction in the Antigravity project. It is
intentionally a planning prompt: the agent must produce and review
documentation before generating the full application.

------------------------------------------------------------------------

## MASTER PROMPT -- TAMIL BIBLE ANDROID

You are acting as a Principal Android Architect, Kotlin Engineer,
Product Manager, UI/UX Designer, Backend Architect, QA Lead, and AI
Integration Engineer.

We are building a production-quality native Android application called
**Tamil Bible**.

Read `documentation/MASTER_BLUEPRINT.md` completely before taking
action.

### Product decisions already made

-   Platform: Android first.
-   Primary application language: Tamil.
-   Secondary application language: English.
-   Bible content: a commonly used contemporary Tamil Bible edition. The
    exact edition and written commercial distribution rights are not yet
    confirmed.
-   Audio: natural AI-generated Tamil voice.
-   Development environment: Antigravity.
-   Android stack: Kotlin, Jetpack Compose, Material 3, Clean
    Architecture, MVVM, Hilt, Room, DataStore, Coroutines, Retrofit, and
    AndroidX Media3.
-   Backend, where needed: Java Spring Boot, PostgreSQL, object storage,
    and a protected AI speech service.
-   Core reading must work offline.
-   Voice input must support Tamil and English Bible references.

### Non-negotiable engineering requirements

1.  Do not generate the entire application in one operation.
2.  Do not invent or fabricate Bible text.
3.  Do not scrape or redistribute copyrighted Bible content.
4.  Do not begin full Bible content integration until the exact edition
    and licensing rights are confirmed.
5.  Do not put AI provider API keys in the Android application.
6.  Do not rely on a backend connection for normal offline Bible
    reading.
7.  Keep voice recognition, reference parsing, validation, and
    navigation separate.
8.  Validate every Bible reference against the installed edition.
9.  Ask the user to confirm uncertain speech recognition results.
10. Do not claim Tamil speech or TTS support works until tested on
    actual devices and with native Tamil reviewers.
11. Use modular, maintainable code and meaningful names.
12. Write tests for business logic and critical UI flows.
13. Run the relevant build and tests before declaring a milestone
    complete.
14. Keep documentation synchronized with implementation.
15. Do not add unrequested dependencies or features without explaining
    their value.

### First task: planning only

Do not write production application code yet.

Inspect the blueprint and create these documents:

1.  `documentation/PRD.md`
2.  `documentation/MARKET_RESEARCH.md`
3.  `documentation/ARCHITECTURE.md`
4.  `documentation/DATABASE.md`
5.  `documentation/API_SPECIFICATION.md`
6.  `documentation/VOICE_SPECIFICATION.md`
7.  `documentation/AUDIO_SPECIFICATION.md`
8.  `documentation/UI_UX.md`
9.  `documentation/SECURITY_PRIVACY.md`
10. `documentation/TEST_STRATEGY.md`
11. `documentation/RELEASE_PLAN.md`
12. `documentation/RISK_REGISTER.md`

For market research, use current official Play Store/App Store listings
and current application information where available. Record the research
date and distinguish verified facts from assumptions. Do not copy
another application's proprietary assets or content.

For the voice feature, define a testable Tamil/English reference parser
and a curated test corpus. For AI audio, compare currently available TTS
providers for Tamil quality, commercial rights, privacy, latency, and
cost. Do not select a provider without a documented proof-of-concept
recommendation.

Identify decisions that block development, especially: - Exact Tamil
Bible edition and licensing. - AI TTS provider and voice rights. -
Speech recognition support and offline/online behavior. - Whether audio
is generated on demand or pre-generated. - Whether user accounts are
required for MVP.

After producing the documents, provide: - A summary of the proposed
architecture. - A list of unresolved decisions. - A phased
implementation plan. - The exact build/test strategy. - A recommendation
for the first coding milestone.

Stop and wait for approval before scaffolding or implementing production
features.

------------------------------------------------------------------------

# 18. Follow-up Antigravity Prompts

Use one prompt at a time after approving the planning deliverables.

## Prompt A -- Scaffold the Android project

Read the approved architecture and create only the Android project
foundation.

Implement: - Kotlin and Jetpack Compose. - Material 3. - Hilt. -
Navigation Compose. - Room. - DataStore. - Coroutines and Flow. - Unit
and Compose UI test setup. - Tamil and English localization structure. -
Basic five-destination navigation shell.

Do not implement Bible content, voice, audio, backend, or AI yet. Build
the project, run tests, and report the exact results.

## Prompt B -- Implement Bible reading

Implement the Bible data model, repository, Room database, book
selector, chapter selector, and reading screen based on the approved
schema.

Use only approved test fixtures until the licensed Bible content is
supplied. Do not invent sample Scripture and present it as authentic
Bible text. Clearly label any synthetic UI fixture as test data.

Implement offline reading, last-read position, and tests for navigation
and data integrity.

## Prompt C -- Implement Tamil/English voice navigation

Implement the voice input flow and reference parser based on
`VOICE_SPECIFICATION.md`.

Support Tamil and English book aliases, number normalization, chapter
and verse references, verse ranges, validation, and confirmation for
ambiguous results.

Keep speech recognition behind an interface. Do not assume all devices
support the same Tamil recognition behavior. Include permission
handling, cancellation, errors, and a manual search fallback.

Run the curated parser tests and report exact-match results.

## Prompt D -- Implement AI Tamil audio

Implement the backend audio-generation adapter and Android Media3 player
based on `AUDIO_SPECIFICATION.md`.

Keep provider credentials on the backend. Use a mock provider for
automated tests and a real provider only after configuration and
approval.

Implement audio caching, playback state, background playback,
notification controls, retry behavior, and audio focus handling.

Do not claim natural Tamil quality without human review of generated
samples.

## Prompt E -- Stabilize the MVP

Run unit tests, UI tests, lint, security checks, offline tests, voice
test corpus, and audio tests.

Fix critical defects. Produce a release-readiness report with: -
Completed requirements. - Incomplete requirements. - Test results. -
Known limitations. - Privacy and licensing blockers. - Device
compatibility results. - Recommended next steps.

Do not publish or upload a release build without explicit approval.

------------------------------------------------------------------------

# 19. Key Risks and Mitigations

  -----------------------------------------------------------------------
  Risk                    Impact                  Mitigation
  ----------------------- ----------------------- -----------------------
  Bible text rights       Release blocker         Confirm exact edition
  unavailable                                     and written rights
                                                  before import

  Tamil speech            Voice errors            Device testing, alias
  recognition varies by                           dictionary,
  device                                          confirmation UI, manual
                                                  fallback

  AI voice pronunciation  Poor listening          Provider proof of
  is unnatural            experience              concept and native
                                                  Tamil review

  AI audio costs grow     Operating cost          Caching, quotas,
                                                  on-demand generation,
                                                  cost monitoring

  Chapter audio lacks     Cannot highlight exact  Add validated timing
  verse timings           spoken verse            metadata or generate
                                                  verse-level audio

  Network unavailable     Voice/audio generation  Keep reading offline;
                          may be limited          clearly show
                                                  online-only feature
                                                  state

  Incorrect AI-generated  Serious trust issue     Retrieve Scripture from
  Scripture                                       licensed database;
                                                  never generate verse
                                                  text

  Tamil font rendering    Poor readability        Device matrix, Unicode
  defects                                         tests, licensed font
                                                  selection

  Provider terms change   Service disruption      Provider abstraction
                                                  and documented fallback

  User data exposure      Privacy harm            Minimize collection,
                                                  secure storage,
                                                  authorization, deletion
                                                  controls
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 20. Product Decisions Still to Confirm

The following are implementation decisions, not reasons to delay all
planning:

1.  **Exact Tamil Bible edition:** Identify the translation, publisher,
    and commercial app distribution rights.
2.  **AI voice provider:** Select after Tamil audio quality, commercial
    rights, privacy, and cost testing.
3.  **Speech recognition provider:** Validate Android device support and
    decide whether a cloud fallback is needed.
4.  **Audio generation strategy:** Start with on-demand generation and
    caching; evaluate chapter pre-generation after usage and cost
    measurements.
5.  **Accounts:** Keep basic Bible reading available without sign-in.
    Add optional accounts only when cloud sync or subscriptions are
    introduced.
6.  **Monetization:** Keep core Scripture reading free. Decide premium
    features and pricing after MVP validation.

------------------------------------------------------------------------

# 21. Definition of Success

The MVP should be considered successful when a Tamil-speaking user can:

1.  Open the app and read Scripture immediately.
2.  Read the installed Bible without internet.
3.  Find a passage by typing Tamil or English references.
4.  Speak a Tamil or English reference and reach the correct passage.
5.  Listen to the passage in a natural, understandable Tamil AI voice.
6.  Continue audio while using another app or with the screen locked.
7.  Save bookmarks, highlights, and notes.
8.  Return to the last reading location.
9.  Share a verse without accidental changes to the Scripture text.
10. Use the application confidently without needing to create an
    account.

**Product promise:** A simple, trustworthy Tamil Bible companion that
lets people read, speak, listen, and stay connected with Scripture.
