package com.example.movieapp.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Кэш для хранения состояния бейджа (активны ли фильтры).
 * Не сохраняется долгосрочно – живёт только в памяти приложения.
 */
class BadgeStateCache {
    private val _showBadge = MutableStateFlow(false)
    val showBadge: StateFlow<Boolean> = _showBadge.asStateFlow()

    fun setBadge(show: Boolean) {
        _showBadge.value = show
    }
}