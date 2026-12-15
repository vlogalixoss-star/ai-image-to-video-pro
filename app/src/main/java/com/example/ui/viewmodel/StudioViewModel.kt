package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CreditTransactionEntity
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.StudioDraftEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.data.preferences.UserSettings
import com.example.data.repository.StudioRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.CameraMovement
import com.example.domain.model.ProviderCapabilities
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.domain.model.VideoStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudioViewModel"

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Error(val message: String) : AiTaskState
}

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Success(val info: String) : ConnectionTestState
    data class Error(val message: String) : ConnectionTestState
}

data class StudioUiState(
    val settings: UserSettings = UserSettings(),
    val draft: StudioDraftEntity = StudioDraftEntity(),
    val projects: List<VideoProjectEntity> = emptyList(),
    val savedScripts: List<SavedScriptEntity> = emptyList(),
    val creditsBalance: Int = 100,
    val transactions: List<CreditTransactionEntity> = emptyList(),
    val providerCapabilities: ProviderCapabilities = VideoProviderType.UNIFIED_CINEMA_GATEWAY.defaultCapabilities,
    val isImageProcessing: Boolean = false,
    val aiTaskState: AiTaskState = AiTaskState.Idle,
    val connectionTestState: ConnectionTestState = ConnectionTestState.Idle
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudioRepository(application.applicationContext)

    private val _capabilities = MutableStateFlow(VideoProviderType.UNIFIED_CINEMA_GATEWAY.defaultCapabilities)
    private val _isImageProcessing = MutableStateFlow(false)
    private val _aiTaskState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    private val _connectionTestState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<StudioUiState> = combine(
        repository.settingsFlow,
        repository.draftFlow,
        repository.projectsFlow,
        repository.savedScriptsFlow,
        repository.walletFlow,
        repository.transactionsFlow,
        _capabilities,
        _isImageProcessing,
        _aiTaskState,
        _connectionTestState
    ) { values ->
        val settings = values[0] as UserSettings
        val draft = (values[1] as? StudioDraftEntity) ?: StudioDraftEntity()
        @Suppress("UNCHECKED_CAST")
        val projects = values[2] as List<VideoProjectEntity>
        @Suppress("UNCHECKED_CAST")
        val scripts = values[3] as List<SavedScriptEntity>
        val wallet = values[4] as? com.example.data.local.entity.CreditWalletEntity
        @Suppress("UNCHECKED_CAST")
        val transactions = values[5] as List<CreditTransactionEntity>
        val caps = values[6] as ProviderCapabilities
        val imgProcessing = values[7] as Boolean
        val aiState = values[8] as AiTaskState
        val connState = values[9] as ConnectionTestState

        StudioUiState(
            settings = settings,
            draft = draft,
            projects = projects,
            savedScripts = scripts,
            creditsBalance = wallet?.balance ?: 100,
            transactions = transactions,
            providerCapabilities = caps,
            isImageProcessing = imgProcessing,
            aiTaskState = aiState,
            connectionTestState = connState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioUiState()
    )

    init {
        viewModelScope.launch {
            repository.initializeWalletAndDraft()
            repository.settingsFlow.collect { settings ->
                val caps = repository.fetchProviderCapabilities(
                    settings.selectedProvider,
                    settings.backendBaseUrl
                )
                _capabilities.value = caps
                // Ensure current draft duration/quality respects active provider capabilities
                val draft = uiState.value.draft
                var needsFix = false
                var fixedDuration = draft.durationSeconds
                var fixedQuality = VideoQuality.fromLabel(draft.quality)
                if (!caps.isDurationExecutable(fixedDuration)) {
                    fixedDuration = caps.maxSingleClipSeconds.coerceAtMost(15)
                    needsFix = true
                }
                if (fixedQuality !in caps.supportedQualities) {
                    fixedQuality = caps.supportedQualities.firstOrNull() ?: VideoQuality.P720
                    needsFix = true
                }
                if (needsFix) {
                    repository.updateDraft {
                        it.copy(durationSeconds = fixedDuration, quality = fixedQuality.label)
                    }
                }
            }
        }
    }

    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            _isImageProcessing.value = true
            val result = repository.savePickedImage(uri)
            _isImageProcessing.value = false
            result.onFailure { err ->
                Log.e(TAG, "Failed to optimize picked image", err)
                _events.tryEmit(err.localizedMessage ?: "Failed to load image")
            }
        }
    }

    fun clearDraftImage() {
        viewModelScope.launch {
            repository.clearDraftImage()
        }
    }

    fun updateScenarioText(text: String) {
        viewModelScope.launch {
            repository.updateDraft { it.copy(scenarioText = text) }
        }
    }

    fun updateNegativePrompt(text: String) {
        viewModelScope.launch {
            repository.updateDraft { it.copy(negativePrompt = text) }
        }
    }

    fun updateCues(
        motion: String? = null,
        camera: String? = null,
        lighting: String? = null,
        background: String? = null
    ) {
        viewModelScope.launch {
            repository.updateDraft { current ->
                current.copy(
                    motionCue = motion ?: current.motionCue,
                    cameraCue = camera ?: current.cameraCue,
                    lightingCue = lighting ?: current.lightingCue,
                    backgroundCue = background ?: current.backgroundCue
                )
            }
        }
    }

    fun updateVideoSettings(
        durationSeconds: Int? = null,
        aspectRatio: VideoAspectRatio? = null,
        quality: VideoQuality? = null,
        style: VideoStyle? = null,
        cameraMovement: CameraMovement? = null
    ) {
        viewModelScope.launch {
            repository.updateDraft { current ->
                current.copy(
                    durationSeconds = durationSeconds ?: current.durationSeconds,
                    aspectRatio = aspectRatio?.label ?: current.aspectRatio,
                    quality = quality?.label ?: current.quality,
                    styleId = style?.id ?: current.styleId,
                    cameraMovementId = cameraMovement?.id ?: current.cameraMovementId
                )
            }
        }
    }

    fun autoGenerateScenario() {
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Loading
            try {
                val lang = uiState.value.settings.language
                val res = repository.generateScenarioFromDraftImage(lang)
                res.onSuccess {
                    _aiTaskState.value = AiTaskState.Idle
                }.onFailure { e ->
                    if (e is CancellationException) throw e
                    Log.e(TAG, "Auto scenario generation failed", e)
                    _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "AI generation failed")
                }
            } catch (e: CancellationException) {
                _aiTaskState.value = AiTaskState.Idle
                throw e
            }
        }
    }

    fun enhanceScenario() {
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Loading
            try {
                val lang = uiState.value.settings.language
                val res = repository.enhanceDraftScenario(lang)
                res.onSuccess {
                    _aiTaskState.value = AiTaskState.Idle
                }.onFailure { e ->
                    if (e is CancellationException) throw e
                    Log.e(TAG, "Scenario enhancement failed", e)
                    _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "AI enhancement failed")
                }
            } catch (e: CancellationException) {
                _aiTaskState.value = AiTaskState.Idle
                throw e
            }
        }
    }

    fun dismissAiError() {
        _aiTaskState.value = AiTaskState.Idle
    }

    fun saveCurrentScript(title: String, successMsg: String) {
        viewModelScope.launch {
            repository.saveCurrentScript(title, uiState.value.settings.language)
            _events.tryEmit(successMsg)
        }
    }

    fun loadSavedScript(script: SavedScriptEntity) {
        viewModelScope.launch {
            repository.loadSavedScriptIntoDraft(script)
        }
    }

    fun deleteSavedScript(id: String) {
        viewModelScope.launch {
            repository.deleteSavedScript(id)
        }
    }

    fun startVideoGeneration(onStarted: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.startVideoGeneration(_capabilities.value)
            result.onSuccess { projectId ->
                onStarted(projectId)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Unable to start generation")
            }
        }
    }

    fun observeProject(projectId: String): Flow<VideoProjectEntity?> =
        repository.observeProject(projectId)

    fun cancelGeneration(projectId: String) {
        repository.cancelGeneration(projectId)
    }

    fun retryProjectGeneration(project: VideoProjectEntity, onStarted: (String) -> Unit) {
        viewModelScope.launch {
            repository.regenerateFromProject(project)
            val result = repository.startVideoGeneration(_capabilities.value)
            result.onSuccess { newId ->
                onStarted(newId)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Retry failed")
            }
        }
    }

    fun prepareRegenerate(project: VideoProjectEntity, onReady: () -> Unit) {
        viewModelScope.launch {
            repository.regenerateFromProject(project)
            onReady()
        }
    }

    fun deleteProject(project: VideoProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    fun saveToGallery(project: VideoProjectEntity, successMessage: String) {
        viewModelScope.launch {
            val res = repository.saveVideoToGallery(project)
            res.onSuccess {
                _events.tryEmit(successMessage)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Gallery save failed")
            }
        }
    }

    fun buildShareIntent(project: VideoProjectEntity, chooserTitle: String): Intent? =
        repository.buildShareIntent(project, chooserTitle)

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setProvider(provider: VideoProviderType) {
        viewModelScope.launch { repository.setProvider(provider) }
    }

    fun saveBackendBaseUrl(url: String) {
        viewModelScope.launch {
            repository.setBackendBaseUrl(url)
            _connectionTestState.value = ConnectionTestState.Idle
        }
    }

    fun testBackendConnection(url: String) {
        viewModelScope.launch {
            _connectionTestState.value = ConnectionTestState.Testing
            val res = repository.testBackendConnection(url)
            _connectionTestState.value = res.fold(
                onSuccess = { ConnectionTestState.Success(it) },
                onFailure = { ConnectionTestState.Error(it.localizedMessage ?: "Connection failed") }
            )
        }
    }

    fun setDefaultDuration(seconds: Int) {
        viewModelScope.launch { repository.setDefaultDuration(seconds) }
    }

    fun setDefaultQuality(quality: VideoQuality) {
        viewModelScope.launch { repository.setDefaultQuality(quality) }
    }

    fun setDefaultAspectRatio(ratio: VideoAspectRatio) {
        viewModelScope.launch { repository.setDefaultAspectRatio(ratio) }
    }
}
