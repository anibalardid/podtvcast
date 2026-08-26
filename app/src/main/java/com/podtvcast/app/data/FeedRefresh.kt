package com.podtvcast.app.data

import android.content.Context
import android.media.MediaMetadataRetriever
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.EpisodeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Refresh helpers: parse the feeds of followed podcasts and persist episodes. */
object FeedRefresh {

    /**
     * Parses every followed feed once and upserts its episodes, preserving the
     * saved position / played state of episodes that already exist.
     */
    suspend fun refreshFollowed(context: Context, episodeLimit: Int? = null): Int {
        val db = AppDatabase.getInstance(context)
        val podcasts = db.podcastDao().getFollowedOnce()
        var total = 0
        podcasts.forEach { podcast ->
            val feed = RssFeedRepository.parseFeed(podcast.feedUrl, episodeLimit = episodeLimit)
            if (feed != null) {
                val entities = buildList {
                    feed.episodes.forEach { e ->
                        add(
                            EpisodeEntity(
                                id = e.id,
                                podcastId = podcast.id,
                                title = e.title,
                                description = e.description,
                                audioUrl = e.audioUrl,
                                durationMs = e.durationMs?.takeIf { it > 0 }
                                    ?: resolveDurationMs(e.audioUrl),
                                pubDateMs = e.pubDateMs,
                                played = false,
                                positionMs = 0,
                                chaptersUrl = e.chaptersUrl
                            )
                        )
                    }
                }
                db.episodeDao().upsertAll(preserveProgress(db, entities))
                total += entities.size
            }
        }
        return total
    }

    /** Merge: existing episodes keep their position/played state across refreshes. */
    suspend fun preserveProgress(
        db: com.podtvcast.app.data.db.AppDatabase,
        entities: List<EpisodeEntity>
    ): List<EpisodeEntity> {
        if (entities.isEmpty()) return entities
        val existing = db.episodeDao().getByIds(entities.map { it.id }).associateBy { it.id }
        return entities.map { e ->
            val prev = existing[e.id]
            if (prev != null) {
                e.copy(
                    durationMs = e.durationMs?.takeIf { it > 0 } ?: prev.durationMs?.takeIf { it > 0 },
                    positionMs = prev.positionMs,
                    played = prev.played
                )
            } else e
        }
    }

    private suspend fun resolveDurationMs(audioUrl: String): Long? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(audioUrl, mapOf("User-Agent" to "PodTv/0.1"))
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.takeIf { it > 0 }
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }
}
