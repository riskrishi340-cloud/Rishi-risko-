package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.StoryViewModel

@Composable
fun MainAppScaffold(viewModel: StoryViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            Screen.SPLASH -> SplashScreen(viewModel)
            Screen.HOME_DASHBOARD -> HomeDashboardScreen(viewModel)
            Screen.CREATE_STORY -> CreateStoryScreen(viewModel)
            Screen.STORY_STUDIO -> StoryStudioScreen(viewModel)
            Screen.GENERATION_PROGRESS -> GenerationProgressScreen(viewModel)
            Screen.EPISODE_READER -> EpisodeReaderScreen(viewModel)
            Screen.STORY_LIBRARY -> StoryLibraryScreen(viewModel)
            Screen.STORY_HISTORY -> StoryHistoryScreen(viewModel)
            Screen.CHARACTER_MANAGEMENT -> CharacterManagementScreen(viewModel)
            Screen.ORIGINALITY_REVIEW -> OriginalityReviewScreen(viewModel)
            Screen.WORD_COUNT_MANAGER -> WordCountManagerScreen(viewModel)
            Screen.EXPORT_CENTER -> ExportCenterScreen(viewModel)
            Screen.APP_SETTINGS -> AppSettingsScreen(viewModel)
            Screen.ABOUT -> AboutScreen(viewModel)
        }
    }
}
