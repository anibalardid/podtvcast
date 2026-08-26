package com.podtvcast.app.ui.queue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.podtvcast.app.R
import com.podtvcast.app.playback.PlayerHolder
import com.podtvcast.app.ui.components.EmptyState
import com.podtvcast.app.ui.components.EpisodeArtworkRow
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.delay

@Composable
fun QueueScreen(onOpenEpisode: (String) -> Unit) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<Pair<Int, MediaItem>>>(emptyList()) }
    var currentIndex by remember { mutableStateOf(-1) }
    val firstRowFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        val c = try { PlayerHolder.get(context) } catch (_: Exception) { null }
        if (c != null) {
            while (true) {
                items = (0 until c.mediaItemCount).map { it to c.getMediaItemAt(it) }
                currentIndex = c.currentMediaItemIndex
                delay(1000)
            }
        }
    }

    LaunchedEffect(items.isNotEmpty()) {
        if (items.isNotEmpty()) firstRowFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = stringResource(R.string.queue_title), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = stringResource(R.string.episodes_count, items.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = LocalPodTvColors.current.textSecondary
                )
            }
            TvSecondaryButton(onClick = { PlayerHolder.clearQueue() }, enabled = items.isNotEmpty()) {
                Text(text = stringResource(R.string.queue_clear))
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (items.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.queue_empty),
                    body = null,
                    actionLabel = null,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.first }) { (index, item) ->
                        QueueRow(
                            index = index,
                            item = item,
                            isCurrent = index == currentIndex,
                            modifier = if (index == items.firstOrNull()?.first) Modifier.focusRequester(firstRowFocus) else Modifier,
                            onPlay = {
                                if (index == currentIndex) onOpenEpisode(item.mediaId)
                                else PlayerHolder.playAtIndex(index)
                            },
                            onMoveUp = { PlayerHolder.move(index, up = true) },
                            onMoveDown = { PlayerHolder.move(index, up = false) },
                            onRemove = { PlayerHolder.remove(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueRow(
    index: Int,
    item: MediaItem,
    isCurrent: Boolean,
    modifier: Modifier,
    onPlay: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    val c = LocalPodTvColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        TvCard(onClick = onPlay, modifier = modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) c.accentHover else c.textSecondary,
                    modifier = Modifier.padding(end = 14.dp)
                )
                if (isCurrent) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = c.accentHover,
                        modifier = Modifier.padding(end = 12.dp).size(18.dp)
                    )
                }
                EpisodeArtworkRow(
                    title = item.mediaMetadata.title?.toString().orEmpty(),
                    subtitle = item.mediaMetadata.artist?.toString(),
                    artworkUrl = item.mediaMetadata.artworkUri?.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        QueueActionButton(Icons.Outlined.KeyboardArrowUp, stringResource(R.string.queue_move_up), onMoveUp)
        QueueActionButton(Icons.Outlined.KeyboardArrowDown, stringResource(R.string.queue_move_down), onMoveDown)
        QueueActionButton(Icons.Outlined.Close, stringResource(R.string.queue_remove), onRemove)
    }
}

@Composable
private fun QueueActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    TvIconButton(onClick = onClick, modifier = Modifier.padding(start = 8.dp)) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(24.dp))
    }
}
