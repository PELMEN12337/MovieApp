package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movieapp.core.data.remote.response.MovieDto
import com.example.movieapp.core.data.repository.MovieRepositoryImpl
import com.example.movieapp.core.data.repository.FavoriteRepository
import com.example.movieapp.core.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    private val movieId: Int,
    private val repository: MovieRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _movieState = MutableStateFlow<UiState<MovieDto>>(UiState.Loading)
    val movieState: StateFlow<UiState<MovieDto>> = _movieState

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    init {
        loadMovie()
        checkFavoriteStatus()
    }

    fun loadMovie() {   // теперь public
        viewModelScope.launch {
            _movieState.value = UiState.Loading
            try {
                val movie = repository.getMovieById(movieId)
                _movieState.value = UiState.Success(movie)
            } catch (e: Exception) {
                _movieState.value = UiState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }

    private fun checkFavoriteStatus() {
        viewModelScope.launch {
            _isFavorite.value = favoriteRepository.isFavorite(movieId)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentMovie = (_movieState.value as? UiState.Success<MovieDto>)?.data
            if (currentMovie != null) {
                if (_isFavorite.value) {
                    favoriteRepository.removeFromFavorites(movieId)
                } else {
                    favoriteRepository.addToFavorites(currentMovie)
                }
                _isFavorite.value = !_isFavorite.value
            }
        }
    }

    companion object {
        fun factory(movieId: Int, favoriteRepository: FavoriteRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MovieDetailViewModel(
                        movieId = movieId,
                        repository = MovieRepositoryImpl(),
                        favoriteRepository = favoriteRepository
                    ) as T
                }
            }
    }
}