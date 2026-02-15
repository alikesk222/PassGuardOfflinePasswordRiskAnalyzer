package com.example.passguardofflinepasswordriskanalyzer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passguardofflinepasswordriskanalyzer.domain.PasswordRiskAnalyzer
import com.example.passguardofflinepasswordriskanalyzer.domain.entropy.EntropyCalculator
import com.example.passguardofflinepasswordriskanalyzer.domain.generator.PasswordGenerator
import com.example.passguardofflinepasswordriskanalyzer.domain.model.PasswordAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PassGuardUiState(
    val password: String = "",
    val revealPassword: Boolean = false,
    val autoClearClipboard: Boolean = true,
    val analysisResult: PasswordAnalysisResult? = null,
    val generatedPassword: String = "",
    val generatedPassphrase: String = ""
)

class PassGuardViewModel(
    private val analyzer: PasswordRiskAnalyzer,
    private val passphraseWordPool: List<String>
) : ViewModel() {

    private val _uiState = MutableStateFlow(PassGuardUiState())
    val uiState: StateFlow<PassGuardUiState> = _uiState.asStateFlow()

    fun updatePassword(password: String) {
        _uiState.update {
            it.copy(password = password)
        }
    }

    fun toggleRevealPassword() {
        _uiState.update { it.copy(revealPassword = !it.revealPassword) }
    }

    fun setAutoClearClipboard(enabled: Boolean) {
        _uiState.update { it.copy(autoClearClipboard = enabled) }
    }

    fun analyze() {
        val password = _uiState.value.password
        if (password.isBlank()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(analysisResult = analyzer.analyze(password))
            }
        }
    }

    fun generateSecurePassword(length: Int = 16) {
        val generated = PasswordGenerator.generateSecurePassword(length)
        _uiState.update {
            it.copy(
                generatedPassword = generated,
                password = generated,
                analysisResult = analyzer.analyze(generated)
            )
        }
    }

    fun generatePassphrase(wordCount: Int = 4) {
        val generated = PasswordGenerator.generatePassphrase(passphraseWordPool, wordCount)
        _uiState.update {
            it.copy(
                generatedPassphrase = generated,
                password = generated,
                analysisResult = analyzer.analyze(generated)
            )
        }
    }

    fun clearSensitiveInput() {
        _uiState.update {
            it.copy(password = "", analysisResult = null, revealPassword = false)
        }
    }

    fun generatedPasswordEntropyBits(): Double {
        val generated = _uiState.value.generatedPassword
        if (generated.isBlank()) return 0.0
        return EntropyCalculator.calculate(generated).entropyBits
    }
}
