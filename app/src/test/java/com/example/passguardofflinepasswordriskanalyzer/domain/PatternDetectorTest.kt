package com.example.passguardofflinepasswordriskanalyzer.domain

import com.example.passguardofflinepasswordriskanalyzer.domain.pattern.PatternDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternDetectorTest {

    private val detector = PatternDetector(
        commonPasswords = setOf("password", "123456", "qwerty")
    )

    @Test
    fun detect_commonPassword_setsCriticalFlag() {
        val flags = detector.detect("Password")

        assertTrue(flags.any { it.code == "COMMON_PASSWORD" })
    }

    @Test
    fun detect_sequencePattern_detected() {
        val flags = detector.detect("myqwerty2026")

        assertTrue(flags.any { it.code == "SEQUENCE_PATTERN" })
    }

    @Test
    fun detect_strongMixedPassword_hasNoFalsePositive() {
        val flags = detector.detect("X7m!vQ2#kL9")

        assertFalse(flags.any { it.code == "ONLY_NUMBERS" })
        assertFalse(flags.any { it.code == "ONLY_LOWERCASE" })
        assertFalse(flags.any { it.code == "SEQUENCE_PATTERN" })
        assertFalse(flags.any { it.code == "COMMON_PASSWORD" })
    }
}
