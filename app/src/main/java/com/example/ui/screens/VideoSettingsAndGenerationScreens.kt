package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.entity.StudioDraftEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.domain.model.CameraMovement
import com.example.domain.model.CreditPricing
import com.example.domain.model.ProviderCapabilities
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoDurationOption
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.domain.model.VideoStyle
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
import com.example.worker.VideoGenerationWorker
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoSettingsScreen(
    strings: AppStrings,
    creditsBalance: Int,
    draft: StudioDraftEntity,
    activeProvider: VideoProviderType,
    capabilities: ProviderCapabilities,
    onDurationSelected: (Int) -> Unit,
    onAspectRatioSelected: (VideoAspectRatio) -> Unit,
    onQualitySelected: (VideoQuality) -> Unit,
    onStyleSelected: (VideoStyle) -> Unit,
    onCameraSelected: (CameraMovement) -> Unit,
    onGenerateClick: () -> Unit,
    onOpenProviderSettings: () -> Unit,
    onBack: () -> Unit,
    onCreditsClick: () -> Unit
) {
    val selectedQuality = VideoQuality.fromLabel(draft.quality)
    val selectedAspect = VideoAspectRatio.fromLabel(draft.aspectRatio)
    val selectedStyle = VideoStyle.fromId(draft.styleId)
    val selectedCamera = CameraMovement.fromId(draft.cameraMovementId)
    val estimatedCost = CreditPricing.calculateCredits(draft.durationSeconds, selectedQuality)
    val canAfford = creditsBalance >= estimatedCost
    val isDurationExecutable = capabilities.isDurationExecutable(draft.durationSeconds)
    val sceneCount = capabilities.sceneCountForDuration(draft.durationSeconds)

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("video_settings_screen")
        ) {
            StudioTopBar(
                title = strings.stepVideoSettingsTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel,
                onCreditsClick = onCreditsClick
            )

            // Active Provider Summary Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                onClick = onOpenProviderSettings
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.activeProviderLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.providerName(activeProvider),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = strings.providerDesc(activeProvider),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    Icon(Icons.Filled.Settings, contentDescription = strings.stepSettingsTitle, tint = LuminousViolet)
                }
            }

            // 1. Duration (15s .. 90s, default 30s, strictly respecting provider capabilities)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.durationTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoDurationOption.entries.forEach { option ->
                        val supported = capabilities.isDurationExecutable(option.seconds)
                        val selected = draft.durationSeconds == option.seconds
                        val label = buildString {
                            append("${option.seconds}${strings.secondsShort}")
                            if (option == VideoDurationOption.DEFAULT) {
                                append(" (${strings.defaultBadge})")
                            } else if (!supported) {
                                append(" • ${strings.unsupportedBadge}")
                            }
                        }
                        FilterChip(
                            selected = selected,
                            enabled = supported,
                            onClick = { onDurationSelected(option.seconds) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = PureWhite,
                                disabledContainerColor = ElevatedCharcoal.copy(alpha = 0.4f),
                                disabledLabelColor = MutedSilver.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.testTag("duration_chip_${option.seconds}")
                        )
                    }
                }
                if (sceneCount > 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = NeonCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = strings.scenesStitchBadge(sceneCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Aspect Ratio
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.aspectRatioTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VideoAspectRatio.entries.forEach { ratio ->
                        val selected = selectedAspect == ratio
                        val sub = when (ratio) {
                            VideoAspectRatio.RATIO_9_16 -> strings.ratioVerticalSub
                            VideoAspectRatio.RATIO_16_9 -> strings.ratioLandscapeSub
                            VideoAspectRatio.RATIO_1_1 -> strings.ratioSquareSub
                        }
                        Surface(
                            onClick = { onAspectRatioSelected(ratio) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricViolet.copy(alpha = 0.25f) else ElevatedCharcoal,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) ElectricViolet else SubtleGlassBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("aspect_${ratio.label}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ratio.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSilver,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // 3. Quality (respecting provider capability)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.qualityTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VideoQuality.entries.forEach { quality ->
                        val supported = quality in capabilities.supportedQualities
                        val selected = selectedQuality == quality
                        FilterChip(
                            selected = selected,
                            enabled = supported,
                            onClick = { onQualitySelected(quality) },
                            label = {
                                Text(
                                    if (supported) quality.label else "${quality.label} • ${strings.unsupportedBadge}"
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("quality_${quality.label}")
                        )
                    }
                }
            }

            // 4. Video Style (8 styles)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.styleTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoStyle.entries.forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { onStyleSelected(style) },
                            label = { Text(strings.styleName(style)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("style_${style.id}")
                        )
                    }
                }
            }

            // 5. Camera Movement (7 options)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.cameraMovementTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CameraMovement.entries.forEach { cam ->
                        FilterChip(
                            selected = selectedCamera == cam,
                            onClick = { onCameraSelected(cam) },
                            label = { Text(strings.cameraName(cam)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("camera_${cam.id}")
                        )
                    }
                }
            }

            // 6. Cost Summary & Generate CTA
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                highlighted = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.estimatedCostLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Toll, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$estimatedCost ${strings.creditsUnit}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (canAfford) EmeraldSuccess else CrimsonError
                        )
                    }
                }
                if (!canAfford) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.insufficientCreditsError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrimsonError
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            GradientActionButton(
                text = strings.generateVideoBtn,
                icon = Icons.Filled.MovieCreation,
                enabled = canAfford && isDurationExecutable && !draft.imagePath.isNullOrBlank() && draft.scenarioText.isNotBlank(),
                onClick = onGenerateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                testTag = "generate_video_button"
            )
        }
    }
}

@Composable
fun VideoGenerationScreen(
    strings: AppStrings,
    creditsBalance: Int,
    project: VideoProjectEntity?,
    onCancel: (String) -> Unit,
    onRetry: (VideoProjectEntity) -> Unit,
    onOpenSettings: () -> Unit,
    onCompleted: (String) -> Unit,
    onBack: () -> Unit,
    onCreditsClick: () -> Unit
) {
    LaunchedEffect(project?.status, project?.id) {
        if (project?.status == VideoGenerationWorker.STATUS_COMPLETED) {
            onCompleted(project.id)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = ((project?.progressPercent ?: 0) / 100f).coerceIn(0f, 1f),
        label = "gen_progress"
    )

    val statusText = when {
        project == null -> strings.statusQueued
        project.status == VideoGenerationWorker.STATUS_COMPLETED -> strings.statusCompleted
        project.status == VideoGenerationWorker.STATUS_FAILED -> strings.generationFailedTitle
        project.status == VideoGenerationWorker.STATUS_CANCELLED -> strings.generationCancelledTitle
        project.statusMessage == "PLANNING_SCENES" -> strings.statusPlanningScenes
        project.statusMessage == "MERGING_SCENES" -> strings.statusMergingScenes
        project.statusMessage.startsWith("SCENE_") -> {
            val parts = project.statusMessage.split("_")
            val i = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val total = parts.getOrNull(3)?.toIntOrNull() ?: project.scenesCount
            strings.statusGeneratingScene(i, total)
        }
        else -> strings.statusQueued
    }

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("video_generation_screen")
        ) {
            StudioTopBar(
                title = strings.stepGeneratingTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel,
                onCreditsClick = onCreditsClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (project != null && File(project.sourceImagePath).exists()) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    AsyncImage(
                        model = File(project.sourceImagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                highlighted = true
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (project?.status) {
                        VideoGenerationWorker.STATUS_FAILED,
                        VideoGenerationWorker.STATUS_CANCELLED -> {
                            Icon(
                                imageVector = if (project.status == VideoGenerationWorker.STATUS_FAILED) {
                                    Icons.Filled.ErrorOutline
                                } else {
                                    Icons.Filled.Cancel
                                },
                                contentDescription = null,
                                tint = if (project.status == VideoGenerationWorker.STATUS_FAILED) CrimsonError else AmberWarning,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val errorReadable = when (project.errorMessage) {
                                "BACKEND_NOT_CONFIGURED" -> strings.backendNotConfiguredMsg
                                "NO_INTERNET" -> strings.noInternetMsg
                                "INSUFFICIENT_CREDITS" -> strings.insufficientCreditsError
                                else -> project.errorMessage.orEmpty()
                            }
                            if (errorReadable.isNotBlank()) {
                                Text(
                                    text = errorReadable,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            Text(
                                text = strings.creditsProtectedNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("gen_open_settings_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Settings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.openSettingsBtn)
                                }
                                GradientActionButton(
                                    text = strings.retryBtn,
                                    icon = Icons.Filled.Refresh,
                                    onClick = { onRetry(project) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "gen_retry_button"
                                )
                            }
                        }

                        VideoGenerationWorker.STATUS_COMPLETED -> {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.statusCompleted,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                        }

                        else -> {
                            Box(
                                modifier = Modifier.size(110.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.fillMaxSize(),
                                    color = NeonCyan,
                                    trackColor = ElevatedCharcoal,
                                    strokeWidth = 7.dp
                                )
                                Text(
                                    text = "${project?.progressPercent ?: 0}%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = ElectricViolet,
                                trackColor = ElevatedCharcoal
                            )
                            if (!project?.remoteJobId.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${strings.jobIdLabel} ${project?.remoteJobId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSilver
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            if (project != null) {
                                OutlinedButton(
                                    onClick = { onCancel(project.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("cancel_generation_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Cancel, contentDescription = null, tint = CrimsonError)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.cancelGenerationBtn, color = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
