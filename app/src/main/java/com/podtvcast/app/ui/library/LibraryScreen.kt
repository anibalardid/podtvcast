package com.podtvcast.app.ui.library

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.media3.common.MediaItem
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.EpisodeWithPodcast
import com.podtvcast.app.data.db.PodcastEntity
import com.podtvcast.app.ui.components.CategoryPill
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.EpisodeArtworkRow
import com.podtvcast.app.ui.components.PodcastCard
import com.podtvcast.app.ui.components.SectionHeader
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvProgressBar
import com.podtvcast.app.ui.components.TvTab
import com.podtvcast.app.ui.navigation.Routes
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.theme.LocalPodTvColors
import com.podtvcast.app.ui.util.remainingTime
import com.podtvcast.app.ui.home.NewEpisodeRow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LibraryPresentation {
    Library,
    Subscriptions,
    History
}

@Composable
fun LibraryScreen(
    initialTab: Int = 0,
    titleRes: Int = R.string.library_placeholder_title,
    presentation: LibraryPresentation = LibraryPresentation.Library,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val podcasts by db.podcastDao().observeFollowed()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val inProgress by db.podcastDao().observeInProgressWithPodcast()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val history by db.podcastDao().observeHistoryWithPodcast()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val followedEpisodes by db.podcastDao().observeFollowedEpisodesWithPodcast()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val finished by db.podcastDao().observeFinishedWithPodcast()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val queue by PlayerHolder.queue.collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTab by remember { mutableStateOf(initialTab.coerceIn(0, 3)) }
    val tabFocusRequesters = remember { List(4) { FocusRequester() } }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 3)
    }
    LaunchedEffect(selectedTab) {
        tabFocusRequesters[selectedTab].requestFocus()
    }

    val tabLabels = listOf(
        stringResource(R.string.library_tab_saved),
        stringResource(R.string.library_tab_history),
        stringResource(R.string.library_tab_queue),
        stringResource(R.string.library_tab_finished)
    )

    if (presentation == LibraryPresentation.Subscriptions) {
        SubscriptionsScreenContent(
            podcasts = podcasts,
            episodes = followedEpisodes,
            onOpenPodcast = { onNavigate(Routes.podcast(it.id)) },
            onOpenEpisode = { onNavigate(Routes.episode(it.episode.id)) },
            onExplore = { onNavigate(Routes.EXPLORE) }
        )
        return
    }
    if (presentation == LibraryPresentation.History) {
        HistoryScreenContent(
            items = history,
            onOpenEpisode = { onNavigate(Routes.episode(it.episode.id)) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tabLabels.size) { index ->
                CategoryPill(
                    label = tabLabels[index],
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.focusRequester(tabFocusRequesters[index])
                )
            }
        }
        when (selectedTab) {
            0 -> {
                if (podcasts.isEmpty() && inProgress.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.library_placeholder_title),
                        body = stringResource(R.string.library_placeholder_desc),
                        actionLabel = stringResource(R.string.library_explore_action),
                        onAction = { onNavigate(Routes.EXPLORE) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        if (inProgress.isNotEmpty()) {
                            SectionHeader(title = stringResource(R.string.home_continue))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                items(inProgress.take(8), key = { "lib_cont_${it.episode.id}" }) { item ->
                                    LibraryContinueCard(item = item, onPlay = {
                                        PlayerHolder.playEpisode(context, item.episode, item.podcast)
                                        onNavigate(Routes.NOW_PLAYING)
                                    })
                                }
                            }
                        }
                        SectionHeader(title = stringResource(R.string.library_saved))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(podcasts, key = { it.id }) { podcast ->
                                PodcastCard(
                                    title = podcast.title,
                                    subtitle = podcast.author,
                                    artworkUrl = podcast.artworkUrl,
                                    onClick = { onNavigate(Routes.podcast(podcast.id)) },
                                    width = 220.dp
                                )
                            }
                        }
                    }
                }
            }
            1 -> EpisodeListOrEmpty(
                title = stringResource(R.string.library_tab_history),
                emptyBody = stringResource(R.string.library_history_empty),
                items = history,
                onPlay = { item ->
                    PlayerHolder.playEpisode(context, item.episode, item.podcast)
                    onNavigate(Routes.NOW_PLAYING)
                }
            )
            2 -> QueueListOrEmpty(
                items = queue,
                onPlay = { index ->
                    PlayerHolder.playAtIndex(index)
                    onNavigate(Routes.NOW_PLAYING)
                }
            )
            3 -> EpisodeListOrEmpty(
                title = stringResource(R.string.library_tab_finished),
                emptyBody = stringResource(R.string.library_finished_empty),
                items = finished,
                onPlay = { item ->
                    PlayerHolder.playEpisode(context, item.episode, item.podcast)
                    onNavigate(Routes.NOW_PLAYING)
                }
            )
        }
    }
}

@Composable
private fun HistoryScreenContent(
    items: List<EpisodeWithPodcast>,
    onOpenEpisode: (EpisodeWithPodcast) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(0) }
    val labels = listOf(
        R.string.search_tab_all,
        R.string.history_today,
        R.string.history_yesterday,
        R.string.history_this_week,
        R.string.history_this_month
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = stringResource(R.string.nav_history), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = stringResource(R.string.history_subtitle), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            labels.forEachIndexed { index, res ->
                TvTab(label = stringResource(res), selected = selectedFilter == index, onClick = { selectedFilter = index })
            }
        }
        if (items.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.nav_history),
                body = stringResource(R.string.library_history_empty),
                actionLabel = null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(items.take(8), key = { it.episode.id }) { item ->
                    val fraction = if (item.episode.durationMs != null && item.episode.durationMs > 0) {
                        (item.episode.positionMs.toFloat() / item.episode.durationMs).coerceIn(0f, 1f)
                    } else null
                    TvCard(onClick = { onOpenEpisode(item) }, modifier = Modifier.fillMaxWidth().height(94.dp)) {
                        EpisodeArtworkRow(
                            title = item.episode.title,
                            subtitle = item.podcast.title,
                            artworkUrl = item.podcast.artworkUrl,
                            progress = fraction,
                            artworkSize = 74.dp,
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            trailing = {
                                Text(
                                    text = item.episode.pubDateMs?.let { formatHistoryDate(it) } ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LocalPodTvColors.current.textSecondary
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionsScreenContent(
    podcasts: List<PodcastEntity>,
    episodes: List<EpisodeWithPodcast>,
    onOpenPodcast: (PodcastEntity) -> Unit,
    onOpenEpisode: (EpisodeWithPodcast) -> Unit,
    onExplore: () -> Unit
) {
    val newEpisodes = episodes
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_subscriptions),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.subscriptions_count, podcasts.size, newEpisodes.size),
            style = MaterialTheme.typography.titleMedium,
            color = LocalPodTvColors.current.accentHover
        )
        if (podcasts.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.nav_subscriptions),
                body = stringResource(R.string.library_placeholder_desc),
                actionLabel = stringResource(R.string.library_explore_action),
                onAction = onExplore,
                modifier = Modifier.fillMaxSize()
            )
            return
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(podcasts, key = { it.id }) { podcast ->
                PodcastCard(
                    title = podcast.title,
                    subtitle = podcast.author,
                    artworkUrl = podcast.artworkUrl,
                    onClick = { onOpenPodcast(podcast) },
                    width = 154.dp
                )
            }
        }
        SectionHeader(title = stringResource(R.string.nav_new_episodes))
        if (newEpisodes.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.home_empty),
                body = null,
                actionLabel = null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(newEpisodes.take(30), key = { it.episode.id }) { item ->
                    NewEpisodeRow(item = item, onPlay = { onOpenEpisode(item) })
                }
            }
        }
    }
}

@Composable
private fun QueueListOrEmpty(items: List<MediaItem>, onPlay: (Int) -> Unit) {
    if (items.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.library_tab_queue),
            body = stringResource(R.string.library_queue_empty),
            actionLabel = null,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items.withIndex().toList(), key = { it.index }) { indexed ->
                val mediaItem = indexed.value
                TvCard(onClick = { onPlay(indexed.index) }, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        RowWithArtwork(
                            artworkUrl = mediaItem.mediaMetadata.artworkUri?.toString(),
                            title = mediaItem.mediaMetadata.title?.toString().orEmpty(),
                            subtitle = mediaItem.mediaMetadata.artist?.toString().orEmpty()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryContinueCard(item: EpisodeWithPodcast, onPlay: () -> Unit) {
    val fraction = if (item.episode.durationMs != null && item.episode.durationMs > 0) {
        (item.episode.positionMs.toFloat() / item.episode.durationMs).coerceIn(0f, 1f)
    } else 0f
    TvCard(onClick = onPlay, modifier = Modifier.width(260.dp).padding(bottom = 8.dp)) {
        Column(modifier = Modifier.padding(10.dp)) {
            EpisodeSummary(item = item)
            TvProgressBar(
                fraction = fraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            Text(
                text = stringResource(
                    R.string.remaining_time,
                    remainingTime(item.episode.durationMs, item.episode.positionMs)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = LocalPodTvColors.current.textTertiary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun EpisodeListOrEmpty(
    title: String,
    emptyBody: String,
    items: List<EpisodeWithPodcast>,
    onPlay: (EpisodeWithPodcast) -> Unit
) {
    if (items.isEmpty()) {
        EmptyState(
            title = title,
            body = emptyBody,
            actionLabel = null,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.episode.id }) { item ->
                TvCard(onClick = { onPlay(item) }, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        EpisodeSummary(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeSummary(item: EpisodeWithPodcast) {
    RowWithArtwork(
        artworkUrl = item.podcast.artworkUrl,
        title = item.episode.title,
        subtitle = item.podcast.title
    )
}

@Composable
private fun RowWithArtwork(artworkUrl: String?, title: String, subtitle: String) {
    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = subtitle,
            modifier = Modifier
                .size(56.dp)
                .background(LocalPodTvColors.current.card, RoundedCornerShape(8.dp))
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalPodTvColors.current.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatHistoryDate(ms: Long): String =
    SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ms))
