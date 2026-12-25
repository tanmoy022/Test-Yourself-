package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "test_yourself_prefs")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_ID = stringPreferencesKey("theme_id")
        val DEFAULT_WRONG_PENALTY = doublePreferencesKey("default_wrong_penalty")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeId = AppThemeId.fromKey(prefs[Keys.THEME_ID]),
            defaultWrongPenalty = prefs[Keys.DEFAULT_WRONG_PENALTY] ?: 0.25
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setTheme(themeId: AppThemeId) {
        context.settingsDataStore.edit { it[Keys.THEME_ID] = themeId.key }
    }

    suspend fun setDefaultWrongPenalty(penalty: Double) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_WRONG_PENALTY] = penalty }
    }

    suspend fun applySettings(settings: AppSettings) {
        context.settingsDataStore.edit {
            it[Keys.LANGUAGE] = settings.language.code
            it[Keys.THEME_ID] = settings.themeId.key
            it[Keys.DEFAULT_WRONG_PENALTY] = settings.defaultWrongPenalty
        }
    }
}
