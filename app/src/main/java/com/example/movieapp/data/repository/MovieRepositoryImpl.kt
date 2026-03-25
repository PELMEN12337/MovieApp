package com.example.movieapp.data.repository

import com.example.movieapp.data.remote.NetworkModule
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.domain.repository.MovieRepository
import java.io.IOException

class MovieRepositoryImpl : MovieRepository {
    private val apiService = NetworkModule.apiService

    override suspend fun getMovies(
        page: Int,
        genre: String?,
        minRating: Double?,
        searchQuery: String?
    ): List<MovieDto> {
        return try {
            val movies = if (!searchQuery.isNullOrBlank()) {
                val response = apiService.searchMovies(page = page, limit = 20, query = searchQuery)
                response.docs
            } else {
                val ratingRange = if (minRating != null && minRating > 0) "${minRating.toInt()}-10" else null
                val response = apiService.getMovies(
                    page = page, limit = 20,
                    genre = genre?.takeIf { it.isNotBlank() },
                    ratingRange = ratingRange
                )
                response.docs
            }
            // Фильтруем фильмы без названия
            movies.filter { !it.title.isNullOrBlank() }
        } catch (e: IOException) {
            throw IOException("Network error: ${e.message}")
        } catch (e: Exception) {
            throw Exception("Unknown error: ${e.message}")
        }
    }

    override suspend fun getMovieById(id: Int): MovieDto {
        return try {
            apiService.getMovieById(id)
        } catch (e: IOException) {
            throw IOException("Network error: ${e.message}")
        } catch (e: Exception) {
            throw Exception("Unknown error: ${e.message}")
        }
    }
}