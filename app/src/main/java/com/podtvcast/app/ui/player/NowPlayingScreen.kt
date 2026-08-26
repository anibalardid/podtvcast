package com.podtvcast.app.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.session.MediaController
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvPlaybackButton
import com.podtvcast.app.ui.components.TvProgressBar
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.delay

private val SPEEDS = floatArrayOf(0.8f, 1.0f, 1.25f, 1.5f, 2.0f)

/**
 * Play/Pause control: white circle with a black icon drawn via Canvas.
 * Uses the shared TV playback button with a fill-size Canvas so the icon is
 * perfectly centered.
 */
@Composable
private fun PlayPauseControl(isPlaying: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val iconColor = MaterialTheme.colorScheme.onPrimary
    TvPlaybackButton(
        onClick = onClick,
        modifier = modifier,
        size = 56.dp
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (isPlaying) {
                val barW = size.width * 0.14f
                drawRoundRect(
                    color = iconColor,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.22f),
                    size = androidx.compose.ui.geometry.Size(barW, size.height * 0.56f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2)
                )
                drawRoundRect(
                    color = iconColor,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.52f, size.height * 0.22f),
                    size = androidx.compose.ui.geometry.Size(barW, size.height * 0.56f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2)
                )
            } else {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width * 0.36f, size.height * 0.2f)
                    lineTo(size.width * 0.36f, size.height * 0.8f)
                    lineTo(size.width * 0.78f, size.height * 0.5f)
                    close()
                }
                drawPath(path, iconColor)
            }
        }
    }
}

@Composable
fun NowPlayingScreen() {
    val context = LocalContext.current
    val db = remember { com.podtvcast.app.data.db.AppDatabase.getInstance(context) }
    val seekPrefs = remember { com.podtvcast.app.data.SeekPreferences.getInstance(context) }
    val backSec by seekPrefs.backwardSec.collectAsState(initial = 5)
    val fwdSec by seekPrefs.forwardSec.collectAsState(initial = 10)
    var controller by remember { mutableStateOf<MediaController?>(null) }

    LaunchedEffect(Unit) {
        controller = try { PlayerHolder.get(context) } catch (_: Exception) { null }
    }

    val player = controller
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var speedIndex by remember { mutableStateOf(1) }
    var metadata by remember { mutableStateOf<MediaMetadata?>(null) }
    var buffering by remember { mutableStateOf(false) }
    var chapters by remember { mutableStateOf<List<com.podtvcast.app.data.Chapter>>(emptyList()) }
    var showChapters by remember { mutableStateOf(false) }
    val preBuffering by com.podtvcast.app.playback.PlayerHolder.preBuffering.collectAsState()
    // Initial focus lands on the play/pause button, not the header.
    val playPauseFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { playPauseFocus.requestFocus() }

    // Load chapters for the current episode when it changes.
    val currentMediaId by com.podtvcast.app.playback.PlayerHolder.currentMediaId.collectAsState()
    LaunchedEffect(currentMediaId) {
        val id = currentMediaId ?: return@LaunchedEffect
        val episode = db.episodeDao().getByIds(listOf(id)).firstOrNull()
        val url = episode?.chaptersUrl
        if (url.isNullOrBlank()) {
            chapters = emptyList()
        } else {
            chapters = try { com.podtvcast.app.data.ChaptersRepository.fetch(url) } catch (_: Exception) { emptyList() }
        }
    }

    LaunchedEffect(player) {
        val p = player ?: return@LaunchedEffect
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlaybackStateChanged(state: Int) {
                isPlaying = p.isPlaying
                durationMs = if (p.duration > 0) p.duration else 0L
                buffering = state == Player.STATE_BUFFERING
            }
            override fun onMediaMetadataChanged(m: MediaMetadata) { metadata = m }
            override fun onPlaybackParametersChanged(params: PlaybackParameters) {
                speedIndex = SPEEDS.indexOfFirst { it == params.speed }.coerceAtLeast(0)
            }
        }
        p.addListener(listener)
        isPlaying = p.isPlaying
        durationMs = if (p.duration > 0) p.duration else 0L
        speedIndex = SPEEDS.indexOfFirst { it == p.playbackParameters.speed }.coerceAtLeast(0)
        metadata = p.mediaMetadata
        buffering = p.playbackState == Player.STATE_BUFFERING
        try {
            var lastSaved = -1L
            while (true) {
                positionMs = p.currentPosition.coerceAtLeast(0L)
                val mediaId = p.currentMediaItem?.mediaId
                if (mediaId != null && (positionMs - lastSaved >= 10_000 || (lastSaved < 0 && positionMs > 0))) {
                    db.episodeDao().updatePosition(mediaId, positionMs)
                    lastSaved = positionMs
                    if (p.duration > 0 && positionMs >= p.duration - 5_000) {
                        db.episodeDao().markPlayed(mediaId)
                    }
                }
                delay(500)
            }
        } finally {
            p.removeListener(listener)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Blurred artwork background + scrim.
        AsyncImage(
            model = metadata?.artworkUri,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(24.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalPodTvColors.current.overlayScrim)
        )

        // Compact split-view so everything fits the TV 960x540dp surface:
        // artwork on the left, info + controls on the right.
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(280.dp)
                    .height(280.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = metadata?.artworkUri,
                    contentDescription = metadata?.title?.toString(),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (buffering || preBuffering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalPodTvColors.current.overlayScrim.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        com.podtvcast.app.ui.components.CircularSpinner(size = 48.dp)
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = metadata?.title?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = LocalPodTvColors.current.overlayText,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.85f),
                            blurRadius = 10f
                        )
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metadata?.artist?.toString().orEmpty(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = LocalPodTvColors.current.overlayText,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.85f),
                            blurRadius = 8f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Progress bar (accent fill).
                val fraction = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                TvProgressBar(
                    fraction = fraction,
                    modifier = Modifier.fillMaxWidth(),
                    fillColor = LocalPodTvColors.current.accentHover
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val timeStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = LocalPodTvColors.current.overlayText,
                        shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.9f), blurRadius = 6f)
                    )
                    Text(text = formatTime(positionMs), style = timeStyle)
                    Text(text = formatTime(durationMs), style = timeStyle)
                }

                // Transport controls.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvSecondaryButton(
                        onClick = { player?.seekTo((player.currentPosition - backSec * 1000L).coerceAtLeast(0L)) }
                    ) {
                        Text(text = "-${backSec}s", style = MaterialTheme.typography.titleMedium)
                    }
                    PlayPauseControl(
                        isPlaying = isPlaying,
                        onClick = {
                            // Toggle based on the local state (the listener is reliable);
                            // the controller's isPlaying property can report stale/false.
                            if (isPlaying) {
                                player?.pause()
                                com.podtvcast.app.playback.PlayerHolder.pause()
                            } else {
                                player?.play()
                            }
                        },
                        modifier = Modifier.focusRequester(playPauseFocus)
                    )
                    TvSecondaryButton(
                        onClick = { player?.seekTo(player.currentPosition + fwdSec * 1000L) }
                    ) {
                        Text(text = "+${fwdSec}s", style = MaterialTheme.typography.titleMedium)
                    }
                }

                // Speed and chapters.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvSecondaryButton(
                        onClick = {
                            speedIndex = (speedIndex + 1) % SPEEDS.size
                            player?.setPlaybackSpeed(SPEEDS[speedIndex])
                        }
                    ) {
                        Text(text = "%.1fx".format(SPEEDS[speedIndex]), style = MaterialTheme.typography.titleMedium)
                    }
                    if (chapters.isNotEmpty()) {
                        TvSecondaryButton(onClick = { showChapters = !showChapters }) {
                            Text(text = stringResource(R.string.player_chapters), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }

        // Chapters overlay.
        if (showChapters) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LocalPodTvColors.current.overlayScrim.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(24.dp)
                        .width(480.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.player_chapters),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    androidx.compose.foundation.lazy.LazyColumn {
                        items(chapters) { ch ->
                            TvCard(
                                onClick = {
                                    player?.seekTo(ch.startMs)
                                    showChapters = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
