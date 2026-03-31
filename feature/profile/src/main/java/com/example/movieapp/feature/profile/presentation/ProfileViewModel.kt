package com.example.movieapp.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.feature.profile.data.repository.ProfileRepository
import com.example.movieapp.core.domain.models.Profile
import com.example.movieapp.utils.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val context: Context
) : ViewModel() {

    private val _profile = MutableStateFlow(Profile("", "", "", ""))
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    init {
        viewModelScope.launch {
            repository.profileFlow.collect { profile ->
                _profile.value = profile
                ReminderScheduler.scheduleReminder(context, profile.reminderTime, profile.fullName)
            }
        }
    }
}