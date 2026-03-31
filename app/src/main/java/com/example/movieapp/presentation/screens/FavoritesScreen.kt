package com.example.movieapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movieapp.core.data.local.AppDatabase
import com.example.movieapp.core.data.local.entity.FavoriteMovie
import com.example.movieapp.core.data.repository.FavoriteRepository
import com.example.movieapp.presentation.FavoritesViewModel
import com.example.movieapp.presentation.FavoritesViewModelFactory
import com.example.movieapp.core.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    viewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(
            FavoriteRepository(AppDatabase.getInstance(LocalContext.current))
        )
    )
) {
    val favorites by viewModel.favorites.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (favorites.isEmpty()) {
                Text(
                    text = "Нет избранных фильмов",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(favorites) { favorite ->
                        FavoriteItem(favorite = favorite) {
                            navController.navigate(Screen.MovieDetail.passId(favorite.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteItem(favorite: FavoriteMovie, onClick: () -> Unit) {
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
                Text(text = favorite.title ?: "Без названия", style = MaterialTheme.typography.titleMedium)
                Text(text = favorite.year?.toString() ?: "Год не указан", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Рейтинг: ${favorite.rating ?: 0.0}", style = MaterialTheme.typography.bodySmall)
                favorite.genres?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall)
                }
            }
            AsyncImage(
                model = favorite.posterUrl,
                contentDescription = "Постер",
                modifier = Modifier.size(80.dp),
                error = painterResource(id = android.R.drawable.ic_menu_gallery)
            )
        }
    }
}