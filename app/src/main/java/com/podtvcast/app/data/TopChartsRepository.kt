package com.podtvcast.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class TopChartPodcast(val id: String, val name: String, val artworkUrl: String?)

data class PodcastLookup(
    val id: String,
    val title: String,
    val author: String,
    val feedUrl: String,
    val artworkUrl: String?,
    val itunesId: String,
    val country: String?
)

object TopChartsRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private const val UA = "Mozilla/5.0 (Linux; Android 14) PodTv/0.1"
    private const val MAX_ATTEMPTS = 3
    private const val RETRY_DELAY_MS = 1_000L
    private const val CHART_CACHE_TTL_MS = 6 * 60 * 60 * 1000L
    private const val LOOKUP_CACHE_TTL_MS = 24 * 60 * 60 * 1000L
    private val chartCache = TtlMemoryCache<String, List<TopChartPodcast>>(CHART_CACHE_TTL_MS)
    private val lookupCache = TtlMemoryCache<String, PodcastLookup>(LOOKUP_CACHE_TTL_MS)

    /**
     * Apple's per-genre top-podcasts RSS as JSON. No API key required.
     * [country] is a 2-letter lowercase ISO code (e.g. "us", "ar") used only for
     * the onboarding suggestions; search stays unfiltered.
     * Retries transient failures / rate limits (429, 5xx) after a 1s delay.
     */
    suspend fun topPodcasts(genreId: String, limit: Int = 10, country: String = "us"): List<TopChartPodcast> =
        withContext(Dispatchers.IO) {
            val normalizedCountry = ChartLocale.normalizeCountryCode(country) ?: "us"
            val cacheKey = "$normalizedCountry:$genreId:$limit"
            chartCache.get(cacheKey)?.let { return@withContext it }

            val url = "https://itunes.apple.com/$normalizedCountry/rss/toppodcasts/limit=$limit/genre=$genreId/json"
            var result: List<TopChartPodcast> = emptyList()
            var ok = false
            repeat(MAX_ATTEMPTS) { attempt ->
                if (ok) return@repeat
                try {
                    client.newCall(Request.Builder().url(url).header("User-Agent", UA).build())
                        .execute().use { resp ->
                            if (resp.isSuccessful) {
                                val body = resp.body?.string()
                                if (body != null) {
                                    result = parseTopCharts(body)
                                    ok = true
                                }
                            }
                            // !isSuccessful (429/5xx) or null body -> retry after delay
                        }
                } catch (_: Exception) {
                    // network error -> retry after delay
                }
                if (!ok && attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
            }
            if (ok) chartCache.put(cacheKey, result)
            result
        }

    /** Resolve an Apple podcast id to its real RSS feed URL and metadata. Retries like above. */
    suspend fun lookupPodcast(id: String): PodcastLookup? = withContext(Dispatchers.IO) {
        lookupCache.get(id)?.let { return@withContext it }

        val url = "https://itunes.apple.com/lookup?id=$id"
        var result: PodcastLookup? = null
        repeat(MAX_ATTEMPTS) { attempt ->
            if (result != null) return@repeat
            try {
                client.newCall(Request.Builder().url(url).header("User-Agent", UA).build())
                    .execute().use { resp ->
                        if (resp.isSuccessful) {
                            val body = resp.body?.string()
                            if (body != null) result = parseLookup(body, id)
                        }
                    }
            } catch (_: Exception) {
            }
            if (result == null && attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        result?.let { lookupCache.put(id, it) }
        result
    }

    fun clearCache() {
        chartCache.clear()
        lookupCache.clear()
    }

    internal fun parseLookup(body: String, fallbackId: String): PodcastLookup? = try {
        val results = JSONObject(body).optJSONArray("results") ?: return null
        if (results.length() == 0) return null
        val r = results.getJSONObject(0)
        val title = r.optString("collectionName").ifEmpty { r.optString("trackName") }
        val feedUrl = r.optString("feedUrl")
        if (title.isEmpty() || feedUrl.isEmpty()) return null
        PodcastLookup(
            id = r.optString("collectionId").ifEmpty { fallbackId },
            title = title,
            author = r.optString("artistName"),
            feedUrl = feedUrl,
            artworkUrl = r.optString("artworkUrl600").ifEmpty { null },
            itunesId = r.optString("collectionId").ifEmpty { fallbackId },
            country = ChartLocale.normalizeCountryCode(r.optString("country"))
        )
    } catch (_: Exception) {
        null
    }

    internal fun parseTopCharts(body: String): List<TopChartPodcast> = try {
        val feed = JSONObject(body).getJSONObject("feed")
        val entry = feed.opt("entry") ?: return emptyList()
        val entries = when (entry) {
            is JSONArray -> (0 until entry.length()).map { entry.getJSONObject(it) }
            is JSONObject -> listOf(entry)
            else -> emptyList()
        }
        entries.mapNotNull { e ->
            val name = e.optJSONObject("im:name")?.optString("label").orEmpty()
            val id = e.optJSONObject("id")?.optJSONObject("attributes")?.optString("im:id")
                ?: e.optJSONObject("id")?.optString("label")
            if (name.isEmpty() || id.isNullOrEmpty()) {
                null
            } else {
                val images = e.optJSONArray("im:image")
                val artwork = if (images != null && images.length() > 0) {
                    images.getJSONObject(images.length() - 1).optString("label").ifEmpty { null }
                } else null
                TopChartPodcast(id = id, name = name, artworkUrl = artwork)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}
