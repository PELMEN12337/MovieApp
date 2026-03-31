package com.example.movieapp.data.remote.response

import com.squareup.moshi.Json

data class MovieDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val title: String?,        // может отсутствовать
    @Json(name = "year") val year: Int?,            // может отсутствовать
    @Json(name = "rating") val rating: RatingDto?,
    @Json(name = "poster") val poster: PosterDto?,
    @Json(name = "description") val description: String?,
    @Json(name = "genres") val genres: List<GenreDto>?
)

data class RatingDto(
    @Json(name = "kp") val kp: Double?,
    @Json(name = "imdb") val imdb: Double?
)

data class PosterDto(
    @Json(name = "url") val url: String?,
    @Json(name = "previewUrl") val previewUrl: String?
)

data class GenreDto(
    @Json(name = "name") val name: String
)

data class MoviesResponse(
    @Json(name = "docs") val docs: List<MovieDto>,
    @Json(name = "total") val total: Int,
    @Json(name = "page") val page: Int
)