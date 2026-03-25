package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.local.SettingsDataStore
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovieListViewModel(
    private val repository: MovieRepository,
    private val dataStore: SettingsDataStore
) : ViewModel() {

    private val _moviesState = MutableStateFlow<UiState<List<MovieDto>>>(UiState.Loading)
    val moviesState: StateFlow<UiState<List<MovieDto>>> = _moviesState

    private var currentPage = 1
    private var isLoadingMore = false
    private var hasMore = true
    private var currentGenre: String? = null
    private var currentMinRating: Double? = null
    private var currentSearchQuery: String? = null

    init {
        viewModelScope.launch {
            dataStore.genreFlow.collect { genre ->
                println("🎬 MovieListViewModel получил жанр: $genre")
                currentGenre = genre
                refreshMovies()
            }
        }
        viewModelScope.launch {
            dataStore.minRatingFlow.collect { minRating ->
                println("🎬 MovieListViewModel получил рейтинг: $minRating")
                currentMinRating = minRating
                refreshMovies()
            }
        }
        viewModelScope.launch {
            dataStore.searchQueryFlow.collect { searchQuery ->
                println("🎬 MovieListViewModel получил поисковый запрос: $searchQuery")
                currentSearchQuery = searchQuery
                refreshMovies()
            }
        }
    }

    private fun refreshMovies() {
        println("🔄 refreshMovies() вызван. Фильтры: жанр=$currentGenre, рейтинг=$currentMinRating, поиск=$currentSearchQuery")
        currentPage = 1
        hasMore = true
        loadMovies(reset = true)
    }

    fun loadMovies(reset: Boolean = false) {
        if (reset) {
            currentPage = 1
            hasMore = true
            _moviesState.value = UiState.Loading
            println("📡 Загрузка начата сбросом")
        }
        if (!hasMore || isLoadingMore) return

        isLoadingMore = true
        println("📡 Загрузка страницы $currentPage с фильтрами: жанр=$currentGenre, рейтинг=$currentMinRating, поиск=$currentSearchQuery")
        viewModelScope.launch {
            try {
                val newMovies = repository.getMovies(
                    page = currentPage,
                    genre = currentGenre,
                    minRating = currentMinRating,
                    searchQuery = currentSearchQuery
                )
                println("✅ Получено фильмов: ${newMovies.size}")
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
                println("❌ Ошибка загрузки: ${e.message}")
                _moviesState.value = UiState.Error(e.message ?: "Ошибка загрузки")
            } finally {
                isLoadingMore = false
            }
        }
    }
}