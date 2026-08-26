package com.podtvcast.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import androidx.tv.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.FeedRefresh
import com.podtvcast.app.data.db.EpisodeWithPodcast
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvPlaybackButton
import com.podtvcast.app.ui.theme.LocalPodTvColors
import com.podtvcast.app.ui.util.formatDuration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun NewReleasesScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val episodes by db.podcastDao().observeFollowedEpisodesWithPodcast(limit = 30)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(Unit) {
        FeedRefresh.refreshFollowed(context, episodeLimit = 30)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_new_episodes),
            style = MaterialTheme.typography.headlineLarge
        )
        Box(modifier = Modifier.weight(1f)) {
            if (episodes.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.home_empty),
                    body = null,
                    actionLabel = null,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(episodes, key = { it.episode.id }) { item ->
                        NewEpisodeRow(
                            item = item,
                            onPlay = {
                                scope.launch {
                                    com.podtvcast.app.playback.PlayerHolder.playEpisode(context, item.episode, item.podcast)
                                }
                                onNavigate(com.podtvcast.app.ui.navigation.Routes.NOW_PLAYING)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewEpisodeRow(item: EpisodeWithPodcast, onPlay: () -> Unit) {
    TvCard(onClick = onPlay) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.podcast.artworkUrl,
                contentDescription = item.podcast.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LocalPodTvColors.current.card)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.episode.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.podcast.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalPodTvColors.current.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.podcast.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalPodTvColors.current.textTertiary
                )
            }
            Text(
                text = item.episode.pubDateMs?.let {
                    SimpleDateFormat("d 'de' MMMM", Locale.getDefault()).format(Date(it))
                } ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = LocalPodTvColors.current.textTertiary,
                modifier = Modifier.width(132.dp)
            )
            Text(
                text = item.episode.durationMs?.takeIf { it > 0 }?.let(::formatDuration) ?: "--:--",
                style = MaterialTheme.typography.bodySmall,
                color = LocalPodTvColors.current.textSecondary,
                modifier = Modifier.width(82.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TvPlaybackButton(onClick = onPlay, modifier = Modifier.padding(end = 8.dp), size = 32.dp, accent = true) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.action_play),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
