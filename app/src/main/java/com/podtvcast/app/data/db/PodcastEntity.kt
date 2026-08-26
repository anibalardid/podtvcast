package com.podtvcast.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "podcasts")
data class PodcastEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val feedUrl: String,
    val artworkUrl: String?,
    val itunesId: String?,
    val followed: Boolean,
    val addedAt: Long
)
