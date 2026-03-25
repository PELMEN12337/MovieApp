package com.example.movieapp.data.repository

import com.example.movieapp.data.remote.NetworkModule
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.domain.repository.MovieRepository
import java.io.IOException

class MovieRepositoryImpl : MovieRepository {
    private val apiService = NetworkModule.apiService

    override suspend fun getMovies(page: Int): List<MovieDto> {
        return try {
            val response = apiService.getMovies(page = page, limit = 50)
            response.docs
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