package com.podtvcast.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Animated equalizer bars shown over the artwork of the currently playing item.
 */
@Composable
fun EqualizerBars(
    modifier: Modifier = Modifier,
    barColor: Color = Color.White,
    barWidth: Int = 4,
    barHeightMax: Int = 24
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val offsets = listOf(0, 150, 300, 450, 600)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        offsets.forEachIndexed { i, delay ->
            val scale by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 420, delayMillis = delay, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "eq$i"
            )
            Box(
                modifier = Modifier
                    .width(barWidth.dp)
                    .height((barHeightMax * scale).dp.coerceAtLeast(4.dp))
                    .background(barColor, RoundedCornerShape(2.dp))
            )
            if (i < offsets.lastIndex) Spacer(modifier = Modifier.width(2.dp))
        }
    }
}
