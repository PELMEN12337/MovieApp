package com.example.movieapp.feature.profile.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.core.domain.models.Profile
import com.example.movieapp.feature.profile.data.repository.ProfileRepository
import com.example.movieapp.feature.profile.utils.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    application: Application,
    private val repository: ProfileRepository
) : AndroidViewModel(application) {

    private val _profile = MutableStateFlow(Profile("", "", "", ""))
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    init {
        viewModelScope.launch {
            repository.profileFlow.collect { profile ->
                _profile.value = profile
                ReminderScheduler.scheduleReminder(getApplication(), profile.reminderTime, profile.fullName)
            }
        }
    }
}