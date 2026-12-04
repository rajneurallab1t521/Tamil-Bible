# Tamil Bible — iOS Application Complete Specification, Feature Guide & Edge Cases

**Document Version:** 1.0  
**Date:** December 4, 2026  
**Target Platform:** iOS 17.0+ (iPhone & iPad)  
**UI Framework:** SwiftUI  
**Language:** Swift 5.10 / Swift 6  
**Primary Focus:** Offline-first 1957 Tamil Bible, **Retinitis Pigmentosa (RP) & Visual Impairment Accessibility**, Tamil/English Voice & Audio Reading

---

## 1. Executive Summary & Feature Parity with Android

This document specifies the complete iOS implementation of **Tamil Bible**, incorporating **100% feature parity** with the verified Android build plus all accessibility and UX refinements:

1. **100% Offline 66-Book Tamil Bible (1957 Public Domain):** Bundled `tamil_bible_1957.json` (66 books, 1,189 chapters, 31,102 verses) seeded into local SQLite + FTS5 on first launch.
2. **Accessibility-First Defaults (Retinitis Pigmentosa):**
   - Default Theme: **Night Dark** (`DARK`)
   - Default Voice: **Male** (`MALE`)
   - Default Reader Font Size: **`40pt`** (range `14pt`–`40pt`)
   - Default Bold Scripture Text: **`true`**
   - Default Search Page Size: **`XXL`** (scale options: `XS`, `S`, `M`, `L`, `XL`, `XXL`, `XXXL`)
   - Default Background Reading: **`false`** (stops automatically on leaving Bible, changing chapters, or backgrounding the app; user-configurable in Settings)
3. **5-Tab Bottom Navigation (`TabView`):**
   - **Home** (`முகப்பு`)
   - **Bible** (`வேதாகமம்`)
   - **Search** (`தேடல்`) — 4-button responsive grid (`BOOK`, `CHAPTER`, `VERSE`, `GO TO VERSE`) with `XS`–`XXXL` scaling
   - **My Library** (`எனது நூலகம்`) — Saved (Bookmarks, Notes, History) & Reading Plans
   - **Settings** (`அமைப்புகள்`) — Voice/Audio controls, Speed, Sleep Timer, Background toggle, 7 Color Themes, Font Style, Bold Text, Font Size, Search Page Size
4. **1-Tap Direct English Voice Navigation:** Floating Mic button immediately listens in English (`en-US`), resolves the book/chapter/verse, navigates to `Bible`, and starts reading aloud—no intermediate modal or text box.
5. **Gesture-Driven & Chunked Audio Playback:**
   - **Swipe Right** on any verse → reads that verse aloud.
   - **Swipe Left** on any verse → stops playback.
   - **Chapter Audio Controls:** Speaker icon changes to **Pause / Continue toggle** + **Stop** button (`Stop` resets to Verse 1; `Pause`/`Continue` resumes from the exact paused verse).
   - **Bookmarked Verses:** Highlighted in **Red (`#D32F2F`)** in the Bible reader.

---

## 2. Recommended iOS Technology Stack & Architecture

| Layer | Technology | Notes |
| :--- | :--- | :--- |
| **UI** | SwiftUI (iOS 17+) | `@Observable` ViewModels, `TabView`, `NavigationStack` |
| **Architecture** | Clean Architecture + MVVM | Domain (pure Swift), Data, Core, Feature modules (Swift Packages) |
| **Local Database** | SQLite via **GRDB.swift** (or SQLite.swift) + **FTS5** | Sub-100ms offline FTS5 search + transactional bulk seeding of 31,102 verses |
| **Preferences** | `UserDefaults` / `@AppStorage` wrapped in `UserPreferencesRepository` | Reactive `AsyncStream` / `Combine` publisher |
| **On-Device Audio (Primary Offline)** | `AVSpeechSynthesizer` (`ta-IN`) + `AVAudioSession` | Chunked verse-by-verse `AVSpeechUtterance` queue with `pauseSpeaking`/`continueSpeaking`/`stopSpeaking` |
| **Remote AI Audio (Optional Online)** | `URLSession` + `AVPlayer` + `MPNowPlayingInfoCenter` | Activated only when backend URL is configured and online; falls back to `AVSpeechSynthesizer` |
| **Voice Input (STT)** | `SFSpeechRecognizer(locale: Locale(identifier: "en-US"))` + `AVAudioEngine` | 1-tap listening, live partial transcript banner, automatic navigation |
| **Sharing & Clipboard** | `ShareLink` / `UIActivityViewController` + `UIPasteboard` | Preserves exact Scripture text + reference + edition attribution |
| **Testing** | XCTest / Swift Testing (`@Test`) | Parser corpus, repository/DB integrity, ViewModel state tests |

---

## 3. Complete Screen-by-Screen Feature Specification

### 3.1 App Shell & Bottom Navigation (`TabView`)
- **5 Tabs:**
  1. **Home** (`house.fill`)
  2. **Bible** (`book.fill`)
  3. **Search** (`magnifyingglass`)
  4. **My Library** (`bookmark.fill`)
  5. **Settings** (`gearshape.fill`)
- **Floating Microphone Button:** Visible on **Home**, **Bible**, and **Search** tabs (`bottom-trailing` overlay above tab bar).
- **Audio Auto-Stop Rules (when `allowBackgroundAudio == false`):**
  - Switching away from the `Bible` tab to `Home`, `Search`, `My Library`, or `Settings` → immediately calls `stopAudio()`.
  - Changing chapters (`Next` / `Previous` / Picker) → immediately calls `stopAudio()` (except when triggered by Voice Search auto-play or Accessible Picker auto-play).
  - App enters background (`scenePhase == .background` or `.inactive` -> `.background`) → immediately calls `stopAudio()`.

---

### 3.2 Home Screen (`HomeView`)
- **Header:** `"வணக்கம் / Welcome"` + `"தமிழ் வேதாகமம் (1957) — 100% Offline"`.
- **Verse of the Day Card:** Loads actual **John 3:16** (`யோவான் 3:16`) from the local SQLite database; button **"Read Chapter"** opens John 3 in `Bible`.
- **Continue Reading Card:** Shows `lastBookId` & `lastChapterNumber` from preferences; **"Continue"** opens that exact passage.
- **Active Reading Plan Card:** Displays `நற்செய்தி 3-நாள் வாசிப்புத் திட்டம்` progress bar (`completedDays / totalDays`).

---

### 3.3 Bible Reader Screen (`BibleView`)
- **Top Control Bar:**
  - **Previous Chapter (`<`)** button (disabled at Genesis 1).
  - **Book & Chapter Picker Pill (`யோவான் 3 ▾`)**: Opens a modal sheet with **OT / NT tabs** and a **Chapter Grid** (`GridItem(.adaptive(minimum: 72))`, `lineLimit(1)`, `minimumScaleFactor(0.8)` so 2- and 3-digit numbers like `23` and `150` never wrap onto two lines).
  - **Accessible Picker Icon (`magnifyingglass`)**: Navigates to the full-screen **Retinitis Pigmentosa Accessible Passage Picker**.
  - **Audio Controls:**
    - When idle: **Speaker icon** (`speaker.wave.2.fill`) → starts reading the whole chapter.
    - When playing or paused: **Pause/Play toggle** (`pause.fill` / `play.fill`) + **Stop** (`stop.fill`).
  - **Next Chapter (`>`)** button (disabled at Revelation 22).
- **Chapter Header Row:**
  - Displays `"யோவான் (John) — 3"` + **"Read Chapter"** button (or **Pause/Continue + Stop** buttons when active).
- **Verse List (`ScrollViewReader` + `LazyVStack`):**
  - Automatically scrolls to `targetVerse` when navigated from **Search**, **Voice**, or **Accessible Picker**.
  - **Typography:** Uses user's `fontSize` (`14pt`–`40pt`, default `40pt`), `fontFamily` (`Clean Sans`, `Classic Serif`, `Fixed Mono`), `isBoldText` (default `true`), and `lineSpacing` (`fontSize * 0.5`) to prevent clipping Tamil vowel signs (`உயிர்மெய்`).
  - **Bookmarked Verses:** Verse number **and** verse text render in **Red (`#D32F2F`)**.
  - **Highlighted Verses:** Soft `0.35` alpha background tint (`#FFF59D`, `#A5D6A7`, `#90CAF9`, `#F48FB1`).
  - **Directional Swipe Gestures on Every Verse:**
    - **Swipe Right (`translation.width > 60`)**: Immediately reads that individual verse aloud (`"யோவான் அதிகாரம் 3 வசனம் 16. <verseText>"`).
    - **Swipe Left (`translation.width < -60`)**: Immediately stops audio playback.
  - **Tap Any Verse:** Opens Verse Action Sheet:
    - **"வாசி / Read This Verse"** button
    - **4 Highlight Color Circles + Clear**
    - **Bookmark** toggle (icon turns red when bookmarked)
    - **Add Note** (modal alert/sheet saving offline note)
    - **Copy** & **Share** (formatted as `"<verseText>\n— <bookTa> <ch>:<v> (<editionName>)"`)

---

### 3.4 Retinitis Pigmentosa (RP) Accessible Passage Picker (`AccessiblePassagePickerView`)
Launched from the top-bar Search icon on `BibleView`. Hides the bottom `TabView` for distraction-free tunnel-vision ergonomics:
- **Color Palette:** Pure Black (`#000000`) background, Dark Surface (`#141414`), High-Contrast Bright Yellow (`#FFD600`) borders & headers, Pure White (`#FFFFFF`) text.
- **4 Guided Steps** with a large `56pt+` **BACK** button at top-left:
  1. **Select Testament:** 2 giant centered buttons (`NEW TESTAMENT / புதிய ஏற்பாடு`, `OLD TESTAMENT / பழைய ஏற்பாடு`).
  2. **Select Book:** Single-column `84pt` tall buttons (`22pt` bold English + `18pt` Tamil).
  3. **Select Chapter:** 3-column grid of `72pt` tall buttons (`26pt` extra-bold, `lineLimit(1)`).
  4. **Select Verse:** Giant yellow **"READ WHOLE CHAPTER"** button + 3-column grid of `72pt` verse buttons.
- **On Selection:** Navigates back to `BibleView`, scrolls to the verse, and automatically starts reading from that verse (or whole chapter).

---

### 3.5 Search Screen (`SearchView` — 4 Huge Buttons + Responsive Grid)
Designed for zero typing friction:
- **4 Main Buttons** (`RoundedCorner(8)` rectangular shape, **not** pill/circle):
  1. **1. BOOK** → opens full-screen OT/NT Book selector
  2. **2. CHAPTER** → opens full-screen Chapter grid
  3. **3. VERSE** → opens full-screen Verse grid
  4. **4. GO TO VERSE** → navigates to `BibleView` scrolled to `<Book> <Chapter>:<Verse>` **without** starting audio
- **Responsive Layout Rules (driven by `SearchScaleSize` in Settings):**
  - **`XS`, `S`:** **4 buttons in 1 row** (`84pt` / `104pt` height, `12pt`–`14pt` values); `4` columns in Chapter/Verse grids.
  - **`M`, `L`:** **2 buttons each in 2 rows (2×2 grid)** (`130pt` / `165pt` height, `18pt`–`22pt` values); `3` columns in Chapter/Verse grids.
  - **`XL`, `XXL` (Default), `XXXL`:** **1 full-width button per row (4 rows)** (`116pt` / `140pt` / `170pt` height, `26pt` / `30pt` / `36pt` values); `3` columns for `XL`, **`2` columns** for `XXL`/`XXXL` so 3-digit numbers stay huge and single-line.

---

### 3.6 My Library (`LibraryView`)
2 sub-tabs:
- **Saved:** Bookmarks list, Personal Notes list (with delete option), and Recent Reading History (last 30 opened chapters). Tapping any item opens it in `BibleView`.
- **Plans:** `நற்செய்தி 3-நாள் வாசிப்புத் திட்டம்` (3-Day Gospel Starter Plan) with day completion checkboxes and chapter navigation.

---

### 3.7 Settings (`SettingsView` — 5th Bottom Tab)
- **Voice & Audio:**
  - Active track title + **Play/Pause** and **Stop** buttons (when active).
  - **Voice Gender:** `Female (பெண்)` / `Male (ஆண்)` (Default: **Male**).
  - **Playback Speed:** `0.75x`, `1.0x`, `1.25x`, `1.5x` (Default: `1.0x`).
  - **Sleep Timer:** `Off`, `15m`, `30m`, `60m`.
  - **Allow Background Reading:** Toggle (Default: **OFF**).
- **Color Theme (7 Themes):**
  - `Classic Light`, `Night Dark` (Default), `Warm Sepia`, `Ocean Blue`, `Forest Green`, `Royal Purple`, `Warm Rose`.
- **Typography & Search Size:**
  - **Reader Font Size Slider:** `14pt`–`40pt` (Default: **`40pt`**).
  - **Font Style:** `Clean Sans`, `Classic Serif`, `Fixed Mono`.
  - **Bold Scripture Text:** Toggle (Default: **ON**).
  - **Search Page Size:** `XS`, `S`, `M`, `L`, `XL`, `XXL` (Default), `XXXL`.

---

## 4. Data & Offline Database Schema (SQLite + FTS5)

Seeded once from `tamil_bible_1957.json` in a single transaction on first launch:
- `bible_versions` (`id`, `code`, `display_name_ta`, `display_name_en`, `publisher`, `copyright_notice`, `is_default`)
- `bible_books` (`id`, `canonical_order`, `osis_id`, `name_ta`, `name_en`, `testament`, `chapter_count`) — 66 rows
- `bible_book_aliases` (`id`, `book_id`, `alias`, `language`, `alias_type`)
- `bible_chapters` (`id`, `version_id`, `book_id`, `chapter_number`, `verse_count`) — 1,189 rows
- `bible_verses` (`id`, `version_id`, `book_id`, `chapter_number`, `verse_number`, `verse_text`) — 31,102 rows
- `bible_verses_fts` (FTS5 virtual table linked to `bible_verses`)
- `user_bookmarks`, `user_highlights`, `user_notes`, `user_reading_history`, `reading_plans`, `reading_plan_days`

---

## 5. Comprehensive Edge Cases & Mitigation Matrix

### 5.1 Offline Database & Seeding Edge Cases
| Edge Case | Expected Behavior / Mitigation |
| :--- | :--- |
| **App killed mid-seeding on first launch** | Wrap all 31,102 inserts in a single SQLite transaction (`BEGIN IMMEDIATE ... COMMIT`). Check `COUNT(*) FROM bible_books == 66` before skipping seed; if `< 66`, wipe partial seed and re-seed cleanly. |
| **Memory spike parsing 12.9 MB JSON** | Stream or decode in background `Task.detached(priority: .userInitiated)` using `JSONDecoder` / `InputStream` and show a clean loading spinner on `BibleView` until seeding completes (`~0.5–1.5s`). |
| **Tamil Unicode combining mark mismatches** | Normalize all seeded text and search/voice inputs to Unicode **NFC** (`precomposedStringWithCanonicalMapping`). |
| **App update adds new tables/columns** | Use versioned GRDB `DatabaseMigrator` migrations; never drop `user_bookmarks`, `user_highlights`, or `user_notes`. |

### 5.2 Audio & `AVSpeechSynthesizer` Edge Cases
| Edge Case | Expected Behavior / Mitigation |
| :--- | :--- |
| **`ta-IN` voice not installed on iOS device** | Check `AVSpeechSynthesisVoice.speechVoices().filter { $0.language.starts(with: "ta") }`. If empty, show a clear, friendly alert guiding the user to **iOS Settings → Accessibility → Spoken Content → Voices → Tamil** to download a Tamil voice. |
| **Male vs Female voice unavailable** | On iOS, inspect `voice.gender == .male` / `.female` (available iOS 13+). If only one Tamil voice is installed, apply `utterance.pitchMultiplier` (`0.85` for Male, `1.05` for Female) so the difference remains audible. |
| **Long chapters (e.g., Psalm 119 — 176 verses)** | Enqueue **one `AVSpeechUtterance` per verse** (never concatenate an entire chapter into one giant string) and track `currentChunkIndex` in `didStart(_ utterance:)` so memory stays flat and Pause/Resume works at verse granularity. |
| **`pauseSpeaking` vs `stopSpeaking` race condition** | When pausing, set `isPaused = true` and call `synthesizer.pauseSpeaking(at: .word)` (or cancel queue while preserving `currentChunkIndex`). On `Stop`, reset `currentChunkIndex = 0`, `isPaused = false`, `isPlaying = false`. |
| **Phone call / Siri / Alarm interruption** | Observe `AVAudioSession.interruptionNotification`. On `.began`, pause playback; on `.ended`, resume only if `allowBackgroundAudio == true` and `.shouldResume` flag is set. |
| **Headphones / Bluetooth disconnected** | Observe `AVAudioSession.routeChangeNotification` for `.oldDeviceUnavailable` and automatically pause playback so audio doesn't blare from the speaker unexpectedly. |
| **Hardware Silent/Mute switch on iPhone** | Configure `AVAudioSession.sharedInstance().setCategory(.playback, mode: .spokenAudio)` so Scripture audio plays even when the iPhone side mute switch is on. |
| **User changes Speed or Voice Gender mid-chapter** | Persist new preference immediately; apply to the next utterance or restart from `currentChunkIndex` with updated rate/voice. |

### 5.3 Voice Search (`SFSpeechRecognizer`) Edge Cases
| Edge Case | Expected Behavior / Mitigation |
| :--- | :--- |
| **Microphone or Speech Recognition permission denied** | Check both `AVAudioApplication.requestRecordPermission` (iOS 17+) and `SFSpeechRecognizer.requestAuthorization`. If either is denied, show an inline banner/toast with a button to open iOS App Settings; never crash. |
| **Device is offline & on-device English STT unavailable** | Check `speechRecognizer.supportsOnDeviceRecognition`. If offline and unsupported, catch recognition error cleanly and display `"Offline voice search unavailable — use the Search tab."` |
| **User taps Mic while audio is reading** | Immediately call `stopAudio()` before activating `AVAudioEngine` input tap so the microphone doesn't record the app's own TTS output! |
| **Spoken book name collisions ("John" vs "1 John")** | Match `BookAliasDictionary` longest-alias-first (`"1 john"`, `"first john"` before `"john"`). |
| **Spoken numbers & homophones ("John three sixteen", "Psalm twenty-three", "to" vs "two")** | Normalize `"to"`/`"too"` when in number position if needed, support `"chapter"`, `"verse"`, `"to"` ranges (`"John 3 16 to 21"`), and validate bounds against `bible_books` / `bible_chapters`. |
| **Invalid spoken reference (e.g., "John 25:1" or "Psalms 151")** | `ReferenceValidator` rejects out-of-range chapters/verses, shows a brief error banner, and **preserves the user's current reading position**. |
| **Speech timeout / silence** | Stop `AVAudioEngine` and `SFSpeechAudioBufferRecognitionRequest` cleanly after a 5-second silence timer or on second tap of the Mic button. |

### 5.4 Gestures, UI & Retinitis Pigmentosa Accessibility Edge Cases
| Edge Case | Expected Behavior / Mitigation |
| :--- | :--- |
| **Horizontal swipe vs vertical scroll conflict in `BibleView`** | Use a `DragGesture(minimumDistance: 30)` where horizontal activation only triggers if `abs(value.translation.width) > abs(value.translation.height) * 1.5` so normal vertical scrolling never accidentally triggers verse audio! |
| **Rapidly swiping multiple verses right** | Each swipe-right stops the previous utterance and immediately starts the newly swiped verse (`stopSpeaking(at: .immediate)` before speaking). |
| **2- and 3-digit numbers wrapping in grids (e.g., `150`)** | Set `.lineLimit(1)` and `.minimumScaleFactor(0.7)` on all chapter/verse number `Text` views and ensure `GridItem` width ≥ `72pt` (or `2` columns for `XXL`/`XXXL`). |
| **Tamil vowel signs (`ி`, `ீ`, `ு`, `ூ`) clipping at `40pt` bold** | Set explicit `.lineSpacing(fontSize * 0.45)` and vertical padding (`6pt`) on every verse row. |
| **iPhone SE (small screen) vs iPhone Pro Max vs iPad** | Wrap `SearchView` main layout in `ScrollView` fallback for `XXXL` on small 4.7" screens so buttons never clip off-screen; cap maximum button height proportionally on compact heights. |
| **VoiceOver compatibility** | Provide explicit `.accessibilityLabel` for every verse (`"Verse 16: ..."`), bookmarked status (`"Bookmarked"`), and gesture hint (`"Swipe right to listen, double tap for options"`). |
| **iOS `Info.plist` Privacy Keys** | Must include `NSMicrophoneUsageDescription` and `NSSpeechRecognitionUsageDescription` with clear Tamil/English explanations—missing either causes an immediate crash on permission request. |

---

## 6. Recommended iOS Implementation Phases

1. **Phase 1 — Foundation:** Xcode project / Swift Package modules, GRDB + FTS5 setup, `tamil_bible_1957.json` seeder + 66-book integrity unit test, `UserPreferencesRepository` (with `DARK`, `MALE`, `40pt`, `XXL` defaults), 7 `Theme` definitions, 5-tab shell.
2. **Phase 2 — Reader & Library:** `BibleView` (`ScrollViewReader`, red bookmarks, highlights, notes, copy/share, `40pt` bold Tamil typography), `HomeView`, `LibraryView` (Bookmarks, Notes, History, 3-day Reading Plan).
3. **Phase 3 — Accessibility Pickers & Search:** `SearchView` (4 rectangular `RoundedCorner(8)` buttons + `XS`–`XXXL` responsive grid) and `AccessiblePassagePickerView` (pure black/yellow RP step-by-step picker).
4. **Phase 4 — Audio & 1-Tap Voice:** `AVSpeechSynthesizer` chunked reader (Pause/Continue/Stop, Male/Female, Speed, Sleep Timer, Swipe Right/Left, auto-stop lifecycle rules) + `SFSpeechRecognizer` 1-tap English voice navigation.
5. **Phase 5 — Hardware QA:** Test on physical iPhone (silent switch, Bluetooth, incoming call, VoiceOver, `ta-IN` voice download flow, and RP contrast review).
