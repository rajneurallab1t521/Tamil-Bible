package com.tamilbible.domain.voice

enum class VoiceIntent {
    OPEN_BOOK,
    OPEN_CHAPTER,
    OPEN_VERSE,
    OPEN_VERSE_RANGE,
    READ_CURRENT_CHAPTER,
    READ_CURRENT_VERSE,
    NEXT_CHAPTER,
    PREVIOUS_CHAPTER,
    NEXT_VERSE,
    PREVIOUS_VERSE,
    PAUSE_AUDIO,
    RESUME_AUDIO,
    STOP_AUDIO,
}

enum class ConfidenceDecision {
    NAVIGATE, // >= 0.85
    CONFIRM,  // 0.55 .. 0.84
    REJECT,   // < 0.55 or invalid bounds
}

data class VoiceCommand(
    val intent: VoiceIntent,
    val bookId: Int? = null,
    val osisId: String? = null,
    val bookNameTa: String? = null,
    val bookNameEn: String? = null,
    val chapter: Int? = null,
    val startVerse: Int? = null,
    val endVerse: Int? = null,
    val inputLanguage: String = "ta",
    val confidence: Float = 0f,
    val rawTranscript: String = "",
)

sealed class ValidationResult {
    data class Valid(
        val command: VoiceCommand,
        val decision: ConfidenceDecision,
    ) : ValidationResult()

    data class Invalid(
        val reason: String,
        val rawTranscript: String,
    ) : ValidationResult()
}
