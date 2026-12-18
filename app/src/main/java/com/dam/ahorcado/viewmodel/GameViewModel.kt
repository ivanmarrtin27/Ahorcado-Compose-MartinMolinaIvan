package com.dam.ahorcado.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.HINT_BONUS_PER_REMAINING_ATTEMPT
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel containing the app data and methods to process the data
 */
class GameViewModel : ViewModel() {

    // Game UI state
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    var userLetter by mutableStateOf("")
        private set

    // Set of words used in the game
    private var usedWords: MutableSet<String> = mutableSetOf()
    private var currentWord: String = ""

    /*
     * Update the user's letter
     */
    fun updateUserLetter(letter: String) {
        val sanitized = letter
            .filter { it.isLetter() }
            .take(1)
            .lowercase()
        userLetter = sanitized
        if (_uiState.value.isLetterAlreadyUsed) {
            _uiState.update { it.copy(isLetterAlreadyUsed = false) }
        }
    }

    /*
     * Starts the game only if there is no match in progress with the same arguments.
     * This keeps the current word, letters and score when the screen rotates.
     */
    fun ensureGameStarted(
        playerName: String,
        category: Category,
        difficulty: Difficulty,
        wordsPerGame: Int,
        hintsEnabled: Boolean,
        showCategory: Boolean
    ) {
        val state = _uiState.value
        val sameGame = state.playerName == playerName &&
            state.category == category &&
            state.difficulty == difficulty &&
            currentWord.isNotEmpty()
        if (sameGame) {
            return
        }
        startGame(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            wordsPerGame = wordsPerGame,
            hintsEnabled = hintsEnabled,
            showCategory = showCategory
        )
    }

    fun startGame(
        playerName: String,
        category: Category,
        difficulty: Difficulty,
        wordsPerGame: Int,
        hintsEnabled: Boolean,
        showCategory: Boolean
    ) {
        usedWords.clear()
        userLetter = ""
        currentWord = pickRandomWord(category)
        _uiState.value = GameUiState(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            currentMaskedWord = maskWord(currentWord, emptySet()),
            usedLetters = emptyList(),
            wrongGuesses = 0,
            maxAttempts = difficulty.maxAttempts,
            remainingAttempts = difficulty.maxAttempts,
            score = 0,
            currentWordCount = 1,
            wordsPerGame = wordsPerGame,
            playedWords = emptyList(),
            isLetterAlreadyUsed = false,
            hintsEnabled = hintsEnabled,
            showCategory = showCategory,
            isGameOver = false,
            showLostWordDialog = false,
            lostWord = ""
        )
    }

    /*
     * Checks if the user's letter is in the word.
     * Increases the score accordingly.
     */
    fun checkUserLetter() {
        val letterText = userLetter.trim()
        if (letterText.isEmpty()) {
            return
        }
        val letter = letterText[0]
        val state = _uiState.value
        if (state.showLostWordDialog || state.isGameOver) {
            return
        }
        if (state.usedLetters.contains(letter)) {
            _uiState.update { it.copy(isLetterAlreadyUsed = true) }
            return
        }

        val isCorrect = currentWord.contains(letter)
        val wrongGuesses = if (isCorrect) {
            state.wrongGuesses
        } else {
            state.wrongGuesses + 1
        }
        applyLetter(letter, wrongGuesses)
    }

    /*
     * Reveals one remaining letter and subtracts one attempt.
     */
    fun useHint() {
        val state = _uiState.value
        if (!state.hintsEnabled || state.showLostWordDialog || state.isGameOver) {
            return
        }
        if (state.wrongGuesses >= state.maxAttempts) {
            return
        }
        val remainingLetters = currentWord
            .toSet()
            .filter { it !in state.usedLetters }
        if (remainingLetters.isEmpty()) {
            return
        }
        val hintLetter = remainingLetters.random()
        applyLetter(hintLetter, state.wrongGuesses + 1)
    }

    fun continueAfterLostWord() {
        val state = _uiState.value
        if (!state.showLostWordDialog) {
            return
        }
        finishCurrentWord(
            guessed = false,
            score = state.score,
            usedLetters = state.usedLetters,
            wrongGuesses = state.wrongGuesses,
            maskedWord = state.lostWord
        )
    }

    /*
     * Re-initializes the game data to restart the game.
     */
    fun resetGame() {
        usedWords.clear()
        userLetter = ""
        currentWord = ""
        _uiState.value = GameUiState()
    }

    private fun applyLetter(letter: Char, wrongGuesses: Int) {
        val state = _uiState.value
        val updatedLetters = state.usedLetters + letter
        val masked = maskWord(currentWord, updatedLetters.toSet())
        val remainingAttempts = (state.maxAttempts - wrongGuesses).coerceAtLeast(0)
        userLetter = ""

        when {
            !masked.contains('_') -> {
                val gained = SCORE_INCREASE + (remainingAttempts * HINT_BONUS_PER_REMAINING_ATTEMPT)
                finishCurrentWord(
                    guessed = true,
                    score = state.score + gained,
                    usedLetters = updatedLetters,
                    wrongGuesses = wrongGuesses,
                    maskedWord = masked
                )
            }

            wrongGuesses >= state.maxAttempts -> {
                _uiState.update {
                    it.copy(
                        usedLetters = updatedLetters,
                        wrongGuesses = wrongGuesses,
                        remainingAttempts = 0,
                        currentMaskedWord = currentWord,
                        isLetterAlreadyUsed = false,
                        showLostWordDialog = true,
                        lostWord = currentWord
                    )
                }
            }

            else -> {
                _uiState.update {
                    it.copy(
                        usedLetters = updatedLetters,
                        wrongGuesses = wrongGuesses,
                        remainingAttempts = remainingAttempts,
                        currentMaskedWord = masked,
                        isLetterAlreadyUsed = false
                    )
                }
            }
        }
    }

    private fun finishCurrentWord(
        guessed: Boolean,
        score: Int,
        usedLetters: List<Char>,
        wrongGuesses: Int,
        maskedWord: String
    ) {
        val state = _uiState.value
        val playedWords = state.playedWords + PlayedWord(word = currentWord, guessed = guessed)
        if (playedWords.size >= state.wordsPerGame) {
            _uiState.update {
                it.copy(
                    score = score,
                    usedLetters = usedLetters,
                    wrongGuesses = wrongGuesses,
                    remainingAttempts = (it.maxAttempts - wrongGuesses).coerceAtLeast(0),
                    currentMaskedWord = maskedWord,
                    playedWords = playedWords,
                    isLetterAlreadyUsed = false,
                    showLostWordDialog = false,
                    lostWord = "",
                    isGameOver = true
                )
            }
        } else {
            currentWord = pickRandomWord(state.category)
            _uiState.update {
                it.copy(
                    score = score,
                    usedLetters = emptyList(),
                    wrongGuesses = 0,
                    remainingAttempts = it.maxAttempts,
                    currentMaskedWord = maskWord(currentWord, emptySet()),
                    currentWordCount = it.currentWordCount.inc(),
                    playedWords = playedWords,
                    isLetterAlreadyUsed = false,
                    showLostWordDialog = false,
                    lostWord = ""
                )
            }
        }
    }

    private fun pickRandomWord(category: Category): String {
        val words = wordsFor(category)
        // Continue picking up a new random word until you get one that hasn't been used before
        currentWord = words.random()
        return if (usedWords.contains(currentWord)) {
            pickRandomWord(category)
        } else {
            usedWords.add(currentWord)
            currentWord
        }
    }

    private fun wordsFor(category: Category): Set<String> {
        return when (category) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }
    }

    private fun maskWord(word: String, revealedLetters: Set<Char>): String {
        return word.map { char ->
            if (char in revealedLetters) {
                char.uppercaseChar()
            } else {
                '_'
            }
        }.joinToString(" ")
    }
}
