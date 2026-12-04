# Product Requirements Document (PRD) — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Platform:** Android (Native Kotlin + Jetpack Compose)  
**Primary Language:** Tamil (`ta`)  
**Secondary Language:** English (`en`)  
**Status:** Planning / Milestone 0 (Pending Licensing & Technical PoC Approvals)

---

## 1. Vision & Product Promise

Build a polished, reliable, offline-first Android Tamil Bible application that makes Scripture easy to read, find, listen to, study, and share.

**Defining Experience:**
> Speak a Bible reference in Tamil or English, open the correct passage, and listen to it in a natural AI-generated Tamil voice.

---

## 2. Target Audience & Personas

1. **Daily Tamil Readers:** Tamil-speaking Christians seeking a clean, distraction-free daily reading experience with Tamil-first UI and typography.
2. **Audio-First Listeners:** Users who prefer listening to chapters during commutes, chores, or rest with background playback.
3. **Voice-First Navigators:** Users (including older adults or busy churchgoers) who find speaking a Tamil or English reference faster than typing.
4. **Bilingual Readers:** Users comfortable switching between Tamil and English book names, references, and UI labels.
5. **Church Attendees:** Users who need to locate a Scripture passage within seconds during a service.

---

## 3. Product Principles

1. **Scripture Accuracy First:** Bible text must come strictly from a verified, licensed source—never AI-generated or paraphrased.
2. **Offline-First Reading:** Core Bible reading, search, bookmarks, highlights, and notes must work without an internet connection or user account.
3. **Tamil-First Experience:** Tamil Unicode rendering, book names, speech recognition, and voice output are primary requirements.
4. **Dependable Voice Navigation:** Support Tamil and English spoken references, validate against the installed edition, and prompt confirmation when confidence is uncertain.
5. **Natural Audio:** Deliver clear, natural AI Tamil narration via a protected backend service with caching and cost controls.
6. **Privacy by Design:** Do not retain raw voice recordings or log personal notes.
7. **No Unlicensed Content:** Confirm written commercial distribution rights for Bible text, fonts, and generated audio before public release.

---

## 4. Scope & Release Strategy

### 4.1 Release 1 — MVP

| Priority | Feature | Description |
| :--- | :--- | :--- |
| **P0** | **Tamil Bible Reading** | All 66 books (OT/NT), canonical order, offline reading, adjustable font size/line spacing, Light/Dark/Sepia themes. |
| **P0** | **Book/Chapter/Verse Navigation** | Fast selectors, next/previous chapter, last-read position persistence. |
| **P0** | **Tamil & English Reference Search** | Unified reference resolver + offline keyword/phrase search over installed edition. |
| **P0** | **Voice Navigation** | Tamil & English voice commands (`OPEN_BOOK`, `OPEN_CHAPTER`, `OPEN_VERSE`, `OPEN_VERSE_RANGE`, playback controls), validation, confirmation UI. |
| **P0** | **AI Tamil Audio** | Natural AI-generated Tamil audio for verses and chapters via protected backend service, cached for reuse. |
| **P0** | **Media3 Audio Player** | Play, pause, resume, stop, seek, speed control, background playback, lock-screen/notification controls, sleep timer, audio focus. |
| **P1** | **Personal Library** | Local bookmarks, multi-color highlights, private notes, reading history. |
| **P1** | **Daily Engagement** | Verse of the Day, basic reading plans, opt-in daily reminder notifications. |
| **P1** | **Verse Sharing** | Copy/share exact verse text + reference + attribution; bundled verse image templates. |
| **P1** | **Settings & Compliance** | Language toggle (Tamil/English), cache management, privacy policy, permissions explanations. |

### 4.2 Out of Scope for MVP (Deferred to Release 2 / 3)
- User accounts, authentication, and cloud sync (deferred to Release 2).
- AI Bible study assistant, chapter summaries, and topic search (Release 2).
- Cross-references, AI-generated verse backgrounds, multiple voice styles (Release 2).
- Prayer journal, Bible quizzes, church mode, subscriptions, iOS client (Release 3).

---

## 5. Functional Requirements Summary

### 5.1 Bible Reading Engine
- Display 66 books in canonical order separated into Old Testament (39) and New Testament (27).
- Render Tamil Unicode cleanly without clipping vowel signs (`உயிர்மெய்`) or combining marks.
- Support single and multi-verse selection for copy, share, highlight, bookmark, and note actions.
- Keep Scripture text visually distinct from any metadata or UI chrome.

### 5.2 Shared Bible Reference Resolver
- Used by both manual search and voice navigation.
- Supports canonical Tamil/English names, abbreviations, spoken forms, Tamil/Arabic numerals, spoken number words, chapter-only, single-verse, and verse-range references.
- Backed by an externalized, editable alias dictionary (`bible_book_aliases`).

### 5.3 Voice Navigation
- Pipeline: `Microphone → Speech Recognition → Transcript Normalization → Intent Detection → Reference Parsing → Validation → Confidence Decision → Navigation`.
- Never navigate to an invalid book/chapter/verse; show confirmation dialog on low confidence; provide manual search fallback.

### 5.4 Natural AI-Generated Tamil Audio
- Backend-mediated generation: `Licensed Bible Text → Backend Audio Service → AI TTS Provider → Validation → Object Storage/CDN → Android Media3 Player`.
- Chapter-level generation recommended for natural flow, with optional verse-level generation and validated verse timings.

---

## 6. Non-Functional Requirements

- **Offline Resilience:** 100% of core reading, local search, and personal library features operate in Airplane Mode.
- **Performance:** Cold launch to last-read chapter under 1.5s on mid-range Android devices; local FTS search under 150ms.
- **Security:** Zero AI provider keys or secrets in APK; HTTPS for all backend calls.
- **Accessibility:** TalkBack semantics, minimum 48dp touch targets, WCAG AA contrast in Light/Dark/Sepia modes, dynamic font scaling.

---

## 7. Release Acceptance Criteria

MVP is ready for closed testing only when:
1. Licensed Tamil Bible edition is confirmed and approved for commercial distribution.
2. All 66 books pass automated content integrity checks (book/chapter/verse counts and Unicode validation).
3. Core reading, search, and personal library work fully offline.
4. Voice navigation achieves ≥95% exact-match accuracy on the curated 200-utterance test corpus in supported conditions.
5. Invalid references are safely rejected without losing reading position.
6. AI Tamil audio pronunciation and naturalness are approved by native Tamil reviewers.
7. Background audio playback, media notifications, and audio focus behave reliably.
8. Privacy policy, Play Store Data Safety declarations, and attribution notices are complete.
