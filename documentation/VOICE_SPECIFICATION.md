# Voice Navigation & Reference Parser Specification

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Supported Input Languages:** Tamil (`ta-IN`), English (`en-IN` / `en-US`), and mixed Tamil-English

---

## 1. Voice Pipeline Architecture

```text
Microphone
  → SpeechRecognitionAdapter (Android SpeechRecognizer / Test Double)
  → TranscriptNormalizer (Unicode NFC, whitespace, punctuation, number words)
  → IntentDetector (Navigation vs Audio Control)
  → BibleReferenceParser (Book alias matching + chapter/verse/range extraction)
  → ReferenceValidator (Check against installed Bible edition bounds)
  → ConfidenceEvaluator (High ≥ 0.85 → Navigate | Medium 0.55–0.84 → Confirm | Low < 0.55 → Retry/Manual)
  → Navigation / Audio Action
```

---

## 2. Supported MVP Intents

| Intent | Tamil Examples | English Examples |
| :--- | :--- | :--- |
| `OPEN_BOOK` | "யோவான் திற", "சங்கீதம்" | "Open John", "Psalms" |
| `OPEN_CHAPTER` | "யோவான் மூன்றாம் அதிகாரம்", "சங்கீதம் 23" | "Open John chapter three", "Psalm twenty-three" |
| `OPEN_VERSE` | "யோவான் 3:16", "ரோமர் எட்டு இருபத்தெட்டு" | "Read John three sixteen", "Romans 8:28" |
| `OPEN_VERSE_RANGE` | "யோவான் 3 16 முதல் 21 வரை" | "John 3:16 to 21" |
| `READ_CURRENT_CHAPTER` | "இந்த அதிகாரத்தை வாசி" | "Read this chapter" |
| `READ_CURRENT_VERSE` | "இந்த வசனத்தை வாசி" | "Read this verse" |
| `NEXT_CHAPTER` / `PREVIOUS_CHAPTER` | "அடுத்த அதிகாரம்", "முந்தைய அதிகாரம்" | "Next chapter", "Previous chapter" |
| `NEXT_VERSE` / `PREVIOUS_VERSE` | "அடுத்த வசனம்", "முந்தைய வசனம்" | "Next verse", "Previous verse" |
| `PAUSE_AUDIO` / `RESUME_AUDIO` / `STOP_AUDIO` | "நிறுத்து", "தொடர்ந்து வாசி" | "Pause reading", "Resume reading", "Stop" |

---

## 3. Transcript Normalization & Parsing Rules

1. **Unicode & Punctuation:** Normalize to Unicode `NFC`; strip trailing speech punctuation; normalize `:` / `.` / `-` separators.
2. **Number Normalization:**
   - **Tamil Cardinals & Ordinals:** `ஒன்று/முதலாம்`→1, `இரண்டு/இரண்டாம்`→2, `மூன்று/மூன்றாம்`→3, ..., `இருபத்தி மூன்று`→23, `நூற்றி பத்தொன்பது`→119, up to 150 (Psalms) and 176 (Psalm 119 verses).
   - **English Cardinals & Ordinals:** `one/first`→1, `twenty-three`→23, spoken pairs like `three sixteen`→`3:16`.
   - **Tamil Numerals:** `௧..௯` → Arabic digits `1..9`.
3. **Book Alias Resolution:**
   - Match against `bible_book_aliases` (canonical Tamil, canonical English, abbreviations like `யோவா`, `சங்`, `Jn`, `Ps`, common STT phonetic variants like `மத்தேயு`/`மத்தேயுவு`, `1 கொரிந்தியர்`/`முதலாம் கொரிந்தியர்`).
   - Longest-match-first so numbered books (`1 யோவான்`, `2 கொரிந்தியர்`) take precedence over unnumbered (`யோவான்`, `கொரிந்தியர்`).
4. **Internal Command Model:**
```json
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

---

## 4. Validation & Error Handling Rules

- **Strict Bounds Check:** Verify `bookId` exists in installed edition, `1 <= chapter <= book.chapterCount`, `1 <= startVerse <= chapter.verseCount`, and `endVerse >= startVerse`.
- **Never Navigate on Invalid Reference:** e.g., "John 25:1" or "Psalms 151" must return a clear Tamil/English error message and preserve the user's current reading position.
- **Ambiguity Confirmation:** If confidence is `0.55–0.84` (e.g., STT heard "யோவான்" vs "யோனா"), display a confirmation sheet showing the raw transcript and interpreted reference with **Open** / **Edit** / **Try Again** actions.
- **Offline / Unavailable STT:** Check `SpeechRecognizer.isOnDeviceRecognitionAvailable()`; if offline and no `ta-IN` pack is installed, inform the user clearly and focus the manual search bar.

---

## 5. Curated Voice Test Corpus Specification

Before Milestone 3 exit, maintain `core/testing/voice_corpus.json` with **≥ 200 reviewed utterances** covering:
- **Tamil-only (80):** Canonical, ordinal ("மூன்றாம் அதிகாரம் பதினாறாம் வசனம்"), colloquial/spoken numbers, numbered books ("ஒன்று பேதுரு").
- **English-only (50):** Standard, spoken pairs ("John three sixteen"), abbreviations.
- **Mixed Tamil-English (30):** e.g., "John 3 பதினாறாம் வசனம்", "சங்கீதம் twenty three".
- **Audio Control Intents (20):** Play, pause, resume, stop, next/previous chapter.
- **Negative / Invalid / Ambiguous Cases (20):** Out-of-range chapters/verses, homophones ("யோவான்" vs "யோனா"), empty/noise transcripts.

**MVP Target:** ≥ 95% exact-match `(intent, bookId, chapter, startVerse, endVerse)` accuracy on valid corpus items; 100% rejection rate on invalid references.
