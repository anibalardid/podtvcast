package com.podtvcast.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "episodes",
    indices = [Index("podcastId")]
)
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val podcastId: String,
    val title: String,
    val description: String?,
    val audioUrl: String,
    val durationMs: Long?,
    val pubDateMs: Long?,
    val played: Boolean,
    val positionMs: Long,
    val chaptersUrl: String? = null
)
