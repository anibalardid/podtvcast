package com.podtvcast.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Card
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.data.ChartLocale
import com.podtvcast.app.data.OnboardingPreferences
import com.podtvcast.app.data.TopChartPodcast
import com.podtvcast.app.data.TopChartsRepository
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.data.db.PodcastEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * "By your genres" row on Home: top charts from the genres chosen in onboarding.
 */
@Composable
fun HomeGenresRow(
    onOpenPodcast: (String) -> Unit,
    playerFocus: FocusRequester,
    armPlayerEntry: () -> Unit
) {
    val context = LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val appLocale = configuration.locales[0] ?: java.util.Locale.getDefault()
    val country = remember(appLocale) { ChartLocale.countryFor(appLocale) }
    var shows by remember { mutableStateOf<List<TopChartPodcast>>(emptyList()) }

    LaunchedEffect(Unit) {
        val genres = OnboardingPreferences.getInstance(context).selectedGenres.first()
        if (genres.isNotEmpty()) {
            shows = genres
                .flatMap { genreId -> TopChartsRepository.topPodcasts(genreId, limit = 6, country = country) }
                .distinctBy { it.id }
                .take(12)
        }
    }
    if (shows.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.home_genres),
                style = MaterialTheme.typography.titleMedium
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                itemsIndexed(shows, key = { _, show -> show.id }) { index, show ->
                    GenreShowCard(
                        show = show,
                        modifier = if (index == shows.lastIndex) {
                            Modifier
                                .onFocusChanged { if (it.isFocused) armPlayerEntry() }
                                .focusProperties { down = playerFocus }
                        } else Modifier,
                        onOpen = {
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
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreShowCard(show: TopChartPodcast, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Column {
            AsyncImage(
                model = show.artworkUrl,
                contentDescription = show.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Text(
                text = show.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
