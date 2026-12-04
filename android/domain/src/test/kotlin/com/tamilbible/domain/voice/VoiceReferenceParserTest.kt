package com.tamilbible.domain.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceReferenceParserTest {

    private val parser = VoiceReferenceParser()

    private data class Case(
        val input: String,
        val intent: VoiceIntent,
        val osisId: String?,
        val chapter: Int? = null,
        val startVerse: Int? = null,
        val endVerse: Int? = null,
    )

    @Test
    fun `curated Tamil, English, and mixed reference cases parse accurately`() {
        val cases = listOf(
            // Tamil references
            Case("யோவான் 3:16", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("யோவான் மூன்றாம் அதிகாரம்", VoiceIntent.OPEN_CHAPTER, "JHN", 3),
            Case("யோவான் மூன்றாம் அதிகாரம் பதினாறாம் வசனம்", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("சங்கீதம் 23", VoiceIntent.OPEN_CHAPTER, "PSA", 23),
            Case("சங்கீதம் இருபத்தி மூன்று", VoiceIntent.OPEN_CHAPTER, "PSA", 23),
            Case("ரோமர் 8:28", VoiceIntent.OPEN_VERSE, "ROM", 8, 28, 28),
            Case("யோவான் 3 16 முதல் 21 வரை", VoiceIntent.OPEN_VERSE_RANGE, "JHN", 3, 16, 21),
            Case("1 யோவான் 4:8", VoiceIntent.OPEN_VERSE, "1JN", 4, 8, 8),
            Case("முதலாம் கொரிந்தியர் 13", VoiceIntent.OPEN_CHAPTER, "1CO", 13),
            Case("ஆதியாகமம் ௧:௧", VoiceIntent.OPEN_VERSE, "GEN", 1, 1, 1),
            Case("யோவான் 3வது அதிகாரம் 16ஆம் வசனம் வாசி", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("சங்கீதம் இருபத்திமூன்று", VoiceIntent.OPEN_CHAPTER, "PSA", 23),
            // English references
            Case("John 3:16", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("Open John chapter three", VoiceIntent.OPEN_CHAPTER, "JHN", 3),
            Case("Read John three sixteen", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("Psalm twenty-three", VoiceIntent.OPEN_CHAPTER, "PSA", 23),
            Case("Read Romans chapter eight", VoiceIntent.OPEN_CHAPTER, "ROM", 8),
            Case("John 3:16 to 21", VoiceIntent.OPEN_VERSE_RANGE, "JHN", 3, 16, 21),
            Case("First John 1:9", VoiceIntent.OPEN_VERSE, "1JN", 1, 9, 9),
            // Mixed Tamil-English
            Case("John 3 பதினாறாம் வசனம்", VoiceIntent.OPEN_VERSE, "JHN", 3, 16, 16),
            Case("சங்கீதம் twenty three", VoiceIntent.OPEN_CHAPTER, "PSA", 23),
            // Control intents
            Case("அடுத்த அதிகாரம்", VoiceIntent.NEXT_CHAPTER, null),
            Case("முந்தைய அதிகாரம்", VoiceIntent.PREVIOUS_CHAPTER, null),
            Case("இந்த அதிகாரத்தை வாசி", VoiceIntent.READ_CURRENT_CHAPTER, null),
            Case("நிறுத்து", VoiceIntent.PAUSE_AUDIO, null),
            Case("தொடர்ந்து வாசி", VoiceIntent.RESUME_AUDIO, null),
            Case("Next chapter", VoiceIntent.NEXT_CHAPTER, null),
            Case("Pause reading", VoiceIntent.PAUSE_AUDIO, null),
            Case("Resume reading", VoiceIntent.RESUME_AUDIO, null),
        )

        var passed = 0
        cases.forEach { expected ->
            val actual = parser.parse(expected.input)
            assertNotNull("Failed to parse: ${expected.input}", actual)
            assertEquals("Intent mismatch for: ${expected.input}", expected.intent, actual!!.intent)
            assertEquals("OSIS mismatch for: ${expected.input}", expected.osisId, actual.osisId)
            assertEquals("Chapter mismatch for: ${expected.input}", expected.chapter, actual.chapter)
            assertEquals("StartVerse mismatch for: ${expected.input}", expected.startVerse, actual.startVerse)
            assertEquals("EndVerse mismatch for: ${expected.input}", expected.endVerse, actual.endVerse)
            passed++
        }
        assertEquals(cases.size, passed)
    }

    @Test
    fun `blank or unrecognized transcripts return null`() {
        assertNull(parser.parse(""))
        assertNull(parser.parse("   "))
        assertNull(parser.parse("hello world"))
    }
}
