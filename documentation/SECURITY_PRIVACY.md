# Security, Privacy & Compliance Specification

**Document Version:** 1.0  
**Date:** November 30, 2026

---

## 1. Security Controls

1. **Zero Embedded Secrets:** No TTS API keys, S3 credentials, or backend secrets may be placed in the Android APK, `BuildConfig`, or Git history.
2. **Transport Security:** Enforce HTTPS/TLS 1.2+ (`network_security_config.xml` disabling cleartext traffic in release builds).
3. **Backend Hardening:**
   - Validate all incoming payloads (OSIS book IDs, chapter bounds, speed ranges).
   - Rate-limit `/api/v1/audio/generate` per IP and per installation/app-attestation token to prevent TTS billing abuse.
   - Serve audio via short-lived signed URLs from private S3 buckets.
4. **Local Data & Integrity:**
   - Validate pre-packaged Bible SQLite database checksum on first launch.
   - Store any future auth tokens using Android Keystore-backed encrypted storage.
5. **Supply Chain:** Maintain a third-party dependency license inventory and keep Android/Spring dependencies patched.

---

## 2. Privacy & Voice Data Handling

1. **Just-in-Time Microphone Permission:** Request `RECORD_AUDIO` only when the user taps the microphone button, preceded by a clear Tamil/English rationale.
2. **No Voice Recording Retention:** Raw audio is never saved to disk or uploaded to our backend by default.
3. **Speech Recognition Disclosure:** Clearly inform users in Settings and the Privacy Policy whether speech recognition uses on-device Android STT or Google/device remote speech services.
4. **Private Personal Notes:** Bookmarks, highlights, and notes stay strictly on-device in MVP. Never log user note text or search queries in crash reports or analytics.
5. **Opt-In Notifications:** Daily verse reminders are opt-in and easily configurable.

---

## 3. Content Licensing & Play Store Compliance

- **Bible Text & Audio Rights:** Written commercial distribution agreement required before importing full Tamil Bible text or serving AI-generated audio of that text.
- **Fonts & Assets:** Verify Open Font License (OFL) or commercial license for any bundled Tamil fonts and verse image templates.
- **Play Store Declarations:** Complete Data Safety form accurately (Microphone usage for voice navigation; crash diagnostics if enabled), host a public Privacy Policy URL, and include required Scripture copyright/attribution notices in Settings and shared verses.
