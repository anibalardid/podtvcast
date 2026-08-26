package com.podtvcast.app.ui.search

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.ChartLocale
import com.podtvcast.app.data.GenreCatalog
import com.podtvcast.app.data.PodcastSearchResult
import com.podtvcast.app.data.SearchRepository
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.PodcastEntity
import com.podtvcast.app.ui.components.CategoryPill
import com.podtvcast.app.ui.components.CircularSpinner
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.FollowedBadge
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvPrimaryButton
import com.podtvcast.app.ui.components.TvTab
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(onOpenPodcast: (String) -> Unit) {
    val context = LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val activeCountry = remember(appLocale) { ChartLocale.countryFor(appLocale) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PodcastSearchResult>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(0) }
    var hasMore by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var textFieldFocused by remember { mutableStateOf(false) }
    val followedIds by db.podcastDao().observeFollowed()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val followedSet = remember(followedIds) { followedIds.map { it.id }.toSet() }
    val textFieldFocus = remember { FocusRequester() }
    val firstResultFocus = remember { FocusRequester() }
    val firstTabFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) { firstTabFocus.requestFocus() }
    LaunchedEffect(loading, results) {
        if (!loading && results.isNotEmpty()) firstResultFocus.requestFocus()
    }

    fun doSearch(term: String) {
        if (term.isBlank()) return
        loading = true
        loadingMore = false
        page = 0
        hasMore = false
        searched = true
        scope.launch {
            val searchPage = SearchRepository.searchPage(term = term, activeCountry = activeCountry, page = 0)
            results = searchPage.results
            hasMore = searchPage.hasMore
            loading = false
            focusManager.clearFocus()
        }
    }

    fun loadMore() {
        if (query.isBlank() || loading || loadingMore || !hasMore) return
        loadingMore = true
        val nextPage = page + 1
        scope.launch {
            val searchPage = SearchRepository.searchPage(term = query, activeCountry = activeCountry, page = nextPage)
            results = appendDistinctResults(results, searchPage.results)
            page = nextPage
            hasMore = searchPage.hasMore
            loadingMore = false
        }
    }

    val voicePrompt = stringResource(R.string.search_voice_prompt)
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!text.isNullOrBlank()) {
            query = text
            doSearch(text)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = stringResource(R.string.nav_search), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(LocalPodTvColors.current.card, RoundedCornerShape(8.dp))
                    .then(
                        if (textFieldFocused) Modifier.border(1.dp, LocalPodTvColors.current.focusRing, RoundedCornerShape(8.dp))
                        else Modifier
                    )
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(textFieldFocus)
                        .onFocusChanged { textFieldFocused = it.isFocused }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { doSearch(query) })
                )
                if (query.isBlank()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalPodTvColors.current.textTertiary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
            TvPrimaryButton(onClick = { doSearch(query) }, modifier = Modifier.padding(start = 12.dp)) {
                Text(text = stringResource(R.string.nav_search))
            }
            TvIconButton(
                onClick = {
                    voiceLauncher.launch(
                        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
                        }
                    )
                },
                modifier = Modifier.padding(start = 10.dp)
            ) {
                Text(text = stringResource(R.string.search_voice_button), style = MaterialTheme.typography.labelLarge)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                R.string.search_tab_all,
                R.string.search_tab_podcasts,
                R.string.search_tab_episodes,
                R.string.search_tab_authors,
                R.string.search_tab_categories
            ).forEachIndexed { index, label ->
                TvTab(
                    label = stringResource(label),
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = if (index == 0) Modifier.focusRequester(firstTabFocus) else Modifier
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularSpinner(size = 56.dp)
                }
                !searched -> SearchStart(onSearch = { term ->
                    query = term
                    doSearch(term)
                })
                selectedTab == 2 -> EmptyState(
                    title = stringResource(R.string.search_no_results, query),
                    body = null,
                    actionLabel = null,
                    modifier = Modifier.fillMaxSize()
                )
                selectedTab == 3 -> AuthorResults(results = results, onSearch = { term ->
                    query = term
                    doSearch(term)
                })
                selectedTab == 4 -> CategoryResults(onSearch = { term ->
                    query = term
                    doSearch(term)
                })
                results.isEmpty() -> EmptyState(
                    title = stringResource(R.string.search_no_results, query),
                    body = null,
                    actionLabel = null,
                    modifier = Modifier.fillMaxSize()
                )
                else -> PodcastResults(
                    results = results,
                    followedSet = followedSet,
                    firstResultFocus = firstResultFocus,
                    loadingMore = loadingMore,
                    hasMore = hasMore,
                    onLoadMore = ::loadMore,
                    onOpenPodcast = { result ->
                        scope.launch {
                            result.feedUrl?.let { feedUrl ->
                                db.podcastDao().upsertDiscovered(
                                    PodcastEntity(
                                        id = result.id,
                                        title = result.name,
                                        author = result.author,
                                        feedUrl = feedUrl,
                                        artworkUrl = result.artworkUrl,
                                        itunesId = result.id,
                                        followed = false,
                                        addedAt = System.currentTimeMillis()
                                    )
                                )
                            }
                            onOpenPodcast(result.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchStart(onSearch: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = stringResource(R.string.search_popular_categories), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(GenreCatalog.all.take(8)) { genre ->
                val label = stringResource(genre.nameRes)
                CategoryPill(label = label, selected = false, onClick = { onSearch(label) })
            }
        }
        EmptyState(title = stringResource(R.string.search_hint), body = null, actionLabel = null, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun AuthorResults(results: List<PodcastSearchResult>, onSearch: (String) -> Unit) {
    val authors = results.map { it.author }.filter { it.isNotBlank() }.distinct().take(12)
    if (authors.isEmpty()) {
        EmptyState(title = stringResource(R.string.search_no_results, ""), body = null, actionLabel = null, modifier = Modifier.fillMaxSize())
    } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(authors, key = { it }) { author ->
                TvTab(label = author, selected = false, onClick = { onSearch(author) })
            }
        }
    }
}

@Composable
private fun CategoryResults(onSearch: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(GenreCatalog.all) { genre ->
            val label = stringResource(genre.nameRes)
            CategoryPill(label = label, selected = false, onClick = { onSearch(label) })
        }
    }
}

@Composable
private fun PodcastResults(
    results: List<PodcastSearchResult>,
    followedSet: Set<String>,
    firstResultFocus: FocusRequester,
    loadingMore: Boolean,
    hasMore: Boolean,
    onLoadMore: () -> Unit,
    onOpenPodcast: (PodcastSearchResult) -> Unit
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState, results.size, hasMore, loadingMore) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisible ->
                if (lastVisible != null && lastVisible >= results.lastIndex - 4) {
                    onLoadMore()
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(results, key = { resultKey(it) }) { podcast ->
            Box(
                modifier = if (resultKey(podcast) == resultKey(results.first())) {
                    Modifier.focusRequester(firstResultFocus)
                } else {
                    Modifier
                }
            ) {
                SearchPodcastGridCard(podcast = podcast, onClick = { onOpenPodcast(podcast) })
                if (podcast.id in followedSet) {
                    FollowedBadge(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                }
            }
        }
        if (loadingMore) {
            item(key = "loading-more", span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularSpinner(size = 36.dp)
                }
            }
        }
    }
}

@Composable
private fun SearchPodcastGridCard(
    podcast: PodcastSearchResult,
    onClick: () -> Unit
) {
    TvCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(174.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LocalPodTvColors.current.card)
            ) {
                AsyncImage(
                    model = podcast.artworkUrl,
                    contentDescription = podcast.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = podcast.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (podcast.author.isNotBlank()) {
                    Text(
                        text = podcast.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalPodTvColors.current.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun appendDistinctResults(
    current: List<PodcastSearchResult>,
    next: List<PodcastSearchResult>
): List<PodcastSearchResult> {
    val seen = current.mapTo(mutableSetOf()) { resultKey(it) }
    val merged = current.toMutableList()
    next.forEach { result ->
        if (seen.add(resultKey(result))) {
            merged.add(result)
        }
    }
    return merged
}

private fun resultKey(result: PodcastSearchResult): String =
    result.id.ifEmpty { result.feedUrl.orEmpty() }.ifEmpty {
        "${result.name.lowercase()}|${result.author.lowercase()}"
    }
