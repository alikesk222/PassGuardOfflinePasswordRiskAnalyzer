package com.example.passguardofflinepasswordriskanalyzer.domain.pattern

import com.example.passguardofflinepasswordriskanalyzer.domain.model.RiskFlag
import com.example.passguardofflinepasswordriskanalyzer.domain.model.Severity

class PatternDetector(
    private val commonPasswords: Set<String>
) {

    private val onlyNumbersRegex = Regex("^\\d+$")
    private val onlyLowercaseRegex = Regex("^[a-z]+$")
    private val repeatRegex = Regex("(.)\\1{2,}")
    private val sequenceRegex = Regex("1234|abcd|qwerty", RegexOption.IGNORE_CASE)
    private val name123Regex = Regex("^[A-Z][a-z]+[0-9]+$")

    fun detect(password: String): List<RiskFlag> {
        if (password.isEmpty()) return emptyList()

        val flags = mutableListOf<RiskFlag>()

        if (onlyNumbersRegex.matches(password)) {
            flags += RiskFlag("ONLY_NUMBERS", "Only numbers used", Severity.CRITICAL)
        }

        if (onlyLowercaseRegex.matches(password)) {
            flags += RiskFlag("ONLY_LOWERCASE", "Only lowercase letters", Severity.HIGH)
        }

        if (repeatRegex.containsMatchIn(password)) {
            flags += RiskFlag("REPEATED_CHARACTERS", "Repeated characters detected", Severity.HIGH)
        }

        if (sequenceRegex.containsMatchIn(password)) {
            flags += RiskFlag("SEQUENCE_PATTERN", "Common sequence pattern detected", Severity.HIGH)
        }

        if (name123Regex.matches(password)) {
            flags += RiskFlag("NAME_NUMBER_PATTERN", "Name123 pattern detected", Severity.MEDIUM)
        }

        if (commonPasswords.contains(password.lowercase())) {
            flags += RiskFlag("COMMON_PASSWORD", "Common password detected", Severity.CRITICAL)
        }

        return flags
    }
}
