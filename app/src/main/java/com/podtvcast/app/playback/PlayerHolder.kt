package com.podtvcast.app.playback

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.podtvcast.app.data.DownloadPreferences
import com.podtvcast.app.data.EpisodeDownloadManager
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.EpisodeEntity
import com.podtvcast.app.data.db.PodcastEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Single entry point to the app's media session. Callers obtain a MediaController
 * once (session is hosted by [PlaybackService]) and use it to play/control audio.
 * Exposes the current playing item so the UI can show "now playing" states.
 */
object PlayerHolder {

    @Volatile
    private var controller: MediaController? = null

    // Playback must survive navigation: UI scopes get cancelled when a screen
    // is disposed (which used to kill the pre-buffer before play() ran).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _currentMediaId = MutableStateFlow<String?>(null)
    val currentMediaId: StateFlow<String?> = _currentMediaId

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _preBuffering = MutableStateFlow(false)
    val preBuffering: StateFlow<Boolean> = _preBuffering

    private val _queue = MutableStateFlow<List<MediaItem>>(emptyList())
    val queue: StateFlow<List<MediaItem>> = _queue

    private var progressJob: Job? = null
    private val deleteAfterFinishScheduled = mutableSetOf<String>()

    suspend fun get(context: Context): MediaController {
        controller?.let { return it }
        return suspendCancellableCoroutine { cont ->
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            val future = MediaController.Builder(context, token).buildAsync()
            future.addListener(
                {
                    try {
                        val c = future.get()
                        controller = c
                        attach(c)
                        cont.resume(c)
                    } catch (e: Exception) {
                        cont.resumeWithException(e)
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }
    }

    private fun attach(c: MediaController) {
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                _currentMediaId.value = mediaItem?.mediaId
                updateQueue(c)
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
            }
            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                updateQueue(c)
            }
        }
        c.addListener(listener)
        _currentMediaId.value = c.currentMediaItem?.mediaId
        _isPlaying.value = c.isPlaying
        updateQueue(c)
    }

    private fun updateQueue(c: MediaController) {
        _queue.value = (0 until c.mediaItemCount).map { c.getMediaItemAt(it) }
    }

    /**
     * Play [episode]; when [queue] is provided the player continues through it
     * (Up Next). Resumes from the saved position when > 0. Runs in a
     * PlayerHolder-owned scope so navigation can't cancel it.
     */
    fun playEpisode(
        context: Context,
        episode: EpisodeEntity,
        podcast: PodcastEntity,
        queue: List<MediaItem> = emptyList()
    ) {
        scope.launch {
            val c = get(context)
            val appContext = context.applicationContext
            val prefs = DownloadPreferences.getInstance(appContext)
            if (prefs.autoDownloadOnPlay.first()) {
                EpisodeDownloadManager.enqueue(appContext, episode)
            }
            val localPath = EpisodeDownloadManager.localPathFor(appContext, episode.id)
            val current = PlaybackService.buildMediaItem(
                episode = episode,
                podcast = podcast,
                audioUri = localPath?.let { android.net.Uri.fromFile(File(it)).toString() } ?: episode.audioUrl
            )
            if (queue.isNotEmpty()) {
                c.setMediaItems(listOf(current) + queue, 0, 0L)
            } else {
                c.setMediaItem(current)
            }
            updateQueue(c)
            if (episode.positionMs > 0) c.seekTo(episode.positionMs)
            c.volume = 1f
            ensureAudibleMusicVolume(context)
            _preBuffering.value = true
            try {
                c.prepare()
                c.play()
                startProgressPersistence(appContext, c)
                val deadline = System.currentTimeMillis() + 4_000
                while (System.currentTimeMillis() < deadline && c.playbackState == Player.STATE_BUFFERING) {
                    delay(100)
                }
            } finally {
                _preBuffering.value = false
            }
        }
    }

    private fun startProgressPersistence(context: Context, c: MediaController) {
        progressJob?.cancel()
        val db = AppDatabase.getInstance(context.applicationContext)
        progressJob = scope.launch {
            var lastSavedId: String? = null
            var lastSavedPosition = -1L
            while (true) {
                val mediaId = c.currentMediaItem?.mediaId
                val position = c.currentPosition.coerceAtLeast(0L)
                if (mediaId != null && (mediaId != lastSavedId || position - lastSavedPosition >= 5_000 || (lastSavedPosition < 0 && position > 0))) {
                    db.episodeDao().updatePosition(mediaId, position)
                    lastSavedId = mediaId
                    lastSavedPosition = position
                    val duration = c.duration
                    if (duration > 0 && position >= duration - 5_000) {
                        db.episodeDao().markPlayed(mediaId)
                        scheduleDownloadDeletionAfterFinish(context, mediaId)
                    }
                }
                delay(1_000)
            }
        }
    }

    private fun scheduleDownloadDeletionAfterFinish(context: Context, mediaId: String) {
        if (!deleteAfterFinishScheduled.add(mediaId)) return
        scope.launch {
            val shouldDelete = withContext(Dispatchers.IO) {
                DownloadPreferences.getInstance(context).deleteAfterFinish.first()
            }
            if (shouldDelete) {
                delay(8_000)
                EpisodeDownloadManager.delete(context, mediaId)
            }
            deleteAfterFinishScheduled.remove(mediaId)
        }
    }

    private fun ensureAudibleMusicVolume(context: Context) {
        val audioManager = context.getSystemService(AudioManager::class.java) ?: return
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (max * 0.6f).toInt().coerceIn(1, max)
        if (current <= 0) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    /** Add [item] right after the currently playing item. */
    fun playNext(item: MediaItem) {
        val c = controller ?: return
        c.addMediaItem(c.currentMediaItemIndex + 1, item)
        updateQueue(c)
    }

    /** Append [item] at the end of the queue. */
    fun addToEnd(item: MediaItem) {
        val c = controller ?: return
        c.addMediaItem(item)
        updateQueue(c)
    }

    /** Start playing the queue item at [index]. */
    fun playAtIndex(index: Int) {
        val c = controller ?: return
        c.seekTo(index, 0L)
        c.play()
        updateQueue(c)
    }

    /** Pause playback from UI or notification controls. */
    fun pause() {
        controller?.pause()
    }

    /** Move the queue item at [index] up (true) or down (false). */
    fun move(index: Int, up: Boolean) {
        val c = controller ?: return
        val target = if (up) index - 1 else index + 1
        if (target in 0 until c.mediaItemCount) {
            c.moveMediaItem(index, target)
            updateQueue(c)
        }
    }

    /** Remove the queue item at [index]. */
    fun remove(index: Int) {
        val c = controller ?: return
        c.removeMediaItem(index)
        updateQueue(c)
    }

    /** Clear every queued item from the current media session. */
    fun clearQueue() {
        val c = controller ?: return
        c.clearMediaItems()
        updateQueue(c)
    }
}
