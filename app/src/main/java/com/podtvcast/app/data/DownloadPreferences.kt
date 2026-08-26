package com.podtvcast.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.downloadDataStore by preferencesDataStore(name = "download_prefs")

private val KEY_AUTO_DOWNLOAD_ON_PLAY = booleanPreferencesKey("auto_download_on_play")
private val KEY_DELETE_AFTER_FINISH = booleanPreferencesKey("delete_download_after_finish")

object DownloadPreferences {
    @Volatile
    private var instance: DownloadPreferencesImpl? = null

    fun getInstance(context: Context): DownloadPreferencesImpl =
        instance ?: synchronized(this) {
            instance ?: DownloadPreferencesImpl(context.applicationContext).also { instance = it }
        }
}

class DownloadPreferencesImpl internal constructor(private val context: Context) {
    val autoDownloadOnPlay: Flow<Boolean> =
        context.downloadDataStore.data.map { it[KEY_AUTO_DOWNLOAD_ON_PLAY] ?: true }

    val deleteAfterFinish: Flow<Boolean> =
        context.downloadDataStore.data.map { it[KEY_DELETE_AFTER_FINISH] ?: true }

    suspend fun setAutoDownloadOnPlay(enabled: Boolean) {
        context.downloadDataStore.edit { it[KEY_AUTO_DOWNLOAD_ON_PLAY] = enabled }
    }

    suspend fun setDeleteAfterFinish(enabled: Boolean) {
        context.downloadDataStore.edit { it[KEY_DELETE_AFTER_FINISH] = enabled }
    }

    suspend fun clear() {
        context.downloadDataStore.edit { it.clear() }
    }
}
