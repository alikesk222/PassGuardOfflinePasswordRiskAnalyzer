package com.example.passguardofflinepasswordriskanalyzer.data

import android.content.Context

class AssetWordlistLoader(
    private val context: Context
) {
    fun loadCommonPasswords(fileName: String = "top_10k_passwords.txt"): Set<String> {
        return context.assets.open(fileName).bufferedReader().useLines { lines ->
            lines.map { it.trim().lowercase() }
                .filter { it.isNotEmpty() }
                .toSet()
        }
    }
}
