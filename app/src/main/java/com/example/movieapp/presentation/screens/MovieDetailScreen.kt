package com.example.movieapp.presentation.screens

import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieapp.presentation.MovieDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: Int,
    viewModel: MovieDetailViewModel = viewModel(factory = MovieDetailViewModel.factory(movieId))
) {
    val movie by viewModel.movie.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали фильма") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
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
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (movie != null) {
                MovieDetailContent(movie!!)
            } else {
                Text("Фильм не найден", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun MovieDetailContent(movie: com.example.movieapp.data.Movie) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (poster, title, year, rating, genres, description) = createRefs()

        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(movie.posterUrl.ifEmpty { "https://via.placeholder.com/200x300?text=No+Poster" })
                .crossfade(true)
                .build(),
            contentDescription = "Постер фильма",
            modifier = Modifier
                .size(150.dp, 200.dp)
                .constrainAs(poster) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                }
        )

        Text(
            text = movie.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(poster.top)
                start.linkTo(poster.end, margin = 16.dp)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = "Год: ${movie.year}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(year) {
                top.linkTo(title.bottom, margin = 8.dp)
                start.linkTo(title.start)
            }
        )

        Text(
            text = "Рейтинг: ${movie.rating}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(rating) {
                top.linkTo(year.bottom, margin = 4.dp)
                start.linkTo(year.start)
            }
        )

        Text(
            text = "Жанры: ${movie.genres.joinToString(", ")}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(genres) {
                top.linkTo(rating.bottom, margin = 8.dp)
                start.linkTo(rating.start)
            }
        )

        Text(
            text = movie.description,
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