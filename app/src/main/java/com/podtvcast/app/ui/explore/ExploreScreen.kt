package com.podtvcast.app.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.ChartLocale
import com.podtvcast.app.data.GenreCatalog
import com.podtvcast.app.data.TopChartPodcast
import com.podtvcast.app.data.TopChartsRepository
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.PodcastEntity
import com.podtvcast.app.ui.components.CategoryPill
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.PodcastCard
import com.podtvcast.app.ui.components.SectionHeader
import com.podtvcast.app.ui.components.Skeleton
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvTab
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(
    initialGenreId: String?,
    onOpenPodcast: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val country = remember(appLocale) { ChartLocale.countryFor(appLocale) }
    val startGenreId = remember(initialGenreId) {
        initialGenreId?.takeIf { requested -> GenreCatalog.all.any { it.id == requested } }
            ?: GenreCatalog.all.first().id
    }
    val startCategoryGenreId = remember(startGenreId) {
        GenreCatalog.all.firstOrNull { it.id != startGenreId }?.id ?: startGenreId
    }
    var selectedDiscoveryGenreId by remember(initialGenreId) { mutableStateOf(startGenreId) }
    var selectedCategoryGenreId by remember(initialGenreId) { mutableStateOf(startCategoryGenreId) }
    var selectedMode by remember { mutableStateOf(0) }
    var discoveryShows by remember { mutableStateOf<List<TopChartPodcast>>(emptyList()) }
    var categoryShows by remember { mutableStateOf<List<TopChartPodcast>>(emptyList()) }
    var discoveryLoading by remember { mutableStateOf(true) }
    var categoryLoading by remember { mutableStateOf(true) }
    val firstDiscoveryPodcastFocus = remember { FocusRequester() }
    val firstCategoryPodcastFocus = remember { FocusRequester() }

    LaunchedEffect(selectedDiscoveryGenreId) {
        discoveryLoading = true
        discoveryShows = try {
            TopChartsRepository.topPodcasts(selectedDiscoveryGenreId, limit = 14, country = country)
        } catch (_: Exception) {
            emptyList()
        }
        discoveryLoading = false
    }

    LaunchedEffect(selectedCategoryGenreId) {
        categoryLoading = true
        categoryShows = try {
            TopChartsRepository.topPodcasts(selectedCategoryGenreId, limit = 14, country = country)
        } catch (_: Exception) {
            emptyList()
        }
        categoryLoading = false
    }

    LaunchedEffect(discoveryLoading, discoveryShows) {
        if (!discoveryLoading && discoveryShows.isNotEmpty()) firstDiscoveryPodcastFocus.requestFocus()
    }

    val selectedDiscoveryGenre = GenreCatalog.all.firstOrNull { it.id == selectedDiscoveryGenreId } ?: GenreCatalog.all.first()
    val modeLabels = listOf(
        R.string.explore_for_you,
        R.string.explore_trending,
        R.string.explore_new,
        R.string.explore_top,
        R.string.explore_best_rated,
        R.string.explore_spanish
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(text = stringResource(R.string.nav_explore), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            Text(text = stringResource(R.string.explore_subtitle), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(modeLabels.size) { index ->
                    TvTab(
                        label = stringResource(modeLabels[index]),
                        selected = selectedMode == index,
                        onClick = {
                            selectedMode = index
                            selectedDiscoveryGenreId = when (index) {
                                1 -> "1489"
                                2 -> "1318"
                                3 -> "1304"
                                4 -> "1488"
                                5 -> "1303"
                                else -> startGenreId
                            }
                        }
                    )
                }
            }
        }

        item {
            if (discoveryLoading) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) { Skeleton(modifier = Modifier.weight(1f).height(150.dp), shape = RoundedCornerShape(8.dp)) }
                }
            } else if (discoveryShows.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    discoveryShows.take(3).forEachIndexed { index, show ->
                        FeaturedShowCard(
                            show = show,
                            eyebrow = if (index == 0) stringResource(selectedDiscoveryGenre.nameRes) else stringResource(R.string.explore_popular_week),
                            modifier = Modifier.weight(1f),
                            onClick = { openGenreShow(scope, db, show, onOpenPodcast) }
                        )
                    }
                }
            }
        }

        item { SectionHeader(title = stringResource(R.string.explore_popular_week)) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    discoveryLoading -> items(7) { SkeletonCard() }
                    discoveryShows.isEmpty() -> item {
                        EmptyState(title = stringResource(R.string.explore_empty), body = null, actionLabel = null)
                    }
                    else -> items(discoveryShows, key = { it.id }) { show ->
                        PodcastCard(
                            title = show.name,
                            subtitle = null,
                            artworkUrl = show.artworkUrl,
                            onClick = { openGenreShow(scope, db, show, onOpenPodcast) },
                            modifier = if (show.id == discoveryShows.firstOrNull()?.id) Modifier.focusRequester(firstDiscoveryPodcastFocus) else Modifier
                        )
                    }
                }
            }
        }

        item { SectionHeader(title = stringResource(R.string.explore_by_category)) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(GenreCatalog.all) { genre ->
                    CategoryPill(
                        label = stringResource(genre.nameRes),
                        selected = genre.id == selectedCategoryGenreId,
                        onClick = { selectedCategoryGenreId = genre.id }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    categoryLoading -> items(7) { SkeletonCard() }
                    categoryShows.isEmpty() -> item {
                        EmptyState(title = stringResource(R.string.explore_empty), body = null, actionLabel = null)
                    }
                    else -> items(categoryShows, key = { it.id }) { show ->
                        PodcastCard(
                            title = show.name,
                            subtitle = null,
                            artworkUrl = show.artworkUrl,
                            onClick = { openGenreShow(scope, db, show, onOpenPodcast) },
                            modifier = if (show.id == categoryShows.firstOrNull()?.id) Modifier.focusRequester(firstCategoryPodcastFocus) else Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedShowCard(
    show: TopChartPodcast,
    eyebrow: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    TvCard(onClick = onClick, modifier = modifier.height(150.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = show.artworkUrl,
                contentDescription = show.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(LocalPodTvColors.current.overlayScrim))
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(text = eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, color = LocalPodTvColors.current.accentHover)
                Text(text = show.name, style = MaterialTheme.typography.titleLarge, color = LocalPodTvColors.current.overlayText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = stringResource(R.string.explore_hero_button), style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary, maxLines = 1)
            }
        }
    }
}

private fun openGenreShow(
    scope: CoroutineScope,
    db: AppDatabase,
    show: TopChartPodcast,
    onOpenPodcast: (String) -> Unit
) {
    scope.launch {
        val lookup = TopChartsRepository.lookupPodcast(show.id)
        if (lookup != null) {
            db.podcastDao().upsertDiscovered(
                PodcastEntity(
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
            onOpenPodcast(lookup.id)
        }
    }
}

@Composable
private fun SkeletonCard() {
    Column {
        Skeleton(modifier = Modifier.width(88.dp).height(88.dp))
        Skeleton(modifier = Modifier.padding(top = 6.dp).width(76.dp).height(10.dp))
    }
}
