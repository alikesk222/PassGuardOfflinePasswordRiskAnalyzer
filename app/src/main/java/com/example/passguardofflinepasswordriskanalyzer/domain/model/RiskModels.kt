package com.example.passguardofflinepasswordriskanalyzer.domain.model

enum class Severity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

data class RiskFlag(
    val code: String,
    val message: String,
    val severity: Severity
)

enum class StrengthLevel {
    VERY_WEAK,
    WEAK,
    MODERATE,
    STRONG,
    VERY_STRONG
}

data class EntropyResult(
    val charsetSize: Int,
    val entropyBits: Double,
    val strengthLevel: StrengthLevel
)

enum class AttackScenario(val displayName: String, val guessesPerSecond: Double) {
    LOW_END_ATTACKER("Low-end attacker", 1e6),
    MODERN_GPU("Modern GPU", 1e9),
    HIGH_END_CLUSTER("High-end cluster", 1e11)
}

data class CrackTimeEstimate(
    val scenario: AttackScenario,
    val seconds: Double,
    val readable: String
)

data class PasswordAnalysisResult(
    val entropy: EntropyResult,
    val crackTimes: List<CrackTimeEstimate>,
    val riskFlags: List<RiskFlag>
)
