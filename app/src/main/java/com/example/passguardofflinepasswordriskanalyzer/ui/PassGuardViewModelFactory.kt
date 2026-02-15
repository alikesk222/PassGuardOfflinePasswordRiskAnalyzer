package com.example.passguardofflinepasswordriskanalyzer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.passguardofflinepasswordriskanalyzer.domain.PasswordRiskAnalyzer

class PassGuardViewModelFactory(
    private val analyzer: PasswordRiskAnalyzer,
    private val passphraseWordPool: List<String>
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PassGuardViewModel::class.java)) {
            return PassGuardViewModel(analyzer, passphraseWordPool) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
