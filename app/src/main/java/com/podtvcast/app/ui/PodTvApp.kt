package com.podtvcast.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.MaterialTheme
import com.podtvcast.app.R
import com.podtvcast.app.ui.navigation.AppNavHost
import com.podtvcast.app.ui.navigation.Routes
import com.podtvcast.app.ui.shell.AppShell
import com.podtvcast.app.ui.shell.SidebarItem

@Composable
fun PodTvApp() {
    val context = LocalContext.current
    val db = remember { com.podtvcast.app.data.db.AppDatabase.getInstance(context) }
    val followedCount by db.podcastDao().observeFollowedCount()
        .collectAsStateWithLifecycle(initialValue = 0)
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val sidebarItems = listOf(
        SidebarItem(Routes.HOME, Icons.Outlined.Home, stringResource(R.string.nav_home)),
        *(if (followedCount > 0) listOf(
            SidebarItem(Routes.NEW_RELEASES, Icons.Outlined.NewReleases, stringResource(R.string.nav_new_episodes))
        ) else emptyList()).toTypedArray(),
        SidebarItem(Routes.EXPLORE, Icons.Outlined.Explore, stringResource(R.string.nav_explore)),
        SidebarItem(Routes.SUBSCRIPTIONS, Icons.Outlined.FavoriteBorder, stringResource(R.string.nav_subscriptions)),
        SidebarItem(Routes.LIBRARY, Icons.Outlined.LibraryMusic, stringResource(R.string.nav_library)),
        SidebarItem(Routes.DOWNLOADS, Icons.Outlined.Download, stringResource(R.string.nav_downloads)),
        SidebarItem(Routes.HISTORY, Icons.Outlined.History, stringResource(R.string.nav_history)),
        SidebarItem(Routes.SEARCH, Icons.Outlined.Search, stringResource(R.string.nav_search)),
        SidebarItem(Routes.QUEUE, Icons.AutoMirrored.Outlined.QueueMusic, stringResource(R.string.nav_queue)),
        SidebarItem(Routes.SETTINGS, Icons.Outlined.Settings, stringResource(R.string.nav_settings)),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppShell(
            currentRoute = currentRoute,
            items = sidebarItems,
            onNavigate = { route ->
                navController.navigate(route) {
                    launchSingleTop = true
                    popUpTo(Routes.HOME)
                }
            },
            onOpenSearch = { navController.navigate(Routes.SEARCH) },
            onOpenFullPlayer = { navController.navigate(Routes.NOW_PLAYING) },
            onOpenQueue = { navController.navigate(Routes.QUEUE) }
        ) { playerFocus, searchFocus, armPlayerEntry ->
            AppNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize(),
                playerFocus = playerFocus,
                searchFocus = searchFocus,
                armPlayerEntry = armPlayerEntry
            )
        }
    }
}
