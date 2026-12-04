# Phased Implementation & Release Plan — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026

---

## 1. Milestone Roadmap

| Milestone | Focus | Key Deliverables | Exit Gate |
| :--- | :--- | :--- | :--- |
| **M0: Discovery & Design** | Planning & Risk Retirement | 12 `documentation/*.md` files, Play Store audit, Bible licensing confirmation, 4-provider Tamil TTS PoC | Licensing confirmed + planning docs approved |
| **M1: Android Foundation** | Project Scaffold | Multi-module Kotlin/Compose project, Material 3, Tamil/English localization, 5-tab Nav, Hilt, Room, DataStore, CI | App builds, launches, navigates 5 tabs, renders Tamil cleanly |
| **M2: Bible Data & Reading** | Offline Reader & Search | Schema, test fixture (then licensed DB), Book/Chapter picker, Verse reader, last-read position, FTS search | Full offline reading & search pass integrity tests |
| **M3: Voice Navigation** | Tamil/English Voice | `SpeechRecognitionAdapter`, normalizer, alias dictionary, parser, validator, confirmation UI, 200-utterance corpus | ≥95% corpus accuracy; invalid refs safely rejected |
| **M4: AI Tamil Audio** | Backend + Media3 | Spring Boot audio API, TTS adapter, S3 cache, Media3 player, background/lock-screen controls | Verse/chapter audio generated, cached, played & reviewed |
| **M5: Personal Library** | Retention & Sharing | Bookmarks, highlights, notes, history, Daily Verse, basic reading plans, verse sharing/images, themes/fonts | All personal tools persist locally offline |
| **M6: Stabilization & Release** | QA & Play Store | Regression, device matrix, security/privacy review, Play Console Data Safety, closed testing → production | Zero P0/P1 bugs; Play Store checklist 100% |

---

## 2. Rollout Strategy

1. **Internal Alpha:** Team + native Tamil theological/language reviewers (verify Scripture text, Tamil UI labels, and AI voice pronunciation).
2. **Closed Beta (Play Store Closed Testing):** 50–200 Tamil-speaking Android users across diverse OEMs (Samsung, Xiaomi, Pixel, OnePlus) to measure real-world `ta-IN` STT accuracy and audio streaming latency.
3. **Production Staged Rollout:** 10% → 25% → 50% → 100% with crash-free rate (≥ 99.5%) and TTS cost-per-DAU monitoring.
