package com.example.passguardofflinepasswordriskanalyzer.domain.brute

import com.example.passguardofflinepasswordriskanalyzer.domain.model.AttackScenario
import com.example.passguardofflinepasswordriskanalyzer.domain.model.CrackTimeEstimate
import kotlin.math.pow

object BruteForceEstimator {

    fun estimate(length: Int, charsetSize: Int, scenario: AttackScenario): CrackTimeEstimate {
        if (length <= 0 || charsetSize <= 0) {
            return CrackTimeEstimate(
                scenario = scenario,
                seconds = 0.0,
                readable = "instant"
            )
        }

        val combinations = charsetSize.toDouble().pow(length.toDouble())
        val seconds = combinations / scenario.guessesPerSecond

        return CrackTimeEstimate(
            scenario = scenario,
            seconds = seconds,
            readable = TimeFormatter.toReadableDuration(seconds)
        )
    }
}

object TimeFormatter {

    fun toReadableDuration(seconds: Double): String {
        if (seconds.isNaN()) return "unknown"
        if (seconds.isInfinite()) return "effectively uncrackable"

        return when {
            seconds < 60 -> "~${"%.1f".format(seconds)} seconds"
            seconds < 3600 -> "~${"%.1f".format(seconds / 60)} minutes"
            seconds < 86400 -> "~${"%.1f".format(seconds / 3600)} hours"
            seconds < 31_557_600 -> "~${"%.1f".format(seconds / 86400)} days"
            else -> "~${"%.1f".format(seconds / 31_557_600)} years"
        }
    }
}
