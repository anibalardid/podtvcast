package com.podtvcast.app.data

import java.util.concurrent.ConcurrentHashMap

internal class TtlMemoryCache<K, V>(private val ttlMs: Long) {
    private data class Entry<V>(val value: V, val expiresAtMs: Long)

    private val values = ConcurrentHashMap<K, Entry<V>>()

    fun get(key: K): V? {
        val entry = values[key] ?: return null
        if (entry.expiresAtMs < System.currentTimeMillis()) {
            values.remove(key, entry)
            return null
        }
        return entry.value
    }

    fun put(key: K, value: V) {
        values[key] = Entry(value, System.currentTimeMillis() + ttlMs)
    }

    fun clear() {
        values.clear()
    }
}

object AppCaches {
    fun clearAll() {
        SearchRepository.clearCache()
        TopChartsRepository.clearCache()
        RssFeedRepository.clearCache()
    }
}
