package com.tamilbible.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    @Test
    fun `normalizeNfc collapses whitespace and preserves Tamil text`() {
        val input = "  யோவான்   3:16  "
        assertEquals("யோவான் 3:16", TextNormalizer.normalizeNfc(input))
    }
}
