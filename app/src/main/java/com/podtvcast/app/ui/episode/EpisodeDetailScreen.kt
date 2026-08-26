package com.podtvcast.app.ui.episode

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.Chapter
import com.podtvcast.app.data.ChaptersRepository
import com.podtvcast.app.data.EpisodeDownloadManager
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.DownloadStatus
import com.podtvcast.app.data.db.EpisodeEntity
import com.podtvcast.app.data.db.PodcastEntity
import com.podtvcast.app.playback.PlaybackService
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.components.SurfacePanel
import com.podtvcast.app.ui.components.DownloadActionButton
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvPrimaryButton
import com.podtvcast.app.ui.components.TvProgressBar
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.theme.LocalPodTvColors
import com.podtvcast.app.ui.util.formatDuration
import com.podtvcast.app.ui.util.plainTextFromHtml
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Episode detail screen. Playback stays on this route. */
@Composable
fun EpisodeDetailScreen(
    episodeId: String,
    onNavigate: (String) -> Unit,
    playerFocus: FocusRequester,
    armPlayerEntry: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    var episode by remember { mutableStateOf<EpisodeEntity?>(null) }
    var podcast by remember { mutableStateOf<PodcastEntity?>(null) }
    var chapters by remember { mutableStateOf<List<Chapter>>(emptyList()) }
    val download by db.downloadDao().observeByEpisodeId(episodeId).collectAsStateWithLifecycle(initialValue = null)
    val queue by PlayerHolder.queue.collectAsStateWithLifecycle(initialValue = emptyList())
    val queued = remember(queue, episode?.id) { episode?.id != null && queue.any { it.mediaId == episode?.id } }
    val playFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(episodeId) {
        val loaded = db.episodeDao().getByIds(listOf(episodeId)).firstOrNull()
        episode = loaded
        podcast = loaded?.let { db.podcastDao().byId(it.podcastId) }
        chapters = loaded?.chaptersUrl?.takeIf { it.isNotBlank() }?.let {
            runCatching { ChaptersRepository.fetch(it) }.getOrDefault(emptyList())
        } ?: emptyList()
    }
    LaunchedEffect(episode?.id) {
        if (episode != null) playFocus.requestFocus()
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .onPreviewKeyEvent { event: KeyEvent ->
                if (event.type != KeyEventType.KeyDown || event.key != Key.DirectionDown) return@onPreviewKeyEvent false
                if (listState.canScrollForward) {
                    scope.launch { listState.animateScrollBy(360f) }
                } else {
                    armPlayerEntry()
                    scope.launch {
                        kotlinx.coroutines.yield()
                        playerFocus.requestFocus()
                    }
                }
                true
            },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
    ) {
        item {
            TvSecondaryButton(
                onClick = { podcast?.let { onNavigate(com.podtvcast.app.ui.navigation.Routes.podcast(it.id)) } },
                enabled = podcast != null
            ) {
                Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.action_back), modifier = Modifier.padding(start = 4.dp))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().height(310.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Artwork(podcast)
                Column(
                    modifier = Modifier.weight(1f).padding(start = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(podcast?.title.orEmpty(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        episode?.title.orEmpty(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        podcast?.author ?: podcast?.title.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalPodTvColors.current.accentHover
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            buildString {
                                episode?.pubDateMs?.let { append(formatDate(it)) }
                                episode?.durationMs?.let { if (isNotEmpty()) append("  ·  "); append(formatDuration(it)) }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalPodTvColors.current.textSecondary
                        )
                        Icon(Icons.Outlined.Star, contentDescription = null, tint = LocalPodTvColors.current.textSecondary, modifier = Modifier.size(14.dp))
                        Text(stringResource(R.string.podcast_rating_placeholder), style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
                    }
                    Text(
                        plainTextFromHtml(episode?.description).orEmpty(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = LocalPodTvColors.current.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvPrimaryButton(
                            onClick = {
                                val e = episode ?: return@TvPrimaryButton
                                val p = podcast ?: return@TvPrimaryButton
                                scope.launch { PlayerHolder.playEpisode(context, e, p) }
                            },
                            enabled = episode != null && podcast != null,
                            modifier = Modifier.focusRequester(playFocus)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(R.string.episode_play), modifier = Modifier.padding(start = 6.dp))
                        }
                        DownloadActionButton(
                            download = download,
                            onClick = {
                                val e = episode ?: return@DownloadActionButton
                                if (download?.status == DownloadStatus.DOWNLOADED) {
                                    scope.launch { EpisodeDownloadManager.delete(context, e.id) }
                                } else {
                                    EpisodeDownloadManager.enqueue(context, e)
                                }
                            }
                        )
                        TvSecondaryButton(
                            onClick = {
                                val e = episode ?: return@TvSecondaryButton
                                val p = podcast ?: return@TvSecondaryButton
                                if (queued) return@TvSecondaryButton
                                PlayerHolder.addToEnd(PlaybackService.buildMediaItem(e, p))
                            },
                            enabled = episode != null && podcast != null
                        ) {
                            Icon(
                                if (queued) Icons.Outlined.CheckCircle else Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (queued) LocalPodTvColors.current.accentHover else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                stringResource(if (queued) R.string.action_in_queue else R.string.action_add_queue),
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                        TvSecondaryButton(
                            onClick = {
                                podcast?.let { p ->
                                    scope.launch { db.podcastDao().setFollowed(p.id, !p.followed) }
                                    podcast = p.copy(followed = !p.followed)
                                }
                            },
                            enabled = podcast != null
                        ) {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(if (podcast?.followed == true) R.string.action_unfollow else R.string.action_follow), modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }
        }
        item {
            val duration = episode?.durationMs ?: 0L
            val position = episode?.positionMs ?: 0L
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.episode_progress), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatDuration(position), style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
                    TvProgressBar(
                        fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        fillColor = LocalPodTvColors.current.accentHover
                    )
                    Text(if (duration > 0) formatDuration(duration) else "--:--", style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
                }
            }
        }
        item {
            SurfacePanel(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.episode_description), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(plainTextFromHtml(episode?.description).orEmpty(), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(34.dp)) {
                        MetadataBlock(stringResource(R.string.episode_release_date), episode?.pubDateMs?.let { formatDate(it) }.orEmpty())
                        MetadataBlock(stringResource(R.string.episode_duration), episode?.durationMs?.let { formatDuration(it) }.orEmpty())
                    }
                }
            }
        }
        if (chapters.isNotEmpty()) {
            item { Text(stringResource(R.string.player_chapters), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface) }
            items(chapters.take(5), key = { it.startMs }) { chapter ->
                TvCard(onClick = { /* Chapter seeking is available in Now Playing. */ }, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(formatDuration(chapter.startMs), color = LocalPodTvColors.current.textSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(64.dp))
                        Text(chapter.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun Artwork(podcast: PodcastEntity?) {
    Box(modifier = Modifier.width(280.dp).height(300.dp).clip(RoundedCornerShape(10.dp)).background(LocalPodTvColors.current.card)) {
        AsyncImage(model = podcast?.artworkUrl, contentDescription = podcast?.title, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun MetadataBlock(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun formatDate(ms: Long): String = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(ms))
