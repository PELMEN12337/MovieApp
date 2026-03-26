package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.repository.ProfileRepository
import com.example.movieapp.domain.models.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName.asStateFlow()

    private val _position = MutableStateFlow("")
    val position: StateFlow<String> = _position.asStateFlow()

    private val _resumeUrl = MutableStateFlow("")
    val resumeUrl: StateFlow<String> = _resumeUrl.asStateFlow()

    private val _avatarUri = MutableStateFlow<String?>(null)
    val avatarUri: StateFlow<String?> = _avatarUri.asStateFlow()

    init {
        viewModelScope.launch {
            repository.profileFlow.collect { profile ->
                _fullName.value = profile.fullName
                _position.value = profile.position
                _resumeUrl.value = profile.resumeUrl
                _avatarUri.value = profile.avatarPath.ifEmpty { null }
            }
        }
    }

    fun updateFullName(value: String) {
        _fullName.value = value
    }

    fun updatePosition(value: String) {
        _position.value = value
    }

    fun updateResumeUrl(value: String) {
        _resumeUrl.value = value
    }

    suspend fun saveAvatarFromUri(uri: android.net.Uri): String {
        val newPath = repository.saveAvatarFromUri(uri)
        _avatarUri.value = newPath
        return newPath
    }

    suspend fun saveProfile() {
        val profile = Profile(
            fullName = _fullName.value,
            avatarPath = _avatarUri.value ?: "",
            resumeUrl = _resumeUrl.value,
            position = _position.value
        )
        repository.saveProfile(profile)
    }
}