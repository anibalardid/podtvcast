package com.podtvcast.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.podtvcast.app.R
import com.podtvcast.app.data.ChartLocale
import com.podtvcast.app.data.GenreCatalog
import com.podtvcast.app.data.OnboardingPreferences
import com.podtvcast.app.data.TopChartPodcast
import com.podtvcast.app.data.TopChartsRepository
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.PodcastEntity
import com.podtvcast.app.ui.components.CircularSpinner
import com.podtvcast.app.ui.components.ErrorState
import com.podtvcast.app.ui.components.FollowedBadge
import com.podtvcast.app.ui.components.PodcastCard
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvPrimaryButton
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private enum class Step { GENRES, SUGGESTIONS }

// Maximum per-request page size and safety cap for the total suggestion list.
private const val PAGE_SIZE = 8
private const val MAX_LIMIT = 40

private val stringSetSaver = listSaver<Set<String>, String>(
    save = { it.toList() },
    restore = { it.toSet() }
)

private val suggestionsSaver = listSaver<List<TopChartPodcast>, String>(
    save = { list -> list.map { "${it.id}\t${it.name}\t${it.artworkUrl.orEmpty()}" } },
    restore = { lines ->
        lines.map { line ->
            val parts = line.split("\t", limit = 3)
            TopChartPodcast(
                id = parts[0],
                name = parts.getOrElse(1) { "" },
                artworkUrl = parts.getOrNull(2)?.ifEmpty { null }
            )
        }
    }
)

@Composable
fun OnboardingFlow(
    onFinished: () -> Unit,
    onSearch: () -> Unit
) {
    val context = LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val prefs = remember { OnboardingPreferences.getInstance(context) }
    val scope = rememberCoroutineScope()
    // Country for the onboarding suggestions only (app language/locale).
    // Searches elsewhere stay unfiltered.
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val country = remember(appLocale) { ChartLocale.countryFor(appLocale) }

    // rememberSaveable so the wizard survives navigating to Search and back.
    var step by rememberSaveable { mutableStateOf(Step.GENRES) }
    var selectedGenres by rememberSaveable(stateSaver = stringSetSaver) { mutableStateOf(setOf<String>()) }
    var suggestions by rememberSaveable(stateSaver = suggestionsSaver) { mutableStateOf(listOf<TopChartPodcast>()) }
    var followed by rememberSaveable(stateSaver = stringSetSaver) { mutableStateOf(setOf<String>()) }
    var limit by rememberSaveable { mutableStateOf(PAGE_SIZE) }
    var exhausted by rememberSaveable { mutableStateOf(false) }
    var initialLoading by rememberSaveable { mutableStateOf(false) }
    var loadingMore by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf(false) }

    suspend fun fetch(pageLimit: Int): List<TopChartPodcast> = try {
        selectedGenres
            .flatMap { genreId -> TopChartsRepository.topPodcasts(genreId, limit = pageLimit, country = country) }
            .distinctBy { it.id }
    } catch (_: Exception) {
        emptyList()
    }

    fun startSuggestions() {
        step = Step.SUGGESTIONS
        initialLoading = true
        error = false
        limit = PAGE_SIZE
        exhausted = false
        scope.launch {
            val results = fetch(PAGE_SIZE)
            suggestions = results
            initialLoading = false
            if (suggestions.isEmpty()) error = true
        }
    }

    fun loadMore() {
        if (loadingMore || exhausted || initialLoading) return
        loadingMore = true
        scope.launch {
            val newLimit = limit + PAGE_SIZE
            val results = fetch(if (newLimit > MAX_LIMIT) MAX_LIMIT else newLimit)
            val known = suggestions.map { it.id }.toSet()
            val fresh = results.filter { it.id !in known }
            suggestions = suggestions + fresh
            limit = newLimit
            loadingMore = false
            if (fresh.isEmpty() || newLimit >= MAX_LIMIT) exhausted = true
        }
    }

    fun finish(withFollows: Boolean) {
        scope.launch {
            prefs.setSelectedGenres(selectedGenres)
            if (withFollows) {
                prefs.setFollowedPodcasts(followed)
                // Resolve followed suggestions into real Room subscriptions (needs feedUrl).
                val db = AppDatabase.getInstance(context)
                followed.forEach { id ->
                    val lookup = TopChartsRepository.lookupPodcast(id)
                    if (lookup != null) {
                        db.podcastDao().upsert(
                            PodcastEntity(
                                id = lookup.id,
                                title = lookup.title,
                                author = lookup.author,
                                feedUrl = lookup.feedUrl,
                                artworkUrl = lookup.artworkUrl,
                                itunesId = lookup.itunesId,
                                followed = true,
                                addedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
            prefs.setOnboardingComplete(true)
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (step) {
            Step.GENRES -> GenreStep(
                selectedGenres = selectedGenres,
                onToggleGenre = { id ->
                    selectedGenres =
                        if (id in selectedGenres) selectedGenres - id else selectedGenres + id
                },
                onContinue = ::startSuggestions
            )
            Step.SUGGESTIONS -> SuggestionsStep(
                initialLoading = initialLoading,
                loadingMore = loadingMore,
                error = error,
                suggestions = suggestions,
                followed = followed,
                onToggleFollow = { id ->
                    followed = if (id in followed) followed - id else followed + id
                },
                onLoadMore = ::loadMore,
                onRetry = ::startSuggestions,
                onSkip = { finish(withFollows = false) },
                onSearch = onSearch,
                onFinish = { finish(withFollows = true) }
            )
        }
    }
}

@Composable
private fun GenreStep(
    selectedGenres: Set<String>,
    onToggleGenre: (String) -> Unit,
    onContinue: () -> Unit
) {
    val firstChipFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstChipFocus.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.onboarding_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = LocalPodTvColors.current.textTertiary
        )
        Box(modifier = Modifier.weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(GenreCatalog.all, key = { it.id }) { genre ->
                    GenreChip(
                        name = stringResource(genre.nameRes),
                        selected = genre.id in selectedGenres,
                        onClick = { onToggleGenre(genre.id) },
                        modifier = if (genre.id == GenreCatalog.all.first().id) {
                            Modifier.focusRequester(firstChipFocus)
                        } else Modifier
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            // A disabled button must not steal focus on TV.
            val continueModifier = if (selectedGenres.isEmpty()) {
                Modifier.focusProperties { canFocus = false }
            } else Modifier
            TvPrimaryButton(
                onClick = onContinue,
                enabled = selectedGenres.isNotEmpty(),
                modifier = continueModifier
            ) {
                Text(text = stringResource(R.string.onboarding_continue))
            }
        }
    }
}

@Composable
private fun GenreChip(name: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TvCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary)
                else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SuggestionsStep(
    initialLoading: Boolean,
    loadingMore: Boolean,
    error: Boolean,
    suggestions: List<TopChartPodcast>,
    followed: Set<String>,
    onToggleFollow: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onSkip: () -> Unit,
    onSearch: () -> Unit,
    onFinish: () -> Unit
) {
    val gridState = rememberLazyGridState()
    val firstSuggestionFocus = remember { FocusRequester() }
    LaunchedEffect(suggestions.isNotEmpty()) {
        if (suggestions.isNotEmpty()) firstSuggestionFocus.requestFocus()
    }
    // Infinite scroll: whenever the grid approaches its end, fetch the next page.
    // Keyed on suggestions.size so a page append re-evaluates (and chains pages when
    // the user stays near the bottom). snapshotFlow observes real scroll/layout state.
    LaunchedEffect(suggestions.size, gridState) {
        snapshotFlow {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            suggestions.isNotEmpty() && last >= suggestions.size - 3
        }
            .distinctUntilChanged()
            .collect { nearEnd ->
                if (nearEnd) onLoadMore()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = stringResource(R.string.onboarding_suggestions_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.onboarding_suggestions_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = LocalPodTvColors.current.textTertiary
        )
        Box(modifier = Modifier.weight(1f)) {
            when {
                initialLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularSpinner(size = 56.dp)
                }
                error -> ErrorState(
                    title = stringResource(R.string.loading_error),
                    body = null,
                    actionLabel = stringResource(R.string.retry),
                    onAction = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
                else -> LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(suggestions, key = { it.id }) { podcast ->
                        SuggestionCard(
                            podcast = podcast,
                            followed = podcast.id in followed,
                            onToggle = { onToggleFollow(podcast.id) },
                            modifier = if (podcast.id == suggestions.firstOrNull()?.id) {
                                Modifier.focusRequester(firstSuggestionFocus)
                            } else Modifier
                        )
                    }
                    if (loadingMore) {
                        item(key = "loading_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularSpinner(size = 40.dp)
                            }
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TvSecondaryButton(onClick = onSearch) {
                    Text(text = stringResource(R.string.nav_search))
                }
                TvSecondaryButton(onClick = onSkip) {
                    Text(text = stringResource(R.string.onboarding_skip))
                }
            }
            TvPrimaryButton(onClick = onFinish) {
                Text(text = stringResource(R.string.onboarding_start))
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    podcast: TopChartPodcast,
    followed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        PodcastCard(
            title = podcast.name,
            subtitle = null,
            artworkUrl = podcast.artworkUrl,
            onClick = onToggle,
            width = 220.dp
        )
        if (followed) {
            FollowedBadge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
    }
}
