package com.podtvcast.app.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.podtvcast.app.R
import com.podtvcast.app.data.EpisodeDownloadManager
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.DownloadStatus
import com.podtvcast.app.data.db.DownloadedEpisodeRow
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.EpisodeArtworkRow
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.navigation.Routes
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.launch

@Composable
fun DownloadsScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getInstance(context) }
    val downloads by db.downloadDao().observeRows().collectAsStateWithLifecycle(initialValue = emptyList())
    val contentFocus = remember { FocusRequester() }

    LaunchedEffect(downloads.size) {
        if (downloads.isNotEmpty()) contentFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_downloads),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.downloads_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = LocalPodTvColors.current.textSecondary
        )
        if (downloads.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.nav_downloads),
                body = stringResource(R.string.downloads_empty),
                actionLabel = null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(downloads, key = { it.download.episodeId }) { item ->
                    DownloadRow(
                        item = item,
                        modifier = if (item == downloads.first()) Modifier.focusRequester(contentFocus) else Modifier,
                        onPlay = {
                            PlayerHolder.playEpisode(context, item.episode, item.podcast)
                            onNavigate(Routes.NOW_PLAYING)
                        },
                        onDelete = { scope.launch { EpisodeDownloadManager.delete(context, item.download.episodeId) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    item: DownloadedEpisodeRow,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val download = item.download
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        TvCard(onClick = onPlay, modifier = Modifier.weight(1f)) {
            EpisodeArtworkRow(
                title = item.episode.title,
                subtitle = item.podcast.title,
                artworkUrl = item.podcast.artworkUrl,
                progress = if (download.status == DownloadStatus.DOWNLOADING || download.status == DownloadStatus.QUEUED) download.progress else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                trailing = {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = statusText(download.status, download.progress),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalPodTvColors.current.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (download.totalBytes > 0) {
                            Text(
                                text = bytesText(download.bytesDownloaded, download.totalBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalPodTvColors.current.textTertiary
                            )
                        }
                    }
                }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(start = 12.dp)) {
            TvIconButton(onClick = onPlay, enabled = download.status == DownloadStatus.DOWNLOADED) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = stringResource(R.string.episode_play), modifier = Modifier.size(22.dp))
            }
            TvIconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.download_delete), modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun statusText(status: Int, progress: Float): String = when (status) {
    DownloadStatus.QUEUED -> stringResource(R.string.download_queued)
    DownloadStatus.DOWNLOADING -> stringResource(R.string.download_downloading, (progress * 100).toInt().coerceIn(0, 100))
    DownloadStatus.DOWNLOADED -> stringResource(R.string.download_downloaded)
    DownloadStatus.FAILED -> stringResource(R.string.download_failed)
    else -> stringResource(R.string.action_download)
}

private fun bytesText(done: Long, total: Long): String =
    "${done / 1_000_000} MB / ${total / 1_000_000} MB"
