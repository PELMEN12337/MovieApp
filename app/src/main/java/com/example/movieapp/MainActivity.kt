package com.example.movieapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.example.movieapp.presentation.*
import com.example.movieapp.presentation.screens.*
import com.example.movieapp.ui.theme.MovieAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val badgeStateCache = BadgeStateCache()
        setContent {
            MovieAppTheme {
                MovieApp(badgeStateCache)
            }
        }
    }
}

@Composable
fun MovieApp(badgeStateCache: BadgeStateCache) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem(Screen.Movies.route, "Фильмы", Icons.Default.Movie),
        BottomNavItem(Screen.Favorites.route, "Избранное", Icons.Default.Favorite),
        BottomNavItem(Screen.Profile.route, "Профиль", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            BottomNavigationBar(items, navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Movies.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Movies.route) {
                // Явно указываем тип ViewModel
                val movieListViewModel: MovieListViewModel = viewModel(
                    factory = MovieListViewModelFactory(LocalContext.current, badgeStateCache)
                )
                MovieListScreen(navController, movieListViewModel)
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(navController)
            }
            composable(Screen.Filter.route) {
                // Явно указываем тип ViewModel
                val filterViewModel: FilterViewModel = viewModel(
                    factory = FilterViewModelFactory(LocalContext.current, badgeStateCache)
                )
                FilterScreen(navController, filterViewModel)
            }
            composable(Screen.MovieDetail.route) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getString("movieId")?.toIntOrNull() ?: 0
                MovieDetailScreen(navController, movieId)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(navController)
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(navController)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(items: List<BottomNavItem>, navController: NavController) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

data class BottomNavItem(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)