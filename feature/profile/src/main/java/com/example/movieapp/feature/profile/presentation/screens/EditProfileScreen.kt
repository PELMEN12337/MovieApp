package com.example.movieapp.presentation.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.movieapp.feature.profile.presentation.EditProfileViewModel
import com.example.movieapp.feature.profile.presentation.EditProfileViewModelFactory
import com.example.movieapp.utils.ReminderScheduler
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: EditProfileViewModel = viewModel(
        factory = EditProfileViewModelFactory(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val fullName by viewModel.fullName.collectAsState()
    val position by viewModel.position.collectAsState()
    val resumeUrl by viewModel.resumeUrl.collectAsState()
    val avatarUri by viewModel.avatarUri.collectAsState()
    val reminderTime by viewModel.reminderTime.collectAsState()

    var showImageSourceDialog by remember { mutableStateOf(false) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    // Launcher для запроса точных будильников
    val requestExactAlarmLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        // После возврата из настроек нужно снова нажать "Готово"
    }

    // Launcher для запроса разрешения на уведомления
    val requestNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // После получения разрешения сохраняем и планируем
            coroutineScope.launch {
                viewModel.saveProfile()
                val name = viewModel.fullName.value
                val time = viewModel.reminderTime.value
                ReminderScheduler.scheduleReminder(context, time, name)
                navController.popBackStack()
            }
        } else {
            navController.popBackStack()
        }
    }

    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(context.cacheDir, "JPEG_${timeStamp}_").apply {
            createNewFile()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                viewModel.saveAvatarFromUri(it)
            }
        }
    }

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoUri?.let { uri ->
                coroutineScope.launch {
                    viewModel.saveAvatarFromUri(uri)
                }
            }
        }
    }

    val requestCameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = createImageFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            photoUri = uri
            cameraLauncher.launch(uri)
        } else {
            navController.popBackStack()
        }
    }

    val requestStoragePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            galleryLauncher.launch("image/*")
        } else {
            navController.popBackStack()
        }
    }

    fun selectImageFromSource(source: String) {
        when (source) {
            "gallery" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.READ_MEDIA_IMAGES
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        galleryLauncher.launch("image/*")
                    } else {
                        requestStoragePermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                    }
                } else {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        galleryLauncher.launch("image/*")
                    } else {
                        requestStoragePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
            }
            "camera" -> {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    val file = createImageFile()
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    photoUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            // Валидация времени
                            if (reminderTime.isNotBlank() && !reminderTime.matches(Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$"))) {
                                timeError = "Неверный формат (HH:MM)"
                                return@Button
                            }
                            timeError = null

                            // Разрешение на уведомления (Android 13+)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                    requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    return@Button
                                }
                            }

                            // Разрешение на точные будильники (Android 12+)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                                if (!alarmManager.canScheduleExactAlarms()) {
                                    showPermissionDialog = true
                                    return@Button
                                }
                            }

                            // Сохранение и планирование
                            coroutineScope.launch {
                                viewModel.saveProfile()
                                val name = viewModel.fullName.value
                                val time = viewModel.reminderTime.value
                                ReminderScheduler.scheduleReminder(context, time, name)
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Text("Готово")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showImageSourceDialog = true },
                contentAlignment = Alignment.Center
            ) {
                val avatarPainter = rememberAsyncImagePainter(
                    model = if (!avatarUri.isNullOrEmpty()) {
                        File(avatarUri!!)
                    } else {
                        ImageRequest.Builder(context)
                            .data(android.R.drawable.ic_menu_camera)
                            .build()
                    }
                )
                Image(
                    painter = avatarPainter,
                    contentDescription = "Аватар",
                    modifier = Modifier.size(100.dp)
                )
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { viewModel.updateFullName(it) },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = position,
                onValueChange = { viewModel.updatePosition(it) },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = resumeUrl,
                onValueChange = { viewModel.updateResumeUrl(it) },
                label = { Text("Ссылка на резюме (PDF)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = reminderTime,
                onValueChange = {
                    viewModel.updateReminderTime(it)
                    if (it.isNotBlank() && !it.matches(Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$"))) {
                        timeError = "Неверный формат (HH:MM)"
                    } else {
                        timeError = null
                    }
                },
                label = { Text("Время любимой пары (HH:MM)") },
                placeholder = { Text("Например, 14:30") },
                trailingIcon = {
                    IconButton(onClick = {
                        val calendar = Calendar.getInstance()
                        val hour = if (reminderTime.isNotBlank()) {
                            reminderTime.split(":").getOrNull(0)?.toIntOrNull() ?: calendar.get(Calendar.HOUR_OF_DAY)
                        } else calendar.get(Calendar.HOUR_OF_DAY)
                        val minute = if (reminderTime.isNotBlank()) {
                            reminderTime.split(":").getOrNull(1)?.toIntOrNull() ?: calendar.get(Calendar.MINUTE)
                        } else calendar.get(Calendar.MINUTE)

                        android.app.TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->
                                val formatted = String.format("%02d:%02d", selectedHour, selectedMinute)
                                viewModel.updateReminderTime(formatted)
                                timeError = null
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    }) {
                        Icon(Icons.Default.Schedule, contentDescription = "Выбрать время")
                    }
                },
                isError = timeError != null,
                supportingText = {
                    if (timeError != null) {
                        Text(timeError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Выберите источник") },
            text = { Text("Откуда взять фото?") },
            confirmButton = {
                TextButton(onClick = {
                    selectImageFromSource("gallery")
                    showImageSourceDialog = false
                }) {
                    Text("Галерея")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectImageFromSource("camera")
                    showImageSourceDialog = false
                }) {
                    Text("Камера")
                }
            }
        )
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Разрешение на точные уведомления") },
            text = { Text("Для точного напоминания о паре нужно разрешение на точные будильники. Перейти в настройки?") },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    intent.data = Uri.parse("package:${context.packageName}")
                    requestExactAlarmLauncher.launch(intent)
                    showPermissionDialog = false
                }) {
                    Text("Перейти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}