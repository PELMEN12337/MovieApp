package com.example.movieapp.core.data.repository

import com.example.movieapp.core.data.local.AppDatabase
import com.example.movieapp.core.data.local.entity.FavoriteMovie
import com.example.movieapp.core.data.remote.response.MovieDto
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val db: AppDatabase) {

    fun getAllFavorites(): Flow<List<FavoriteMovie>> = db.favoriteMovieDao().getAll()

    suspend fun addToFavorites(movie: MovieDto) {
        val favorite = FavoriteMovie.Companion.fromMovieDto(movie)
        db.favoriteMovieDao().insert(favorite)
    }

    suspend fun removeFromFavorites(movieId: Int) {
        db.favoriteMovieDao().delete(movieId)
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return db.favoriteMovieDao().isFavorite(movieId) > 0
    }
}