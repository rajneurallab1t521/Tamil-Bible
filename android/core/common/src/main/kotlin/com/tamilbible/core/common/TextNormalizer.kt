package com.tamilbible.core.common

import java.text.Normalizer

/**
 * Normalizes Tamil or English text to Unicode NFC and collapses redundant whitespace.
 */
object TextNormalizer {
    fun normalizeNfc(input: String): String {
        val trimmed = input.trim().replace(Regex("\\s+"), " ")
        return Normalizer.normalize(trimmed, Normalizer.Form.NFC)
    }
}
