package com.podtvcast.app.ui.podcast

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.EpisodeDownloadManager
import com.podtvcast.app.data.PodcastLibrary
import com.podtvcast.app.data.RssFeedRepository
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.DownloadEntity
import com.podtvcast.app.data.db.DownloadStatus
import com.podtvcast.app.data.db.EpisodeEntity
import com.podtvcast.app.ui.components.CircularSpinner
import com.podtvcast.app.ui.components.DownloadActionButton
import com.podtvcast.app.ui.components.EpisodeArtworkRow
import com.podtvcast.app.ui.components.ErrorState
import com.podtvcast.app.ui.components.SurfacePanel
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvPrimaryButton
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.components.TvTab
import com.podtvcast.app.ui.theme.LocalPodTvColors
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.util.formatDuration
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PodcastDetailScreen(podcastId: String, onNavigate: (String) -> Unit) {
    val pageSize = 100
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val podcast by db.podcastDao().observeById(podcastId)
        .collectAsStateWithLifecycle(initialValue = null)
    var episodeLimit by remember(podcastId) { mutableStateOf(pageSize) }
    val episodes by db.episodeDao().observeByPodcast(podcastId, episodeLimit)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val downloads by db.downloadDao().observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val downloadsByEpisode = remember(downloads) { downloads.associateBy { it.episodeId } }
    val queue by PlayerHolder.queue.collectAsStateWithLifecycle(initialValue = emptyList())
    val queuedIds = remember(queue) { queue.map { it.mediaId }.toSet() }

    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var retryKey by remember { mutableStateOf(0) }
    var selectedTab by remember { mutableStateOf(0) }
    var endReached by remember(podcastId, retryKey) { mutableStateOf(false) }
    var episodeQuery by remember(podcastId) { mutableStateOf("") }
    val episodesListState = rememberLazyListState()
    val filteredEpisodes = remember(episodes, episodeQuery) {
        val query = episodeQuery.trim()
        if (query.isBlank()) {
            episodes
        } else {
            val normalized = query.lowercase()
            episodes.filter { episode ->
                episode.title.lowercase().contains(normalized) ||
                    episode.description.orEmpty().lowercase().contains(normalized)
            }
        }
    }

    val followButtonFocus = remember { FocusRequester() }
    LaunchedEffect(podcast?.id, podcast?.followed) {
        if (podcast != null) followButtonFocus.requestFocus()
    }

    // Parse the feed and persist episodes (Room updates the flow automatically).
    LaunchedEffect(podcastId, retryKey, episodeLimit) {
        val initialLoad = episodeLimit == pageSize
        if (initialLoad) loading = true else loadingMore = true
        error = false
        val p = db.podcastDao().byId(podcastId) ?: run {
            loading = false
            loadingMore = false
            return@LaunchedEffect
        }
        val feed = RssFeedRepository.parseFeed(p.feedUrl, episodeLimit = episodeLimit)
        if (feed != null) {
            val entities = feed.episodes.map { e ->
                EpisodeEntity(
                    id = e.id,
                    podcastId = podcastId,
                    title = e.title,
                    description = e.description,
                    audioUrl = e.audioUrl,
                    durationMs = e.durationMs,
                    pubDateMs = e.pubDateMs,
                    played = false,
                    positionMs = 0,
                    chaptersUrl = e.chaptersUrl
                )
            }
            db.episodeDao().upsertAll(com.podtvcast.app.data.FeedRefresh.preserveProgress(db, entities))
            endReached = entities.size < episodeLimit
        } else {
            error = true
        }
        loading = false
        loadingMore = false
    }

    LaunchedEffect(episodesListState, episodes.size, endReached, loadingMore) {
        snapshotFlow {
            episodesListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        }
            .map { lastVisibleIndex -> lastVisibleIndex >= episodes.size - 10 }
            .distinctUntilChanged()
            .collect { nearEnd ->
                if (nearEnd && episodes.isNotEmpty() && !endReached && !loadingMore) {
                    episodeLimit += pageSize
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp, bottom = 0.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SurfacePanel(modifier = Modifier.fillMaxWidth().height(188.dp)) {
            Row(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(210.dp)
                        .height(164.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LocalPodTvColors.current.card)
                ) {
                    AsyncImage(
                        model = podcast?.artworkUrl,
                        contentDescription = podcast?.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = podcast?.title ?: "",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = podcast?.author ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Star, contentDescription = null, tint = LocalPodTvColors.current.textSecondary, modifier = Modifier.size(14.dp))
                        Text(
                            text = stringResource(R.string.podcast_rating_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalPodTvColors.current.textSecondary
                        )
                        Text(
                            text = stringResource(R.string.episodes_count, episodes.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalPodTvColors.current.textSecondary
                        )
                    }
                    Text(
                        text = stringResource(R.string.podcast_detail_description_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    podcast?.let { p ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            if (p.followed) {
                                TvSecondaryButton(
                                    onClick = { scope.launch { db.podcastDao().setFollowed(p.id, PodcastLibrary.nextFollowedState(p.followed)) } },
                                    modifier = Modifier.focusRequester(followButtonFocus)
                                ) {
                                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(stringResource(PodcastLibrary.detailActionLabelRes(p.followed)), modifier = Modifier.padding(start = 6.dp))
                                }
                            } else {
                                TvPrimaryButton(
                                    onClick = { scope.launch { db.podcastDao().setFollowed(p.id, PodcastLibrary.nextFollowedState(p.followed)) } },
                                    modifier = Modifier.focusRequester(followButtonFocus)
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(stringResource(PodcastLibrary.detailActionLabelRes(p.followed)), modifier = Modifier.padding(start = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            TvTab(stringResource(R.string.podcast_tab_episodes), selectedTab == 0, onClick = { selectedTab = 0 })
            TvTab(stringResource(R.string.podcast_tab_info), selectedTab == 1, onClick = { selectedTab = 1 })
            TvTab(stringResource(R.string.podcast_tab_recommended), selectedTab == 2, onClick = { selectedTab = 2 })
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularSpinner(size = 56.dp)
                }
                error && episodes.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ErrorState(
                        title = stringResource(R.string.loading_error),
                        body = null,
                        actionLabel = stringResource(R.string.retry_action),
                        onAction = { retryKey++ }
                    )
                }
                else -> when (selectedTab) {
                    1 -> SurfacePanel(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = stringResource(R.string.podcast_tab_info), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = stringResource(R.string.podcast_detail_description_placeholder), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary)
                        }
                    }
                    2 -> SurfacePanel(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = stringResource(R.string.podcast_tab_recommended), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = stringResource(R.string.podcast_recommended_placeholder), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary)
                        }
                    }
                    else -> LazyColumn(
                        state = episodesListState,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
                    ) {
                        item {
                            EpisodeSearchField(
                                query = episodeQuery,
                                onQueryChange = { episodeQuery = it },
                                onSearch = { focusManager.clearFocus() },
                                onClear = { episodeQuery = "" },
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        item {
                            Text(
                                text = if (episodeQuery.isBlank()) {
                                    stringResource(R.string.episodes_count, episodes.size)
                                } else {
                                    stringResource(R.string.podcast_episode_search_results, filteredEpisodes.size, episodes.size)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = LocalPodTvColors.current.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        if (episodeQuery.isNotBlank() && filteredEpisodes.isEmpty()) {
                            item(key = "episode_search_empty") {
                                SurfacePanel(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = stringResource(R.string.podcast_episode_search_no_results, episodeQuery),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LocalPodTvColors.current.textSecondary,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        }
                        itemsIndexed(filteredEpisodes, key = { _, episode -> episode.id }) { _, episode ->
                            EpisodeRow(
                                episode = episode,
                                podcast = podcast,
                                download = downloadsByEpisode[episode.id],
                                queued = episode.id in queuedIds,
                                onDownload = {
                                    val currentDownload = downloadsByEpisode[episode.id]
                                    if (currentDownload?.status == DownloadStatus.DOWNLOADED) {
                                        scope.launch { EpisodeDownloadManager.delete(context, episode.id) }
                                    } else {
                                        EpisodeDownloadManager.enqueue(context, episode)
                                    }
                                },
                                onOpen = { onNavigate(com.podtvcast.app.ui.navigation.Routes.episode(episode.id)) }
                            )
                        }
                        if (loadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularSpinner(size = 36.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPodTvColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val inputFocus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }

    LaunchedEffect(editing) {
        if (editing) {
            inputFocus.requestFocus()
            keyboard?.show()
        }
    }

    fun finishEditing() {
        editing = false
        onSearch()
    }

    if (!editing) {
        TvCard(
            onClick = { editing = true },
            modifier = modifier.fillMaxWidth()
        ) {
            EpisodeSearchContent(
                query = query,
                focused = false,
                onClear = onClear,
                modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
            )
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, RoundedCornerShape(8.dp))
            .then(
                if (focused) Modifier.border(1.dp, colors.focusRing, RoundedCornerShape(8.dp))
                else Modifier.border(1.dp, colors.separatorStrong, RoundedCornerShape(8.dp))
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = if (focused) MaterialTheme.colorScheme.onSurface else colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Box(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inputFocus)
                        .onFocusChanged { focused = it.isFocused },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { finishEditing() }),
                    decorationBox = { innerTextField ->
                        Box {
                            if (query.isBlank()) {
                                Text(
                                    text = stringResource(R.string.podcast_episode_search_hint),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
            if (query.isNotBlank()) {
                TvIconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.clear_search),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeSearchContent(
    query: String,
    focused: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPodTvColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = if (focused) MaterialTheme.colorScheme.onSurface else colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = query.ifBlank { stringResource(R.string.podcast_episode_search_hint) },
            style = MaterialTheme.typography.titleMedium,
            color = if (query.isBlank()) colors.textSecondary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 10.dp)
        )
        if (query.isNotBlank()) {
            TvIconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.clear_search),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: EpisodeEntity,
    podcast: com.podtvcast.app.data.db.PodcastEntity?,
    download: DownloadEntity?,
    queued: Boolean,
    onDownload: () -> Unit,
    onOpen: () -> Unit
) {
    val p = podcast
    // Stable focus layout: card + always-present action buttons on the right.
    Row(verticalAlignment = Alignment.CenterVertically) {
        TvCard(onClick = onOpen, modifier = Modifier.weight(1f)) {
            EpisodeArtworkRow(
                title = episode.title,
                subtitle = buildString {
                    episode.pubDateMs?.let { append(formatDate(it)) }
                    episode.durationMs?.let {
                        if (isNotEmpty()) append("  ·  ")
                        append(formatDuration(it))
                    }
                }.ifBlank { null },
                artworkUrl = p?.artworkUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        episode.durationMs?.let {
                            Text(text = formatDuration(it), style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
                        }
                        if (episode.played) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = LocalPodTvColors.current.accentHover,
                                modifier = Modifier.size(20.dp)
                    )
                }
            }
                }
            )
        }
        DownloadActionButton(
            download = download,
            onClick = onDownload,
            modifier = Modifier.padding(start = 8.dp)
        )
        TvIconButton(
            onClick = {
                p?.let {
                    com.podtvcast.app.playback.PlayerHolder.playNext(
                        com.podtvcast.app.playback.PlaybackService.buildMediaItem(episode, it)
                    )
                }
            },
            enabled = p != null,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                contentDescription = stringResource(R.string.action_play_next),
                modifier = Modifier.size(24.dp)
            )
        }
        TvIconButton(
            onClick = {
                if (queued) return@TvIconButton
                p?.let {
                    com.podtvcast.app.playback.PlayerHolder.addToEnd(
                        com.podtvcast.app.playback.PlaybackService.buildMediaItem(episode, it)
                    )
                }
            },
            enabled = p != null,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.QueueMusic,
                contentDescription = stringResource(if (queued) R.string.action_in_queue else R.string.action_add_end),
                modifier = Modifier.size(24.dp),
                tint = if (queued) LocalPodTvColors.current.accentHover else androidx.tv.material3.LocalContentColor.current
            )
        }
    }
}

private fun formatDate(ms: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(ms))
