package com.example.movieapp.data.remote

import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.data.remote.response.MoviesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // Общий запрос с фильтрацией (жанр, рейтинг, сортировка)
    @GET("v1.4/movie")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: String = "-1",
        @Query("genres.name") genre: String? = null,
        @Query("rating.kp") ratingRange: String? = null
    ): MoviesResponse

    // Поиск по названию
    @GET("v1.4/movie/search")
    suspend fun searchMovies(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("query") query: String
    ): MoviesResponse

    @GET("v1.4/movie/{id}")
    suspend fun getMovieById(@Path("id") id: Int): MovieDto
}