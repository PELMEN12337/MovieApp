package com.example.movieapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MovieRepository {

    // Моковые данные для списка
    private val movies = listOf(
        Movie(
            id = 1,
            title = "Побег из Шоушенка",
            year = 1994,
            rating = 9.3,
            posterUrl = "",
            description = "Бухгалтер Энди Дюфрейн обвинён в убийстве собственной жены и её любовника. Оказавшись в тюрьме Шоушенк, он постепенно находит путь к свободе.",
            genres = listOf("Драма")
        ),
        Movie(
            id = 2,
            title = "Крёстный отец",
            year = 1972,
            rating = 9.2,
            posterUrl = "",
            description = "Криминальная сага о семье мафиози Корлеоне, в которой отец передаёт власть своему младшему сыну.",
            genres = listOf("Драма", "Криминал")
        ),
        Movie(
            id = 3,
            title = "Тёмный рыцарь",
            year = 2008,
            rating = 9.0,
            posterUrl = "",
            description = "Бэтмен вступает в противостояние с харизматичным психопатом Джокером.",
            genres = listOf("Боевик", "Драма")
        ),
        Movie(
            id = 4,
            title = "Криминальное чтиво",
            year = 1994,
            rating = 8.9,
            posterUrl = "",
            description = "Несколько историй, переплетённых между собой, рассказывают о двух гангстерах, боксёре и жене босса мафии.",
            genres = listOf("Криминал", "Драма")
        )
    )

    suspend fun getMovies(): List<Movie> {
        // Имитация задержки загрузки
        delay(500)
        return movies
    }

    suspend fun getMovieById(id: Int): Movie? {
        delay(300)
        return movies.find { it.id == id }
    }
}