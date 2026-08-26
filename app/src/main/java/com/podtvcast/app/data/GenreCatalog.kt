package com.podtvcast.app.data

import androidx.annotation.StringRes
import com.podtvcast.app.R

data class PodcastGenre(val id: String, @StringRes val nameRes: Int)

object GenreCatalog {
    // Apple podcast genre ids — verified against live top-charts content (2026-08-07):
    // 1318 -> Technology, 1303 -> Comedy, 1488 -> True Crime, 1304 -> Education,
    // 1487 -> History, 1305 -> Kids & Family, 1489 -> News, 1309 -> TV & Film.
    val all: List<PodcastGenre> = listOf(
        PodcastGenre("1318", R.string.genre_technology),
        PodcastGenre("1303", R.string.genre_comedy),
        PodcastGenre("1488", R.string.genre_truecrime),
        PodcastGenre("1304", R.string.genre_education),
        PodcastGenre("1487", R.string.genre_history),
        PodcastGenre("1305", R.string.genre_kids),
        PodcastGenre("1489", R.string.genre_news),
        PodcastGenre("1309", R.string.genre_tvfilm)
    )
}
