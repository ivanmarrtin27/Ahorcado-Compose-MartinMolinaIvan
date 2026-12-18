package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

data class PlayedWord(
    val word: String,
    val guessed: Boolean
)

// Estado de la partida que ve la pantalla. Es inmutable: se cambia con copy()
data class GameUiState(
    val playerName: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val currentMaskedWord: String = "",
    val usedLetters: List<Char> = emptyList(),
    val wrongGuesses: Int = 0,
    val maxAttempts: Int = Difficulty.NORMAL.maxAttempts,
    val remainingAttempts: Int = Difficulty.NORMAL.maxAttempts,
    val score: Int = 0,
    val currentWordCount: Int = 1,
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,
    val playedWords: List<PlayedWord> = emptyList(),
    val isLetterAlreadyUsed: Boolean = false,
    val hintsEnabled: Boolean = true,
    val showCategory: Boolean = true,
    val isGameOver: Boolean = false,
    val showLostWordDialog: Boolean = false,
    val lostWord: String = ""
)
