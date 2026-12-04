package com.tamilbible.domain.voice

import com.tamilbible.domain.repository.BibleRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ReferenceValidator @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend fun validate(
        command: VoiceCommand?,
        versionId: Int,
        speechConfidence: Float? = null,
    ): ValidationResult {
        if (command == null) {
            return ValidationResult.Invalid(
                reason = "Could not recognize a Bible reference.",
                rawTranscript = "",
            )
        }

        // Control intents don't carry a book/chapter reference
        if (command.bookId == null) {
            return ValidationResult.Valid(command, ConfidenceDecision.NAVIGATE)
        }

        val book = bibleRepository.getBookById(command.bookId)
            ?: return ValidationResult.Invalid(
                reason = "${command.bookNameEn ?: "Book"} is not available in the installed edition.",
                rawTranscript = command.rawTranscript,
            )

        val chapter = command.chapter
        if (chapter != null && (chapter < 1 || chapter > book.chapterCount)) {
            return ValidationResult.Invalid(
                reason = "${book.nameEn} has ${book.chapterCount} chapters (requested chapter $chapter).",
                rawTranscript = command.rawTranscript,
            )
        }

        val startVerse = command.startVerse
        val endVerse = command.endVerse
        if (startVerse != null && chapter != null) {
            val verses = bibleRepository.observeChapterVerses(versionId, book.id, chapter).first()
            val maxVerse = verses.maxOfOrNull { it.verseNumber } ?: 0
            if (startVerse < 1 || startVerse > maxVerse) {
                return ValidationResult.Invalid(
                    reason = "${book.nameEn} $chapter does not have verse $startVerse.",
                    rawTranscript = command.rawTranscript,
                )
            }
            if (endVerse != null && (endVerse < startVerse || endVerse > maxVerse)) {
                return ValidationResult.Invalid(
                    reason = "Invalid verse range $startVerse–$endVerse in ${book.nameEn} $chapter.",
                    rawTranscript = command.rawTranscript,
                )
            }
        }

        val effectiveConfidence = if (speechConfidence != null && speechConfidence in 0f..1f) {
            minOf(command.confidence, speechConfidence)
        } else {
            command.confidence
        }

        val decision = when {
            effectiveConfidence >= 0.85f -> ConfidenceDecision.NAVIGATE
            effectiveConfidence >= 0.55f -> ConfidenceDecision.CONFIRM
            else -> ConfidenceDecision.REJECT
        }

        return if (decision == ConfidenceDecision.REJECT) {
            ValidationResult.Invalid(
                reason = "Low recognition confidence. Please try again or search manually.",
                rawTranscript = command.rawTranscript,
            )
        } else {
            ValidationResult.Valid(
                command = command.copy(confidence = effectiveConfidence),
                decision = decision,
            )
        }
    }
}
