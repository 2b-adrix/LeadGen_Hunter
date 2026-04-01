package com.leadgen.hunter.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val API_KEY = stringPreferencesKey("google_places_api_key")
    private val SEARCH_HISTORY = stringSetPreferencesKey("search_history")

    val apiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[API_KEY]
    }

    val searchHistory: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[SEARCH_HISTORY]?.toList() ?: emptyList()
    }

    suspend fun updateApiKey(key: String) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = key
        }
    }

    suspend fun addSearchQuery(query: String) {
        if (query.isBlank()) return
        context.dataStore.edit { preferences ->
            val currentHistory = preferences[SEARCH_HISTORY] ?: emptySet()
            // Keep only last 10 unique searches
            val newHistory = (currentHistory + query).toList().takeLast(10).toSet()
            preferences[SEARCH_HISTORY] = newHistory
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_HISTORY] = emptySet()
        }
    }
}