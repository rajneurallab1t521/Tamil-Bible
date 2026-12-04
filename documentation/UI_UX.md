# UI/UX & Accessibility Specification — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Design System:** Material 3 (Jetpack Compose)  
**Languages:** Tamil (Primary) & English (Secondary)

---

## 1. Information Architecture (5-Destination Bottom Navigation)

| Destination | Tamil Label | English Label | Primary Purpose |
| :--- | :--- | :--- | :--- |
| **Home** | முகப்பு | Home | Daily verse, Continue Reading, Continue Listening, Quick Search, Mic CTA, Today's Plan |
| **Bible** | வேதாகமம் | Bible | OT/NT Book & Chapter selector, Verse reader, Audio trigger, Verse selection toolbar |
| **Listen** | கேட்க | Listen | Full-screen Media3 player, speed, sleep timer, chapter queue, cache status |
| **Search** | தேடல் | Search | Reference lookup + offline keyword search across Book / OT / NT |
| **My Library** | எனது நூலகம் | My Library | Bookmarks, Highlights, Notes, Reading History, Reading Plans, Audio Cache, Settings |

*(Note: Native Tamil speakers should review final Tamil navigation labels before public launch.)*

---

## 2. Core Screen Inventory & Flows

1. **Home Screen (`HomeScreen`):**
   - Time-aware Tamil/English greeting.
   - Prominent **Mic / Voice Command** button + quick reference search bar.
   - **Verse of the Day** card (with Share & Open in Bible actions).
   - **Continue Reading** & **Continue Listening** cards.
   - **Today's Reading Plan** progress card.
2. **Bible Reader (`BibleScreen`):**
   - Top bar: `[Book Chapter ▼]` picker pill, Translation badge, Listen (Audio) icon, Mic icon, Text settings (`Aa`).
   - Clean vertical verse list with subtle verse numbers; tapping/long-pressing verses opens a bottom action bar: **Listen from here**, **Highlight** (4–5 soft colors), **Bookmark**, **Note**, **Copy**, **Share / Create Image**.
   - Bottom/edge Previous & Next chapter navigation.
3. **Voice Input Sheet (`VoiceSheet`):**
   - Explains microphone permission before prompting.
   - Animated listening indicator, live partial transcript (if available), Cancel button.
   - **Confirmation State:** When confidence is medium, displays `"Did you mean: யோவான் 3:16 (John 3:16)?"` with **Open**, **Edit**, and **Retry** buttons.
4. **Listen Screen (`ListenScreen`) + Persistent Mini-Player:**
   - Mini-player bar docked above bottom navigation when audio is active.
   - Full screen: Book/Chapter title, voice label, scrubbable seek bar, Play/Pause, -10s/+10s, Prev/Next chapter, Speed (`0.75x–1.5x`), Sleep Timer, Offline Cache toggle.
5. **Verse Image Creator (`VerseShareSheet`):**
   - 3–5 bundled, high-contrast typography templates; preserves exact Scripture text + reference + translation attribution.

---

## 3. Tamil Typography & Accessibility

- **Themes:** Light, Dark (OLED-friendly), and Sepia (warm paper) with WCAG AA (≥ 4.5:1) text contrast.
- **Tamil Font & Shaping:**
  - Use a properly licensed Tamil-compatible font (e.g., Noto Sans Tamil / Noto Serif Tamil under OFL—verify license before bundling).
  - Generous line height (`1.5x–1.7x` of font size) and vertical padding so Tamil vowel signs (`உயிர்மெய்` ascenders/descenders like `ி`, `ீ`, `ு`, `ூ`) never clip.
- **Accessibility:**
  - Dynamic font scaling (`14sp` to `28sp` reader setting + system font scale respect).
  - Minimum `48dp × 48dp` touch targets on all buttons and verse actions.
  - Complete TalkBack `contentDescription` semantics in both Tamil and English.
