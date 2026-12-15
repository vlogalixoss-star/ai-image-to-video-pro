package com.example.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.ai.ScenarioAiService
import com.example.data.local.AppDatabase
import com.example.data.media.Media3VideoClipMerger
import com.example.data.preferences.SettingsDataStore
import com.example.data.remote.BackendGatewayVideoProvider
import com.example.data.remote.BackendNotConfiguredException
import com.example.data.remote.NoInternetException
import com.example.data.remote.VideoGenerationJobInput
import com.example.domain.model.CameraMovement
import com.example.domain.model.CreditPricing
import com.example.domain.model.ScenePromptSegment
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.domain.model.VideoStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.io.File

private const val TAG = "VideoGenerationWorker"

class VideoGenerationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_PROJECT_ID = "project_id"
        const val STATUS_QUEUED = "QUEUED"
        const val STATUS_RUNNING = "RUNNING"
        const val STATUS_MERGING = "MERGING"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_FAILED = "FAILED"
        const val STATUS_CANCELLED = "CANCELLED"
    }

    override suspend fun doWork(): Result {
        val projectId = inputData.getString(KEY_PROJECT_ID) ?: return Result.failure()
        val db = AppDatabase.getInstance(applicationContext)
        val projectDao = db.videoProjectDao()
        val creditDao = db.creditDao()
        val settingsStore = SettingsDataStore(applicationContext)

        val project = projectDao.getProject(projectId) ?: return Result.failure()
        val settings = settingsStore.settingsFlow.first()
        val provider = BackendGatewayVideoProvider(applicationContext)
        val aiService = ScenarioAiService()
        val clipMerger = Media3VideoClipMerger(applicationContext)

        val providerType = VideoProviderType.fromId(project.providerId)
        val quality = VideoQuality.fromLabel(project.quality)
        val aspectRatio = VideoAspectRatio.fromLabel(project.aspectRatio)
        val style = VideoStyle.fromId(project.styleId)
        val cameraMovement = CameraMovement.fromId(project.cameraMovementId)
        val requiredCredits = CreditPricing.calculateCredits(project.durationSeconds, quality)

        var lastRemoteJobId: String? = project.remoteJobId
        val tempClips = mutableListOf<File>()

        try {
            // 1. Validate credit balance upfront (never deduct until success!)
            creditDao.ensureInitialized()
            val wallet = creditDao.getWallet()
            if (wallet == null || wallet.balance < requiredCredits) {
                projectDao.updateProgress(
                    id = projectId,
                    status = STATUS_FAILED,
                    progress = 0,
                    statusMessage = "INSUFFICIENT_CREDITS",
                    errorMessage = "INSUFFICIENT_CREDITS"
                )
                return Result.failure()
            }

            // 2. Validate backend configuration & internet connectivity
            if (settings.backendBaseUrl.isBlank()) {
                throw BackendNotConfiguredException()
            }
            if (!provider.isNetworkAvailable()) {
                throw NoInternetException()
            }

            // 3. Fetch live provider capabilities and respect duration boundaries
            val capabilities = provider.fetchCapabilities(providerType, settings.backendBaseUrl)
                .getOrElse { providerType.defaultCapabilities }

            if (!capabilities.isDurationExecutable(project.durationSeconds)) {
                throw IllegalStateException(
                    "Selected duration (${project.durationSeconds}s) exceeds provider maximum (${capabilities.maxSingleClipSeconds}s)."
                )
            }

            // 4. Split scenario into continuous scenes if duration > provider single clip max
            projectDao.updateProgress(
                id = projectId,
                status = STATUS_RUNNING,
                progress = 5,
                statusMessage = "PLANNING_SCENES"
            )

            val segments: List<ScenePromptSegment> = if (project.durationSeconds > capabilities.maxSingleClipSeconds) {
                runCatching {
                    aiService.splitScenarioIntoScenes(
                        scenarioText = project.scenarioText,
                        negativePrompt = project.negativePrompt,
                        totalDurationSeconds = project.durationSeconds,
                        maxClipSeconds = capabilities.maxSingleClipSeconds,
                        style = style,
                        cameraMovement = cameraMovement
                    )
                }.getOrElse { fallbackErr ->
                    Log.w(TAG, "AI scene split failed, using deterministic scene partitioning", fallbackErr)
                    val count = capabilities.sceneCountForDuration(project.durationSeconds)
                    val base = project.durationSeconds / count
                    (1..count).map { idx ->
                        ScenePromptSegment(
                            sceneIndex = idx,
                            durationSeconds = if (idx == count) project.durationSeconds - base * (count - 1) else base,
                            prompt = "${project.scenarioText} (Scene $idx of $count, maintain exact character and lighting continuity)",
                            continuityNotes = "Part $idx/$count"
                        )
                    }
                }
            } else {
                listOf(
                    ScenePromptSegment(
                        sceneIndex = 1,
                        durationSeconds = project.durationSeconds,
                        prompt = project.scenarioText,
                        continuityNotes = ""
                    )
                )
            }

            val sourceFile = File(project.sourceImagePath)
            val clipsDir = File(applicationContext.cacheDir, "clips/$projectId").apply { mkdirs() }

            // 5. Generate each scene clip via unified provider API
            segments.forEachIndexed { index, segment ->
                val clipFile = File(clipsDir, "scene_${index + 1}.mp4")
                val clipResult = provider.generateClip(
                    input = VideoGenerationJobInput(
                        providerType = providerType,
                        backendBaseUrl = settings.backendBaseUrl,
                        imageFile = sourceFile,
                        prompt = segment.prompt,
                        negativePrompt = project.negativePrompt,
                        durationSeconds = segment.durationSeconds,
                        aspectRatio = aspectRatio,
                        quality = quality,
                        style = style,
                        cameraMovement = cameraMovement,
                        sceneIndex = segment.sceneIndex,
                        totalScenes = segments.size,
                        continuityNotes = segment.continuityNotes
                    ),
                    outputFile = clipFile,
                    onJobCreated = { remoteId ->
                        lastRemoteJobId = remoteId
                        projectDao.updateProgress(
                            id = projectId,
                            status = STATUS_RUNNING,
                            progress = 10 + (index * 75 / segments.size),
                            statusMessage = "SCENE_${index + 1}_OF_${segments.size}",
                            remoteJobId = remoteId
                        )
                    },
                    onProgress = { clipPercent, _ ->
                        val baseProgress = 10 + (index * 75 / segments.size)
                        val slice = 75 / segments.size
                        val overall = (baseProgress + (clipPercent * slice / 100)).coerceIn(10, 85)
                        projectDao.updateProgress(
                            id = projectId,
                            status = STATUS_RUNNING,
                            progress = overall,
                            statusMessage = "SCENE_${index + 1}_OF_${segments.size}"
                        )
                    }
                )
                val generatedClip = clipResult.getOrThrow()
                tempClips.add(generatedClip)
            }

            // 6. Stitch multiple clips seamlessly via Media3 Transformer if needed
            val videosDir = File(applicationContext.filesDir, "videos").apply { mkdirs() }
            val finalVideoFile = File(videosDir, "video_$projectId.mp4")

            if (tempClips.size > 1) {
                projectDao.updateProgress(
                    id = projectId,
                    status = STATUS_MERGING,
                    progress = 88,
                    statusMessage = "MERGING_SCENES"
                )
                clipMerger.mergeClips(tempClips, finalVideoFile) { mergePct ->
                    // Best-effort non-blocking update
                }.getOrThrow()
            } else {
                tempClips.first().copyTo(finalVideoFile, overwrite = true)
            }

            // 7. Deduct credits ONLY after full success, using idempotent referenceKey
            val deducted = creditDao.deductCreditsIdempotent(
                referenceKey = "gen_$projectId",
                amount = requiredCredits,
                projectId = projectId,
                description = "${project.durationSeconds}s ${project.quality} (${segments.size} scene(s))"
            )
            if (!deducted) {
                finalVideoFile.delete()
                throw IllegalStateException("INSUFFICIENT_CREDITS")
            }

            // 8. Persist completed project
            val completedProject = project.copy(
                outputVideoPath = finalVideoFile.absolutePath,
                remoteJobId = lastRemoteJobId,
                status = STATUS_COMPLETED,
                progressPercent = 100,
                statusMessage = "COMPLETED",
                errorMessage = null,
                fileSizeBytes = finalVideoFile.length(),
                creditsCharged = requiredCredits,
                scenesCount = segments.size,
                updatedAt = System.currentTimeMillis()
            )
            projectDao.upsertProject(completedProject)

            // Clean temporary scene clips
            clipsDir.deleteRecursively()
            return Result.success()
        } catch (e: CancellationException) {
            lastRemoteJobId?.let { remoteId ->
                provider.cancelRemoteJob(settings.backendBaseUrl, remoteId)
            }
            projectDao.updateProgress(
                id = projectId,
                status = STATUS_CANCELLED,
                progress = 0,
                statusMessage = "CANCELLED",
                errorMessage = "CANCELLED_BY_USER"
            )
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Video generation failed for project $projectId", e)
            val code = when (e) {
                is BackendNotConfiguredException -> "BACKEND_NOT_CONFIGURED"
                is NoInternetException -> "NO_INTERNET"
                else -> e.localizedMessage ?: "GENERATION_FAILED"
            }
            projectDao.updateProgress(
                id = projectId,
                status = STATUS_FAILED,
                progress = 0,
                statusMessage = "FAILED",
                errorMessage = code
            )
            return Result.failure()
        }
    }
}
