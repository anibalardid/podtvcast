package com.podtvcast.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.podtvcast.app.R
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvPlaybackButton
import com.podtvcast.app.ui.components.TvProgressBar
import com.podtvcast.app.ui.theme.LocalPodTvColors

// ---------------------------------------------------------------------------
// Sidebar: fixed, explicit and information-rich for TV navigation.
// ---------------------------------------------------------------------------
@Composable
fun Sidebar(
    currentRoute: String?,
    items: List<SidebarItem>,
    onNavigate: (String) -> Unit,
    playerFocus: FocusRequester,
    onPlayerEntryArmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    // Resolve the active item for routes that represent a sidebar section.
    val activeRoute = remember(currentRoute, items) {
        items.firstOrNull { item ->
            currentRoute == item.route ||
                (item.route == "explore" && currentRoute?.startsWith("explore/") == true) ||
                (item.route == "library" && currentRoute?.startsWith("episode/") == true) ||
                (item.route == "queue" && currentRoute == "nowplaying")
        }?.route
    }
    Column(
        modifier = modifier
            .width(166.dp)
            .fillMaxHeight()
            .background(c.sidebar)
            .border(BorderStroke(1.dp, c.separatorStrong))
            .padding(start = 14.dp, end = 10.dp, top = 20.dp, bottom = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, bottom = 18.dp)
        ) {
            LogoMark()
            Text(
                text = "PodTV",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        items.forEachIndexed { index, item ->
            val selected = activeRoute == item.route &&
                items.indexOfFirst { it.route == item.route } == index
            Card(
                onClick = { onNavigate(item.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .then(
                        if (index == items.lastIndex) {
                            Modifier
                                .onFocusChanged { if (it.isFocused) onPlayerEntryArmed() }
                                .focusProperties { down = playerFocus }
                        } else {
                            Modifier
                        }
                    ),
                scale = CardDefaults.scale(focusedScale = 1.0f),
                shape = CardDefaults.shape(shape = RoundedCornerShape(10.dp)),
                colors = CardDefaults.colors(
                    containerColor = if (selected) c.card else Color.Transparent,
                    focusedContainerColor = c.cardHover,
                    pressedContainerColor = c.cardActive,
                ),
                border = CardDefaults.border(
                    focusedBorder = androidx.tv.material3.Border(
                        border = BorderStroke(1.dp, c.focusRing)
                    )
                ),
                glow = CardDefaults.glow(
                    focusedGlow = androidx.tv.material3.Glow(
                        elevationColor = c.accentHover,
                        elevation = 10.dp
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) c.primaryText else c.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected) c.primaryText else c.textSecondary,
                        modifier = Modifier.padding(start = 10.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
        }
    }
}

@Composable
private fun LogoMark() {
    val c = LocalPodTvColors.current
    val heights = listOf(12.dp, 18.dp, 24.dp, 16.dp, 10.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        heights.forEachIndexed { index, height ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height)
                    .background(
                        if (index == 2) c.accentHover else c.accent,
                        CircleShape
                    )
            )
        }
    }
}

data class SidebarItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

// ---------------------------------------------------------------------------
// Header (spec 03): search + user actions.
// ---------------------------------------------------------------------------
@Composable
fun Header(
    onOpenSearch: () -> Unit,
    searchFocus: FocusRequester,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    var searchFocused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .padding(start = 22.dp, end = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 350.dp)
                .weight(1f, fill = false)
                .height(26.dp)
                .focusRequester(searchFocus)
                .background(c.card, RoundedCornerShape(9.dp))
                .border(
                    BorderStroke(1.dp, if (searchFocused) c.focusRing else c.separatorStrong),
                    RoundedCornerShape(9.dp)
                )
                .onFocusChanged { searchFocused = it.isFocused }
                .clickable(onClick = onOpenSearch),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search),
                    tint = c.textSecondary,
                    modifier = Modifier.padding(end = 7.dp).size(14.dp)
                )
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.textSecondary
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Mini Player (spec 03/05): persistent when audio is active.
// Three columns: now-playing | transport + progress | queue/speed/more.
// ---------------------------------------------------------------------------
@Composable
fun MiniPlayer(
    onOpenFullPlayer: () -> Unit,
    onOpenQueue: () -> Unit,
    playerFocus: FocusRequester,
    focusEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    val currentMediaId by PlayerHolder.currentMediaId.collectAsState()
    val isPlaying by PlayerHolder.isPlaying.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val db = remember { com.podtvcast.app.data.db.AppDatabase.getInstance(context) }
    var controller by remember { mutableStateOf<androidx.media3.session.MediaController?>(null) }
    var episode by remember { mutableStateOf<com.podtvcast.app.data.db.EpisodeEntity?>(null) }
    var podcast by remember { mutableStateOf<com.podtvcast.app.data.db.PodcastEntity?>(null) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    val speeds = floatArrayOf(1.0f, 1.25f, 1.5f, 2.0f)

    LaunchedEffect(Unit) {
        controller = try { PlayerHolder.get(context) } catch (_: Exception) { null }
    }
    LaunchedEffect(controller) {
        val p = controller ?: return@LaunchedEffect
        durationMs = if (p.duration > 0) p.duration else 0L
        speed = if (p.playbackParameters.speed > 0f) p.playbackParameters.speed else 1.0f
        while (true) {
            positionMs = p.currentPosition.coerceAtLeast(0L)
            durationMs = if (p.duration > 0) p.duration else 0L
            kotlinx.coroutines.delay(500)
        }
    }
    LaunchedEffect(currentMediaId) {
        if (currentMediaId == null) {
            episode = null; podcast = null; return@LaunchedEffect
        }
        val e = db.episodeDao().getByIds(listOf(currentMediaId!!)).firstOrNull()
        episode = e
        podcast = e?.let { db.podcastDao().byId(it.podcastId) }
    }

    AnimatedVisibility(
        visible = currentMediaId != null,
        enter = slideInVertically(animationSpec = tween(200)) { it } + fadeIn(),
        exit = slideOutVertically(animationSpec = tween(200)) { it } + fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                .heightIn(min = 78.dp)
                .background(MaterialTheme.colorScheme.surface)
                .border(BorderStroke(1.dp, c.separatorStrong)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Col 1: Now playing info.
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = podcast?.artworkUrl,
                    contentDescription = episode?.title,
                    modifier = Modifier
                        .size(50.dp)
                        .background(c.card, RoundedCornerShape(8.dp))
                )
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        text = episode?.title ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = podcast?.title ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Col 2: Transport controls + progress.
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .widthIn(min = 300.dp, max = 430.dp)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvIconButton(onClick = {
                        controller?.seekTo((controller?.currentPosition?.minus(15_000L) ?: 0L).coerceAtLeast(0L))
                    }, modifier = Modifier
                        .focusRequester(playerFocus)
                        .focusProperties { canFocus = focusEnabled }) {
                        Icon(Icons.Outlined.SkipPrevious, contentDescription = stringResource(R.string.player_previous), modifier = Modifier.size(16.dp))
                    }
                    TvPlaybackButton(
                        onClick = {
                            if (isPlaying) { controller?.pause(); PlayerHolder.pause() }
                            else { controller?.play() }
                        },
                        modifier = Modifier.focusProperties { canFocus = focusEnabled }
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) stringResource(R.string.player_pause) else stringResource(R.string.player_play),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    TvIconButton(onClick = {
                        controller?.seekTo((controller?.currentPosition ?: 0L) + 30_000L)
                    }, modifier = Modifier.focusProperties { canFocus = focusEnabled }) {
                        Icon(Icons.Outlined.SkipNext, contentDescription = stringResource(R.string.player_next), modifier = Modifier.size(16.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = com.podtvcast.app.ui.util.formatDuration(positionMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(min = 42.dp)
                    )
                    TvProgressBar(
                        fraction = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f,
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .weight(1f),
                        trackColor = c.separatorStrong
                    )
                    Text(
                        text = if (durationMs > 0) com.podtvcast.app.ui.util.formatDuration(durationMs) else "--:--",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.widthIn(min = 42.dp)
                    )
                }
            }

            // Col 3: only controls with implemented actions.
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvIconButton(onClick = onOpenQueue, modifier = Modifier.focusProperties { canFocus = focusEnabled }) {
                    Icon(Icons.AutoMirrored.Outlined.QueueMusic, contentDescription = stringResource(R.string.nav_queue), modifier = Modifier.size(16.dp))
                }
                TvIconButton(onClick = {
                    val next = speeds[(speeds.indexOfFirst { it == speed } + 1) % speeds.size]
                    speed = next
                    controller?.setPlaybackSpeed(next)
                }, modifier = Modifier.focusProperties { canFocus = focusEnabled }) {
                    Text(text = "%.1fx".format(speed), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// AppShell: sidebar + header + content + mini player.
// ---------------------------------------------------------------------------
@Composable
fun AppShell(
    currentRoute: String?,
    items: List<SidebarItem>,
    onNavigate: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenQueue: () -> Unit,
    content: @Composable (FocusRequester, FocusRequester, () -> Unit) -> Unit
) {
    val playerFocus = remember { FocusRequester() }
    val searchFocus = remember { FocusRequester() }
    var playerArmed by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute) { playerArmed = false }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(modifier = Modifier.weight(1f)) {
            Sidebar(
                currentRoute = currentRoute,
                items = items,
                onNavigate = onNavigate,
                playerFocus = playerFocus,
                onPlayerEntryArmed = { playerArmed = true }
            )
            Column(modifier = Modifier.weight(1f)) {
                Header(onOpenSearch = onOpenSearch, searchFocus = searchFocus)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .focusGroup()
                ) {
                    content(playerFocus, searchFocus) { playerArmed = true }
                }
            }
        }
        // Keep the content viewport stable when the footer player appears.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            MiniPlayer(
                onOpenFullPlayer = onOpenFullPlayer,
                onOpenQueue = onOpenQueue,
                playerFocus = playerFocus,
                focusEnabled = playerArmed,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
