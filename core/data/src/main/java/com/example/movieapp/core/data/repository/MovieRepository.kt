package com.example.movieapp.core.data.repository

import com.example.movieapp.core.data.remote.response.MovieDto

interface MovieRepository {
    suspend fun getMovies(
        page: Int,
        genre: String?,
        minRating: Double?,
        searchQuery: String?
    ): List<MovieDto>
    suspend fun getMovieById(id: Int): MovieDto
}