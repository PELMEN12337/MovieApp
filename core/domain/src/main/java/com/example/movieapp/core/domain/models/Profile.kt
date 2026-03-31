package com.example.movieapp.domain.models

data class Profile(
    val fullName: String,
    val avatarPath: String,
    val resumeUrl: String,
    val position: String,
    val reminderTime: String = "" // HH:mm
)