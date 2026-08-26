package com.podtvcast.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore by preferencesDataStore(name = "onboarding_prefs")

private val KEY_ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
private val KEY_SELECTED_GENRES = stringSetPreferencesKey("selected_genres")
private val KEY_FOLLOWED_PODCASTS = stringSetPreferencesKey("followed_podcasts")

object OnboardingPreferences {
    @Volatile
    private var instance: OnboardingPreferencesImpl? = null

    fun getInstance(context: Context): OnboardingPreferencesImpl =
        instance ?: synchronized(this) {
            instance ?: OnboardingPreferencesImpl(context.applicationContext).also { instance = it }
        }
}

class OnboardingPreferencesImpl internal constructor(private val context: Context) {

    val onboardingComplete: Flow<Boolean> =
        context.onboardingDataStore.data.map { it[KEY_ONBOARDING_COMPLETE] ?: false }

    val selectedGenres: Flow<Set<String>> =
        context.onboardingDataStore.data.map { it[KEY_SELECTED_GENRES] ?: emptySet() }

    val followedPodcasts: Flow<Set<String>> =
        context.onboardingDataStore.data.map { it[KEY_FOLLOWED_PODCASTS] ?: emptySet() }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.onboardingDataStore.edit { it[KEY_ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setSelectedGenres(genres: Set<String>) {
        context.onboardingDataStore.edit { it[KEY_SELECTED_GENRES] = genres }
    }

    suspend fun setFollowedPodcasts(ids: Set<String>) {
        context.onboardingDataStore.edit { it[KEY_FOLLOWED_PODCASTS] = ids }
    }

    suspend fun clear() {
        context.onboardingDataStore.edit { it.clear() }
    }
}
