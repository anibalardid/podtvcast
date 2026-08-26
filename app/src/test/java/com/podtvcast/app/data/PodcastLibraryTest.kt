package com.podtvcast.app.data

import com.podtvcast.app.R
import com.podtvcast.app.data.db.PodcastEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PodcastLibraryTest {
    @Test
    fun `detail action asks to follow a podcast that is not followed`() {
        assertEquals(R.string.action_follow, PodcastLibrary.detailActionLabelRes(false))
    }

    @Test
    fun `detail action asks to unfollow a podcast that is followed`() {
        assertEquals(R.string.action_unfollow, PodcastLibrary.detailActionLabelRes(true))
    }

    @Test
    fun `detail action toggles followed state`() {
        assertTrue(PodcastLibrary.nextFollowedState(currentlyFollowed = false))
        assertFalse(PodcastLibrary.nextFollowedState(currentlyFollowed = true))
    }

    @Test
    fun `opening discovered podcast does not add it to library`() {
        val discovered = podcast(followed = true, addedAt = 20L)

        val stored = PodcastLibrary.preserveExistingLibraryState(discovered, existing = null)

        assertFalse(stored.followed)
        assertEquals(20L, stored.addedAt)
    }

    @Test
    fun `opening discovered podcast preserves existing library state`() {
        val existing = podcast(followed = true, addedAt = 10L)
        val discovered = podcast(followed = false, addedAt = 20L)

        val stored = PodcastLibrary.preserveExistingLibraryState(discovered, existing)

        assertTrue(stored.followed)
        assertEquals(10L, stored.addedAt)
    }

    private fun podcast(followed: Boolean, addedAt: Long): PodcastEntity =
        PodcastEntity(
            id = "podcast-1",
            title = "Podcast",
            author = "Author",
            feedUrl = "https://example.com/feed.xml",
            artworkUrl = null,
            itunesId = "podcast-1",
            followed = followed,
            addedAt = addedAt
        )
}
