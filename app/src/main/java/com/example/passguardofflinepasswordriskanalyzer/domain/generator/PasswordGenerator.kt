package com.example.passguardofflinepasswordriskanalyzer.domain.generator

import java.security.SecureRandom

object PasswordGenerator {
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()-_=+[]{};:,.<>?/|"
    private val random = SecureRandom()

    fun generateSecurePassword(length: Int): String {
        val normalizedLength = length.coerceIn(12, 32)
        val all = LOWER + UPPER + DIGITS + SYMBOLS
        return buildString(normalizedLength) {
            repeat(normalizedLength) {
                append(all[random.nextInt(all.length)])
            }
        }
    }

    fun generatePassphrase(wordPool: List<String>, wordCount: Int = 4): String {
        if (wordPool.isEmpty()) return ""
        val normalizedCount = wordCount.coerceAtLeast(3)
        return List(normalizedCount) {
            wordPool[random.nextInt(wordPool.size)]
        }.joinToString(" ")
    }
}
