package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.domain.model.CameraMovement
import com.example.domain.model.VideoStyle
import com.example.localization.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAmbientBackdrop
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.worker.VideoGenerationWorker
import java.io.File
import java.util.Locale

@kotlin.OptIn(ExperimentalLayoutApi::class)
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoPreviewScreen(
    strings: AppStrings,
    creditsBalance: Int,
    project: VideoProjectEntity?,
    onSaveToGallery: (VideoProjectEntity) -> Unit,
    onShare: (VideoProjectEntity) -> Unit,
    onRegenerate: (VideoProjectEntity) -> Unit,
    onDeleteConfirmed: (VideoProjectEntity) -> Unit,
    onBack: () -> Unit,
    onCreditsClick: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val videoFile = project?.outputVideoPath?.let { File(it) }?.takeIf { it.exists() }
    val exoPlayer = remember(videoFile?.absolutePath) {
        if (videoFile != null) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.fromFile(videoFile)))
                repeatMode = Player.REPEAT_MODE_ONE
                prepare()
                playWhenReady = true
            }
        } else {
            null
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer?.release()
        }
    }

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
                .testTag("video_preview_screen")
        ) {
            StudioTopBar(
                title = strings.stepPreviewTitle,
                creditsBalance = creditsBalance,
                onBack = onBack,
                backContentDescription = strings.backLabel,
                onCreditsClick = onCreditsClick
            )

            if (project == null) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(strings.noVideosYet, color = PureWhite)
                }
                return@StudioAmbientBackdrop
            }

            // Video Player Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                highlighted = true,
                contentPadding = PaddingValues(10.dp)
            ) {
                val aspect = when (project.aspectRatio) {
                    "16:9" -> 16f / 9f
                    "1:1" -> 1f
                    else -> 9f / 14f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBlack)
                ) {
                    if (exoPlayer != null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = true
                                    layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            update = { view -> view.player = exoPlayer },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = File(project.sourceImagePath),
                            contentDescription = project.scenarioText,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Metadata chips
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val sizeMb = String.format(
                    Locale.US,
                    "%.2f MB",
                    (project.fileSizeBytes / (1024.0 * 1024.0)).coerceAtLeast(0.01)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(onClick = {}, label = { Text("${project.durationSeconds}${strings.secondsShort}") })
                    AssistChip(onClick = {}, label = { Text(project.quality) })
                    AssistChip(onClick = {}, label = { Text(project.aspectRatio) })
                    if (project.fileSizeBytes > 0L) {
                        AssistChip(onClick = {}, label = { Text("${strings.fileSizeLabel}: $sizeMb") })
                    }
                    AssistChip(onClick = {}, label = { Text(strings.styleName(VideoStyle.fromId(project.styleId))) })
                    AssistChip(onClick = {}, label = { Text(strings.cameraName(CameraMovement.fromId(project.cameraMovementId))) })
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = project.scenarioText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PureWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Actions: Save to Gallery & Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientActionButton(
                    text = strings.saveToGalleryBtn,
                    icon = Icons.Filled.Download,
                    enabled = videoFile != null,
                    onClick = { onSaveToGallery(project) },
                    modifier = Modifier.weight(1f),
                    testTag = "save_gallery_button"
                )
                OutlinedButton(
                    onClick = { onShare(project) },
                    enabled = videoFile != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("share_video_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.shareVideoBtn)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Secondary Actions: Regenerate & Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onRegenerate(project) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("regenerate_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.regenerateBtn)
                }

                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("delete_video_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = CrimsonError)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.deleteVideoBtn, color = CrimsonError)
                }
            }
        }
    }

    if (showDeleteConfirm && project != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.confirmDeleteTitle) },
            text = { Text(strings.confirmDeleteMsg) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteConfirmed(project)
                    }
                ) {
                    Text(strings.confirmBtn, color = CrimsonError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }
}

@Composable
fun HistoryScreen(
    strings: AppStrings,
    creditsBalance: Int,
    projects: List<VideoProjectEntity>,
    savedScripts: List<SavedScriptEntity>,
    onOpenProject: (VideoProjectEntity) -> Unit,
    onRegenerate: (VideoProjectEntity) -> Unit,
    onDeleteProject: (VideoProjectEntity) -> Unit,
    onLoadScript: (SavedScriptEntity) -> Unit,
    onDeleteScript: (String) -> Unit,
    onCreditsClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    StudioAmbientBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("history_screen")
        ) {
            StudioTopBar(
                title = strings.stepHistoryTitle,
                creditsBalance = creditsBalance,
                onCreditsClick = onCreditsClick
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ElevatedCharcoal.copy(alpha = 0.7f),
                contentColor = PureWhite,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ElectricViolet
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${strings.tabVideos} (${projects.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.tabSavedScripts} (${savedScripts.size})") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                if (projects.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassCard {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_empty_vault),
                                    contentDescription = strings.noVideosYet,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(strings.noVideosYet, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(strings.noVideosTip, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(projects, key = { it.id }) { project ->
                            GlassCard(onClick = { onOpenProject(project) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = File(project.sourceImagePath),
                                        contentDescription = project.scenarioText,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (project.status == VideoGenerationWorker.STATUS_COMPLETED) {
                                                    EmeraldSuccess.copy(alpha = 0.2f)
                                                } else {
                                                    CrimsonError.copy(alpha = 0.2f)
                                                }
                                            ) {
                                                Text(
                                                    text = project.status,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (project.status == VideoGenerationWorker.STATUS_COMPLETED) {
                                                        EmeraldSuccess
                                                    } else {
                                                        CrimsonError
                                                    },
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "${project.durationSeconds}${strings.secondsShort} • ${project.quality}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NeonCyan
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = project.scenarioText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PureWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TextButton(onClick = { onOpenProject(project) }) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(strings.previewBtn)
                                            }
                                            TextButton(onClick = { onRegenerate(project) }) {
                                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(strings.regenerateBtn)
                                            }
                                            IconButton(onClick = { onDeleteProject(project) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = strings.deleteVideoBtn, tint = CrimsonError)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (savedScripts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassCard {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.EditNote, contentDescription = null, tint = LuminousViolet, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(strings.noSavedScriptsTip, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(savedScripts, key = { it.id }) { script ->
                            GlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(script.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = script.scenarioText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        TextButton(onClick = { onLoadScript(script) }) {
                                            Text(strings.loadScriptBtn, color = NeonCyan)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteScript(script.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = strings.deleteVideoBtn, tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
