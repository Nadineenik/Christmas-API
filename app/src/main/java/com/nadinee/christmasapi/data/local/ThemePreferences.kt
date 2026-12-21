package com.nadinee.christmasapi.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.explorerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "explorer_preferences"
)

class ThemePreferences(private val context: Context) {
    private val darkThemeKey = booleanPreferencesKey("is_dark_theme")
    private val wrapLinesKey = booleanPreferencesKey("json_wrap_lines")

    val isDarkTheme: Flow<Boolean> = context.explorerDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    val wrapLines: Flow<Boolean> = context.explorerDataStore.data.map { prefs ->
        prefs[wrapLinesKey] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
        }
    }

    suspend fun setWrapLines(enabled: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[wrapLinesKey] = enabled
        }
    }
}
