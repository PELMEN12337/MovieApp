package com.example.movieapp.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.movieapp.core.data.local.AppDatabase
import com.example.movieapp.core.data.local.SettingsDataStore
import com.example.movieapp.core.data.repository.FavoriteRepository
import com.example.movieapp.core.data.repository.MovieRepositoryImpl

class MovieListViewModelFactory(
    private val context: Context,
    private val badgeStateCache: BadgeStateCache
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MovieListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MovieListViewModel(
                repository = MovieRepositoryImpl(),
                favoriteRepository = FavoriteRepository(AppDatabase.getInstance(context)),
                dataStore = SettingsDataStore(context),
                badgeStateCache = badgeStateCache
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}