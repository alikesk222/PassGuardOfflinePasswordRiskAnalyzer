package com.example.passguardofflinepasswordriskanalyzer.domain

import com.example.passguardofflinepasswordriskanalyzer.domain.brute.BruteForceEstimator
import com.example.passguardofflinepasswordriskanalyzer.domain.entropy.EntropyCalculator
import com.example.passguardofflinepasswordriskanalyzer.domain.model.AttackScenario
import com.example.passguardofflinepasswordriskanalyzer.domain.model.PasswordAnalysisResult
import com.example.passguardofflinepasswordriskanalyzer.domain.pattern.PatternDetector

class PasswordRiskAnalyzer(
    commonPasswords: Set<String>
) {
    private val patternDetector = PatternDetector(commonPasswords)

    fun analyze(password: String): PasswordAnalysisResult {
        val entropy = EntropyCalculator.calculate(password)
        val crackTimes = AttackScenario.entries.map {
            BruteForceEstimator.estimate(password.length, entropy.charsetSize, it)
        }
        val riskFlags = patternDetector.detect(password)

        return PasswordAnalysisResult(
            entropy = entropy,
            crackTimes = crackTimes,
            riskFlags = riskFlags
        )
    }
}
