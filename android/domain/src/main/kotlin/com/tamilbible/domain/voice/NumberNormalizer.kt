package com.tamilbible.domain.voice

/**
 * Converts Tamil numerals (௧..௯), Tamil spoken cardinals/ordinals,
 * and English spoken cardinals/ordinals into Arabic digit tokens.
 */
object NumberNormalizer {

    private val tamilDigits = mapOf(
        '௦' to '0', '௧' to '1', '௨' to '2', '௩' to '3', '௪' to '4',
        '௫' to '5', '௬' to '6', '௭' to '7', '௮' to '8', '௯' to '9',
    )

    private val englishUnits = mapOf(
        "one" to 1, "first" to 1,
        "two" to 2, "second" to 2,
        "three" to 3, "third" to 3,
        "four" to 4, "fourth" to 4,
        "five" to 5, "fifth" to 5,
        "six" to 6, "sixth" to 6,
        "seven" to 7, "seventh" to 7,
        "eight" to 8, "eighth" to 8,
        "nine" to 9, "ninth" to 9,
        "ten" to 10, "tenth" to 10,
        "eleven" to 11, "eleventh" to 11,
        "twelve" to 12, "twelfth" to 12,
        "thirteen" to 13, "thirteenth" to 13,
        "fourteen" to 14, "fourteenth" to 14,
        "fifteen" to 15, "fifteenth" to 15,
        "sixteen" to 16, "sixteenth" to 16,
        "seventeen" to 17, "seventeenth" to 17,
        "eighteen" to 18, "eighteenth" to 18,
        "nineteen" to 19, "nineteenth" to 19,
    )

    private val englishTens = mapOf(
        "twenty" to 20, "twentieth" to 20,
        "thirty" to 30, "thirtieth" to 30,
        "forty" to 40, "fortieth" to 40,
        "fifty" to 50, "fiftieth" to 50,
        "sixty" to 60, "sixtieth" to 60,
        "seventy" to 70, "seventieth" to 70,
        "eighty" to 80, "eightieth" to 80,
        "ninety" to 90, "ninetieth" to 90,
    )

    private val tamilExactNumbers = mapOf(
        "ஒன்று" to 1, "முதலாம்" to 1, "முதல்" to 1, "ஒன்னு" to 1, "ஒன்றாம்" to 1,
        "இரண்டு" to 2, "இரண்டாம்" to 2, "ரெண்டு" to 2, "ரெண்டாம்" to 2,
        "மூன்று" to 3, "மூன்றாம்" to 3, "மூணு" to 3, "மூணாம்" to 3,
        "நான்கு" to 4, "நான்காம்" to 4, "நாலு" to 4, "நாலாம்" to 4,
        "ஐந்து" to 5, "ஐந்தாம்" to 5, "அஞ்சு" to 5, "அஞ்சாம்" to 5,
        "ஆறு" to 6, "ஆறாம்" to 6,
        "ஏழு" to 7, "ஏழாம்" to 7,
        "எட்டு" to 8, "எட்டாம்" to 8,
        "ஒன்பது" to 9, "ஒன்பதாம்" to 9,
        "பத்து" to 10, "பத்தாம்" to 10,
        "பதினொன்று" to 11, "பதினொன்றாம்" to 11, "பதினொன்னு" to 11,
        "பன்னிரண்டு" to 12, "பன்னிரண்டாம்" to 12, "பன்னெண்டு" to 12,
        "பதிமூன்று" to 13, "பதிமூன்றாம்" to 13, "பதிமூணு" to 13,
        "பதினான்கு" to 14, "பதினான்காம்" to 14, "பதினாலு" to 14,
        "பதினைந்து" to 15, "பதினைந்தாம்" to 15, "பதினஞ்சு" to 15,
        "பதினாறு" to 16, "பதினாறாம்" to 16, "பதினாறாவது" to 16,
        "பதினேழு" to 17, "பதினேழாம்" to 17,
        "பதினெட்டு" to 18, "பதினெட்டாம்" to 18,
        "பத்தொன்பது" to 19, "பத்தொன்பதாம்" to 19,
        "இருபது" to 20, "இருபதாம்" to 20,
        "முப்பது" to 30, "முப்பதாம்" to 30,
        "நாற்பது" to 40, "நாற்பதாம்" to 40,
        "ஐம்பது" to 50, "ஐம்பதாம்" to 50,
        "அறுபது" to 60, "அறுபதாம்" to 60,
        "எழுபது" to 70, "எழுபதாம்" to 70,
        "எண்பது" to 80, "எண்பதாம்" to 80,
        "தொண்ணூறு" to 90, "தொண்ணூறாம்" to 90,
        "நூறு" to 100, "நூறாம்" to 100,
    )

    private val tamilTensPrefix = mapOf(
        "இருபத்தி" to 20, "இருபத்து" to 20,
        "முப்பத்தி" to 30, "முப்பத்து" to 30,
        "நாற்பத்தி" to 40, "நாற்பத்து" to 40,
        "ஐம்பத்தி" to 50, "ஐம்பத்து" to 50,
        "அறுபத்தி" to 60, "அறுபத்து" to 60,
        "எழுபத்தி" to 70, "எழுபத்து" to 70,
        "எண்பத்தி" to 80, "எண்பத்து" to 80,
        "தொண்ணூற்றி" to 90, "தொண்ணூற்று" to 90,
    )

    private val tamilHundredsPrefix = mapOf(
        "நூற்றி" to 100, "நூற்று" to 100,
    )

    fun normalizeTamilDigits(input: String): String = buildString {
        for (ch in input) {
            append(tamilDigits[ch] ?: ch)
        }
    }

    /**
     * Replaces spoken Tamil and English number phrases with Arabic integers.
     * Note: "முதல்" is preserved when used in range context ("16 முதல் 21 வரை")
     * if preceded by a digit; otherwise handled as 1 when appropriate.
     */
    fun normalizeSpokenNumbers(input: String): String {
        var withDigits = normalizeTamilDigits(input)
            .replace("-", " ")
            .replace(",", " ")
            // Strip Tamil ordinal suffixes attached to digits (e.g. "3வது", "16ஆம்", "3ம்")
            .replace(Regex("(\\d+)(?:வது|ஆவது|ஆம்|ம்)\\b"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Split concatenated Tamil tens+unit like "இருபத்திமூன்று" -> "இருபத்தி மூன்று"
        for (prefix in tamilTensPrefix.keys) {
            withDigits = withDigits.replace(Regex("$prefix(?=\\S)"), "$prefix ")
        }

        val tokens = withDigits.split(" ")
        val out = mutableListOf<String>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            val lower = token.lowercase()

            // English: "twenty three" -> 23
            val engTen = englishTens[lower]
            if (engTen != null) {
                val nextUnit = tokens.getOrNull(i + 1)?.lowercase()?.let { englishUnits[it] }
                if (nextUnit != null && nextUnit in 1..9) {
                    out += (engTen + nextUnit).toString()
                    i += 2
                    continue
                }
                out += engTen.toString()
                i++
                continue
            }

            val engUnit = englishUnits[lower]
            if (engUnit != null) {
                out += engUnit.toString()
                i++
                continue
            }

            // Tamil range keyword: if previous token is a number and token is "முதல்", keep as range marker
            if (token == "முதல்" && out.lastOrNull()?.toIntOrNull() != null) {
                out += "to"
                i++
                continue
            }

            // Tamil hundred + tens + unit: e.g. "நூற்றி இருபத்தி மூன்று" or "நூற்றி பத்தொன்பது"
            val taHundred = tamilHundredsPrefix[token]
            if (taHundred != null) {
                val next = tokens.getOrNull(i + 1)
                val nextTen = next?.let { tamilTensPrefix[it] }
                if (nextTen != null) {
                    val unit = tokens.getOrNull(i + 2)?.let { tamilExactNumbers[it] } ?: 0
                    out += (taHundred + nextTen + unit).toString()
                    i += if (unit > 0) 3 else 2
                    continue
                }
                val nextExact = next?.let { tamilExactNumbers[it] }
                if (nextExact != null) {
                    out += (taHundred + nextExact).toString()
                    i += 2
                    continue
                }
            }

            // Tamil tens + unit: e.g. "இருபத்தி மூன்று"
            val taTen = tamilTensPrefix[token]
            if (taTen != null) {
                val nextUnit = tokens.getOrNull(i + 1)?.let { tamilExactNumbers[it] }
                if (nextUnit != null && nextUnit in 1..9) {
                    out += (taTen + nextUnit).toString()
                    i += 2
                    continue
                }
                out += taTen.toString()
                i++
                continue
            }

            val taExact = tamilExactNumbers[token]
            if (taExact != null) {
                out += taExact.toString()
                i++
                continue
            }

            out += token
            i++
        }
        return out.joinToString(" ")
    }
}
