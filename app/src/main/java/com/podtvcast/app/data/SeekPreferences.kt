package com.podtvcast.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.seekDataStore by preferencesDataStore(name = "seek_prefs")

private val KEY_BACKWARD_SEC = intPreferencesKey("backward_sec")
private val KEY_FORWARD_SEC = intPreferencesKey("forward_sec")

/** Allowed seek increments: 5s .. 30s in 5s steps. */
val SEEK_OPTIONS: List<Int> = (5..30 step 5).toList()

/** Next seek value stepping by one option; clamps at the bounds. */
fun nextSeekValue(current: Int, direction: Int): Int {
    val idx = SEEK_OPTIONS.indexOf(current).coerceAtLeast(0)
    val next = (idx + direction).coerceIn(0, SEEK_OPTIONS.lastIndex)
    return SEEK_OPTIONS[next]
}

object SeekPreferences {
    @Volatile
    private var instance: SeekPreferencesImpl? = null

    fun getInstance(context: Context): SeekPreferencesImpl =
        instance ?: synchronized(this) {
            instance ?: SeekPreferencesImpl(context.applicationContext).also { instance = it }
        }
}

class SeekPreferencesImpl internal constructor(private val context: Context) {

    val backwardSec: Flow<Int> = context.seekDataStore.data.map { it[KEY_BACKWARD_SEC] ?: 5 }
    val forwardSec: Flow<Int> = context.seekDataStore.data.map { it[KEY_FORWARD_SEC] ?: 10 }

    suspend fun setBackward(sec: Int) {
        context.seekDataStore.edit { it[KEY_BACKWARD_SEC] = sec }
    }

    suspend fun setForward(sec: Int) {
        context.seekDataStore.edit { it[KEY_FORWARD_SEC] = sec }
    }
}
