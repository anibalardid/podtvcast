package com.podtvcast.app.ui.util

/**
 * Format a duration in milliseconds as a compact, TV-friendly timestamp.
 * - Less than an hour:  "M:SS" (e.g. "7:05")
 * - An hour or more:    "H:MM:SS" (e.g. "1:02:03")
 */
fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/**
 * Time remaining for an in-progress episode, clamped to >= 0.
 * Returns "" when the total duration is unknown (null).
 */
fun remainingTime(durationMs: Long?, positionMs: Long): String {
    val d = durationMs ?: return ""
    val remaining = (d - positionMs).coerceAtLeast(0L)
    return formatDuration(remaining)
}
