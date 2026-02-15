package com.example.passguardofflinepasswordriskanalyzer.domain

import com.example.passguardofflinepasswordriskanalyzer.domain.entropy.EntropyCalculator
import com.example.passguardofflinepasswordriskanalyzer.domain.model.StrengthLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EntropyCalculatorTest {

    @Test
    fun detectCharsetSize_detectsLowerUpperDigits() {
        val charset = EntropyCalculator.detectCharsetSize("Abc123")

        assertEquals(62, charset)
    }

    @Test
    fun calculate_entropyFor8CharWithCharset62_isAccurate() {
        val result = EntropyCalculator.calculate("Abc123xy")

        assertTrue(result.entropyBits in 47.5..47.7)
        assertEquals(StrengthLevel.MODERATE, result.strengthLevel)
    }

    @Test
    fun mapStrength_boundaryValues_matchTable() {
        assertEquals(StrengthLevel.VERY_WEAK, EntropyCalculator.mapStrength(27.9))
        assertEquals(StrengthLevel.WEAK, EntropyCalculator.mapStrength(28.0))
        assertEquals(StrengthLevel.MODERATE, EntropyCalculator.mapStrength(36.0))
        assertEquals(StrengthLevel.STRONG, EntropyCalculator.mapStrength(60.0))
        assertEquals(StrengthLevel.VERY_STRONG, EntropyCalculator.mapStrength(128.0))
    }
}
