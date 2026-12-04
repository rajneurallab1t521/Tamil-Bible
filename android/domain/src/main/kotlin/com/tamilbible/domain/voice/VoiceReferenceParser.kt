package com.tamilbible.domain.voice

import java.text.Normalizer
import javax.inject.Inject

class VoiceReferenceParser @Inject constructor() {

    fun parse(rawTranscript: String): VoiceCommand? {
        val cleaned = Normalizer.normalize(rawTranscript, Normalizer.Form.NFC)
            .trim()
            .replace(Regex("[.?!'\"]"), " ")
            .replace(Regex("\\s+"), " ")
        if (cleaned.isBlank()) return null

        val hasTamil = cleaned.any { it in '\u0B80'..'\u0BFF' }
        val inputLanguage = if (hasTamil) "ta" else "en"

        // 1. Check standalone audio / relative navigation intents first
        detectControlIntent(cleaned, inputLanguage)?.let { return it }

        // 2. Normalize numbers (preserve "3:16" colon format)
        val normalized = NumberNormalizer.normalizeSpokenNumbers(cleaned)

        // 3. Match book alias (longest match first)
        val lowerNormalized = normalized.lowercase()
        val matched = BookAliasDictionary.sortedAliases.firstOrNull { (alias, _) ->
            containsTokenSequence(lowerNormalized, alias)
        } ?: return null

        val (matchedAlias, book) = matched
        val remainder = lowerNormalized
            .replaceFirst(matchedAlias, " ")
            .replace(Regex("\\b(open|read|chapter|verse|verses|to|அதிகாரம்|அதிகாரத்தை|வசனம்|வசனத்தை|வசனங்கள்|திற|வாசி|வாசிங்க|படி|வரை)\\b"), " ")
            .replace(":", " ")
            .replace("-", " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        val numbers = Regex("\\d+").findAll(remainder)
            .mapNotNull { it.value.toIntOrNull() }
            .toList()

        val isExactCanonical = matchedAlias == book.nameTa.lowercase() || matchedAlias == book.nameEn.lowercase()
        val baseConfidence = if (isExactCanonical) 0.95f else 0.88f

        return when (numbers.size) {
            0 -> VoiceCommand(
                intent = VoiceIntent.OPEN_BOOK,
                bookId = book.bookId,
                osisId = book.osisId,
                bookNameTa = book.nameTa,
                bookNameEn = book.nameEn,
                inputLanguage = inputLanguage,
                confidence = baseConfidence,
                rawTranscript = rawTranscript,
            )

            1 -> VoiceCommand(
                intent = VoiceIntent.OPEN_CHAPTER,
                bookId = book.bookId,
                osisId = book.osisId,
                bookNameTa = book.nameTa,
                bookNameEn = book.nameEn,
                chapter = numbers[0],
                inputLanguage = inputLanguage,
                confidence = baseConfidence,
                rawTranscript = rawTranscript,
            )

            2 -> VoiceCommand(
                intent = VoiceIntent.OPEN_VERSE,
                bookId = book.bookId,
                osisId = book.osisId,
                bookNameTa = book.nameTa,
                bookNameEn = book.nameEn,
                chapter = numbers[0],
                startVerse = numbers[1],
                endVerse = numbers[1],
                inputLanguage = inputLanguage,
                confidence = baseConfidence,
                rawTranscript = rawTranscript,
            )

            else -> VoiceCommand(
                intent = VoiceIntent.OPEN_VERSE_RANGE,
                bookId = book.bookId,
                osisId = book.osisId,
                bookNameTa = book.nameTa,
                bookNameEn = book.nameEn,
                chapter = numbers[0],
                startVerse = numbers[1],
                endVerse = numbers[2],
                inputLanguage = inputLanguage,
                confidence = baseConfidence,
                rawTranscript = rawTranscript,
            )
        }
    }

    private fun detectControlIntent(cleaned: String, lang: String): VoiceCommand? {
        val lower = cleaned.lowercase()
        val intent = when {
            lower.contains("அடுத்த அதிகாரம்") || lower.contains("next chapter") -> VoiceIntent.NEXT_CHAPTER
            lower.contains("முந்தைய அதிகாரம்") || lower.contains("previous chapter") -> VoiceIntent.PREVIOUS_CHAPTER
            lower.contains("அடுத்த வசனம்") || lower.contains("next verse") -> VoiceIntent.NEXT_VERSE
            lower.contains("முந்தைய வசனம்") || lower.contains("previous verse") -> VoiceIntent.PREVIOUS_VERSE
            lower.contains("இந்த அதிகாரத்தை வாசி") || lower.contains("read this chapter") -> VoiceIntent.READ_CURRENT_CHAPTER
            lower.contains("இந்த வசனத்தை வாசி") || lower.contains("read this verse") -> VoiceIntent.READ_CURRENT_VERSE
            lower.contains("தொடர்ந்து வாசி") || lower.contains("resume reading") -> VoiceIntent.RESUME_AUDIO
            lower.contains("நிறுத்து") || lower.contains("pause reading") -> VoiceIntent.PAUSE_AUDIO
            lower == "stop" || lower.contains("stop reading") -> VoiceIntent.STOP_AUDIO
            else -> null
        } ?: return null

        return VoiceCommand(
            intent = intent,
            inputLanguage = lang,
            confidence = 0.96f,
            rawTranscript = cleaned,
        )
    }

    private fun containsTokenSequence(text: String, alias: String): Boolean {
        val pattern = Regex("(^|\\s)${Regex.escape(alias)}(\\s|$|:)")
        return pattern.containsMatchIn(text)
    }
}
