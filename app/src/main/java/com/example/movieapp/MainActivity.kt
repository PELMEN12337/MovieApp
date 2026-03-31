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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.movieapp.core.ui.navigation.Screen
import com.example.movieapp.core.ui.theme.MovieAppTheme
import com.example.movieapp.feature.profile.presentation.EditProfileViewModel
import com.example.movieapp.feature.profile.presentation.EditProfileViewModelFactory
import com.example.movieapp.feature.profile.presentation.ProfileViewModel
import com.example.movieapp.feature.profile.presentation.ProfileViewModelFactory
import com.example.movieapp.feature.profile.presentation.screens.EditProfileScreen
import com.example.movieapp.feature.profile.presentation.screens.ProfileScreen
import com.example.movieapp.presentation.*
import com.example.movieapp.presentation.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val badgeStateCache = BadgeStateCache()
        setContent {
            MovieAppTheme {
                MovieApp(application, badgeStateCache)
            }
        }
    }
}

@Composable
fun MovieApp(application: android.app.Application, badgeStateCache: BadgeStateCache) {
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
                val movieListViewModel: MovieListViewModel = viewModel(
                    factory = MovieListViewModelFactory(application, badgeStateCache)
                )
                MovieListScreen(navController, movieListViewModel)
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(navController)
            }
            composable(Screen.Profile.route) {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModelFactory(application)
                )
                ProfileScreen(navController, profileViewModel)
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(navController)
            }
            composable(Screen.Filter.route) {
                val filterViewModel: FilterViewModel = viewModel(
                    factory = FilterViewModelFactory(application)
                )
                FilterScreen(navController, filterViewModel)
            }
            composable(Screen.MovieDetail.route) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getString("movieId")?.toIntOrNull() ?: 0
                MovieDetailScreen(navController, movieId)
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