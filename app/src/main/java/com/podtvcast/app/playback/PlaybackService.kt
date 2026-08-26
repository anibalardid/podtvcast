package com.podtvcast.app.playback

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.podtvcast.app.data.db.EpisodeEntity
import com.podtvcast.app.data.db.PodcastEntity

/**
 * Media playback (Media3). The session lives in a service so playback survives
 * in-app navigation; MainActivity pauses it when the app goes to TV home.
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        // Generous buffers so episodes stream smoothly on TV (less choppy audio)
        // and seeking (e.g. +30s) works right after start.
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(60_000, 300_000, 20_000, 20_000)
            .build()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        val player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .build()
            .apply { volume = 1f }
        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    companion object {
        fun buildMediaItem(
            episode: EpisodeEntity,
            podcast: PodcastEntity,
            audioUri: String = episode.audioUrl
        ): MediaItem =
            MediaItem.Builder()
                .setUri(audioUri)
                .setMediaId(episode.id)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(episode.title)
                        .setArtist(podcast.title)
                        .setArtworkUri(podcast.artworkUrl?.let { android.net.Uri.parse(it) })
                        .build()
                )
                .build()
    }
}
