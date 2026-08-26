package com.podtvcast.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")

private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")

object ThemePreferences {

    @Volatile
    private var instance: ThemePreferencesImpl? = null

    fun getInstance(context: Context): ThemePreferencesImpl =
        instance ?: synchronized(this) {
            instance ?: ThemePreferencesImpl(context.applicationContext).also { instance = it }
        }
}

class ThemePreferencesImpl internal constructor(private val context: Context) {

    val themeMode: Flow<ThemeMode> = context.themeDataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE]?.let { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw }
        } ?: ThemeMode.DARK
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun clear() {
        context.themeDataStore.edit { it.clear() }
    }
}
