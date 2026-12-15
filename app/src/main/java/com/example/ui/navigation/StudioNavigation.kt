package com.example.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.localization.stringsFor
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImagePickerScreen
import com.example.ui.screens.ScenarioEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideoGenerationScreen
import com.example.ui.screens.VideoPreviewScreen
import com.example.ui.screens.VideoSettingsScreen
import com.example.ui.theme.AIImageToVideoProTheme
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.StudioViewModel
import com.example.worker.VideoGenerationWorker

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val IMAGE_PICKER = "image_picker"
    const val SCENARIO_EDITOR = "scenario_editor"
    const val VIDEO_SETTINGS = "video_settings"
    const val VIDEO_GENERATION = "video_generation/{projectId}"
    const val VIDEO_PREVIEW = "video_preview/{projectId}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val CREDITS = "credits"

    fun videoGeneration(projectId: String) = "video_generation/$projectId"
    fun videoPreview(projectId: String) = "video_preview/$projectId"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun StudioRootApp(viewModel: StudioViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.settings.language) { stringsFor(uiState.settings.language) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    AIImageToVideoProTheme(language = uiState.settings.language) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val tabs = listOf(
            TopLevelTab(Routes.HOME, strings.navHome, Icons.Filled.Home),
            TopLevelTab(Routes.IMAGE_PICKER, strings.navStudio, Icons.Filled.MovieCreation),
            TopLevelTab(Routes.HISTORY, strings.navHistory, Icons.Filled.VideoLibrary),
            TopLevelTab(Routes.CREDITS, strings.navCredits, Icons.Filled.Toll),
            TopLevelTab(Routes.SETTINGS, strings.navSettings, Icons.Filled.Settings)
        )

        val showNavChrome = currentRoute in setOf(
            Routes.HOME,
            Routes.HISTORY,
            Routes.CREDITS,
            Routes.SETTINGS
        )

        fun navigateTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showNavChrome && !useRail) {
                        NavigationBar(
                            containerColor = CharcoalSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = PureWhite,
                                        indicatorColor = ElectricViolet,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showNavChrome && useRail) {
                        NavigationRail(containerColor = CharcoalSurface) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = PureWhite,
                                        indicatorColor = ElectricViolet,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver
                                    )
                                )
                            }
                        }
                    }

                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            // 1. Splash Screen
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    strings = strings,
                                    onFinished = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            // 2. Home Screen
                            composable(Routes.HOME) {
                                HomeScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    draft = uiState.draft,
                                    recentProjects = uiState.projects,
                                    onCreateNew = { navController.navigate(Routes.IMAGE_PICKER) },
                                    onResumeDraft = {
                                        if (uiState.draft.imagePath.isNullOrBlank()) {
                                            navController.navigate(Routes.IMAGE_PICKER)
                                        } else {
                                            navController.navigate(Routes.SCENARIO_EDITOR)
                                        }
                                    },
                                    onOpenHistory = { navigateTab(Routes.HISTORY) },
                                    onOpenCredits = { navigateTab(Routes.CREDITS) },
                                    onOpenSettings = { navigateTab(Routes.SETTINGS) },
                                    onOpenProject = { project ->
                                        if (project.status == VideoGenerationWorker.STATUS_COMPLETED) {
                                            navController.navigate(Routes.videoPreview(project.id))
                                        } else {
                                            navController.navigate(Routes.videoGeneration(project.id))
                                        }
                                    }
                                )
                            }

                            // 3. Image Picker Screen
                            composable(Routes.IMAGE_PICKER) {
                                ImagePickerScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    draft = uiState.draft,
                                    isProcessing = uiState.isImageProcessing,
                                    onImageSelected = viewModel::onImagePicked,
                                    onClearImage = viewModel::clearDraftImage,
                                    onNextScenario = { navController.navigate(Routes.SCENARIO_EDITOR) },
                                    onBack = { navController.popBackStack() },
                                    onCreditsClick = { navController.navigate(Routes.CREDITS) }
                                )
                            }

                            // 4. Scenario Editor Screen
                            composable(Routes.SCENARIO_EDITOR) {
                                ScenarioEditorScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    draft = uiState.draft,
                                    aiTaskState = uiState.aiTaskState,
                                    savedScripts = uiState.savedScripts,
                                    onScenarioChange = viewModel::updateScenarioText,
                                    onNegativePromptChange = viewModel::updateNegativePrompt,
                                    onCueChange = viewModel::updateCues,
                                    onAutoGenerate = viewModel::autoGenerateScenario,
                                    onEnhance = viewModel::enhanceScenario,
                                    onDismissAiError = viewModel::dismissAiError,
                                    onSaveScript = { title ->
                                        viewModel.saveCurrentScript(title, strings.scriptSavedMsg)
                                    },
                                    onLoadScript = viewModel::loadSavedScript,
                                    onDeleteScript = viewModel::deleteSavedScript,
                                    onPickImageFirst = { navController.navigate(Routes.IMAGE_PICKER) },
                                    onNextSettings = { navController.navigate(Routes.VIDEO_SETTINGS) },
                                    onBack = { navController.popBackStack() },
                                    onCreditsClick = { navController.navigate(Routes.CREDITS) }
                                )
                            }

                            // 5. Video Settings Screen
                            composable(Routes.VIDEO_SETTINGS) {
                                VideoSettingsScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    draft = uiState.draft,
                                    activeProvider = uiState.settings.selectedProvider,
                                    capabilities = uiState.providerCapabilities,
                                    onDurationSelected = { dur ->
                                        viewModel.updateVideoSettings(durationSeconds = dur)
                                    },
                                    onAspectRatioSelected = { ratio ->
                                        viewModel.updateVideoSettings(aspectRatio = ratio)
                                    },
                                    onQualitySelected = { q ->
                                        viewModel.updateVideoSettings(quality = q)
                                    },
                                    onStyleSelected = { style ->
                                        viewModel.updateVideoSettings(style = style)
                                    },
                                    onCameraSelected = { cam ->
                                        viewModel.updateVideoSettings(cameraMovement = cam)
                                    },
                                    onGenerateClick = {
                                        viewModel.startVideoGeneration { projectId ->
                                            navController.navigate(Routes.videoGeneration(projectId))
                                        }
                                    },
                                    onOpenProviderSettings = { navController.navigate(Routes.SETTINGS) },
                                    onBack = { navController.popBackStack() },
                                    onCreditsClick = { navController.navigate(Routes.CREDITS) }
                                )
                            }

                            // 6. Video Generation Screen
                            composable(
                                route = Routes.VIDEO_GENERATION,
                                arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                            ) { entry ->
                                val projectId = entry.arguments?.getString("projectId") ?: ""
                                val project by viewModel.observeProject(projectId).collectAsStateWithLifecycle(initialValue = null)
                                VideoGenerationScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    project = project,
                                    onCancel = viewModel::cancelGeneration,
                                    onRetry = { failedProject ->
                                        viewModel.retryProjectGeneration(failedProject) { newId ->
                                            navController.navigate(Routes.videoGeneration(newId)) {
                                                popUpTo(Routes.videoGeneration(projectId)) { inclusive = true }
                                            }
                                        }
                                    },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                    onCompleted = { completedId ->
                                        navController.navigate(Routes.videoPreview(completedId)) {
                                            popUpTo(Routes.videoGeneration(projectId)) { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    onCreditsClick = { navController.navigate(Routes.CREDITS) }
                                )
                            }

                            // 7. Video Preview Screen
                            composable(
                                route = Routes.VIDEO_PREVIEW,
                                arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                            ) { entry ->
                                val projectId = entry.arguments?.getString("projectId") ?: ""
                                val project by viewModel.observeProject(projectId).collectAsStateWithLifecycle(initialValue = null)
                                VideoPreviewScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    project = project,
                                    onSaveToGallery = { p ->
                                        viewModel.saveToGallery(p, strings.savedToGalleryMsg)
                                    },
                                    onShare = { p ->
                                        val intent = viewModel.buildShareIntent(p, strings.shareVideoBtn)
                                        if (intent != null) {
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, strings.generationFailedTitle, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onRegenerate = { p ->
                                        viewModel.prepareRegenerate(p) {
                                            navController.navigate(Routes.VIDEO_SETTINGS)
                                        }
                                    },
                                    onDeleteConfirmed = { p ->
                                        viewModel.deleteProject(p)
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() },
                                    onCreditsClick = { navController.navigate(Routes.CREDITS) }
                                )
                            }

                            // 8. History Screen
                            composable(Routes.HISTORY) {
                                HistoryScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    projects = uiState.projects,
                                    savedScripts = uiState.savedScripts,
                                    onOpenProject = { p ->
                                        if (p.status == VideoGenerationWorker.STATUS_COMPLETED) {
                                            navController.navigate(Routes.videoPreview(p.id))
                                        } else {
                                            navController.navigate(Routes.videoGeneration(p.id))
                                        }
                                    },
                                    onRegenerate = { p ->
                                        viewModel.prepareRegenerate(p) {
                                            navController.navigate(Routes.VIDEO_SETTINGS)
                                        }
                                    },
                                    onDeleteProject = viewModel::deleteProject,
                                    onLoadScript = { script ->
                                        viewModel.loadSavedScript(script)
                                        navController.navigate(Routes.SCENARIO_EDITOR)
                                    },
                                    onDeleteScript = viewModel::deleteSavedScript,
                                    onCreditsClick = { navigateTab(Routes.CREDITS) }
                                )
                            }

                            // 9. Settings Screen
                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    settings = uiState.settings,
                                    connectionTestState = uiState.connectionTestState,
                                    onLanguageSelected = viewModel::setLanguage,
                                    onProviderSelected = viewModel::setProvider,
                                    onSaveBackendUrl = viewModel::saveBackendBaseUrl,
                                    onTestBackendConnection = viewModel::testBackendConnection,
                                    onDefaultDurationSelected = viewModel::setDefaultDuration,
                                    onDefaultQualitySelected = viewModel::setDefaultQuality,
                                    onDefaultAspectSelected = viewModel::setDefaultAspectRatio,
                                    onCreditsClick = { navigateTab(Routes.CREDITS) }
                                )
                            }

                            // 10. Credits & Subscription Screen
                            composable(Routes.CREDITS) {
                                CreditsScreen(
                                    strings = strings,
                                    creditsBalance = uiState.creditsBalance,
                                    transactions = uiState.transactions
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
