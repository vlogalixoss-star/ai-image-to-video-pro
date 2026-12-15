package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.StudioDraftEntity
import com.example.localization.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAmbientBackdrop
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGlassBorder
import com.example.ui.viewmodel.AiTaskState
import java.io.File

@Composable
fun ImagePickerScreen(
    strings: AppStrings,
    creditsBalance: Int,
    draft: StudioDraftEntity,
    isProcessing: Boolean,
    onImageSelected: (android.net.Uri) -> Unit,
    onClearImage: () -> Unit,
    onNextScenario: () -> Unit,
    onBack: () -> Unit,
    onCreditsClick: () -> Unit
) {
    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageSelected(uri)
        }
    }

    val hasValidImage = !draft.imagePath.isNullOrBlank() && File(draft.imagePath).exists()

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
                .testTag("image_picker_screen")
        ) {
            StudioTopBar(
                title = strings.stepImageTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel,
                onCreditsClick = onCreditsClick
            )

            Text(
                text = strings.stepImageSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MutedSilver,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                highlighted = hasValidImage,
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                    }
                } else if (hasValidImage) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = File(draft.imagePath!!),
                            contentDescription = strings.imageReady,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            val kb = (draft.imageSizeBytes / 1024L).coerceAtLeast(1L)
                            Text(
                                text = "${draft.imageWidth}×${draft.imageHeight} • ${kb}KB",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(listOf(ElectricViolet, NeonCyan)),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = strings.pickFromGallery,
                            tint = LuminousViolet,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.noImageSelected,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.pickFromGallery,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pick_gallery_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hasValidImage) strings.replaceImage else strings.pickFromGallery)
                }

                if (hasValidImage) {
                    OutlinedButton(
                        onClick = onClearImage,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("clear_image_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Clear, contentDescription = strings.clearImage)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            GradientActionButton(
                text = strings.continueToScenario,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = hasValidImage && !isProcessing,
                onClick = onNextScenario,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                testTag = "continue_to_scenario_button"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScenarioEditorScreen(
    strings: AppStrings,
    creditsBalance: Int,
    draft: StudioDraftEntity,
    aiTaskState: AiTaskState,
    savedScripts: List<SavedScriptEntity>,
    onScenarioChange: (String) -> Unit,
    onNegativePromptChange: (String) -> Unit,
    onCueChange: (motion: String?, camera: String?, lighting: String?, background: String?) -> Unit,
    onAutoGenerate: () -> Unit,
    onEnhance: () -> Unit,
    onDismissAiError: () -> Unit,
    onSaveScript: (String) -> Unit,
    onLoadScript: (SavedScriptEntity) -> Unit,
    onDeleteScript: (String) -> Unit,
    onPickImageFirst: () -> Unit,
    onNextSettings: () -> Unit,
    onBack: () -> Unit,
    onCreditsClick: () -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var scriptTitleInput by remember { mutableStateOf("") }
    var showSavedScriptsSheet by remember { mutableStateOf(false) }
    var showCues by remember { mutableStateOf(false) }

    val hasValidImage = !draft.imagePath.isNullOrBlank() && File(draft.imagePath).exists()
    val isAiLoading = aiTaskState is AiTaskState.Loading

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("scenario_editor_screen")
        ) {
            StudioTopBar(
                title = strings.stepScenarioTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel,
                onCreditsClick = onCreditsClick
            )

            // 1. Source image pinned at top
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                onClick = onPickImageFirst,
                contentPadding = PaddingValues(10.dp)
            ) {
                if (hasValidImage) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = File(draft.imagePath!!),
                            contentDescription = strings.imageReady,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = strings.pickFromGallery,
                            tint = LuminousViolet
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.noImageSelected, color = MutedSilver)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Large Scenario TextBox DIRECTLY BELOW the image
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                highlighted = true
            ) {
                OutlinedTextField(
                    value = draft.scenarioText,
                    onValueChange = onScenarioChange,
                    placeholder = {
                        Text(
                            text = strings.scenarioHint,
                            color = MutedSilver
                        )
                    },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scenario_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = SubtleGlassBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = NeonCyan
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Example prompt helper chip (tappable to insert example)
                Surface(
                    onClick = { onScenarioChange(strings.scenarioExampleText) },
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedCharcoal
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = strings.scenarioExampleLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.scenarioExampleText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // AI Action Chips: Auto-Generate, AI Enhance, Clear, Save, Saved Scripts
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = onAutoGenerate,
                        enabled = hasValidImage && !isAiLoading,
                        label = { Text(strings.aiAutoGenerateBtn) },
                        leadingIcon = {
                            if (isAiLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = NeonCyan
                                )
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeonCyan)
                            }
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = ElevatedCharcoal,
                            labelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("ai_auto_generate_button")
                    )

                    AssistChip(
                        onClick = onEnhance,
                        enabled = draft.scenarioText.isNotBlank() && !isAiLoading,
                        label = { Text(strings.aiEnhanceBtn) },
                        leadingIcon = {
                            Icon(Icons.Filled.AutoFixHigh, contentDescription = null, tint = LuminousViolet)
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = ElevatedCharcoal,
                            labelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("ai_enhance_button")
                    )

                    AssistChip(
                        onClick = { onScenarioChange("") },
                        enabled = draft.scenarioText.isNotBlank(),
                        label = { Text(strings.clearTextBtn) },
                        leadingIcon = {
                            Icon(Icons.Filled.Clear, contentDescription = null)
                        },
                        modifier = Modifier.testTag("clear_scenario_button")
                    )

                    AssistChip(
                        onClick = {
                            scriptTitleInput = ""
                            showSaveDialog = true
                        },
                        enabled = draft.scenarioText.isNotBlank(),
                        label = { Text(strings.saveScriptBtn) },
                        leadingIcon = {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, tint = EmeraldSuccess)
                        },
                        modifier = Modifier.testTag("save_script_button")
                    )

                    AssistChip(
                        onClick = { showSavedScriptsSheet = true },
                        label = { Text("${strings.savedScriptsBtn} (${savedScripts.size})") },
                        leadingIcon = {
                            Icon(Icons.Filled.Bookmarks, contentDescription = null)
                        },
                        modifier = Modifier.testTag("saved_scripts_button")
                    )
                }

                if (aiTaskState is AiTaskState.Error) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = CrimsonError.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = aiTaskState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onDismissAiError) {
                                Icon(Icons.Filled.Clear, contentDescription = strings.cancelBtn, tint = PureWhite)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Directing Cues & Negative Prompt
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = LuminousViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.directingCuesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                    TextButton(onClick = { showCues = !showCues }) {
                        Text(if (showCues) "▲" else "▼", color = NeonCyan)
                    }
                }

                if (showCues) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.motionCue,
                        onValueChange = { onCueChange(it, null, null, null) },
                        label = { Text(strings.motionCueLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.cameraCue,
                        onValueChange = { onCueChange(null, it, null, null) },
                        label = { Text(strings.cameraCueLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.lightingCue,
                        onValueChange = { onCueChange(null, null, it, null) },
                        label = { Text(strings.lightingCueLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.backgroundCue,
                        onValueChange = { onCueChange(null, null, null, it) },
                        label = { Text(strings.backgroundCueLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = draft.negativePrompt,
                    onValueChange = onNegativePromptChange,
                    label = { Text(strings.negativePromptLabel) },
                    placeholder = { Text(strings.negativePromptHint, color = MutedSilver) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("negative_prompt_input")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            GradientActionButton(
                text = strings.continueToSettings,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                enabled = hasValidImage && draft.scenarioText.isNotBlank(),
                onClick = onNextSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                testTag = "continue_to_settings_button"
            )
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.saveScriptBtn) },
            text = {
                OutlinedTextField(
                    value = scriptTitleInput,
                    onValueChange = { scriptTitleInput = it },
                    label = { Text(strings.enterScriptTitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveScript(scriptTitleInput)
                        showSaveDialog = false
                    }
                ) {
                    Text(strings.saveScriptBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (showSavedScriptsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSavedScriptsSheet = false },
            containerColor = ElevatedCharcoal
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = strings.savedScriptsBtn,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (savedScripts.isEmpty()) {
                    Text(
                        text = strings.noSavedScriptsTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(savedScripts, key = { it.id }) { script ->
                            GlassCard(
                                onClick = {
                                    onLoadScript(script)
                                    showSavedScriptsSheet = false
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = script.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = script.scenarioText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onDeleteScript(script.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = strings.deleteVideoBtn,
                                            tint = CrimsonError
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
