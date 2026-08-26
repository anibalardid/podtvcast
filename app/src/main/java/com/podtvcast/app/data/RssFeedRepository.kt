package com.podtvcast.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

data class RssEpisode(
    val id: String,
    val title: String,
    val description: String?,
    val audioUrl: String,
    val durationMs: Long?,
    val pubDateMs: Long?,
    val chaptersUrl: String? = null
)

data class RssFeed(
    val title: String,
    val imageUrl: String?,
    val language: String?,
    val episodes: List<RssEpisode>
)

object RssFeedRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private const val UA = "Mozilla/5.0 (Linux; Android 14) PodTv/0.1"
    private const val MAX_ATTEMPTS = 3
    private const val RETRY_DELAY_MS = 1_000L
    private const val FEED_CACHE_TTL_MS = 30 * 60 * 1000L
    private val feedCache = TtlMemoryCache<String, RssFeed>(FEED_CACHE_TTL_MS)

    /** Fetch and parse an RSS feed. Retries transient failures after a 1s delay. */
    suspend fun parseFeed(feedUrl: String, episodeLimit: Int? = null): RssFeed? = withContext(Dispatchers.IO) {
        val cacheKey = "$feedUrl#limit=${episodeLimit ?: "all"}"
        feedCache.get(cacheKey)?.let { return@withContext it }

        var result: RssFeed? = null
        repeat(MAX_ATTEMPTS) { attempt ->
            if (result != null) return@repeat
            try {
                client.newCall(Request.Builder().url(feedUrl).header("User-Agent", UA).build())
                    .execute().use { resp ->
                        if (resp.isSuccessful) {
                            val stream = resp.body?.byteStream()
                            if (stream != null) {
                                stream.use { result = parseXml(it, episodeLimit) }
                            }
                        }
                    }
            } catch (_: Exception) {
            }
            if (result == null && attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        result?.let { feedCache.put(cacheKey, it) }
        result
    }

    fun clearCache() {
        feedCache.clear()
    }

    internal fun parseXml(stream: InputStream, episodeLimit: Int? = null): RssFeed? = try {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(stream, null)

        var channelTitle = ""
        var channelImage: String? = null
        var channelLanguage: String? = null
        var inItem = false
        var inImage = false
        var inItunesImage = false
        var textBuffer = StringBuilder()
        val items = mutableListOf<RssEpisode>()

        var title = ""
        var description: String? = null
        var enclosureUrl: String? = null
        var durationRaw: String? = null
        var pubDateRaw: String? = null
        var guid: String? = null
        var chaptersUrl: String? = null

        var eventType = parser.eventType
        parseLoop@ while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name ?: ""
                    when {
                        tag == "item" -> {
                            inItem = true
                            title = ""
                            description = null
                            enclosureUrl = null
                            durationRaw = null
                            pubDateRaw = null
                            guid = null
                            chaptersUrl = null
                        }
                        tag == "image" -> inImage = true
                        tag == "itunes:image" -> inItunesImage = true
                        tag == "enclosure" -> enclosureUrl = parser.getAttributeValue(null, "url")
                        tag.substringAfter(':') == "duration" -> {
                            durationRaw = parser.getAttributeValue(null, "seconds")
                                ?: parser.getAttributeValue(null, "value")
                                ?: parser.getAttributeValue(null, "duration")
                        }
                        tag == "chapters" || tag == "podcast:chapters" ->
                            chaptersUrl = parser.getAttributeValue(null, "url") ?: chaptersUrl
                    }
                    textBuffer = StringBuilder()
                }
                XmlPullParser.TEXT -> textBuffer.append(parser.text)
                XmlPullParser.END_TAG -> {
                    val tag = parser.name ?: ""
                    val text = textBuffer.toString().trim()
                    when {
                        inItem -> when (tag) {
                            "title" -> title = text
                            "description", "itunes:summary", "summary" -> if (description.isNullOrEmpty()) description = text
                            "guid" -> guid = text
                            "pubDate" -> pubDateRaw = text
                            "item" -> {
                                val id = guid?.takeIf { it.isNotBlank() }
                                    ?: enclosureUrl
                                    ?: "$title-$pubDateRaw"
                                if (title.isNotBlank() && !enclosureUrl.isNullOrBlank()) {
                                    items.add(
                                        RssEpisode(
                                            id = id,
                                            title = title,
                                            description = description,
                                            audioUrl = enclosureUrl,
                                            durationMs = parseDuration(durationRaw),
                                            pubDateMs = parsePubDate(pubDateRaw),
                                            chaptersUrl = chaptersUrl
                                        )
                                    )
                                    if (episodeLimit != null && items.size >= episodeLimit) {
                                        inItem = false
                                        break@parseLoop
                                    }
                                }
                                inItem = false
                            }
                            else -> if (tag.substringAfter(':') == "duration" && text.isNotBlank()) {
                                durationRaw = text
                            }
                        }
                        !inItem && tag == "title" && channelTitle.isEmpty() -> channelTitle = text
                        !inItem && tag == "language" && channelLanguage.isNullOrEmpty() -> channelLanguage = text
                        inImage && tag == "url" -> channelImage = text
                        inItunesImage && tag == "itunes:image" ->
                            channelImage = parser.getAttributeValue(null, "href") ?: channelImage
                        tag == "image" -> inImage = false
                        tag == "itunes:image" -> inItunesImage = false
                    }
                    textBuffer = StringBuilder()
                }
            }
            eventType = parser.next()
        }
        if (items.isEmpty() && channelTitle.isEmpty()) null
        else RssFeed(
            title = channelTitle.ifEmpty { "Podcast" },
            imageUrl = channelImage,
            language = channelLanguage?.takeIf { it.isNotBlank() },
            episodes = items
        )
    } catch (_: Exception) {
        null
    }

    internal fun parseDuration(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val r = raw.trim()
        return if (r.all { it.isDigit() }) {
            r.toLongOrNull()?.times(1000)
        } else if (r.startsWith("PT", ignoreCase = true)) {
            Regex("""PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+(?:\.\d+)?)S)?""", RegexOption.IGNORE_CASE)
                .matchEntire(r)
                ?.let { match ->
                    val hours = match.groupValues[1].toLongOrNull() ?: 0
                    val minutes = match.groupValues[2].toLongOrNull() ?: 0
                    val seconds = match.groupValues[3].toDoubleOrNull() ?: 0.0
                    ((hours * 3600 + minutes * 60) * 1000 + (seconds * 1000).toLong())
                }
        } else {
            val parts = r.split(":").map { it.toLongOrNull() ?: return null }
            when (parts.size) {
                3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]) * 1000
                2 -> (parts[0] * 60 + parts[1]) * 1000
                else -> null
            }
        }
    }

    internal fun parsePubDate(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        return try {
            OffsetDateTime.parse(raw.trim(), DateTimeFormatter.RFC_1123_DATE_TIME)
                .toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}
