package com.example.movieapp.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "movie_filters")

class SettingsDataStore(private val context: Context) {

    companion object {
        private val GENRE_KEY = stringPreferencesKey("genre")
        private val MIN_RATING_KEY = doublePreferencesKey("min_rating")
        private val SEARCH_QUERY_KEY = stringPreferencesKey("search_query")
    }

    val genreFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[GENRE_KEY]
    }

    val minRatingFlow: Flow<Double?> = context.dataStore.data.map { preferences ->
        preferences[MIN_RATING_KEY]
    }

    val searchQueryFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SEARCH_QUERY_KEY]
    }

    suspend fun saveFilters(genre: String?, minRating: Double?, searchQuery: String?) {
        context.dataStore.edit { preferences ->
            if (genre.isNullOrBlank()) {
                preferences.remove(GENRE_KEY)
            } else {
                preferences[GENRE_KEY] = genre
            }
            if (minRating == null || minRating <= 0.0) {
                preferences.remove(MIN_RATING_KEY)
            } else {
                preferences[MIN_RATING_KEY] = minRating
            }
            if (searchQuery.isNullOrBlank()) {
                preferences.remove(SEARCH_QUERY_KEY)
            } else {
                preferences[SEARCH_QUERY_KEY] = searchQuery
            }
        }
        println("Сохранены фильтры: жанр=$genre, рейтинг=$minRating, поиск=$searchQuery")
    }

    suspend fun clearFilters() {
        context.dataStore.edit { preferences ->
            preferences.remove(GENRE_KEY)
            preferences.remove(MIN_RATING_KEY)
            preferences.remove(SEARCH_QUERY_KEY)
        }
        println("Фильтры сброшены")
    }
}