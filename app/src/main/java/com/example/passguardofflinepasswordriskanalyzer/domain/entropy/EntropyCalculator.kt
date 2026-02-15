package com.example.passguardofflinepasswordriskanalyzer.domain.entropy

import com.example.passguardofflinepasswordriskanalyzer.domain.model.EntropyResult
import com.example.passguardofflinepasswordriskanalyzer.domain.model.StrengthLevel
import kotlin.math.log2

object EntropyCalculator {

    private data class StrengthThreshold(
        val minInclusive: Double,
        val level: StrengthLevel
    )

    private val strengthThresholds = listOf(
        StrengthThreshold(128.0, StrengthLevel.VERY_STRONG),
        StrengthThreshold(60.0, StrengthLevel.STRONG),
        StrengthThreshold(36.0, StrengthLevel.MODERATE),
        StrengthThreshold(28.0, StrengthLevel.WEAK),
        StrengthThreshold(0.0, StrengthLevel.VERY_WEAK)
    )

    fun detectCharsetSize(password: String): Int {
        if (password.isEmpty()) return 0

        var charsetSize = 0
        if (password.any { it in 'a'..'z' }) charsetSize += 26
        if (password.any { it in 'A'..'Z' }) charsetSize += 26
        if (password.any { it in '0'..'9' }) charsetSize += 10
        if (password.any { !it.isLetterOrDigit() }) charsetSize += 32
        return charsetSize
    }

    fun calculate(password: String): EntropyResult {
        val charsetSize = detectCharsetSize(password)
        if (charsetSize == 0 || password.isEmpty()) {
            return EntropyResult(
                charsetSize = charsetSize,
                entropyBits = 0.0,
                strengthLevel = StrengthLevel.VERY_WEAK
            )
        }

        val entropy = password.length * log2(charsetSize.toDouble())
        return EntropyResult(
            charsetSize = charsetSize,
            entropyBits = entropy,
            strengthLevel = mapStrength(entropy)
        )
    }

    fun mapStrength(entropyBits: Double): StrengthLevel {
        return strengthThresholds.first { entropyBits >= it.minInclusive }.level
    }
}
