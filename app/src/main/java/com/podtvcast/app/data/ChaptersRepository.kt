package com.podtvcast.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Chapter(val startMs: Long, val title: String)

/** Fetches podcast:chapters JSON (Podcast Index spec). */
object ChaptersRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private const val UA = "Mozilla/5.0 (Linux; Android 14) PodTv/0.1"
    private const val MAX_ATTEMPTS = 3
    private const val RETRY_DELAY_MS = 1_000L

    suspend fun fetch(url: String): List<Chapter> = withContext(Dispatchers.IO) {
        var result: List<Chapter> = emptyList()
        repeat(MAX_ATTEMPTS) { attempt ->
            if (result.isNotEmpty()) return@repeat
            try {
                client.newCall(Request.Builder().url(url).header("User-Agent", UA).build())
                    .execute().use { resp ->
                        if (resp.isSuccessful) {
                            val body = resp.body?.string()
                            if (body != null) {
                                val parsed = parse(body)
                                if (parsed.isNotEmpty() || result.isEmpty()) result = parsed
                            }
                        }
                    }
            } catch (_: Exception) {
            }
            if (result.isEmpty() && attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        result
    }

    internal fun parse(body: String): List<Chapter> = try {
        val root = JSONObject(body)
        val arr: JSONArray = if (root.has("chapters")) root.getJSONArray("chapters") else JSONArray(body)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val title = o.optString("title")
            val startSec = o.optDouble("startTime", -1.0)
            if (title.isBlank() || startSec < 0) null
            else Chapter(startMs = (startSec * 1000).toLong(), title = title)
        }
    } catch (_: Exception) {
        emptyList()
    }
}
