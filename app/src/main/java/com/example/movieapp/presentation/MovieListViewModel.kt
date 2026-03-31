package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.core.data.local.SettingsDataStore
import com.example.movieapp.core.data.remote.response.MovieDto
import com.example.movieapp.core.data.repository.FavoriteRepository
import com.example.movieapp.core.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovieListViewModel(
    private val repository: MovieRepository,
    private val favoriteRepository: FavoriteRepository,
    private val dataStore: SettingsDataStore,
    val badgeStateCache: BadgeStateCache   // доступен для UI
) : ViewModel() {

    private val _moviesState = MutableStateFlow<UiState<List<MovieDto>>>(UiState.Loading)
    val moviesState: StateFlow<UiState<List<MovieDto>>> = _moviesState

    private val _favoriteIds = MutableStateFlow(emptySet<Int>())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds

    private var currentPage = 1
    private var isLoadingMore = false
    private var hasMore = true
    private var currentGenre: String? = null
    private var currentMinRating: Double? = null
    private var currentSearchQuery: String? = null

    init {
        // Подписка на изменения фильтров
        viewModelScope.launch {
            dataStore.genreFlow.collect { genre ->
                currentGenre = genre
                refreshMovies()
                updateBadge()
            }
        }
        viewModelScope.launch {
            dataStore.minRatingFlow.collect { minRating ->
                currentMinRating = minRating
                refreshMovies()
                updateBadge()
            }
        }
        viewModelScope.launch {
            dataStore.searchQueryFlow.collect { searchQuery ->
                currentSearchQuery = searchQuery
                refreshMovies()
                updateBadge()
            }
        }

        // Подписка на избранное
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _favoriteIds.value = favorites.map { it.id }.toSet()
            }
        }
    }

    private fun updateBadge() {
        val hasFilters = !currentGenre.isNullOrBlank() ||
                (currentMinRating != null && currentMinRating!! > 0) ||
                !currentSearchQuery.isNullOrBlank()
        badgeStateCache.setBadge(hasFilters)
    }

    private fun refreshMovies() {
        currentPage = 1
        hasMore = true
        loadMovies(reset = true)
    }

    fun loadMovies(reset: Boolean = false) {
        if (reset) {
            currentPage = 1
            hasMore = true
            _moviesState.value = UiState.Loading
        }
        if (!hasMore || isLoadingMore) return

        isLoadingMore = true
        viewModelScope.launch {
            try {
                val newMovies = repository.getMovies(
                    page = currentPage,
                    genre = currentGenre,
                    minRating = currentMinRating,
                    searchQuery = currentSearchQuery
                )
                if (newMovies.isEmpty()) {
                    hasMore = false
                } else {
                    val currentList = if (currentPage == 1) {
                        emptyList()
                    } else {
                        (_moviesState.value as? UiState.Success<List<MovieDto>>)?.data ?: emptyList()
                    }
                    _moviesState.value = UiState.Success(currentList + newMovies)
                    currentPage++
                }
            } catch (e: Exception) {
                _moviesState.value = UiState.Error(e.message ?: "Ошибка загрузки")
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun toggleFavorite(movie: MovieDto) {
        // Мгновенное обновление UI
        val currentSet = _favoriteIds.value.toMutableSet()
        val isCurrentlyFavorite = currentSet.contains(movie.id)
        if (isCurrentlyFavorite) {
            currentSet.remove(movie.id)
        } else {
            currentSet.add(movie.id)
        }
        _favoriteIds.value = currentSet

        // Сохранение в базу
        viewModelScope.launch {
            if (isCurrentlyFavorite) {
                favoriteRepository.removeFromFavorites(movie.id)
            } else {
                favoriteRepository.addToFavorites(movie)
            }
        }
    }
}