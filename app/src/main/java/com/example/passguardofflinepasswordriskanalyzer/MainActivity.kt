package com.example.passguardofflinepasswordriskanalyzer

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.passguardofflinepasswordriskanalyzer.data.AssetWordlistLoader
import com.example.passguardofflinepasswordriskanalyzer.domain.PasswordRiskAnalyzer
import com.example.passguardofflinepasswordriskanalyzer.ui.PassGuardScreen
import com.example.passguardofflinepasswordriskanalyzer.ui.PassGuardViewModel
import com.example.passguardofflinepasswordriskanalyzer.ui.PassGuardViewModelFactory
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.PassGuardOfflinePasswordRiskAnalyzerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()

        val commonPasswords = AssetWordlistLoader(this).loadCommonPasswords()
        val passphraseWordPool = commonPasswords.filter { token ->
            token.length >= 4 && token.all { it.isLetter() }
        }

        setContent {
            PassGuardOfflinePasswordRiskAnalyzerTheme {
                val passGuardViewModel: PassGuardViewModel = viewModel(
                    factory = PassGuardViewModelFactory(
                        analyzer = PasswordRiskAnalyzer(commonPasswords),
                        passphraseWordPool = passphraseWordPool
                    )
                )

                PassGuardScreen(
                    viewModel = passGuardViewModel,
                    modifier = Modifier
                )
            }
        }
    }
}