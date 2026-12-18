package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME

data class SettingsUiState(
    val darkTheme: Boolean = false,
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,
    val hintsEnabled: Boolean = true,
    val showCategory: Boolean = true
)
