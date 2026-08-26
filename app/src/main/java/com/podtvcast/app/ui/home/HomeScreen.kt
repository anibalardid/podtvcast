package com.podtvcast.app.ui.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.podtvcast.app.R
import com.podtvcast.app.data.ChartLocale
import com.podtvcast.app.data.FeedRefresh
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.EpisodeWithPodcast
import com.podtvcast.app.ui.components.CircularSpinner
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.HeroBanner
import com.podtvcast.app.ui.components.PodcastCard
import com.podtvcast.app.ui.components.SectionHeader
import com.podtvcast.app.ui.components.Skeleton
import com.podtvcast.app.ui.components.TvProgressBar
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.navigation.Routes
import com.podtvcast.app.ui.theme.LocalPodTvColors
import com.podtvcast.app.ui.util.plainTextFromHtml
import com.podtvcast.app.ui.util.formatDuration
import com.podtvcast.app.ui.util.remainingTime
import kotlinx.coroutines.launch

internal const val HomeHeroMaxItems = 5

internal fun <T> homeHeroItems(items: List<T>): List<T> = items.take(HomeHeroMaxItems)

internal fun nextHomeHeroIndex(currentIndex: Int, itemCount: Int): Int =
    if (itemCount <= 0) 0 else (currentIndex + 1).floorMod(itemCount)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    playerFocus: FocusRequester,
    searchFocus: FocusRequester,
    armPlayerEntry: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val podcasts by db.podcastDao().observeFollowed().collectAsStateWithLifecycle(initialValue = emptyList())
    val episodes by db.podcastDao().observeFollowedEpisodesWithPodcast(limit = HomeHeroMaxItems)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val inProgress by db.podcastDao().observeInProgressWithPodcast()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var refreshing by remember { mutableStateOf(false) }
    val heroPlayFocus = remember { FocusRequester() }
    val trendsFirstFocus = remember { FocusRequester() }

    LaunchedEffect(podcasts.size) {
        if (podcasts.isNotEmpty() && !refreshing) {
            refreshing = true
            FeedRefresh.refreshFollowed(context, episodeLimit = HomeHeroMaxItems)
            refreshing = false
        }
    }

    var heroIndex by remember { mutableStateOf(0) }
    val heroItems = remember(episodes) { homeHeroItems(episodes) }
    LaunchedEffect(heroItems.size) {
        if (heroIndex >= heroItems.size) heroIndex = 0
    }
    val heroItem = heroItems.getOrNull(heroIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 18.dp, bottom = 0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when {
                refreshing && episodes.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularSpinner(size = 56.dp)
                }
                episodes.isEmpty() && podcasts.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = stringResource(R.string.home_empty_title),
                        body = stringResource(R.string.home_empty),
                        actionLabel = stringResource(R.string.home_explore_action),
                        onAction = { onNavigate(Routes.EXPLORE) }
                    )
                }
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Cinematic hero banner.
                    if (heroItem != null) {
                        item(key = "hero") {
                            HeroBanner(
                                artworkUrl = heroItem.podcast.artworkUrl,
                                title = heroItem.episode.title,
                                subtitle = heroItem.podcast.title,
                                description = plainTextFromHtml(heroItem.episode.description),
                                onPlay = {
                                    scope.launch {
                                        com.podtvcast.app.playback.PlayerHolder.playEpisode(
                                            context, heroItem.episode, heroItem.podcast
                                        )
                                    }
                                    onNavigate(Routes.NOW_PLAYING)
                                },
                                carouselIndex = heroIndex,
                                carouselCount = heroItems.size,
                                onNext = {
                                    if (heroItems.isNotEmpty()) {
                                        heroIndex = nextHomeHeroIndex(heroIndex, heroItems.size)
                                    }
                                },
                                playButtonModifier = Modifier
                                    .focusRequester(heroPlayFocus)
                                    .onPreviewKeyEvent { event ->
                                        if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                                            searchFocus.requestFocus()
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    .focusProperties {
                                        up = searchFocus
                                        down = trendsFirstFocus
                                    }
                            )
                        }
                    }

                    // Trends.
                    item(key = "trends_header") {
                        SectionHeader(
                            title = stringResource(R.string.home_trends)
                        )
                    }
                    item(key = "trends_row") {
                        TrendsRow(
                            onOpenPodcast = onNavigate,
                            heroPlayFocus = heroPlayFocus,
                            trendsFirstFocus = trendsFirstFocus
                        )
                    }

                    // Continue listening.
                    if (inProgress.isNotEmpty()) {
                        item(key = "continue_header") {
                            SectionHeader(
                                title = stringResource(R.string.home_continue)
                            )
                        }
                        item(key = "continue_row") {
                            ContinueRow(
                                items = inProgress.take(8),
                                onPlay = { item ->
                                    scope.launch {
                                        com.podtvcast.app.playback.PlayerHolder.playEpisode(
                                            context, item.episode, item.podcast
                                        )
                                    }
                                    onNavigate(Routes.NOW_PLAYING)
                                }
                            )
                        }
                    }

                    // Recommended.
                    item(key = "recommended_header") {
                        SectionHeader(
                            title = stringResource(R.string.home_recommended)
                        )
                    }
                    item(key = "recommended_row") {
                        RecommendedRow(
                            followedPodcasts = podcasts,
                            onOpenPodcast = onNavigate
                        )
                    }

                    // Discovery by onboarding genres.
                    item(key = "genres_row") {
                        HomeGenresRow(
                            onOpenPodcast = onNavigate,
                            playerFocus = playerFocus,
                            armPlayerEntry = armPlayerEntry
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Continue listening: horizontal cards with progress.
// ---------------------------------------------------------------------------
@Composable
private fun ContinueRow(
    items: List<EpisodeWithPodcast>,
    onPlay: (EpisodeWithPodcast) -> Unit
) {
    if (items.isEmpty()) return
    LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        items(items, key = { "cont_${it.episode.id}" }) { item ->
            ContinueCard(item = item, onPlay = { onPlay(item) })
        }
    }
}

@Composable
private fun ContinueCard(item: EpisodeWithPodcast, onPlay: () -> Unit) {
    val fraction = if (item.episode.durationMs != null && item.episode.durationMs > 0) {
        (item.episode.positionMs.toFloat() / item.episode.durationMs).coerceIn(0f, 1f)
    } else 0f
    Column(modifier = Modifier.width(176.dp)) {
        com.podtvcast.app.ui.components.TvCard(onClick = onPlay) {
            Column {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    coil3.compose.AsyncImage(
                        model = item.podcast.artworkUrl,
                        contentDescription = item.podcast.title,
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                LocalPodTvColors.current.card,
                                androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
                            )
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 7.dp)
                    ) {
                        Text(
                            text = item.podcast.title,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.episode.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalPodTvColors.current.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.episode_play),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                TvProgressBar(
                    fraction = fraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                )
                Text(
                    text = stringResource(
                        R.string.remaining_time,
                        remainingTime(item.episode.durationMs, item.episode.positionMs)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalPodTvColors.current.textTertiary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Latest / new releases: podcast cards.
// ---------------------------------------------------------------------------
@Composable
private fun LatestRow(
    items: List<EpisodeWithPodcast>,
    onOpenEpisode: (EpisodeWithPodcast) -> Unit,
    onPlay: (EpisodeWithPodcast) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items.distinctBy { it.podcast.id }.take(8).withIndex().toList(), key = { it.value.podcast.id }) { indexed ->
            val item = indexed.value
            PodcastCard(
                title = "${indexed.index + 1}. ${item.podcast.title}",
                subtitle = item.podcast.author,
                artworkUrl = item.podcast.artworkUrl,
                onClick = { onPlay(item) },
                width = 86.dp
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Recommended for you: top podcasts from first genre.
// ---------------------------------------------------------------------------
@Composable
private fun RecommendedRow(
    followedPodcasts: List<com.podtvcast.app.data.db.PodcastEntity>,
    onOpenPodcast: (String) -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val fallbackCountry = remember(appLocale) { ChartLocale.countryFor(appLocale) }
    val followedIds = remember(followedPodcasts) {
        followedPodcasts.mapNotNull { it.itunesId ?: it.id }.distinct()
    }
    var shows by remember { mutableStateOf<List<com.podtvcast.app.data.TopChartPodcast>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(followedIds, fallbackCountry) {
        loading = true
        shows = try {
            val countries = followedIds
                .mapNotNull { com.podtvcast.app.data.TopChartsRepository.lookupPodcast(it)?.country }
                .plus(fallbackCountry)
                .mapNotNull { ChartLocale.normalizeCountryCode(it) }
                .distinct()

            val chartLists = countries.map { country ->
                com.podtvcast.app.data.TopChartsRepository.topPodcasts(
                    com.podtvcast.app.data.GenreCatalog.all.first().id,
                    limit = 25,
                    country = country
                )
            }
            interleaveDistinctTopCharts(chartLists, limit = 25)
        } catch (_: Exception) {
            emptyList()
        }
        loading = false
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        if (loading) {
            items(5) {
                Skeleton(modifier = Modifier.width(86.dp).height(86.dp))
            }
        } else {
            items(shows, key = { it.id }) { show ->
                PodcastCard(
                    title = show.name,
                    subtitle = null,
                    artworkUrl = show.artworkUrl,
                    width = 86.dp,
                    onClick = {
                        scope.launch {
                            val lookup = com.podtvcast.app.data.TopChartsRepository.lookupPodcast(show.id)
                            if (lookup != null) {
                                db.podcastDao().upsertDiscovered(
                                    com.podtvcast.app.data.db.PodcastEntity(
                                        id = lookup.id,
                                        title = lookup.title,
                                        author = lookup.author,
                                        feedUrl = lookup.feedUrl,
                                        artworkUrl = lookup.artworkUrl,
                                        itunesId = lookup.itunesId,
                                        followed = false,
                                        addedAt = System.currentTimeMillis()
                                    )
                                )
                                onOpenPodcast(Routes.podcast(lookup.id))
                            }
                        }
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Trends: top podcasts from last genre.
// ---------------------------------------------------------------------------
@Composable
private fun TrendsRow(
    onOpenPodcast: (String) -> Unit,
    heroPlayFocus: FocusRequester,
    trendsFirstFocus: FocusRequester
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val country = remember(appLocale) { ChartLocale.countryFor(appLocale) }
    var shows by remember { mutableStateOf<List<com.podtvcast.app.data.TopChartPodcast>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        shows = try {
            com.podtvcast.app.data.TopChartsRepository.topPodcasts(
                com.podtvcast.app.data.GenreCatalog.all.last().id,
                limit = 25,
                country = country
            )
        } catch (_: Exception) {
            emptyList()
        }
        loading = false
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        if (loading) {
            items(5) {
                Skeleton(modifier = Modifier.width(86.dp).height(86.dp))
            }
        } else {
            items(shows.withIndex().toList(), key = { it.value.id }) { indexed ->
                val show = indexed.value
                PodcastCard(
                    title = "${indexed.index + 1}. ${show.name}",
                    subtitle = null,
                    artworkUrl = show.artworkUrl,
                    width = 86.dp,
                    onClick = {
                        scope.launch {
                            val lookup = com.podtvcast.app.data.TopChartsRepository.lookupPodcast(show.id)
                            if (lookup != null) {
                                db.podcastDao().upsertDiscovered(
                                    com.podtvcast.app.data.db.PodcastEntity(
                                        id = lookup.id,
                                        title = lookup.title,
                                        author = lookup.author,
                                        feedUrl = lookup.feedUrl,
                                        artworkUrl = lookup.artworkUrl,
                                        itunesId = lookup.itunesId,
                                        followed = false,
                                        addedAt = System.currentTimeMillis()
                                    )
                                )
                                onOpenPodcast(Routes.podcast(lookup.id))
                            }
                        }
                    },
                    modifier = Modifier
                        .then(if (indexed.index == 0) Modifier.focusRequester(trendsFirstFocus) else Modifier)
                        .focusProperties { up = heroPlayFocus }
                )
            }
        }
    }
}

private fun interleaveDistinctTopCharts(
    chartLists: List<List<com.podtvcast.app.data.TopChartPodcast>>,
    limit: Int
): List<com.podtvcast.app.data.TopChartPodcast> {
    val result = mutableListOf<com.podtvcast.app.data.TopChartPodcast>()
    val seen = mutableSetOf<String>()
    val maxSize = chartLists.maxOfOrNull { it.size } ?: 0
    for (index in 0 until maxSize) {
        for (list in chartLists) {
            val show = list.getOrNull(index) ?: continue
            if (seen.add(show.id)) result += show
            if (result.size == limit) return result
        }
    }
    return result
}

private fun Int.floorMod(divisor: Int): Int = ((this % divisor) + divisor) % divisor
