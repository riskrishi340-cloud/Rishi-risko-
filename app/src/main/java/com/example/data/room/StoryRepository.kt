package com.example.data.room

import android.content.Context
import kotlinx.coroutines.flow.Flow

class StoryRepository(context: Context) {
    private val db = StoryDatabase.getDatabase(context)
    private val storyDao = db.storyDao()
    private val episodeDao = db.episodeDao()
    private val storyMemoryDao = db.storyMemoryDao()

    val allStories: Flow<List<StoryEntity>> = storyDao.getAllStories()

    suspend fun getStoryById(id: Long): StoryEntity? = storyDao.getStoryById(id)
    fun getStoryFlowById(id: Long): Flow<StoryEntity?> = storyDao.getStoryFlowById(id)

    suspend fun insertStory(story: StoryEntity): Long = storyDao.insertStory(story)
    suspend fun updateStory(story: StoryEntity) = storyDao.updateStory(story)
    suspend fun deleteStory(id: Long) {
        episodeDao.deleteEpisodesForStory(id)
        storyDao.deleteStory(id)
    }

    fun getEpisodesForStory(storyId: Long): Flow<List<EpisodeEntity>> = episodeDao.getEpisodesForStory(storyId)
    suspend fun getEpisodesList(storyId: Long): List<EpisodeEntity> = episodeDao.getEpisodesList(storyId)
    suspend fun getEpisode(storyId: Long, episodeNumber: Int): EpisodeEntity? = episodeDao.getEpisode(storyId, episodeNumber)
    suspend fun insertEpisode(episode: EpisodeEntity): Long = episodeDao.insertEpisode(episode)
    suspend fun updateEpisode(episode: EpisodeEntity) = episodeDao.updateEpisode(episode)

    suspend fun getMemoryForStory(storyId: Long): StoryMemoryEntity? = storyMemoryDao.getMemoryForStory(storyId)
    fun getMemoryFlowForStory(storyId: Long): Flow<StoryMemoryEntity?> = storyMemoryDao.getMemoryFlowForStory(storyId)
    suspend fun insertOrUpdateMemory(memory: StoryMemoryEntity): Long = storyMemoryDao.insertOrUpdateMemory(memory)
}
