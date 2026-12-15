package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.ai.ScenarioAiService
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CreditTransactionEntity
import com.example.data.local.entity.CreditWalletEntity
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.StudioDraftEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.data.media.GalleryExporter
import com.example.data.media.ImageStorageHelper
import com.example.data.preferences.SettingsDataStore
import com.example.data.preferences.UserSettings
import com.example.data.remote.BackendGatewayVideoProvider
import com.example.domain.model.AppLanguage
import com.example.domain.model.CameraMovement
import com.example.domain.model.ProviderCapabilities
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.domain.model.VideoStyle
import com.example.worker.VideoGenerationWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.File
import java.util.UUID

class StudioRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val draftDao = db.studioDraftDao()
    private val projectDao = db.videoProjectDao()
    private val scriptDao = db.savedScriptDao()
    private val creditDao = db.creditDao()
    private val settingsStore = SettingsDataStore(context)
    private val aiService = ScenarioAiService()
    private val videoProvider = BackendGatewayVideoProvider(context)
    private val workManager = WorkManager.getInstance(context)

    val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow
    val draftFlow: Flow<StudioDraftEntity?> = draftDao.observeDraft()
    val projectsFlow: Flow<List<VideoProjectEntity>> = projectDao.observeAllProjects()
    val savedScriptsFlow: Flow<List<SavedScriptEntity>> = scriptDao.observeAllScripts()
    val walletFlow: Flow<CreditWalletEntity?> = creditDao.observeWallet()
    val transactionsFlow: Flow<List<CreditTransactionEntity>> = creditDao.observeTransactions()

    suspend fun initializeWalletAndDraft() {
        creditDao.ensureInitialized(welcomeBonus = 100)
        if (draftDao.getDraft() == null) {
            val settings = settingsStore.settingsFlow.first()
            draftDao.upsertDraft(
                StudioDraftEntity(
                    id = 1,
                    durationSeconds = settings.defaultDurationSeconds,
                    aspectRatio = settings.defaultAspectRatio.label,
                    quality = settings.defaultQuality.label
                )
            )
        }
    }

    suspend fun updateDraft(transform: (StudioDraftEntity) -> StudioDraftEntity) {
        val current = draftDao.getDraft() ?: StudioDraftEntity()
        draftDao.upsertDraft(transform(current).copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun savePickedImage(uri: Uri): Result<StudioDraftEntity> {
        val saved = ImageStorageHelper.copyAndOptimizeImage(context, uri)
        return saved.map { res ->
            val current = draftDao.getDraft() ?: StudioDraftEntity()
            // Remove old cached draft source image if it is not referenced by any project
            val updated = current.copy(
                id = 1,
                imagePath = res.localPath,
                imageWidth = res.width,
                imageHeight = res.height,
                imageSizeBytes = res.sizeBytes,
                updatedAt = System.currentTimeMillis()
            )
            draftDao.upsertDraft(updated)
            updated
        }
    }

    suspend fun clearDraftImage() {
        updateDraft { it.copy(imagePath = null, imageWidth = 0, imageHeight = 0, imageSizeBytes = 0L) }
    }

    suspend fun generateScenarioFromDraftImage(language: AppLanguage): Result<String> = runCatching {
        val draft = draftDao.getDraft() ?: throw IllegalStateException("No draft found")
        val imagePath = draft.imagePath ?: throw IllegalStateException("No image selected")
        val bitmap = ImageStorageHelper.loadScaledBitmap(imagePath, maxSizePx = 1024)
            ?: throw IllegalStateException("Unable to load selected image")
        try {
            val generated = aiService.generateScenarioFromImage(bitmap, language)
            updateDraft { it.copy(scenarioText = generated) }
            generated
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun enhanceDraftScenario(language: AppLanguage): Result<String> = runCatching {
        val draft = draftDao.getDraft() ?: throw IllegalStateException("No draft found")
        if (draft.scenarioText.isBlank()) {
            throw IllegalStateException("Please enter a scenario first")
        }
        val enhanced = aiService.enhanceScenario(
            currentScenario = draft.scenarioText,
            motionCue = draft.motionCue,
            cameraCue = draft.cameraCue,
            lightingCue = draft.lightingCue,
            backgroundCue = draft.backgroundCue,
            language = language
        )
        updateDraft { it.copy(scenarioText = enhanced) }
        enhanced
    }

    suspend fun saveCurrentScript(title: String, language: AppLanguage) {
        val draft = draftDao.getDraft() ?: return
        if (draft.scenarioText.isBlank()) return
        scriptDao.insertScript(
            SavedScriptEntity(
                id = UUID.randomUUID().toString(),
                title = title.ifBlank { draft.scenarioText.take(40) },
                scenarioText = draft.scenarioText,
                negativePrompt = draft.negativePrompt,
                languageCode = language.code
            )
        )
    }

    suspend fun deleteSavedScript(id: String) = scriptDao.deleteScript(id)

    suspend fun loadSavedScriptIntoDraft(script: SavedScriptEntity) {
        updateDraft {
            it.copy(
                scenarioText = script.scenarioText,
                negativePrompt = script.negativePrompt
            )
        }
    }

    suspend fun startVideoGeneration(capabilities: ProviderCapabilities): Result<String> = runCatching {
        val draft = draftDao.getDraft() ?: throw IllegalStateException("No active draft")
        val imagePath = draft.imagePath ?: throw IllegalStateException("IMAGE_REQUIRED")
        if (draft.scenarioText.isBlank()) throw IllegalStateException("SCENARIO_REQUIRED")
        if (!capabilities.isDurationExecutable(draft.durationSeconds)) {
            throw IllegalStateException("UNSUPPORTED_DURATION")
        }

        val settings = settingsStore.settingsFlow.first()
        val projectId = UUID.randomUUID().toString()
        val scenesCount = capabilities.sceneCountForDuration(draft.durationSeconds)

        // Copy source image to dedicated project snapshot so editing draft later never breaks project history
        val sourceFile = File(imagePath)
        val projectImageDir = File(context.filesDir, "images").apply { mkdirs() }
        val snapshotImage = File(projectImageDir, "proj_${projectId}.jpg")
        if (sourceFile.exists()) {
            sourceFile.copyTo(snapshotImage, overwrite = true)
        }

        val fullPrompt = buildString {
            append(draft.scenarioText.trim())
            if (draft.motionCue.isNotBlank()) append(". Motion: ${draft.motionCue.trim()}")
            if (draft.cameraCue.isNotBlank()) append(". Camera: ${draft.cameraCue.trim()}")
            if (draft.lightingCue.isNotBlank()) append(". Lighting: ${draft.lightingCue.trim()}")
            if (draft.backgroundCue.isNotBlank()) append(". Background: ${draft.backgroundCue.trim()}")
            append(". Style: ${VideoStyle.fromId(draft.styleId).id}")
            append(". Camera movement: ${CameraMovement.fromId(draft.cameraMovementId).id}")
        }

        val project = VideoProjectEntity(
            id = projectId,
            sourceImagePath = snapshotImage.absolutePath,
            outputVideoPath = null,
            scenarioText = fullPrompt,
            negativePrompt = draft.negativePrompt,
            durationSeconds = draft.durationSeconds,
            aspectRatio = draft.aspectRatio,
            quality = draft.quality,
            styleId = draft.styleId,
            cameraMovementId = draft.cameraMovementId,
            providerId = settings.selectedProvider.id,
            remoteJobId = null,
            status = VideoGenerationWorker.STATUS_QUEUED,
            progressPercent = 0,
            statusMessage = "QUEUED",
            errorMessage = null,
            fileSizeBytes = 0L,
            creditsCharged = 0,
            scenesCount = scenesCount
        )
        projectDao.upsertProject(project)

        val workRequest = OneTimeWorkRequestBuilder<VideoGenerationWorker>()
            .setInputData(workDataOf(VideoGenerationWorker.KEY_PROJECT_ID to projectId))
            .addTag("video_gen_$projectId")
            .build()

        workManager.enqueueUniqueWork(
            "video_gen_$projectId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
        projectId
    }

    fun cancelGeneration(projectId: String) {
        workManager.cancelUniqueWork("video_gen_$projectId")
    }

    fun observeProject(projectId: String): Flow<VideoProjectEntity?> = projectDao.observeProject(projectId)

    suspend fun regenerateFromProject(project: VideoProjectEntity) {
        val imgFile = File(project.sourceImagePath)
        updateDraft {
            it.copy(
                imagePath = if (imgFile.exists()) project.sourceImagePath else it.imagePath,
                scenarioText = project.scenarioText,
                negativePrompt = project.negativePrompt,
                durationSeconds = project.durationSeconds,
                aspectRatio = project.aspectRatio,
                quality = project.quality,
                styleId = project.styleId,
                cameraMovementId = project.cameraMovementId
            )
        }
    }

    suspend fun deleteProject(project: VideoProjectEntity) {
        project.outputVideoPath?.let { path -> File(path).delete() }
        File(project.sourceImagePath).delete()
        projectDao.deleteProject(project.id)
    }

    suspend fun saveVideoToGallery(project: VideoProjectEntity): Result<Uri> {
        val path = project.outputVideoPath ?: return Result.failure(IllegalStateException("No video file"))
        return GalleryExporter.saveVideoToGallery(context, path, project.scenarioText)
    }

    fun buildShareIntent(project: VideoProjectEntity, title: String) =
        project.outputVideoPath?.let { GalleryExporter.buildShareIntent(context, it, title) }

    suspend fun fetchProviderCapabilities(
        providerType: VideoProviderType,
        backendBaseUrl: String
    ): ProviderCapabilities {
        return videoProvider.fetchCapabilities(providerType, backendBaseUrl)
            .getOrElse { providerType.defaultCapabilities }
    }

    suspend fun testBackendConnection(backendBaseUrl: String): Result<String> =
        videoProvider.testConnection(backendBaseUrl)

    suspend fun setLanguage(language: AppLanguage) = settingsStore.setLanguage(language)
    suspend fun setProvider(provider: VideoProviderType) = settingsStore.setProvider(provider)
    suspend fun setBackendBaseUrl(url: String) = settingsStore.setBackendBaseUrl(url)
    suspend fun setDefaultDuration(seconds: Int) {
        settingsStore.setDefaultDuration(seconds)
        updateDraft { it.copy(durationSeconds = seconds) }
    }
    suspend fun setDefaultQuality(quality: VideoQuality) {
        settingsStore.setDefaultQuality(quality)
        updateDraft { it.copy(quality = quality.label) }
    }
    suspend fun setDefaultAspectRatio(ratio: VideoAspectRatio) {
        settingsStore.setDefaultAspectRatio(ratio)
        updateDraft { it.copy(aspectRatio = ratio.label) }
    }
}
