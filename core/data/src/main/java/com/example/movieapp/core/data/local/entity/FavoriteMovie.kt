package com.example.movieapp.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.movieapp.core.data.remote.response.MovieDto

@Entity(tableName = "favorite_movies")
data class FavoriteMovie(
    @PrimaryKey
    val id: Int,
    val title: String?,
    val year: Int?,
    val rating: Double?,
    val posterUrl: String?,
    val description: String?,
    val genres: String?   // храним как строку, объединив через запятую
) {
    companion object {
        fun fromMovieDto(movie: MovieDto): FavoriteMovie {
            return FavoriteMovie(
                id = movie.id,
                title = movie.title ?: "Без названия",
                year = movie.year,
                rating = movie.rating?.kp ?: movie.rating?.imdb,
                posterUrl = movie.poster?.previewUrl ?: movie.poster?.url,
                description = movie.description,
                genres = movie.genres?.joinToString(", ") { it.name }
            )
        }
    }
}