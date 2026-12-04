# API Specification — Tamil Bible Backend (Initial MVP Scope)

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Base URL:** `https://api.tamilbible.example/api/v1` (HTTPS required)  
**Contract Format:** REST + JSON (documented via OpenAPI 3.0 / Swagger)

> [!IMPORTANT]
> Core Bible reading, search, bookmarks, highlights, and notes are 100% offline. Backend APIs exist **only** for features requiring server mediation (primarily AI Tamil audio generation and optional remote configuration). Account, sync, and subscription endpoints are **out of scope for MVP**.

---

## 1. Common Headers & Conventions

- **Headers:**
  - `Content-Type: application/json`
  - `X-App-Version: <semver>`
  - `X-Client-Platform: android`
  - `Accept-Language: ta | en`
- **Standard Error Response:**
```json
{
  "error": {
    "code": "RATE_LIMIT_EXCEEDED",
    "message": "Too many audio generation requests. Please try again shortly.",
    "requestId": "req_9f82a1",
    "retryAfterSeconds": 30
  }
}
```
- **Rate Limiting:** Applied per IP and per installation/app-attestation token on all `/audio/*` endpoints.

---

## 2. MVP Endpoints

### 2.1 `GET /api/v1/health`
Service health check for load balancers and monitoring.
- **Response `200 OK`:**
```json
{
  "status": "UP",
  "timestamp": "2026-11-30T21:55:00Z"
}
```

### 2.2 `GET /api/v1/config`
Remote configuration for feature flags, minimum supported app version, and active voice IDs.
- **Response `200 OK`:**
```json
{
  "minSupportedAndroidVersionCode": 1,
  "defaultVoiceId": "ta_voice_default",
  "availableVoices": [
    {
      "voiceId": "ta_voice_default",
      "displayNameTa": "இயற்கை தமிழ் குரல்",
      "displayNameEn": "Natural Tamil Voice",
      "gender": "FEMALE"
    }
  ],
  "audioGenerationEnabled": true
}
```

### 2.3 `POST /api/v1/audio/generate`
Requests chapter or single-verse Tamil audio. Returns cached audio immediately if `(bibleVersion, bookId, chapter, verseRange, voiceId, speed, textHash, generationVersion)` already exists.
- **Request:**
```json
{
  "bibleVersion": "TAMIL_CONTEMPORARY",
  "bookId": "JHN",
  "chapter": 3,
  "verseNumber": null,
  "voiceId": "ta_voice_default",
  "speed": 1.0,
  "format": "mp3"
}
```
- **Validation Rules:** `bookId` must be valid OSIS ID; `chapter >= 1`; `speed` in `[0.75, 1.5]`; `format` in `["mp3", "aac"]`.
- **Response `200 OK` (Cache Hit / Ready) or `202 Accepted` (Queued):**
```json
{
  "status": "READY",
  "audioId": "audio_jhn_3_ta_default_v1",
  "audioUrl": "https://cdn.tamilbible.example/signed/audio_jhn_3.mp3?token=...",
  "expiresAt": "2026-12-01T03:55:00Z",
  "durationMs": 184000,
  "format": "mp3",
  "verseTimingsAvailable": false
}
```

### 2.4 `GET /api/v1/audio/{audioId}`
Polls status or refreshes a short-lived signed URL for an existing `audioId`.
- **Response `200 OK`:** Same schema as `/audio/generate`. Returns `status: "PROCESSING" | "READY" | "FAILED"`.

### 2.5 `GET /api/v1/audio/{audioId}/stream`
Redirects (`302`) or streams audio bytes with `Accept-Ranges: bytes` support for Media3 seeking.

### 2.6 `GET /api/v1/daily-verse`
Optional endpoint to fetch curated Verse of the Day metadata (falls back to bundled offline schedule when offline).

### 2.7 `GET /api/v1/reading-plans`
Optional endpoint to fetch updated reading plan definitions (MVP ships with bundled offline plans).

---

## 3. Deferred Endpoints (Release 2+)
- `POST /api/v1/sync` (bookmarks, highlights, notes, reading progress)
- `POST /api/v1/auth/*`
- `POST /api/v1/study/ask` (grounded AI Bible assistant)
