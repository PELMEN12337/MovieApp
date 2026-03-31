package com.example.movieapp.core.ui.navigation

sealed class Screen(val route: String) {
    object Movies : Screen("movies")
    object Favorites : Screen("favorites")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object MovieDetail : Screen("movie_detail/{movieId}") {
        fun passId(movieId: Int): String = "movie_detail/$movieId"
    }
    object Filter : Screen("filter")
}