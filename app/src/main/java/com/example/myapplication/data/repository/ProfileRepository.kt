package com.example.myapplication.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepository(private val context: Context) {
    private val Context.dataStore by preferencesDataStore(name = "profile")

    private object Keys {
        val FULL_NAME: Preferences.Key<String> = stringPreferencesKey("full_name")
        val AVATAR_URI: Preferences.Key<String> = stringPreferencesKey("avatar_uri")
        val RESUME_URL: Preferences.Key<String> = stringPreferencesKey("resume_url")
        val POSITION: Preferences.Key<String> = stringPreferencesKey("position")
        val FAVORITE_PAIR_TIME: Preferences.Key<String> = stringPreferencesKey("favorite_pair_time")
    }

    val profile: Flow<Profile> = context.dataStore.data.map { prefs ->
        Profile(
            fullName = prefs[Keys.FULL_NAME] ?: "",
            avatarUri = prefs[Keys.AVATAR_URI] ?: "",
            resumeUrl = prefs[Keys.RESUME_URL] ?: "",
            position = prefs[Keys.POSITION] ?: "",
            favoritePairTime = prefs[Keys.FAVORITE_PAIR_TIME] ?: ""
        )
    }

    suspend fun updateProfile(profile: Profile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FULL_NAME] = profile.fullName
            prefs[Keys.AVATAR_URI] = profile.avatarUri
            prefs[Keys.RESUME_URL] = profile.resumeUrl
            prefs[Keys.POSITION] = profile.position
            prefs[Keys.FAVORITE_PAIR_TIME] = profile.favoritePairTime
        }
    }
}

