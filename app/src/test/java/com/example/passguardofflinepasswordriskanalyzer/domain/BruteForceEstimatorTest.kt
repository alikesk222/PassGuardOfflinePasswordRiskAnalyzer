package com.example.passguardofflinepasswordriskanalyzer.domain

import com.example.passguardofflinepasswordriskanalyzer.domain.brute.BruteForceEstimator
import com.example.passguardofflinepasswordriskanalyzer.domain.model.AttackScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BruteForceEstimatorTest {

    @Test
    fun estimate_forLength8Charset62_modernGpu_isReasonable() {
        val estimate = BruteForceEstimator.estimate(
            length = 8,
            charsetSize = 62,
            scenario = AttackScenario.MODERN_GPU
        )

        assertTrue(estimate.seconds in 218.0..219.5)
        assertTrue(estimate.readable.contains("minutes"))
    }

    @Test
    fun estimate_emptyInput_returnsInstant() {
        val estimate = BruteForceEstimator.estimate(
            length = 0,
            charsetSize = 62,
            scenario = AttackScenario.LOW_END_ATTACKER
        )

        assertEquals(0.0, estimate.seconds, 0.0)
        assertEquals("instant", estimate.readable)
    }
}
