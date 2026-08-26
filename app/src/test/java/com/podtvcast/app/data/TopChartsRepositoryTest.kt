package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopChartsRepositoryTest {

    @Test
    fun `parses top charts JSON with entry array`() {
        val json = """
            {"feed":{"author":{"name":{"label":"iTunes"}},"entry":[
                {"im:name":{"label":"Podcast A"},"id":{"attributes":{"im:id":"111"}},"im:image":[{"label":"small.jpg"},{"label":"big.jpg"}]},
                {"im:name":{"label":"Podcast B"},"id":{"attributes":{"im:id":"222"}},"im:image":[{"label":"b2.jpg"}]}
            ]}}
        """.trimIndent()
        val results = TopChartsRepository.parseTopCharts(json)
        assertEquals(2, results.size)
        assertEquals("Podcast A", results[0].name)
        assertEquals("111", results[0].id)
        assertEquals("big.jpg", results[0].artworkUrl) // largest image wins
    }

    @Test
    fun `parses top charts JSON with single entry object`() {
        val json = """
            {"feed":{"entry":{"im:name":{"label":"Solo"},"id":{"attributes":{"im:id":"1"}},"im:image":[{"label":"a.jpg"}]}}}
        """.trimIndent()
        val results = TopChartsRepository.parseTopCharts(json)
        assertEquals(1, results.size)
        assertEquals("Solo", results[0].name)
    }

    @Test
    fun `handles malformed JSON`() {
        assertTrue(TopChartsRepository.parseTopCharts("not json").isEmpty())
    }

    @Test
    fun `skips top chart entries without id or name`() {
        val json = """
            {"feed":{"entry":[
                {"im:name":{"label":"Missing Id"}},
                {"id":{"attributes":{"im:id":"222"}}},
                {"im:name":{"label":"Complete"},"id":{"attributes":{"im:id":"333"}}}
            ]}}
        """.trimIndent()

        val results = TopChartsRepository.parseTopCharts(json)

        assertEquals(1, results.size)
        assertEquals("333", results.single().id)
        assertEquals("Complete", results.single().name)
    }

    @Test
    fun `parses podcast lookup metadata`() {
        val json = """
            {"resultCount":1,"results":[
                {"collectionId":123,"collectionName":"Lookup Podcast","artistName":"Host",
                 "feedUrl":"https://example.com/feed.xml","artworkUrl600":"https://example.com/art.jpg",
                 "country":"ARG"}
            ]}
        """.trimIndent()

        val lookup = TopChartsRepository.parseLookup(json, fallbackId = "fallback")!!

        assertEquals("123", lookup.id)
        assertEquals("Lookup Podcast", lookup.title)
        assertEquals("Host", lookup.author)
        assertEquals("https://example.com/feed.xml", lookup.feedUrl)
        assertEquals("https://example.com/art.jpg", lookup.artworkUrl)
        assertEquals("123", lookup.itunesId)
        assertEquals("ar", lookup.country)
    }

    @Test
    fun `lookup returns null without feed url`() {
        val json = """{"resultCount":1,"results":[{"collectionId":123,"collectionName":"No Feed"}]}"""

        assertEquals(null, TopChartsRepository.parseLookup(json, fallbackId = "fallback"))
    }
}
