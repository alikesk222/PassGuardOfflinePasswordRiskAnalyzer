package com.example.passguardofflinepasswordriskanalyzer.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.passguardofflinepasswordriskanalyzer.R
import com.example.passguardofflinepasswordriskanalyzer.domain.model.Severity
import com.example.passguardofflinepasswordriskanalyzer.domain.model.StrengthLevel
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.Slate400
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.StrengthModerate
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.StrengthStrong
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.StrengthVeryStrong
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.StrengthVeryWeak
import com.example.passguardofflinepasswordriskanalyzer.ui.theme.StrengthWeak
import kotlinx.coroutines.delay

@Composable
fun PassGuardScreen(
    viewModel: PassGuardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var isInputFocused by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.password.isNotEmpty()) {
        if (isInputFocused) {
            focusManager.clearFocus()
        } else {
            viewModel.clearSensitiveInput()
        }
    }

    LaunchedEffect(uiState.password, uiState.autoClearClipboard) {
        if (uiState.autoClearClipboard && uiState.password.isNotBlank()) {
            delay(30_000)
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("", ""))
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Top spacing for edge-to-edge ──
        item { Spacer(modifier = Modifier.height(48.dp)) }

        // ── Hero Header ──
        item { HeroHeader() }

        // ── Password Input Card ──
        item { PasswordInputCard(uiState, viewModel) { isInputFocused = it } }

        // ── Action Buttons ──
        item { ActionButtons(viewModel) }

        // ── Clipboard Toggle ──
        item { ClipboardToggleRow(uiState, viewModel) }

        // ── Analysis Result ──
        val result = uiState.analysisResult
        if (result != null) {
            item { StrengthCard(result.entropy.strengthLevel, result.entropy.entropyBits) }
            item { CrackTimeCard(result) }
            item { RiskFlagsCard(result) }
        }

        // ── Generated info ──
        if (uiState.generatedPassword.isNotBlank() || uiState.generatedPassphrase.isNotBlank()) {
            item { GeneratedInfoCard(uiState, viewModel) }
        }

        // ── OWASP Footer ──
        item { OWASPFooter() }

        // ── Bottom spacing ──
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

// ═══════════════════════════════════════════════════════════════
// HERO HEADER
// ═══════════════════════════════════════════════════════════════

@Composable
private fun HeroHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.hero_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.hero_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// PASSWORD INPUT CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun PasswordInputCard(
    uiState: PassGuardUiState,
    viewModel: PassGuardViewModel,
    onFocusChanged: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::updatePassword,
                label = { Text(stringResource(R.string.input_label)) },
                placeholder = { Text(stringResource(R.string.input_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { onFocusChanged(it.isFocused) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                visualTransformation = if (uiState.revealPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = viewModel::toggleRevealPassword) {
                        Icon(
                            imageVector = if (uiState.revealPassword)
                                Icons.Outlined.VisibilityOff
                            else
                                Icons.Outlined.Visibility,
                            contentDescription = stringResource(R.string.toggle_visibility),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// ACTION BUTTONS
// ═══════════════════════════════════════════════════════════════

@Composable
private fun ActionButtons(viewModel: PassGuardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = viewModel::analyze,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_analyze), style = MaterialTheme.typography.labelLarge)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton(
                onClick = { viewModel.generateSecurePassword(16) },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_generate), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = { viewModel.generatePassphrase(4) },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.btn_passphrase), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// CLIPBOARD TOGGLE
// ═══════════════════════════════════════════════════════════════

@Composable
private fun ClipboardToggleRow(uiState: PassGuardUiState, viewModel: PassGuardViewModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        stringResource(R.string.clipboard_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        stringResource(R.string.clipboard_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = uiState.autoClearClipboard,
                onCheckedChange = viewModel::setAutoClearClipboard,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STRENGTH CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StrengthCard(strengthLevel: StrengthLevel, entropyBits: Double) {
    val targetProgress = (entropyBits / 128.0).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 800),
        label = "strength_progress"
    )

    val meterColor = when (strengthLevel) {
        StrengthLevel.VERY_WEAK -> StrengthVeryWeak
        StrengthLevel.WEAK -> StrengthWeak
        StrengthLevel.MODERATE -> StrengthModerate
        StrengthLevel.STRONG -> StrengthStrong
        StrengthLevel.VERY_STRONG -> StrengthVeryStrong
    }

    val animatedColor by animateColorAsState(
        targetValue = meterColor,
        animationSpec = tween(durationMillis = 600),
        label = "strength_color"
    )

    val strengthLabel = when (strengthLevel) {
        StrengthLevel.VERY_WEAK -> stringResource(R.string.strength_very_weak)
        StrengthLevel.WEAK -> stringResource(R.string.strength_weak)
        StrengthLevel.MODERATE -> stringResource(R.string.strength_moderate)
        StrengthLevel.STRONG -> stringResource(R.string.strength_strong)
        StrengthLevel.VERY_STRONG -> stringResource(R.string.strength_very_strong)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionLabel(icon = Icons.Outlined.Shield, label = stringResource(R.string.section_strength))

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = strengthLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = animatedColor,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.entropy_bits, entropyBits),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    animatedColor.copy(alpha = 0.7f),
                                    animatedColor
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.entropy_scale_min), style = MaterialTheme.typography.labelSmall, color = Slate400)
                Text(stringResource(R.string.entropy_scale_max), style = MaterialTheme.typography.labelSmall, color = Slate400)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// CRACK TIME CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun CrackTimeCard(result: com.example.passguardofflinepasswordriskanalyzer.domain.model.PasswordAnalysisResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionLabel(icon = Icons.Outlined.Timer, label = stringResource(R.string.section_crack_time))

            Spacer(modifier = Modifier.height(12.dp))

            result.crackTimes.forEachIndexed { index, estimate ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = estimate.scenario.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatGuessRate(estimate.scenario.guessesPerSecond),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = estimate.readable,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (index < result.crackTimes.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                    )
                }
            }
        }
    }
}

@Composable
private fun formatGuessRate(rate: Double): String {
    return when {
        rate >= 1e12 -> stringResource(R.string.guess_rate_trillion, rate / 1e12)
        rate >= 1e9 -> stringResource(R.string.guess_rate_billion, rate / 1e9)
        rate >= 1e6 -> stringResource(R.string.guess_rate_million, rate / 1e6)
        else -> stringResource(R.string.guess_rate_raw, rate)
    }
}

// ═══════════════════════════════════════════════════════════════
// RISK FLAGS CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun RiskFlagsCard(result: com.example.passguardofflinepasswordriskanalyzer.domain.model.PasswordAnalysisResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionLabel(icon = Icons.Outlined.Warning, label = stringResource(R.string.section_risk))

            Spacer(modifier = Modifier.height(12.dp))

            if (result.riskFlags.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        stringResource(R.string.risk_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                result.riskFlags.forEach { flag ->
                    val flagColor = when (flag.severity) {
                        Severity.CRITICAL -> MaterialTheme.colorScheme.error
                        Severity.HIGH -> StrengthWeak
                        Severity.MEDIUM -> StrengthModerate
                        Severity.LOW -> Slate400
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(flagColor.copy(alpha = 0.08f))
                            .border(
                                width = 1.dp,
                                color = flagColor.copy(alpha = 0.2f),
                                shape = MaterialTheme.shapes.small
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(flagColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedFlagMessage(flag.code),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = flag.severity.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = flagColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// GENERATED INFO CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun GeneratedInfoCard(uiState: PassGuardUiState, viewModel: PassGuardViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.section_generated),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            if (uiState.generatedPassword.isNotBlank()) {
                Text(
                    text = stringResource(R.string.generated_entropy, viewModel.generatedPasswordEntropyBits()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (uiState.generatedPassphrase.isNotBlank()) {
                Text(
                    text = stringResource(R.string.generated_passphrase, uiState.generatedPassphrase),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// OWASP FOOTER
// ═══════════════════════════════════════════════════════════════

@Composable
private fun OWASPFooter() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                stringResource(R.string.owasp_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                stringResource(R.string.owasp_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// SHARED COMPONENTS
// ═══════════════════════════════════════════════════════════════

@Composable
private fun localizedFlagMessage(code: String): String {
    return when (code) {
        "ONLY_NUMBERS" -> stringResource(R.string.pattern_only_numbers)
        "ONLY_LOWERCASE" -> stringResource(R.string.pattern_only_lowercase)
        "REPEATED_CHARACTERS" -> stringResource(R.string.pattern_repeated)
        "SEQUENCE_PATTERN" -> stringResource(R.string.pattern_sequence)
        "NAME_NUMBER_PATTERN" -> stringResource(R.string.pattern_name_number)
        "COMMON_PASSWORD" -> stringResource(R.string.pattern_common)
        else -> code
    }
}

@Composable
private fun SectionLabel(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}
