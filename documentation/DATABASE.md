# Database Design — Tamil Bible Android

**Document Version:** 1.0  
**Date:** November 30, 2026  
**Local Engine:** SQLite via Android Room (+ FTS4/FTS5 for offline search)  
**Backend Engine:** PostgreSQL (for audio metadata, caching, and future sync)

---

## 1. Core Principles

1. **Stable Canonical Identifiers:** Every book uses a canonical `osis_id` (e.g., `GEN`, `PSA`, `JHN`, `REV`) and `canonical_order` (1–66) so Tamil/English aliases, audio assets, and user notes remain translation-agnostic.
2. **Data Integrity:** Enforce unique constraints on `(version_id, book_id, chapter_number, verse_number)` and validate checksums/row counts on first launch.
3. **Safe Updates:** Bible content updates use versioned Room migrations or atomic staged file replacement so an interrupted update never corrupts the active database.

---

## 2. Local Room Schema (Android)

### 2.1 Scripture Content Tables

#### `bible_versions`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK` | Internal version ID |
| `code` | `TEXT` | `UNIQUE, NOT NULL` | e.g., `TAMIL_CONTEMPORARY` |
| `display_name_ta` | `TEXT` | `NOT NULL` | Tamil edition name |
| `display_name_en` | `TEXT` | `NOT NULL` | English edition name |
| `publisher` | `TEXT` | `NOT NULL` | Rights holder |
| `copyright_notice` | `TEXT` | `NOT NULL` | Required attribution text |
| `license_reference` | `TEXT` | `NOT NULL` | Internal license record ID |
| `is_default` | `INTEGER` | `NOT NULL` | Boolean flag (0/1) |
| `created_at` | `INTEGER` | `NOT NULL` | Epoch millis |

#### `bible_books`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK` | 1..66 |
| `canonical_order` | `INTEGER` | `UNIQUE, NOT NULL` | 1..66 |
| `osis_id` | `TEXT` | `UNIQUE, NOT NULL` | e.g., `JHN`, `PSA` |
| `name_ta` | `TEXT` | `NOT NULL` | Canonical Tamil name |
| `name_en` | `TEXT` | `NOT NULL` | Canonical English name |
| `testament` | `TEXT` | `NOT NULL` | `OT` or `NT` |
| `chapter_count` | `INTEGER` | `NOT NULL` | Total chapters in book |

#### `bible_book_aliases`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK, AUTOINCREMENT` | |
| `book_id` | `INTEGER` | `FK -> bible_books(id)` | Indexed |
| `alias` | `TEXT` | `NOT NULL` | Normalized lowercase/Tamil form |
| `language` | `TEXT` | `NOT NULL` | `ta` or `en` |
| `alias_type` | `TEXT` | `NOT NULL` | `canonical`, `abbr`, `spoken`, `phonetic` |

#### `bible_chapters`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK, AUTOINCREMENT` | |
| `version_id` | `INTEGER` | `FK -> bible_versions(id)` | |
| `book_id` | `INTEGER` | `FK -> bible_books(id)` | |
| `chapter_number` | `INTEGER` | `NOT NULL` | 1-based |
| `verse_count` | `INTEGER` | `NOT NULL` | Exact verse count |

*Unique index:* `(version_id, book_id, chapter_number)`

#### `bible_verses`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK, AUTOINCREMENT` | |
| `version_id` | `INTEGER` | `FK -> bible_versions(id)` | |
| `book_id` | `INTEGER` | `FK -> bible_books(id)` | |
| `chapter_number` | `INTEGER` | `NOT NULL` | |
| `verse_number` | `INTEGER` | `NOT NULL` | |
| `verse_text` | `TEXT` | `NOT NULL` | Exact licensed UTF-8 Tamil text |

*Unique index:* `(version_id, book_id, chapter_number, verse_number)`

#### `bible_verses_fts` (Room `@Fts4`)
Virtual FTS table indexing `verse_text` linked to `bible_verses(id)` for sub-150ms offline keyword and phrase search.

---

### 2.2 Audio Cache Tables (Local)

#### `audio_assets`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PK` | Backend `audioId` |
| `version_id` | `INTEGER` | `NOT NULL` | |
| `book_id` | `INTEGER` | `NOT NULL` | |
| `chapter_number` | `INTEGER` | `NOT NULL` | |
| `verse_number` | `INTEGER` | `NULLABLE` | `NULL` for full chapter audio |
| `voice_id` | `TEXT` | `NOT NULL` | |
| `generation_version` | `TEXT` | `NOT NULL` | Tracks TTS model/prompt version |
| `local_file_path` | `TEXT` | `NULLABLE` | Path in app cache if downloaded |
| `remote_url` | `TEXT` | `NULLABLE` | Last signed URL |
| `format` | `TEXT` | `NOT NULL` | `mp3` / `aac` |
| `duration_ms` | `INTEGER` | `NOT NULL` | |
| `status` | `TEXT` | `NOT NULL` | `READY`, `DOWNLOADING`, `CACHED`, `FAILED` |
| `created_at` | `INTEGER` | `NOT NULL` | |

#### `audio_verse_timings`
| Column | Type | Constraints | Notes |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PK, AUTOINCREMENT` | |
| `audio_asset_id` | `TEXT` | `FK -> audio_assets(id)` | Cascade delete |
| `verse_number` | `INTEGER` | `NOT NULL` | |
| `start_ms` | `INTEGER` | `NOT NULL` | |
| `end_ms` | `INTEGER` | `NOT NULL` | |

---

### 2.3 Personal Library & Engagement Tables (Local)

- `user_bookmarks` (`id`, `version_id`, `book_id`, `chapter_number`, `verse_number`, `created_at`)
- `user_highlights` (`id`, `version_id`, `book_id`, `chapter_number`, `verse_number`, `color_hex`, `created_at`, `updated_at`)
- `user_notes` (`id`, `version_id`, `book_id`, `chapter_number`, `start_verse`, `end_verse`, `note_text`, `created_at`, `updated_at`)
- `user_reading_history` (`id`, `version_id`, `book_id`, `chapter_number`, `verse_number`, `opened_at`)
- `reading_plans` (`id`, `title_ta`, `title_en`, `description_ta`, `description_en`, `total_days`)
- `reading_plan_items` (`id`, `plan_id`, `day_number`, `book_id`, `start_chapter`, `end_chapter`)
- `user_reading_progress` (`id`, `plan_id`, `day_number`, `is_completed`, `completed_at`)

*Note:* `user_profiles` and cloud sync metadata columns (`sync_status`, `remote_id`, `deleted_at`) are reserved for Release 2.

---

## 3. Offline Packaging & Integrity Verification

1. Pre-populate a signed SQLite asset (`seed/tamil_bible_v1.db`) once the licensed Bible edition is approved.
2. On first launch, copy/open via Room `createFromAsset()` and verify:
   - Expected `bible_versions` metadata & checksum.
   - Total book count = 66, expected chapter count = 1,189, and expected verse count matching the licensed source.
3. Until licensing is confirmed, Milestone 1–2 development uses a clearly labeled synthetic/public-domain test fixture (`is_test_fixture = true`).
