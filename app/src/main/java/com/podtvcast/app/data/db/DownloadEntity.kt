package com.podtvcast.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

object DownloadStatus {
    const val QUEUED = 0
    const val DOWNLOADING = 1
    const val DOWNLOADED = 2
    const val FAILED = 3
}

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val episodeId: String,
    val localPath: String?,
    val status: Int,
    val progress: Float,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val updatedAtMs: Long,
    val error: String? = null
)

data class DownloadedEpisodeRow(
    @androidx.room.Embedded(prefix = "download_") val download: DownloadEntity,
    @androidx.room.Embedded(prefix = "episode_") val episode: EpisodeEntity,
    @androidx.room.Embedded(prefix = "podcast_") val podcast: PodcastEntity
)
