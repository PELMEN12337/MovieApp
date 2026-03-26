package com.example.movieapp.domain.models

data class Profile(
    val fullName: String,
    val avatarPath: String, // путь к файлу аватарки во внутреннем хранилище
    val resumeUrl: String,
    val position: String
)