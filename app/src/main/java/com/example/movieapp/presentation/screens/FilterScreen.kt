package com.example.movieapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.movieapp.presentation.FilterViewModel
import com.example.movieapp.presentation.FilterViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    navController: NavController,
    viewModel: FilterViewModel = viewModel(
        factory = FilterViewModelFactory(LocalContext.current)
    )
) {
    val genre by viewModel.genre.collectAsState()
    val minRating by viewModel.minRating.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Список доступных жанров (можно расширить или загрузить из API)
    val genreOptions = listOf(
        "боевик", "драма", "комедия", "триллер", "ужасы",
        "фантастика", "фэнтези", "детектив", "мелодрама", "приключения",
        "аниме", "биография", "вестерн", "военный", "документальный",
        "история", "криминал", "музыка", "мюзикл", "нуар",
        "семейный", "спорт", "фильм-нуар"
    )

    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Фильтры") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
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
            // Выпадающий список жанров
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = genre,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Жанр") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    genreOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                viewModel.updateGenre(option)
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Слайдер рейтинга
            Column {
                Text("Минимальный рейтинг: ${String.format("%.1f", minRating)}")
                Slider(
                    value = minRating.toFloat(),
                    onValueChange = { viewModel.updateMinRating(it.toDouble()) },
                    valueRange = 0f..10f,
                    steps = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Поиск по названию (оставляем текстовое поле)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = { Text("Название фильма") },
                placeholder = { Text("поиск по названию") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        viewModel.applyFilters()
                        navController.popBackStack()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Применить")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.resetFilters()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Сбросить")
                }
            }
        }
    }
}