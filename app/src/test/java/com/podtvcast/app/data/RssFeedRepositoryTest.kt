package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class RssFeedRepositoryTest {

    private val sampleFeed = """
        <?xml version="1.0" encoding="UTF-8"?>
        <rss version="2.0" xmlns:itunes="http://www.itunes.com/dtds/podcast-1.0.dtd" xmlns:podcast="https://podcastindex.org/namespace/1.0">
        <channel>
            <title>Test Podcast</title>
            <link>https://example.com</link>
            <description>Desc</description>
            <itunes:author>Test Author</itunes:author>
            <image><url>https://example.com/art.jpg</url></image>
            <item>
                <title>Episode One</title>
                <guid>ep1</guid>
                <pubDate>Wed, 06 Aug 2025 12:00:00 GMT</pubDate>
                <enclosure url="https://example.com/ep1.mp3" length="1000" type="audio/mpeg"/>
                <itunes:duration>22:27</itunes:duration>
                <description>First episode</description>
            </item>
            <item>
                <title>Episode Two</title>
                <guid>ep2</guid>
                <pubDate>Thu, 07 Aug 2025 10:30:00 GMT</pubDate>
                <enclosure url="https://example.com/ep2.mp3" type="audio/mpeg"/>
                <itunes:duration>1:02:03</itunes:duration>
            </item>
            <item>
                <title>Episode Three (no duration)</title>
                <guid>ep3</guid>
                <pubDate>Fri, 08 Aug 2025 08:00:00 +0000</pubDate>
                <enclosure url="https://example.com/ep3.mp3" type="audio/mpeg"/>
                <itunes:duration>4500</itunes:duration>
            </item>
        </channel>
        </rss>
    """.trimIndent()

    @Test
    fun `parses channel metadata`() {
        val feed = RssFeedRepository.parseXml(ByteArrayInputStream(sampleFeed.toByteArray()))
        assertNotNull(feed)
        assertEquals("Test Podcast", feed!!.title)
        assertEquals("https://example.com/art.jpg", feed.imageUrl)
        assertEquals(null, feed.language)
    }

    @Test
    fun `parses channel language`() {
        val feed = """
            <rss version="2.0">
              <channel>
                <title>Italian Podcast</title>
                <language>it-IT</language>
                <item>
                  <title>Episode</title>
                  <enclosure url="https://example.com/episode.mp3" type="audio/mpeg"/>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = RssFeedRepository.parseXml(ByteArrayInputStream(feed.toByteArray()))!!

        assertEquals("it-IT", parsed.language)
    }

    @Test
    fun `parses episodes with audio and metadata`() {
        val feed = RssFeedRepository.parseXml(ByteArrayInputStream(sampleFeed.toByteArray()))!!
        assertEquals(3, feed.episodes.size)

        val first = feed.episodes[0]
        assertEquals("ep1", first.id)
        assertEquals("Episode One", first.title)
        assertEquals("https://example.com/ep1.mp3", first.audioUrl)
        assertEquals("First episode", first.description)
        assertEquals(22 * 60_000L + 27 * 1000L, first.durationMs)
        assertEquals(1754481600000L, first.pubDateMs) // 2025-08-06T12:00:00Z
    }

    @Test
    fun `limits parsed episodes when requested`() {
        val feed = RssFeedRepository.parseXml(ByteArrayInputStream(sampleFeed.toByteArray()), episodeLimit = 1)!!

        assertEquals(listOf("Episode One"), feed.episodes.map { it.title })
    }

    @Test
    fun `parses HH colon MM colon SS duration`() {
        val feed = RssFeedRepository.parseXml(ByteArrayInputStream(sampleFeed.toByteArray()))!!
        assertEquals(1 * 3600_000L + 2 * 60_000L + 3 * 1000L, feed.episodes[1].durationMs)
    }

    @Test
    fun `parses plain-seconds duration`() {
        val feed = RssFeedRepository.parseXml(ByteArrayInputStream(sampleFeed.toByteArray()))!!
        assertEquals(4_500_000L, feed.episodes[2].durationMs)
    }

    @Test
    fun `parseDuration handles formats`() {
        assertEquals(90_000L, RssFeedRepository.parseDuration("1:30"))
        assertEquals(3661_000L, RssFeedRepository.parseDuration("1:01:01"))
        assertEquals(120_000L, RssFeedRepository.parseDuration("120"))
        assertEquals(null, RssFeedRepository.parseDuration("abc"))
        assertEquals(null, RssFeedRepository.parseDuration(null))
    }

    @Test
    fun `parseDuration handles ISO 8601 and namespaced duration attributes`() {
        assertEquals(3_723_000L, RssFeedRepository.parseDuration("PT1H2M3S"))

        val feed = """
            <rss version="2.0" xmlns:podcast="https://podcastindex.org/namespace/1.0">
              <channel><title>Podcast</title><item>
                <title>Episode</title>
                <enclosure url="https://example.com/episode.mp3" />
                <podcast:duration seconds="123" />
              </item></channel>
            </rss>
        """.trimIndent()

        assertEquals(123_000L, RssFeedRepository.parseXml(ByteArrayInputStream(feed.toByteArray()))!!.episodes.single().durationMs)
    }

    @Test
    fun `parsePubDate handles RFC 1123`() {
        assertEquals(1754481600000L, RssFeedRepository.parsePubDate("Wed, 06 Aug 2025 12:00:00 GMT"))
        assertEquals(null, RssFeedRepository.parsePubDate("not-a-date"))
    }

    @Test
    fun `parses podcast chapters url`() {
        val feed = """
            <rss version="2.0" xmlns:podcast="https://podcastindex.org/namespace/1.0">
              <channel>
                <title>Chapters Podcast</title>
                <item>
                  <title>Episode With Chapters</title>
                  <guid>chapters-1</guid>
                  <enclosure url="https://example.com/chapters.mp3" type="audio/mpeg"/>
                  <podcast:chapters url="https://example.com/chapters.json" type="application/json"/>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = RssFeedRepository.parseXml(ByteArrayInputStream(feed.toByteArray()))!!

        assertEquals("https://example.com/chapters.json", parsed.episodes.single().chaptersUrl)
    }

    @Test
    fun `uses enclosure url as id when guid is missing`() {
        val feed = """
            <rss version="2.0">
              <channel>
                <title>No Guid Podcast</title>
                <item>
                  <title>Episode Without Guid</title>
                  <enclosure url="https://example.com/no-guid.mp3" type="audio/mpeg"/>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = RssFeedRepository.parseXml(ByteArrayInputStream(feed.toByteArray()))!!

        assertEquals("https://example.com/no-guid.mp3", parsed.episodes.single().id)
    }

    @Test
    fun `skips items without playable enclosure`() {
        val feed = """
            <rss version="2.0">
              <channel>
                <title>Mixed Podcast</title>
                <item>
                  <title>Transcript Only</title>
                  <guid>text-only</guid>
                </item>
                <item>
                  <title>Playable</title>
                  <guid>playable</guid>
                  <enclosure url="https://example.com/playable.mp3" type="audio/mpeg"/>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = RssFeedRepository.parseXml(ByteArrayInputStream(feed.toByteArray()))!!

        assertEquals(listOf("Playable"), parsed.episodes.map { it.title })
    }
}
