package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_settings")

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val selectedProvider: VideoProviderType = VideoProviderType.UNIFIED_CINEMA_GATEWAY,
    val backendBaseUrl: String = "",
    val defaultDurationSeconds: Int = 30,
    val defaultQuality: VideoQuality = VideoQuality.P720,
    val defaultAspectRatio: VideoAspectRatio = VideoAspectRatio.RATIO_9_16
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val PROVIDER = stringPreferencesKey("provider_id")
        val BACKEND_URL = stringPreferencesKey("backend_base_url")
        val DEFAULT_DURATION = intPreferencesKey("default_duration_seconds")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect_ratio")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            selectedProvider = VideoProviderType.fromId(prefs[Keys.PROVIDER]),
            backendBaseUrl = prefs[Keys.BACKEND_URL] ?: "",
            defaultDurationSeconds = prefs[Keys.DEFAULT_DURATION] ?: 30,
            defaultQuality = VideoQuality.fromLabel(prefs[Keys.DEFAULT_QUALITY]),
            defaultAspectRatio = VideoAspectRatio.fromLabel(prefs[Keys.DEFAULT_ASPECT])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setProvider(provider: VideoProviderType) {
        context.dataStore.edit { it[Keys.PROVIDER] = provider.id }
    }

    suspend fun setBackendBaseUrl(url: String) {
        context.dataStore.edit { it[Keys.BACKEND_URL] = url.trim() }
    }

    suspend fun setDefaultDuration(seconds: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_DURATION] = seconds }
    }

    suspend fun setDefaultQuality(quality: VideoQuality) {
        context.dataStore.edit { it[Keys.DEFAULT_QUALITY] = quality.label }
    }

    suspend fun setDefaultAspectRatio(aspectRatio: VideoAspectRatio) {
        context.dataStore.edit { it[Keys.DEFAULT_ASPECT] = aspectRatio.label }
    }
}
