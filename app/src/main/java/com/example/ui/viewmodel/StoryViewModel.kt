package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStoryEngine
import com.example.data.room.EpisodeEntity
import com.example.data.room.StoryEntity
import com.example.data.room.StoryMemoryEntity
import com.example.data.room.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter

enum class Screen {
    SPLASH,
    HOME_DASHBOARD,
    CREATE_STORY,
    STORY_STUDIO,
    GENERATION_PROGRESS,
    EPISODE_READER,
    STORY_LIBRARY,
    STORY_HISTORY,
    CHARACTER_MANAGEMENT,
    ORIGINALITY_REVIEW,
    WORD_COUNT_MANAGER,
    EXPORT_CENTER,
    APP_SETTINGS,
    ABOUT
}

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StoryRepository(application)
    private val aiEngine = AiStoryEngine()

    val allStories: StateFlow<List<StoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _selectedStoryId = MutableStateFlow<Long?>(null)
    val selectedStoryId: StateFlow<Long?> = _selectedStoryId.asStateFlow()

    private val _selectedEpisodeNumber = MutableStateFlow(1)
    val selectedEpisodeNumber: StateFlow<Int> = _selectedEpisodeNumber.asStateFlow()

    private val _currentStory = MutableStateFlow<StoryEntity?>(null)
    val currentStory: StateFlow<StoryEntity?> = _currentStory.asStateFlow()

    private val _currentEpisodes = MutableStateFlow<List<EpisodeEntity>>(emptyList())
    val currentEpisodes: StateFlow<List<EpisodeEntity>> = _currentEpisodes.asStateFlow()

    private val _currentMemory = MutableStateFlow<StoryMemoryEntity?>(null)
    val currentMemory: StateFlow<StoryMemoryEntity?> = _currentMemory.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationProgress = MutableStateFlow(0f)
    val generationProgress: StateFlow<Float> = _generationProgress.asStateFlow()

    private val _generationStatusText = MutableStateFlow("Ready to begin generation")
    val generationStatusText: StateFlow<String> = _generationStatusText.asStateFlow()

    private val _originalityReport = MutableStateFlow("")
    val originalityReport: StateFlow<String> = _originalityReport.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectStory(storyId: Long) {
        _selectedStoryId.value = storyId
        viewModelScope.launch {
            val story = repository.getStoryById(storyId)
            _currentStory.value = story
            val eps = repository.getEpisodesList(storyId)
            _currentEpisodes.value = eps
            val mem = repository.getMemoryForStory(storyId)
            _currentMemory.value = mem
        }
    }

    fun selectEpisode(episodeNum: Int) {
        _selectedEpisodeNumber.value = episodeNum
    }

    fun createAndStartStory(
        title: String,
        description: String,
        mainCharacterName: String,
        mainCharacterPersonality: String,
        characterBackground: String,
        supportingCharacters: String,
        antagonist: String,
        location: String,
        storyWorld: String,
        setting: String,
        genres: String,
        language: String,
        writingTone: String,
        perspective: String,
        dialogueStyle: String,
        actionIntensity: String,
        emotionalIntensity: String,
        suspenseLevel: String,
        totalEpisodes: Int,
        wordsPerEpisode: Int,
        endingType: String,
        customInstructions: String
    ) {
        viewModelScope.launch {
            val story = StoryEntity(
                title = title.ifBlank { "Untitled Epic Story" },
                description = description,
                mainCharacterName = mainCharacterName.ifBlank { "Protagonist" },
                mainCharacterPersonality = mainCharacterPersonality,
                characterBackground = characterBackground,
                supportingCharacters = supportingCharacters,
                antagonist = antagonist,
                location = location,
                storyWorld = storyWorld,
                historicalOrModernSetting = setting,
                genres = genres,
                language = language,
                writingTone = writingTone,
                narrativePerspective = perspective,
                dialogueStyle = dialogueStyle,
                actionIntensity = actionIntensity,
                emotionalIntensity = emotionalIntensity,
                suspenseLevel = suspenseLevel,
                totalEpisodes = totalEpisodes,
                wordsPerEpisode = wordsPerEpisode,
                storyEndingType = endingType,
                customInstructions = customInstructions,
                status = "GENERATING"
            )

            val storyId = repository.insertStory(story)
            _selectedStoryId.value = storyId
            _currentStory.value = story.copy(id = storyId)

            // Initialize Memory
            val initialMemory = StoryMemoryEntity(
                storyId = storyId,
                charactersSummary = "Main: $mainCharacterName ($mainCharacterPersonality). Supporting: $supportingCharacters. Antagonist: $antagonist.",
                plotSummary = "Story begins in $storyWorld ($location).",
                unresolvedConflicts = "Initial inciting incident.",
                timelineEvents = "Day 1: Journey starts.",
                lastEpisodeEnding = "Story initialization."
            )
            repository.insertOrUpdateMemory(initialMemory)
            _currentMemory.value = initialMemory
            _currentEpisodes.value = emptyList()

            navigateTo(Screen.GENERATION_PROGRESS)
            startAutomaticGeneration(storyId, totalEpisodes, wordsPerEpisode)
        }
    }

    fun startAutomaticGeneration(storyId: Long, totalEpisodes: Int, targetWords: Int) {
        viewModelScope.launch {
            _isGenerating.value = true
            val story = repository.getStoryById(storyId) ?: return@launch
            val existingEps = repository.getEpisodesList(storyId)
            val startIndex = existingEps.size + 1

            for (epNum in startIndex..totalEpisodes) {
                if (!_isGenerating.value) break // Paused or stopped

                _generationStatusText.value = "Generating Episode $epNum of $totalEpisodes..."
                _generationProgress.value = (epNum - 1).toFloat() / totalEpisodes.toFloat()

                val memory = repository.getMemoryForStory(storyId)
                val prevSummary = memory?.lastEpisodeEnding ?: "Beginning of the saga."

                try {
                    val content = aiEngine.generateEpisodeContent(
                        storyTitle = story.title,
                        storyDescription = story.description,
                        genres = story.genres,
                        language = story.language,
                        writingTone = story.writingTone,
                        perspective = story.narrativePerspective,
                        dialogueStyle = story.dialogueStyle,
                        mainCharacter = story.mainCharacterName,
                        characterBg = story.characterBackground,
                        antagonist = story.antagonist,
                        world = story.storyWorld,
                        setting = story.historicalOrModernSetting,
                        endingType = story.storyEndingType,
                        customInstructions = story.customInstructions,
                        episodeNumber = epNum,
                        totalEpisodes = totalEpisodes,
                        targetWords = targetWords,
                        previousMemorySummary = prevSummary
                    )

                    val actualWordCount = content.split("\\s+".toRegex()).size
                    val epTitle = "Episode $epNum: Chapter Journey"

                    val episodeEntity = EpisodeEntity(
                        storyId = storyId,
                        episodeNumber = epNum,
                        title = epTitle,
                        content = content,
                        targetWords = targetWords,
                        actualWords = actualWordCount,
                        status = "COMPLETED"
                    )
                    repository.insertEpisode(episodeEntity)
                    _currentEpisodes.value = repository.getEpisodesList(storyId)

                    // Update memory
                    val updatedSummary = aiEngine.updateStoryMemory(prevSummary, content, epNum)
                    val newMem = memory?.copy(
                        lastEpisodeEnding = updatedSummary,
                        plotSummary = "${memory.plotSummary}\nEp $epNum completed.",
                        updatedAt = System.currentTimeMillis()
                    ) ?: StoryMemoryEntity(
                        storyId = storyId,
                        charactersSummary = story.mainCharacterName,
                        plotSummary = updatedSummary,
                        unresolvedConflicts = "Pending",
                        timelineEvents = "Ep $epNum",
                        lastEpisodeEnding = updatedSummary
                    )
                    repository.insertOrUpdateMemory(newMem)
                    _currentMemory.value = newMem

                } catch (e: Exception) {
                    Log.e("StoryViewModel", "Failed to generate episode $epNum", e)
                    _generationStatusText.value = "Error on Episode $epNum: ${e.localizedMessage}. Retrying..."
                    // Retry once or pause
                }
            }

            _isGenerating.value = false
            _generationProgress.value = 1f
            _generationStatusText.value = "Story Generation Completed Successfully!"
            story.let {
                repository.updateStory(it.copy(status = "COMPLETED", updatedAt = System.currentTimeMillis()))
                _currentStory.value = repository.getStoryById(storyId)
            }
        }
    }

    fun pauseGeneration() {
        _isGenerating.value = false
        _generationStatusText.value = "Generation Paused by User."
    }

    fun resumeGeneration() {
        val story = _currentStory.value ?: return
        val eps = _currentEpisodes.value
        val nextEp = eps.size + 1
        if (nextEp <= story.totalEpisodes) {
            startAutomaticGeneration(story.id, story.totalEpisodes, story.wordsPerEpisode)
        }
    }

    fun runOriginalityCheckForCurrentStory() {
        viewModelScope.launch {
            val story = _currentStory.value ?: return@launch
            val eps = _currentEpisodes.value
            if (eps.isEmpty()) {
                _originalityReport.value = "No episodes generated yet for originality review."
                return@launch
            }
            _originalityReport.value = "Analyzing originality across episodes..."
            val latestEp = eps.last()
            val report = aiEngine.reviewOriginality(story.title, latestEp.content)
            _originalityReport.value = report
        }
    }

    fun deleteStory(storyId: Long) {
        viewModelScope.launch {
            repository.deleteStory(storyId)
            navigateTo(Screen.HOME_DASHBOARD)
        }
    }

    fun exportStoryAsTxt(context: Context, story: StoryEntity, episodes: List<EpisodeEntity>): Intent? {
        try {
            val file = File(context.cacheDir, "${story.title.replace(" ", "_")}_RishiRisko.txt")
            val writer = FileWriter(file)
            writer.append("=== ${story.title.uppercase()} ===\n")
            writer.append("Tagline: Your Imagination. Your World. Your Original Story.\n")
            writer.append("Genres: ${story.genres} | Language: ${story.language}\n\n")
            for (ep in episodes) {
                writer.append("\n\n--- ${ep.title} ---\n\n")
                writer.append(ep.content)
            }
            writer.flush()
            writer.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, story.title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            return Intent.createChooser(intent, "Export Story as TXT")
        } catch (e: Exception) {
            Log.e("StoryViewModel", "Export failed", e)
            return null
        }
    }
}
