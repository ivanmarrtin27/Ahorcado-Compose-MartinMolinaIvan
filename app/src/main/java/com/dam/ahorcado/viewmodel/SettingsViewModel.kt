package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.WORDS_PER_GAME_FIVE
import com.dam.ahorcado.data.WORDS_PER_GAME_TEN
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel containing the settings data and methods to process the data
 */
class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(darkTheme = enabled) }
    }

    fun setWordsPerGame(words: Int) {
        val sanitized = when (words) {
            WORDS_PER_GAME_TEN -> WORDS_PER_GAME_TEN
            else -> WORDS_PER_GAME_FIVE
        }
        _uiState.update { it.copy(wordsPerGame = sanitized) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hintsEnabled = enabled) }
    }

    fun setShowCategory(enabled: Boolean) {
        _uiState.update { it.copy(showCategory = enabled) }
    }
}
