package com.example.movieapp.data.remote

import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.data.remote.response.MoviesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("v1.4/movie")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: String = "-1" // -1 = desc
    ): MoviesResponse

    @GET("v1.4/movie/{id}")
    suspend fun getMovieById(@Path("id") id: Int): MovieDto
}