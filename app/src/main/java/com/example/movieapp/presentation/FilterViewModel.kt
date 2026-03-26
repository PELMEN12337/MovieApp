package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.local.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilterViewModel(
    private val dataStore: SettingsDataStore,
    private val badgeStateCache: BadgeStateCache
) : ViewModel() {

    private val _genre = MutableStateFlow("")
    val genre: StateFlow<String> = _genre.asStateFlow()

    private val _minRating = MutableStateFlow(0.0)
    val minRating: StateFlow<Double> = _minRating.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.genreFlow.collect { savedGenre ->
                _genre.value = savedGenre ?: ""
            }
        }
        viewModelScope.launch {
            dataStore.minRatingFlow.collect { savedRating ->
                _minRating.value = savedRating ?: 0.0
            }
        }
        viewModelScope.launch {
            dataStore.searchQueryFlow.collect { savedQuery ->
                _searchQuery.value = savedQuery ?: ""
            }
        }
    }

    fun updateGenre(genre: String) {
        _genre.value = genre
    }

    fun updateMinRating(rating: Double) {
        _minRating.value = rating
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun applyFilters() {
        viewModelScope.launch {
            dataStore.saveFilters(
                genre = _genre.value.takeIf { it.isNotBlank() },
                minRating = _minRating.value.takeIf { it > 0 },
                searchQuery = _searchQuery.value.takeIf { it.isNotBlank() }
            )
            // Бейдж обновится автоматически через подписку в MovieListViewModel
        }
    }

    fun resetFilters() {
        viewModelScope.launch {
            dataStore.clearFilters()
            _genre.value = ""
            _minRating.value = 0.0
            _searchQuery.value = ""
            // Бейдж обновится автоматически
        }
    }
}