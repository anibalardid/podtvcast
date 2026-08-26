package com.podtvcast.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.podtvcast.app.ui.home.HomeScreen
import com.podtvcast.app.ui.library.LibraryPresentation
import com.podtvcast.app.ui.library.LibraryScreen
import com.podtvcast.app.ui.podcast.PodcastDetailScreen
import com.podtvcast.app.ui.search.SearchScreen
import com.podtvcast.app.ui.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val EXPLORE = "explore"
    const val LIBRARY = "library"
    const val SUBSCRIPTIONS = "subscriptions"
    const val DOWNLOADS = "downloads"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val PODCAST = "podcast"
    const val NEW_RELEASES = "newreleases"
    const val NOW_PLAYING = "nowplaying"
    const val QUEUE = "queue"
    const val EPISODE = "episode"
    fun podcast(id: String) = "podcast/$id"
    fun episode(id: String) = "episode/" + android.net.Uri.encode(id)
    fun explore(genreId: String) = "explore/" + android.net.Uri.encode(genreId)
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    playerFocus: FocusRequester,
    searchFocus: FocusRequester,
    armPlayerEntry: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) },
                playerFocus = playerFocus,
                searchFocus = searchFocus,
                armPlayerEntry = armPlayerEntry
            )
        }
        composable(Routes.NEW_RELEASES) {
            com.podtvcast.app.ui.home.NewReleasesScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.SEARCH) {
            SearchScreen(onOpenPodcast = { id -> navController.navigate(Routes.podcast(id)) })
        }
        composable(Routes.EXPLORE) {
            com.podtvcast.app.ui.explore.ExploreScreen(
                initialGenreId = null,
                onOpenPodcast = { id -> navController.navigate(Routes.podcast(id)) }
            )
        }
        composable(
            route = "${Routes.EXPLORE}/{genreId}",
            arguments = listOf(navArgument("genreId") { type = NavType.StringType })
        ) { entry ->
            com.podtvcast.app.ui.explore.ExploreScreen(
                initialGenreId = android.net.Uri.decode(entry.arguments?.getString("genreId").orEmpty()),
                onOpenPodcast = { id -> navController.navigate(Routes.podcast(id)) }
            )
        }
        composable(Routes.NOW_PLAYING) {
            com.podtvcast.app.ui.player.NowPlayingScreen()
        }
        composable(Routes.QUEUE) {
            com.podtvcast.app.ui.queue.QueueScreen(
                onOpenEpisode = { mediaId -> navController.navigate(Routes.episode(mediaId)) }
            )
        }
        composable(
            route = "${Routes.EPISODE}/{episodeId}",
            arguments = listOf(navArgument("episodeId") { type = NavType.StringType })
        ) { entry ->
            val episodeId = android.net.Uri.decode(entry.arguments?.getString("episodeId").orEmpty())
            com.podtvcast.app.ui.episode.EpisodeDetailScreen(
                episodeId = episodeId,
                onNavigate = { route -> navController.navigate(route) },
                playerFocus = playerFocus,
                armPlayerEntry = armPlayerEntry
            )
        }
        composable(Routes.LIBRARY) {
            LibraryScreen(initialTab = 0, titleRes = com.podtvcast.app.R.string.nav_library, presentation = LibraryPresentation.Library, onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.SUBSCRIPTIONS) {
            LibraryScreen(initialTab = 0, titleRes = com.podtvcast.app.R.string.nav_subscriptions, presentation = LibraryPresentation.Subscriptions, onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.HISTORY) {
            LibraryScreen(initialTab = 1, titleRes = com.podtvcast.app.R.string.nav_history, presentation = LibraryPresentation.History, onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.DOWNLOADS) {
            com.podtvcast.app.ui.library.DownloadsScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(
            route = "${Routes.PODCAST}/{podcastId}",
            arguments = listOf(navArgument("podcastId") { type = NavType.StringType })
        ) { entry ->
            val podcastId = entry.arguments?.getString("podcastId").orEmpty()
            PodcastDetailScreen(
                podcastId = podcastId,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
    }
}
