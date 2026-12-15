package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CreditTransactionEntity
import com.example.data.preferences.UserSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoDurationOption
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.localization.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAmbientBackdrop
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGlassBorder
import com.example.ui.viewmodel.ConnectionTestState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: AppStrings,
    creditsBalance: Int,
    settings: UserSettings,
    connectionTestState: ConnectionTestState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onProviderSelected: (VideoProviderType) -> Unit,
    onSaveBackendUrl: (String) -> Unit,
    onTestBackendConnection: (String) -> Unit,
    onDefaultDurationSelected: (Int) -> Unit,
    onDefaultQualitySelected: (VideoQuality) -> Unit,
    onDefaultAspectSelected: (VideoAspectRatio) -> Unit,
    onCreditsClick: () -> Unit
) {
    var urlInput by remember(settings.backendBaseUrl) { mutableStateOf(settings.backendBaseUrl) }

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("settings_screen")
        ) {
            StudioTopBar(
                title = strings.stepSettingsTitle,
                creditsBalance = creditsBalance,
                onCreditsClick = onCreditsClick
            )

            // 1. Language Switcher (AR RTL / FR / EN)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = NeonCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.languageSectionTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.language == lang,
                            onClick = { onLanguageSelected(lang) },
                            label = { Text(lang.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }

            // 2. Flexible AI Video Provider Selection
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(strings.providerSectionTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoProviderType.entries.forEach { provider ->
                        val selected = settings.selectedProvider == provider
                        Surface(
                            onClick = { onProviderSelected(provider) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricViolet.copy(alpha = 0.2f) else ElevatedCharcoal,
                            border = BorderStroke(1.dp, if (selected) ElectricViolet else SubtleGlassBorder),
                            modifier = Modifier.testTag("provider_${provider.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onProviderSelected(provider) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.providerName(provider), style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(strings.providerDesc(provider), style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Secure Backend Proxy URL
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                highlighted = true
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldSuccess)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.backendUrlTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.backendSecurityNote, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    placeholder = { Text(strings.backendUrlHint, color = MutedSilver) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backend_url_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientActionButton(
                        text = strings.saveEndpointBtn,
                        onClick = { onSaveBackendUrl(urlInput) },
                        modifier = Modifier.weight(1f),
                        testTag = "save_backend_url_button"
                    )
                    OutlinedButton(
                        onClick = {
                            onSaveBackendUrl(urlInput)
                            onTestBackendConnection(urlInput)
                        },
                        enabled = urlInput.isNotBlank() && connectionTestState !is ConnectionTestState.Testing,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("test_connection_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (connectionTestState is ConnectionTestState.Testing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.CloudDone, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.testConnectionBtn)
                        }
                    }
                }

                when (connectionTestState) {
                    is ConnectionTestState.Success -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${strings.connectionSuccessPrefix} ${connectionTestState.info}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSuccess
                        )
                    }
                    is ConnectionTestState.Error -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = connectionTestState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonError
                        )
                    }
                    else -> Unit
                }
            }

            // 4. Default Preferences
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(strings.defaultsSectionTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.durationTitle, style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoDurationOption.entries.forEach { opt ->
                        FilterChip(
                            selected = settings.defaultDurationSeconds == opt.seconds,
                            onClick = { onDefaultDurationSelected(opt.seconds) },
                            label = { Text("${opt.seconds}${strings.secondsShort}") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.qualityTitle, style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.defaultQuality == q,
                            onClick = { onDefaultQualitySelected(q) },
                            label = { Text(q.label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.aspectRatioTitle, style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = settings.defaultAspectRatio == ratio,
                            onClick = { onDefaultAspectSelected(ratio) },
                            label = { Text(ratio.label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreditsScreen(
    strings: AppStrings,
    creditsBalance: Int,
    transactions: List<CreditTransactionEntity>,
    onBack: (() -> Unit)? = null
) {
    var selectedPlanMessage by remember { mutableStateOf<String?>(null) }
    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("credits_screen")
        ) {
            StudioTopBar(
                title = strings.stepCreditsTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel
            )

            // Balance Hero Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                highlighted = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.currentBalanceLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$creditsBalance ${strings.creditsUnit}",
                            style = MaterialTheme.typography.displaySmall,
                            color = PureWhite
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Toll,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            // Billing Compliance Notice
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = AmberWarning)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(strings.billingNoticeTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(strings.billingNoticeBody, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                    }
                }
            }

            // Optional Plans
            Text(
                text = strings.plansSectionTitle,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            val plans = listOf(
                Triple(strings.planStarterName, "$4.99", false),
                Triple(strings.planProName, "$12.99", true),
                Triple(strings.planUltraName, "$29.99", false)
            )

            plans.forEach { (name, price, featured) ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    highlighted = featured,
                    onClick = { selectedPlanMessage = "$name ($price)\n\n${strings.billingNoticeBody}" }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = if (featured) NeonCyan else LuminousViolet
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(name, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(price, style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                            }
                        }
                        TextButton(onClick = { selectedPlanMessage = "$name ($price)\n\n${strings.billingNoticeBody}" }) {
                            Text(strings.selectPlanBtn, color = LuminousViolet)
                        }
                    }
                }
            }

            // Transactions Ledger
            Text(
                text = strings.ledgerSectionTitle,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (transactions.isEmpty()) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(strings.noTransactionsYet, color = MutedSilver)
                }
            } else {
                transactions.forEach { tx ->
                    val isPositive = tx.amountDelta >= 0
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isPositive) EmeraldSuccess else LuminousViolet,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(tx.description, style = MaterialTheme.typography.bodyLarge, color = PureWhite)
                                    Text(
                                        text = dateFormatter.format(Date(tx.createdAt)),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MutedSilver
                                    )
                                }
                            }
                            Text(
                                text = if (isPositive) "+${tx.amountDelta}" else "${tx.amountDelta}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isPositive) EmeraldSuccess else AmberWarning
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedPlanMessage != null) {
        AlertDialog(
            onDismissRequest = { selectedPlanMessage = null },
            title = { Text(strings.billingNoticeTitle) },
            text = { Text(selectedPlanMessage!!) },
            confirmButton = {
                TextButton(onClick = { selectedPlanMessage = null }) {
                    Text(strings.confirmBtn)
                }
            }
        )
    }
}
