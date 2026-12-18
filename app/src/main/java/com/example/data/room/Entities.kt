package com.example.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val mainCharacterName: String,
    val mainCharacterPersonality: String,
    val characterBackground: String,
    val supportingCharacters: String,
    val antagonist: String,
    val location: String,
    val storyWorld: String,
    val historicalOrModernSetting: String,
    val genres: String, // comma-separated
    val language: String, // Hindi / English
    val writingTone: String,
    val narrativePerspective: String,
    val dialogueStyle: String,
    val actionIntensity: String,
    val emotionalIntensity: String,
    val suspenseLevel: String,
    val totalEpisodes: Int,
    val wordsPerEpisode: Int,
    val storyEndingType: String,
    val customInstructions: String,
    val currentEpisodeIndex: Int = 0,
    val status: String = "PENDING", // PENDING, GENERATING, PAUSED, COMPLETED, ERROR
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val storyId: Long,
    val episodeNumber: Int,
    val title: String,
    val content: String,
    val targetWords: Int,
    val actualWords: Int,
    val status: String = "COMPLETED", // PENDING, GENERATING, COMPLETED, FAILED
    val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "story_memories")
data class StoryMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val storyId: Long,
    val charactersSummary: String,
    val plotSummary: String,
    val unresolvedConflicts: String,
    val timelineEvents: String,
    val lastEpisodeEnding: String,
    val updatedAt: Long = System.currentTimeMillis()
)
