package com.example.movieapp.presentation.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.movieapp.data.remote.response.MovieDto
import com.example.movieapp.presentation.MovieListViewModel
import com.example.movieapp.presentation.MovieListViewModelFactory
import com.example.movieapp.presentation.Screen
import com.example.movieapp.presentation.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    navController: NavController,
    viewModel: MovieListViewModel = viewModel(
        factory = MovieListViewModelFactory(LocalContext.current)
    )
) {
    val state by viewModel.moviesState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()   // ← это обновляется мгновенно
    val listState = rememberLazyListState()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(currentBackStackEntry) {
        if (currentBackStackEntry?.destination?.route == Screen.Movies.route) {
            viewModel.loadMovies(reset = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Фильмы") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Filter.route) }) {
                        Icon(Icons.Default.FilterAlt, contentDescription = "Фильтр")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                            MovieItem(
                                movie = movie,
                                onClick = { navController.navigate(Screen.MovieDetail.passId(movie.id)) },
                                isFavorite = favoriteIds.contains(movie.id),   // ← вычисляется заново при изменении favoriteIds
                                onFavoriteClick = { viewModel.toggleFavorite(movie) }
                            )
                        }

                        // Пагинация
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
}

@Composable
fun MovieItem(
    movie: MovieDto,
    onClick: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = movie.title ?: "Без названия", style = MaterialTheme.typography.titleMedium)
                Text(text = movie.year?.toString() ?: "Год не указан", style = MaterialTheme.typography.bodyMedium)
                val rating = movie.rating?.kp ?: movie.rating?.imdb ?: 0.0
                Text(text = "Рейтинг: $rating", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.Favorite,
                    contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                    tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                )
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