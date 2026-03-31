package com.example.movieapp.presentation.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.movieapp.feature.profile.presentation.ProfileViewModel
import com.example.movieapp.feature.profile.presentation.ProfileViewModelFactory
import com.example.movieapp.core.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(LocalContext.current)
    )
) {
    val profile by viewModel.profile.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.EditProfile.route) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val avatarPainter = rememberAsyncImagePainter(
                model = if (profile.avatarPath.isNotEmpty()) {
                    File(profile.avatarPath)
                } else {
                    ImageRequest.Builder(context)
                        .data(android.R.drawable.ic_menu_camera)
                        .build()
                }
            )
            Image(
                painter = avatarPainter,
                contentDescription = "Аватар",
                modifier = Modifier
                    .size(120.dp)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = profile.fullName.ifEmpty { "Имя не указано" },
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = profile.position.ifEmpty { "Должность не указана" },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (profile.reminderTime.isNotEmpty()) {
                Text(
                    text = "Напоминание: ${profile.reminderTime}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (profile.resumeUrl.isNotEmpty()) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            downloadAndOpenResume(context, profile.resumeUrl)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Открыть резюме")
                }
            } else {
                OutlinedButton(
                    onClick = { /* можно показать сообщение */ },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                ) {
                    Text("Резюме не добавлено")
                }
            }
        }
    }
}

private suspend fun downloadAndOpenResume(context: Context, url: String) {
    try {
        val fileName = "resume_${System.currentTimeMillis()}.pdf"
        val file = File(context.cacheDir, fileName)
        withContext(Dispatchers.IO) {
            URL(url).openStream().use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
        }
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Открыть резюме"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}