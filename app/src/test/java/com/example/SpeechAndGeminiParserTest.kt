package com.example

import com.example.data.GeminiAutomationService
import com.example.data.SpeechTextSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechAndGeminiParserTest {

    @Test
    fun `speech sanitizer removes all symbols and preserves Telugu matras and words`() {
        val raw = "1. నమస్తే! నేను మీ జెమిని ఏఐ ని 😊. రోజుకు 8 గ్లాసులు నీళ్ళు (50% ఆరోగ్యం & ₹100 ఆదా) తాగండి?"
        val sentences = SpeechTextSanitizer.splitIntoReadableSentences(raw)

        assertTrue("Expected non-empty spoken sentences", sentences.isNotEmpty())
        val joined = sentences.joinToString(" ")
        assertTrue("Expected Telugu words preserved", joined.contains("నమస్తే"))
        assertTrue("Expected Telugu vowel matras preserved", joined.contains("ఆరోగ్యం"))
        assertFalse("Should not contain punctuation or emojis", Regex("[^\\p{L}\\p{M}\\p{N}\\s]").containsMatchIn(joined))
    }

    @Test
    fun `speech sanitizer handles English contractions and decimals cleanly`() {
        val raw = "1. I'm healthy! Temperature is 98.6 & don't worry, ₹500 saved."
        val sentences = SpeechTextSanitizer.splitIntoReadableSentences(raw)

        assertTrue(sentences.isNotEmpty())
        val joined = sentences.joinToString(" ")
        assertTrue(joined.contains("I am healthy"))
        assertTrue(joined.contains("98 point 6"))
        assertTrue(joined.contains("do not worry"))
        assertFalse(Regex("[^\\p{L}\\p{M}\\p{N}\\s]").containsMatchIn(joined))
    }

    @Test
    fun `gemini parser separates Telugu and English sections without markdown`() {
        val raw = """
            [TELUGU]
            **నమస్తే!** చార్మినార్ హైదరాబాద్‌లో ఉంది ✨.
            [/TELUGU]
            [ENGLISH]
            1. **Charminar** is in Hyderabad! ✅
            [/ENGLISH]
        """.trimIndent()

        val parsed = GeminiAutomationService.parseAgentReply(raw, "Gemini 4 Hydrogen")
        assertTrue(parsed.teluguText.contains("చార్మినార్"))
        assertFalse(parsed.teluguText.contains("*"))
        assertFalse(parsed.teluguText.contains("✨"))
        assertEquals("1. Charminar is in Hyderabad!", parsed.englishText)
    }
}
