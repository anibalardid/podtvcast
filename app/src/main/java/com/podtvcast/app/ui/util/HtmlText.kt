package com.podtvcast.app.ui.util

import android.os.Build
import android.text.Html

fun plainTextFromHtml(value: String?): String? {
    if (value.isNullOrBlank()) return null
    val normalized = value
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</p\\s*>"), "\n")
    val spanned = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(normalized, Html.FROM_HTML_MODE_LEGACY)
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(normalized)
    }
    return spanned.toString()
        .replace('\u00a0', ' ')
        .lines()
        .joinToString("\n") { it.trim() }
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()
        .takeIf { it.isNotBlank() }
}
