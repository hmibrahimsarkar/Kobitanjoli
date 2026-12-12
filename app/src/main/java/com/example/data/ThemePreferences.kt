package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kobitanjoli_settings")

class ThemePreferences(private val context: Context) {

    private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
    private val KEY_DEFAULT_FONT = stringPreferencesKey("default_font")

    val darkModeFlow: Flow<Boolean?> = context.dataStore.data.map { preferences ->
        preferences[KEY_DARK_MODE]
    }

    val defaultFontFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEFAULT_FONT] ?: "Serif"
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = isDark
        }
    }

    suspend fun setDefaultFont(fontName: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DEFAULT_FONT] = fontName
        }
    }
}
