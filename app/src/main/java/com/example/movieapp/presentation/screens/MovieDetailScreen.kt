package com.example.movieapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieapp.data.local.AppDatabase
import com.example.movieapp.data.repository.FavoriteRepository
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.presentation.MovieDetailViewModel
import com.example.movieapp.presentation.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: Int,
    viewModel: MovieDetailViewModel = viewModel(
        factory = MovieDetailViewModel.factory(
            movieId,
            FavoriteRepository(AppDatabase.getInstance(LocalContext.current))
        )
    )
) {
    val state by viewModel.movieState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали фильма") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.Favorite,
                            contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UiState.Success -> {
                    val movie = (state as UiState.Success<MovieDto>).data
                    MovieDetailContent(movie)
                }
                is UiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(text = (state as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadMovie() }) {
                            Text("Повторить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovieDetailContent(movie: MovieDto) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (poster, title, year, rating, genres, description) = createRefs()

        AsyncImage(
            model = movie.poster?.url ?: movie.poster?.previewUrl,
            contentDescription = "Постер фильма",
            modifier = Modifier
                .size(150.dp, 200.dp)
                .constrainAs(poster) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                },
            error = painterResource(id = android.R.drawable.ic_menu_gallery)
        )

        Text(
            text = movie.title ?: "Без названия",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(poster.top)
                start.linkTo(poster.end, margin = 16.dp)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = "Год: ${movie.year?.toString() ?: "не указан"}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(year) {
                top.linkTo(title.bottom, margin = 8.dp)
                start.linkTo(title.start)
            }
        )

        val ratingValue = movie.rating?.kp ?: movie.rating?.imdb ?: 0.0
        Text(
            text = "Рейтинг: $ratingValue",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(rating) {
                top.linkTo(year.bottom, margin = 4.dp)
                start.linkTo(year.start)
            }
        )

        val genresText = movie.genres?.joinToString(", ") { genre -> genre.name } ?: "Не указаны"
        Text(
            text = "Жанры: $genresText",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(genres) {
                top.linkTo(rating.bottom, margin = 8.dp)
                start.linkTo(rating.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = movie.description ?: "Описание отсутствует",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.constrainAs(description) {
                top.linkTo(genres.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}