package com.podtvcast.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class PodcastSearchResult(
    val id: String,
    val name: String,
    val author: String,
    val artworkUrl: String?,
    val feedUrl: String?
)

object SearchRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private const val UA = "Mozilla/5.0 (Linux; Android 14) PodTv/0.1"
    private const val MAX_ATTEMPTS = 3
    private const val RETRY_DELAY_MS = 1_000L
    private const val SEARCH_CACHE_TTL_MS = 6 * 60 * 60 * 1000L
    private const val SEARCH_CACHE_VERSION = 3
    private const val COUNTRY_RESULT_LIMIT = 50
    private const val NEXT_PAGE_COUNTRY_COUNT = 3
    private val searchCache = TtlMemoryCache<String, List<PodcastSearchResult>>(SEARCH_CACHE_TTL_MS)

    internal val globalSearchCountries = listOf("us", "gb", "ca", "au", "es", "mx", "ar", "it", "fr", "br")

    data class SearchPage(
        val results: List<PodcastSearchResult>,
        val hasMore: Boolean
    )

    /**
     * iTunes Search API does not provide a true global podcast search endpoint.
     * Query a practical set of storefronts, merge, and dedupe so app UI language
     * does not restrict the user's content search.
     */
    suspend fun search(term: String, limit: Int = 80, activeCountry: String = "us"): List<PodcastSearchResult> =
        withContext(Dispatchers.IO) {
            val normalizedTerm = term.trim()
            if (normalizedTerm.isEmpty()) return@withContext emptyList()
            val countries = orderedSearchCountries(activeCountry)
            val cacheKey = "v$SEARCH_CACHE_VERSION:global:${normalizedTerm.lowercase()}:$limit:${activeCountry.lowercase()}"
            searchCache.get(cacheKey)?.let { return@withContext it }

            val countryResults = coroutineScope {
                countries.map { country ->
                    async {
                        searchCountry(
                            term = normalizedTerm,
                            limit = COUNTRY_RESULT_LIMIT.coerceAtMost(limit.coerceAtLeast(1)),
                            country = country
                        )
                    }
                }.awaitAll()
            }
            mergeResults(normalizedTerm, countryResults).take(limit)
                .also { searchCache.put(cacheKey, it) }
        }

    suspend fun searchPage(
        term: String,
        activeCountry: String,
        page: Int
    ): SearchPage = withContext(Dispatchers.IO) {
        val normalizedTerm = term.trim()
        if (normalizedTerm.isEmpty()) return@withContext SearchPage(emptyList(), hasMore = false)

        val countries = countriesForPage(activeCountry, page)
        if (countries.isEmpty()) return@withContext SearchPage(emptyList(), hasMore = false)

        val countryResults = coroutineScope {
            countries.map { country ->
                async { searchCountry(normalizedTerm, COUNTRY_RESULT_LIMIT, country) }
            }.awaitAll()
        }

        SearchPage(
            results = mergeResults(normalizedTerm, countryResults),
            hasMore = countriesForPage(activeCountry, page + 1).isNotEmpty()
        )
    }

    fun clearCache() {
        searchCache.clear()
    }

    internal fun orderedSearchCountries(activeCountry: String): List<String> {
        val normalized = activeCountry.trim().lowercase().ifEmpty { "us" }
        return (listOf(normalized) + globalSearchCountries).distinct()
    }

    internal fun countriesForPage(activeCountry: String, page: Int): List<String> {
        if (page < 0) return emptyList()
        val countries = orderedSearchCountries(activeCountry)
        return if (page == 0) {
            countries.take(1)
        } else {
            val start = 1 + (page - 1) * NEXT_PAGE_COUNTRY_COUNT
            countries.drop(start).take(NEXT_PAGE_COUNTRY_COUNT)
        }
    }

    private suspend fun searchCountry(term: String, limit: Int, country: String): List<PodcastSearchResult> {
        val cacheKey = "v$SEARCH_CACHE_VERSION:country:$country:${term.lowercase()}:$limit"
        searchCache.get(cacheKey)?.let { return it }

        val url = searchUrl(term, limit, country)
        var result: List<PodcastSearchResult> = emptyList()
        var ok = false
        repeat(MAX_ATTEMPTS) { attempt ->
            if (ok) return@repeat
            try {
                client.newCall(Request.Builder().url(url).header("User-Agent", UA).build())
                    .execute().use { resp ->
                        if (resp.isSuccessful) {
                            val body = resp.body?.string()
                            if (body != null) {
                                result = parse(body)
                                ok = true
                            }
                        }
                    }
            } catch (_: Exception) {
            }
            if (!ok && attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        if (ok) searchCache.put(cacheKey, result)
        return result
    }

    internal fun searchUrl(term: String, limit: Int, country: String): String =
        "https://itunes.apple.com/search?media=podcast&entity=podcast&term=" +
            URLEncoder.encode(term, "UTF-8") + "&limit=$limit&country=$country"

    internal fun mergeResults(
        term: String,
        countryResults: List<List<PodcastSearchResult>>
    ): List<PodcastSearchResult> {
        data class Ranked(
            val result: PodcastSearchResult,
            val countryIndex: Int,
            val resultIndex: Int,
            val score: Int
        )

        fun isBetter(left: Ranked, right: Ranked): Boolean =
            compareValuesBy(left, right, { it.score }, { it.countryIndex }, { it.resultIndex }) < 0

        val query = term.trim().lowercase()
        val bestByKey = linkedMapOf<String, Ranked>()
        countryResults.forEachIndexed { countryIndex, results ->
            results.forEachIndexed { resultIndex, result ->
                val key = result.id.ifEmpty { result.feedUrl.orEmpty() }.ifEmpty {
                    "${result.name.lowercase()}|${result.author.lowercase()}"
                }
                val ranked = Ranked(
                    result = result,
                    countryIndex = countryIndex,
                    resultIndex = resultIndex,
                    score = matchScore(query, result)
                )
                val existing = bestByKey[key]
                if (existing == null || isBetter(ranked, existing)) {
                    bestByKey[key] = ranked
                }
            }
        }
        return bestByKey.values
            .sortedWith(compareBy<Ranked> { it.score }.thenBy { it.countryIndex }.thenBy { it.resultIndex })
            .map { it.result }
    }

    private fun matchScore(query: String, result: PodcastSearchResult): Int {
        val name = result.name.lowercase()
        val author = result.author.lowercase()
        return when {
            name == query -> 0
            name.startsWith(query) -> 1
            name.contains(query) -> 2
            author.contains(query) -> 3
            else -> 4
        }
    }

    internal fun parse(body: String): List<PodcastSearchResult> = try {
        val results = JSONObject(body).optJSONArray("results") ?: return emptyList()
        val out = mutableListOf<PodcastSearchResult>()
        for (i in 0 until results.length()) {
            val r = results.getJSONObject(i)
            val name = r.optString("collectionName").ifEmpty { r.optString("trackName") }
            if (name.isEmpty()) continue
            out.add(
                PodcastSearchResult(
                    id = r.optString("collectionId").ifEmpty { r.optString("trackId") },
                    name = name,
                    author = r.optString("artistName"),
                    artworkUrl = r.optString("artworkUrl600").ifEmpty { null },
                    feedUrl = r.optString("feedUrl").ifEmpty { null }
                )
            )
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}
