package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.repository.MovieRepositoryImpl
import com.example.movieapp.data.remote.response.MovieDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.movieapp.presentation.UiState

class MovieListViewModel : ViewModel() {
    private val repository = MovieRepositoryImpl()
    private var currentPage = 1
    private var isLoadingMore = false
    private var hasMore = true

    private val _moviesState = MutableStateFlow<UiState<List<MovieDto>>>(UiState.Loading)
    val moviesState: StateFlow<UiState<List<MovieDto>>> = _moviesState

    init {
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
                val newMovies = repository.getMovies(page = currentPage)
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
}