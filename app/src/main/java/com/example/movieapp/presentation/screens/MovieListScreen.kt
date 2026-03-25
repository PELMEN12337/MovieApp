package com.example.movieapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.presentation.MovieListViewModel
import com.example.movieapp.presentation.Screen
import com.example.movieapp.presentation.UiState

@Composable
fun MovieListScreen(
    navController: NavController,
    viewModel: MovieListViewModel = viewModel()
) {
    val state by viewModel.moviesState.collectAsState()
    val listState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (state) {
            is UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is UiState.Success -> {
                val movies = (state as UiState.Success<List<MovieDto>>).data
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies) { movie ->
                        MovieItem(movie = movie) {
                            navController.navigate(Screen.MovieDetail.passId(movie.id))
                        }
                    }

                    // Индикатор загрузки следующей страницы
                    if (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index == movies.size - 1) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                LaunchedEffect(Unit) {
                                    viewModel.loadMovies()
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(text = (state as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadMovies(reset = true) }) {
                        Text("Повторить")
                    }
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: MovieDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = movie.title ?: "Без названия", style = MaterialTheme.typography.titleMedium)
                Text(text = movie.year?.toString() ?: "Год не указан", style = MaterialTheme.typography.bodyMedium)
                val rating = movie.rating?.kp ?: movie.rating?.imdb ?: 0.0
                Text(text = "Рейтинг: $rating", style = MaterialTheme.typography.bodySmall)
            }
            AsyncImage(
                model = movie.poster?.previewUrl ?: movie.poster?.url,
                contentDescription = "Постер",
                modifier = Modifier.size(80.dp),
                error = painterResource(id = android.R.drawable.ic_menu_gallery)
            )
        }
    }
}