package com.podtvcast.app.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import com.podtvcast.app.data.PodcastLibrary
import kotlinx.coroutines.flow.Flow

data class EpisodeWithPodcast(
    @Embedded val episode: EpisodeEntity,
    @Relation(parentColumn = "podcastId", entityColumn = "id")
    val podcast: PodcastEntity
)

@Dao
interface PodcastDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(podcast: PodcastEntity)

    @Transaction
    suspend fun upsertDiscovered(podcast: PodcastEntity) {
        upsert(PodcastLibrary.preserveExistingLibraryState(podcast, byId(podcast.id)))
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(podcasts: List<PodcastEntity>)

    @Query("SELECT * FROM podcasts WHERE id = :id")
    suspend fun byId(id: String): PodcastEntity?

    @Query("SELECT * FROM podcasts WHERE id = :id")
    fun observeById(id: String): Flow<PodcastEntity?>

    @Query("SELECT * FROM podcasts WHERE followed = 1 ORDER BY addedAt DESC")
    fun observeFollowed(): Flow<List<PodcastEntity>>

    @Query("SELECT * FROM podcasts WHERE followed = 1")
    suspend fun getFollowedOnce(): List<PodcastEntity>

    @Transaction
    @Query("SELECT * FROM episodes ORDER BY pubDateMs DESC")
    fun observeAllEpisodesWithPodcast(): Flow<List<EpisodeWithPodcast>>

    @Transaction
    @Query("SELECT * FROM episodes WHERE podcastId IN (SELECT id FROM podcasts WHERE followed = 1) ORDER BY pubDateMs DESC")
    fun observeFollowedEpisodesWithPodcast(): Flow<List<EpisodeWithPodcast>>

    @Transaction
    @Query("SELECT * FROM episodes WHERE podcastId IN (SELECT id FROM podcasts WHERE followed = 1) ORDER BY pubDateMs DESC LIMIT :limit")
    fun observeFollowedEpisodesWithPodcast(limit: Int): Flow<List<EpisodeWithPodcast>>

    @Transaction
    @Query("SELECT * FROM episodes WHERE positionMs > 0 ORDER BY pubDateMs DESC")
    fun observeInProgressWithPodcast(): Flow<List<EpisodeWithPodcast>>

    @Transaction
    @Query("SELECT * FROM episodes WHERE positionMs > 0 OR played = 1 ORDER BY pubDateMs DESC")
    fun observeHistoryWithPodcast(): Flow<List<EpisodeWithPodcast>>

    @Transaction
    @Query("SELECT * FROM episodes WHERE played = 1 ORDER BY pubDateMs DESC")
    fun observeFinishedWithPodcast(): Flow<List<EpisodeWithPodcast>>

    @Query("UPDATE podcasts SET followed = 1 WHERE id = :id")
    suspend fun markFollowed(id: String)

    @Query("UPDATE podcasts SET followed = 0 WHERE id = :id")
    suspend fun markUnfollowed(id: String)

    @Query("UPDATE podcasts SET followed = :followed WHERE id = :id")
    suspend fun setFollowed(id: String, followed: Boolean)

    @Query("SELECT COUNT(*) FROM podcasts WHERE followed = 1")
    fun observeFollowedCount(): Flow<Int>
}
