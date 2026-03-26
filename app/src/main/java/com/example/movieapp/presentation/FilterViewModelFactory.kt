package com.example.movieapp.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.movieapp.data.local.SettingsDataStore

class FilterViewModelFactory(
    private val context: Context,
    private val badgeStateCache: BadgeStateCache
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FilterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FilterViewModel(
                dataStore = SettingsDataStore(context),
                badgeStateCache = badgeStateCache
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}