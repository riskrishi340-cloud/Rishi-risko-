package com.example.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories ORDER BY updatedAt DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :storyId")
    suspend fun getStoryById(storyId: Long): StoryEntity?

    @Query("SELECT * FROM stories WHERE id = :storyId")
    fun getStoryFlowById(storyId: Long): Flow<StoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity): Long

    @Update
    suspend fun updateStory(story: StoryEntity)

    @Query("DELETE FROM stories WHERE id = :storyId")
    suspend fun deleteStory(storyId: Long)
}

@Dao
interface EpisodeDao {
    @Query("SELECT * FROM episodes WHERE storyId = :storyId ORDER BY episodeNumber ASC")
    fun getEpisodesForStory(storyId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE storyId = :storyId ORDER BY episodeNumber ASC")
    suspend fun getEpisodesList(storyId: Long): List<EpisodeEntity>

    @Query("SELECT * FROM episodes WHERE storyId = :storyId AND episodeNumber = :episodeNumber")
    suspend fun getEpisode(storyId: Long, episodeNumber: Int): EpisodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: EpisodeEntity): Long

    @Update
    suspend fun updateEpisode(episode: EpisodeEntity)

    @Query("DELETE FROM episodes WHERE storyId = :storyId")
    suspend fun deleteEpisodesForStory(storyId: Long)
}

@Dao
interface StoryMemoryDao {
    @Query("SELECT * FROM story_memories WHERE storyId = :storyId")
    suspend fun getMemoryForStory(storyId: Long): StoryMemoryEntity?

    @Query("SELECT * FROM story_memories WHERE storyId = :storyId")
    fun getMemoryFlowForStory(storyId: Long): Flow<StoryMemoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMemory(memory: StoryMemoryEntity): Long
}
