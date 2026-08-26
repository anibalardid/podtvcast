package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EpisodeDownloadManagerTest {
    @Test
    fun `stable file name is deterministic and filesystem safe`() {
        val first = EpisodeDownloadManager.stableFileName("https://example.com/episode?id=1")
        val second = EpisodeDownloadManager.stableFileName("https://example.com/episode?id=1")

        assertEquals(first, second)
        assertEquals(64, first.length)
        assertTrue(first.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `stable file name differs by episode id`() {
        assertNotEquals(
            EpisodeDownloadManager.stableFileName("episode-1"),
            EpisodeDownloadManager.stableFileName("episode-2")
        )
    }

    @Test
    fun `extension keeps known audio extension`() {
        assertEquals(".m4a", EpisodeDownloadManager.extensionFor("https://example.com/show/episode.m4a?token=abc"))
    }

    @Test
    fun `extension defaults to mp3 for unknown or missing extension`() {
        assertEquals(".mp3", EpisodeDownloadManager.extensionFor("https://example.com/download/episode"))
        assertEquals(".mp3", EpisodeDownloadManager.extensionFor("not a url"))
    }
}
