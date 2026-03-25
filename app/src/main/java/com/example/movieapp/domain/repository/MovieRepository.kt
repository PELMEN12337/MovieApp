package com.example.movieapp.domain.repository

import com.example.movieapp.data.remote.response.MovieDto

interface MovieRepository {
    suspend fun getMovies(
        page: Int,
        genre: String?,
        minRating: Double?,
        searchQuery: String?
    ): List<MovieDto>
    suspend fun getMovieById(id: Int): MovieDto
}