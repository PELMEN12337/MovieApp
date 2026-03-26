package com.example.movieapp.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.movieapp.domain.models.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileOutputStream

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

class ProfileRepository(private val context: Context) {

    companion object {
        private val FULL_NAME_KEY = stringPreferencesKey("full_name")
        private val AVATAR_PATH_KEY = stringPreferencesKey("avatar_path")
        private val RESUME_URL_KEY = stringPreferencesKey("resume_url")
        private val POSITION_KEY = stringPreferencesKey("position")
    }

    val profileFlow: Flow<Profile> = context.profileDataStore.data.map { preferences ->
        Profile(
            fullName = preferences[FULL_NAME_KEY] ?: "",
            avatarPath = preferences[AVATAR_PATH_KEY] ?: "",
            resumeUrl = preferences[RESUME_URL_KEY] ?: "",
            position = preferences[POSITION_KEY] ?: ""
        )
    }

    suspend fun saveProfile(profile: Profile) {
        context.profileDataStore.edit { preferences ->
            preferences[FULL_NAME_KEY] = profile.fullName
            preferences[AVATAR_PATH_KEY] = profile.avatarPath
            preferences[RESUME_URL_KEY] = profile.resumeUrl
            preferences[POSITION_KEY] = profile.position
        }
    }

    suspend fun updateFullName(fullName: String) {
        context.profileDataStore.edit { preferences ->
            preferences[FULL_NAME_KEY] = fullName
        }
    }

    suspend fun updatePosition(position: String) {
        context.profileDataStore.edit { preferences ->
            preferences[POSITION_KEY] = position
        }
    }

    suspend fun updateResumeUrl(url: String) {
        context.profileDataStore.edit { preferences ->
            preferences[RESUME_URL_KEY] = url
        }
    }

    /**
     * Сохраняет аватарку: копирует изображение из URI во внутреннее хранилище,
     * возвращает путь к сохранённому файлу.
     */
    suspend fun saveAvatarFromUri(uri: Uri): String {
        val fileName = "avatar_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        return file.absolutePath
    }

    /**
     * Удаляет старый файл аватарки, если он существует и не является стандартным.
     */
    private fun deleteOldAvatarIfNeeded(oldPath: String) {
        if (oldPath.isNotEmpty()) {
            val oldFile = File(oldPath)
            if (oldFile.exists() && oldFile.parent == context.filesDir.absolutePath) {
                oldFile.delete()
            }
        }
    }

    suspend fun updateAvatarFromUri(uri: Uri): String {
        val oldPath = getCurrentAvatarPath()
        val newPath = saveAvatarFromUri(uri)
        // Сохраняем новый путь в DataStore
        context.profileDataStore.edit { preferences ->
            preferences[AVATAR_PATH_KEY] = newPath
        }
        // Удаляем старый файл, если он существует и отличается
        if (oldPath != newPath) {
            deleteOldAvatarIfNeeded(oldPath)
        }
        return newPath
    }

    private suspend fun getCurrentAvatarPath(): String {
        return context.profileDataStore.data.map { preferences ->
            preferences[AVATAR_PATH_KEY] ?: ""
        }.firstOrNull() ?: ""
    }
}