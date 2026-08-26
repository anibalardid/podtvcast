package com.podtvcast.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.podtvcast.app.R
import com.podtvcast.app.ui.theme.LocalPodTvColors

// ---------------------------------------------------------------------------
// Focus ring / elevation tokens shared by cards.
// ---------------------------------------------------------------------------
private val FocusRingColor: Color
    @Composable get() = LocalPodTvColors.current.focusRing

/**
 * Standard elevated card style with the spec focus ring + glow and a flat scale
 * that does not shift layout (the default zoom clips inside grids/rails).
 */
@Composable
fun TvCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        scale = CardDefaults.scale(focusedScale = 1.0f),
        shape = CardDefaults.shape(shape = RoundedCornerShape(8.dp)),
        colors = CardDefaults.colors(
            containerColor = LocalPodTvColors.current.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = LocalPodTvColors.current.cardHover,
            focusedContentColor = MaterialTheme.colorScheme.onSurface,
            pressedContainerColor = LocalPodTvColors.current.cardActive,
            pressedContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = CardDefaults.border(
            focusedBorder = Border(border = BorderStroke(1.dp, FocusRingColor))
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(elevationColor = FocusRingColor, elevation = 14.dp)
        )
    ) {
        content()
    }
}

// ---------------------------------------------------------------------------
// Primary / Secondary / Icon buttons (spec 05).
// ---------------------------------------------------------------------------
@Composable
fun TvPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        enabled = enabled,
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            focusedContainerColor = LocalPodTvColors.current.accentHover,
            focusedContentColor = MaterialTheme.colorScheme.onPrimary,
            pressedContainerColor = LocalPodTvColors.current.accentPressed,
            pressedContentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = LocalPodTvColors.current.cardActive,
            disabledContentColor = LocalPodTvColors.current.textDisabled,
        ),
        border = ButtonDefaults.border(
            border = Border(border = BorderStroke(1.dp, LocalPodTvColors.current.accentSoft)),
            focusedBorder = Border(border = BorderStroke(2.dp, LocalPodTvColors.current.focusRing))
        ),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) { content() }
}

@Composable
fun TvSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val c = LocalPodTvColors.current
    Button(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        enabled = enabled,
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.colors(
            containerColor = c.buttonSecondaryBg,
            contentColor = c.primaryText,
            focusedContainerColor = c.cardHover,
            focusedContentColor = c.primaryText,
            pressedContainerColor = c.cardActive,
            pressedContentColor = c.primaryText,
            disabledContainerColor = c.cardActive.copy(alpha = 0.45f),
            disabledContentColor = c.textDisabled,
        ),
        border = ButtonDefaults.border(
            border = Border(border = BorderStroke(1.dp, c.buttonSecondaryBorder)),
            focusedBorder = Border(border = BorderStroke(1.dp, c.focusRing))
        ),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) { content() }
}

@Composable
fun TvIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(30.dp),
        enabled = enabled,
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = LocalPodTvColors.current.textSecondary,
            focusedContainerColor = LocalPodTvColors.current.cardHover,
            focusedContentColor = LocalPodTvColors.current.primaryText,
            pressedContainerColor = LocalPodTvColors.current.cardActive,
            pressedContentColor = LocalPodTvColors.current.primaryText,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = LocalPodTvColors.current.textDisabled,
        ),
        border = ButtonDefaults.border(
            focusedBorder = Border(border = BorderStroke(1.dp, LocalPodTvColors.current.focusRing))
        ),
        contentPadding = PaddingValues(0.dp)
    ) { content() }
}

@Composable
fun TvPlaybackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    enabled: Boolean = true,
    accent: Boolean = false,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = enabled,
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(CircleShape),
        colors = ButtonDefaults.colors(
            containerColor = if (accent) LocalPodTvColors.current.accent else MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            focusedContainerColor = if (accent) LocalPodTvColors.current.accentHover else LocalPodTvColors.current.cardHover,
            focusedContentColor = if (accent) MaterialTheme.colorScheme.onPrimary else LocalPodTvColors.current.primaryText,
            pressedContainerColor = if (accent) LocalPodTvColors.current.accentPressed else LocalPodTvColors.current.accentPressed,
            pressedContentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = LocalPodTvColors.current.cardActive,
            disabledContentColor = LocalPodTvColors.current.textDisabled,
        ),
        border = ButtonDefaults.border(
            border = Border(border = BorderStroke(1.dp, LocalPodTvColors.current.accentSoft)),
            focusedBorder = Border(border = BorderStroke(2.dp, LocalPodTvColors.current.focusRing))
        ),
        contentPadding = PaddingValues(0.dp)
    ) { content() }
}

@Composable
fun SurfacePanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val c = LocalPodTvColors.current
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .border(BorderStroke(1.dp, c.separatorStrong), RoundedCornerShape(8.dp))
    ) {
        content()
    }
}

@Composable
fun TvTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    Button(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) c.accent else c.card,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText,
            focusedContainerColor = if (selected) c.accentHover else c.cardHover,
            focusedContentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText,
            pressedContainerColor = if (selected) c.accentPressed else c.cardActive,
            pressedContentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText
        ),
        border = ButtonDefaults.border(
            border = Border(border = BorderStroke(1.dp, if (selected) c.accent else c.separatorStrong)),
            focusedBorder = Border(border = BorderStroke(1.dp, c.focusRing))
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun EpisodeArtworkRow(
    title: String,
    subtitle: String?,
    artworkUrl: String?,
    trailing: @Composable (() -> Unit)? = null,
    progress: Float? = null,
    modifier: Modifier = Modifier,
    artworkSize: Dp = 52.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(artworkSize)
                .clip(RoundedCornerShape(6.dp))
                .background(LocalPodTvColors.current.card)
        ) {
            coil3.compose.AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
                .widthIn(min = 0.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalPodTvColors.current.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress != null) {
                TvProgressBar(
                    fraction = progress,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                )
            }
        }
        if (trailing != null) {
            Box(modifier = Modifier.padding(start = 12.dp)) {
                trailing()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Category pill (spec 05).
// ---------------------------------------------------------------------------
@Composable
fun CategoryPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    Button(
        onClick = onClick,
        modifier = modifier.height(30.dp),
        scale = ButtonDefaults.scale(focusedScale = 1.0f),
        shape = ButtonDefaults.shape(shape = CircleShape),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) c.accent else c.card,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText,
            focusedContainerColor = if (selected) c.accentHover else c.cardHover,
            focusedContentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText,
            pressedContainerColor = if (selected) c.accentPressed else c.cardActive,
            pressedContentColor = if (selected) MaterialTheme.colorScheme.onPrimary else c.primaryText,
        ),
        border = ButtonDefaults.border(
            border = Border(border = BorderStroke(1.dp, if (selected) c.accent else c.separatorStrong)),
            focusedBorder = Border(border = BorderStroke(1.dp, c.focusRing))
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

// ---------------------------------------------------------------------------
// Podcast card (spec 05): square artwork + title + subtitle.
// ---------------------------------------------------------------------------
@Composable
fun PodcastCard(
    title: String,
    subtitle: String?,
    artworkUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp = 88.dp,
    contentDescription: String? = title
) {
    TvCard(onClick = onClick, modifier = modifier.width(width)) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(LocalPodTvColors.current.card)
            ) {
                coil3.compose.AsyncImage(
                    model = artworkUrl,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, top = 6.dp, end = 6.dp, bottom = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalPodTvColors.current.textTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Progress bar (spec 05): 4px track + violet fill.
// ---------------------------------------------------------------------------
@Composable
fun TvProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = LocalPodTvColors.current.separatorStrong,
    fillColor: Color = MaterialTheme.colorScheme.primary
) {
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(4.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(f)
                .height(4.dp)
                .background(fillColor)
        )
    }
}

// ---------------------------------------------------------------------------
// Skeleton shimmer (spec 05 / 07).
// ---------------------------------------------------------------------------
@androidx.compose.runtime.Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp)
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(LocalPodTvColors.current.cardHover.copy(alpha = alpha))
    )
}

// ---------------------------------------------------------------------------
// Empty / Error states (spec 05 / 07): sober + actionable, one primary action.
// ---------------------------------------------------------------------------
@Composable
fun EmptyState(
    title: String,
    body: String?,
    actionLabel: String?,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = LocalPodTvColors.current.textTertiary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (actionLabel != null && onAction != null) {
            TvPrimaryButton(onClick = onAction, modifier = Modifier.padding(top = 20.dp)) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun ErrorState(
    title: String,
    body: String?,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = LocalPodTvColors.current.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        TvSecondaryButton(onClick = onAction, modifier = Modifier.padding(top = 20.dp)) {
            Text(actionLabel)
        }
    }
}

// ---------------------------------------------------------------------------
// Followed badge (accent pill, top-end) shown over followed podcast cards.
// ---------------------------------------------------------------------------
@Composable
fun FollowedBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(LocalPodTvColors.current.accent, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.onboarding_following),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------------------------------------------------------------------------
// Section header (title + optional trailing action) for editorial rows.
// ---------------------------------------------------------------------------
@Composable
fun SectionHeader(
    title: String,
    onSeeAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (onSeeAll != null) {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.see_all) + "  >",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalPodTvColors.current.textSecondary
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Hero banner (spec 03/04): cover artwork as background with dark overlay,
// then content on top. Cover left, metadata center, ambient fade right.
// ---------------------------------------------------------------------------
@Composable
fun HeroBanner(
    artworkUrl: String?,
    title: String,
    subtitle: String,
    description: String?,
    onPlay: () -> Unit,
    carouselIndex: Int = 0,
    carouselCount: Int = 1,
    onNext: (() -> Unit)? = null,
    playButtonModifier: Modifier = Modifier,
    modifier: Modifier = Modifier
) {
    val c = LocalPodTvColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .onPreviewKeyEvent { event ->
                if (
                    event.type == KeyEventType.KeyDown &&
                    event.key == Key.DirectionRight &&
                    carouselCount > 1 &&
                    onNext != null
                ) {
                    onNext()
                    true
                } else {
                    false
                }
            }
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF06111B), Color(0xFF24155D), Color(0xFF193071))
                )
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x665D35FF), Color.Transparent),
                        radius = 760f
                    )
                )
        )
        if (carouselCount > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(carouselCount) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == carouselIndex) 7.dp else 5.dp)
                            .background(
                                if (index == carouselIndex) Color.White else Color.White.copy(alpha = 0.42f),
                                CircleShape
                            )
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(206.dp)
                    .height(138.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF05080C))
            ) {
                coil3.compose.AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 22.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.accentHover,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                description?.let { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(30.dp),
                    modifier = Modifier.padding(top = 5.dp)
                ) {
                    Text(text = stringResource(R.string.hero_episode_count, 120), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                    Text(text = stringResource(R.string.hero_average_duration, "4h"), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(top = 7.dp)) {
                    TvPrimaryButton(onClick = onPlay, modifier = playButtonModifier) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text(stringResource(R.string.hero_play), modifier = Modifier.padding(start = 5.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Metadata chip (spec 05): small rounded pill for episode metadata.
// ---------------------------------------------------------------------------
@Composable
fun MetadataChip(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(28.dp)
            .background(LocalPodTvColors.current.cardHover, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LocalPodTvColors.current.textSecondary,
            maxLines = 1
        )
    }
}
