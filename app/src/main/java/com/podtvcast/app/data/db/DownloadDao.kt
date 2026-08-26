package com.podtvcast.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(download: DownloadEntity)

    @Query("SELECT * FROM downloads WHERE episodeId = :episodeId")
    suspend fun byEpisodeId(episodeId: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE episodeId = :episodeId")
    fun observeByEpisodeId(episodeId: String): Flow<DownloadEntity?>

    @Query("SELECT * FROM downloads")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query(
        """
        SELECT
            d.episodeId AS download_episodeId,
            d.localPath AS download_localPath,
            d.status AS download_status,
            d.progress AS download_progress,
            d.bytesDownloaded AS download_bytesDownloaded,
            d.totalBytes AS download_totalBytes,
            d.updatedAtMs AS download_updatedAtMs,
            d.error AS download_error,
            e.id AS episode_id,
            e.podcastId AS episode_podcastId,
            e.title AS episode_title,
            e.description AS episode_description,
            e.audioUrl AS episode_audioUrl,
            e.durationMs AS episode_durationMs,
            e.pubDateMs AS episode_pubDateMs,
            e.played AS episode_played,
            e.positionMs AS episode_positionMs,
            e.chaptersUrl AS episode_chaptersUrl,
            p.id AS podcast_id,
            p.title AS podcast_title,
            p.author AS podcast_author,
            p.feedUrl AS podcast_feedUrl,
            p.artworkUrl AS podcast_artworkUrl,
            p.itunesId AS podcast_itunesId,
            p.followed AS podcast_followed,
            p.addedAt AS podcast_addedAt
        FROM downloads d
        INNER JOIN episodes e ON e.id = d.episodeId
        INNER JOIN podcasts p ON p.id = e.podcastId
        ORDER BY d.updatedAtMs DESC
        """
    )
    fun observeRows(): Flow<List<DownloadedEpisodeRow>>

    @Query("UPDATE downloads SET status = :status, progress = :progress, bytesDownloaded = :bytesDownloaded, totalBytes = :totalBytes, updatedAtMs = :updatedAtMs, error = :error WHERE episodeId = :episodeId")
    suspend fun updateProgress(
        episodeId: String,
        status: Int,
        progress: Float,
        bytesDownloaded: Long,
        totalBytes: Long,
        updatedAtMs: Long,
        error: String?
    )

    @Query("UPDATE downloads SET status = :status, localPath = :localPath, progress = :progress, bytesDownloaded = :bytesDownloaded, totalBytes = :totalBytes, updatedAtMs = :updatedAtMs, error = NULL WHERE episodeId = :episodeId")
    suspend fun markComplete(
        episodeId: String,
        status: Int,
        localPath: String,
        progress: Float,
        bytesDownloaded: Long,
        totalBytes: Long,
        updatedAtMs: Long
    )

    @Query("DELETE FROM downloads WHERE episodeId = :episodeId")
    suspend fun deleteByEpisodeId(episodeId: String)

    @Query("DELETE FROM downloads")
    suspend fun clear()
}
