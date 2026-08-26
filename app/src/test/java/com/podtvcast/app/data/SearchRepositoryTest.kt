package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRepositoryTest {

    @Test
    fun `parses iTunes search results`() {
        val json = """
            {"resultCount":1,"results":[
                {"wrapperType":"track","kind":"podcast","collectionId":1434243584,
                 "collectionName":"Lex Fridman Podcast","artistName":"Lex Fridman",
                 "feedUrl":"https://lexfridman.com/feed/podcast/","artworkUrl600":"https://art.jpg"}
            ]}
        """.trimIndent()
        val results = SearchRepository.parse(json)
        assertEquals(1, results.size)
        val r = results[0]
        assertEquals("1434243584", r.id)
        assertEquals("Lex Fridman Podcast", r.name)
        assertEquals("Lex Fridman", r.author)
        assertEquals("https://lexfridman.com/feed/podcast/", r.feedUrl)
        assertEquals("https://art.jpg", r.artworkUrl)
    }

    @Test
    fun `skips empty results`() {
        assertTrue(SearchRepository.parse("""{"resultCount":0,"results":[]}""").isEmpty())
        assertTrue(SearchRepository.parse("garbage").isEmpty())
    }

    @Test
    fun `falls back to track name and tolerates missing optional fields`() {
        val json = """
            {"resultCount":1,"results":[
                {"trackId":999,"trackName":"Fallback Name","artistName":"Unknown"}
            ]}
        """.trimIndent()

        val result = SearchRepository.parse(json).single()

        assertEquals("999", result.id)
        assertEquals("Fallback Name", result.name)
        assertEquals("Unknown", result.author)
        assertEquals(null, result.feedUrl)
        assertEquals(null, result.artworkUrl)
    }

    @Test
    fun `skips results without any display name`() {
        val json = """{"resultCount":1,"results":[{"collectionId":1,"artistName":"No Name"}]}"""

        assertTrue(SearchRepository.parse(json).isEmpty())
    }

    @Test
    fun `builds storefront search url`() {
        val url = SearchRepository.searchUrl(term = "radio ambulante", limit = 12, country = "it")

        assertTrue(url.contains("media=podcast"))
        assertTrue(url.contains("entity=podcast"))
        assertTrue(url.contains("term=radio+ambulante"))
        assertTrue(url.contains("limit=12"))
        assertTrue(url.contains("country=it"))
    }

    @Test
    fun `orders active country before fallback storefronts`() {
        val countries = SearchRepository.orderedSearchCountries("es")

        assertEquals("es", countries.first())
        assertEquals(countries.size, countries.distinct().size)
    }

    @Test
    fun `merges storefront results and deduplicates by podcast id`() {
        val usResult = PodcastSearchResult(
            id = "1",
            name = "Tech Talks",
            author = "Host",
            artworkUrl = null,
            feedUrl = "https://example.com/us.xml"
        )
        val duplicateWithBetterTitleMatch = usResult.copy(name = "Radio Tech")
        val italianResult = PodcastSearchResult(
            id = "2",
            name = "Radio Italia",
            author = "Host",
            artworkUrl = null,
            feedUrl = "https://example.com/it.xml"
        )

        val merged = SearchRepository.mergeResults(
            term = "radio",
            countryResults = listOf(
                listOf(usResult),
                listOf(duplicateWithBetterTitleMatch, italianResult)
            )
        )

        assertEquals(listOf("1", "2"), merged.map { it.id })
        assertEquals("Radio Tech", merged.first().name)
    }

    @Test
    fun `paginates storefront groups starting with active country only`() {
        assertEquals(listOf("es"), SearchRepository.countriesForPage("es", 0))
        assertEquals(listOf("us", "gb", "ca"), SearchRepository.countriesForPage("es", 1))
        assertTrue(SearchRepository.countriesForPage("es", -1).isEmpty())
    }
}
