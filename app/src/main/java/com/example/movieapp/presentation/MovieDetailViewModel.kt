package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.repository.MovieRepositoryImpl
import com.example.movieapp.data.remote.response.MovieDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.movieapp.presentation.UiState

class MovieDetailViewModel(private val movieId: Int) : ViewModel() {
    private val repository = MovieRepositoryImpl()

    private val _movieState = MutableStateFlow<UiState<MovieDto>>(UiState.Loading)
    val movieState: StateFlow<UiState<MovieDto>> = _movieState

    init {
        loadMovie()
    }

    fun loadMovie() {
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

    companion object {
        fun factory(movieId: Int): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MovieDetailViewModel(movieId) as T
            }
        }
    }
}