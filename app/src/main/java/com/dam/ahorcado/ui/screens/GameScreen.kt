package com.dam.ahorcado.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel

@Composable
fun GameScreen(
    gameViewModel: GameViewModel,
    playerName: String,
    category: Category,
    difficulty: Difficulty,
    onGameFinished: (player: String, score: Int) -> Unit,
    onAbandonConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    // collectAsState: al pulsar Probar cambia el UiState y esta pantalla se recompone
    val uiState by gameViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isGameOver) {
        if (uiState.isGameOver) {
            onGameFinished(uiState.playerName.ifBlank { playerName }, uiState.score)
        }
    }

    GameScreenContent(
        uiState = uiState,
        playerName = playerName,
        category = category,
        difficulty = difficulty,
        userLetter = gameViewModel.userLetter,
        onUserLetterChanged = gameViewModel::updateUserLetter,
        onTryLetter = gameViewModel::checkUserLetter,
        onHint = gameViewModel::useHint,
        onContinueAfterLostWord = gameViewModel::continueAfterLostWord,
        onAbandonConfirmed = onAbandonConfirmed,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreenContent(
    uiState: GameUiState,
    playerName: String,
    category: Category,
    difficulty: Difficulty,
    userLetter: String,
    onUserLetterChanged: (String) -> Unit,
    onTryLetter: () -> Unit,
    onHint: () -> Unit,
    onContinueAfterLostWord: () -> Unit,
    onAbandonConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }
    // El atrás del sistema abre el mismo diálogo que Abandonar
    BackHandler {
        if (showAbandonDialog) {
            showAbandonDialog = false
        } else if (!uiState.showLostWordDialog) {
            showAbandonDialog = true
        }
    }
    val remainingAttempts = uiState.remainingAttempts
    val targetProgress = if (uiState.maxAttempts == 0) {
        0f
    } else {
        remainingAttempts.toFloat() / uiState.maxAttempts.toFloat()
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 400),
        label = "attemptsProgress"
    )
    val attemptsColor by animateColorAsState(
        targetValue = when {
            remainingAttempts <= 1 -> MaterialTheme.colorScheme.error
            remainingAttempts <= uiState.maxAttempts / 2 -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 300),
        label = "attemptsColor"
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_title)) },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = { showAbandonDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showAbandonDialog = true }) {
                        Text(stringResource(R.string.game_abandon))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(R.string.game_player, playerName.ifBlank { uiState.playerName }),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            R.string.game_word_count,
                            uiState.currentWordCount,
                            uiState.wordsPerGame
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            R.string.game_difficulty,
                            difficultyLabel(difficulty)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    AnimatedContent(
                        targetState = uiState.score,
                        transitionSpec = {
                            fadeIn(tween(220)) + slideInVertically { -it / 3 } togetherWith
                                fadeOut(tween(180)) + slideOutVertically { it / 3 }
                        },
                        label = "score"
                    ) { score ->
                        Text(
                            text = stringResource(R.string.game_score, score),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    AnimatedVisibility(visible = uiState.showCategory) {
                        Text(
                            text = stringResource(
                                R.string.game_category,
                                categoryLabel(category)
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            HangmanImage(
                wrongGuesses = uiState.wrongGuesses,
                maxAttempts = uiState.maxAttempts
            )

            AnimatedContent(
                targetState = uiState.currentMaskedWord,
                transitionSpec = {
                    fadeIn(tween(250)) togetherWith fadeOut(tween(180))
                },
                label = "maskedWord"
            ) { maskedWord ->
                Text(
                    text = maskedWord,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = stringResource(R.string.game_attempts, remainingAttempts),
                style = MaterialTheme.typography.bodyLarge,
                color = attemptsColor
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            LetterGuessField(
                userLetter = userLetter,
                isError = uiState.isLetterAlreadyUsed,
                onUserLetterChanged = onUserLetterChanged,
                onTryLetter = onTryLetter,
                enabled = !uiState.showLostWordDialog && !uiState.isGameOver
            )

            Button(
                onClick = onTryLetter,
                enabled = !uiState.showLostWordDialog && !uiState.isGameOver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.game_try_letter))
            }

            AnimatedVisibility(
                visible = uiState.hintsEnabled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedButton(
                    onClick = onHint,
                    enabled = !uiState.showLostWordDialog &&
                        !uiState.isGameOver &&
                        remainingAttempts > 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.game_hint))
                }
            }

            UsedLettersRow(usedLetters = uiState.usedLetters)
        }
    }
    // Diálogo de Abandonar: también lo abre el atrás del sistema
    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(stringResource(R.string.game_abandon_title)) },
            text = { Text(stringResource(R.string.game_abandon_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        onAbandonConfirmed()
                    }
                ) {
                    Text(stringResource(R.string.game_abandon_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(stringResource(R.string.game_abandon_dismiss))
                }
            }
        )
    }
    if (uiState.showLostWordDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.game_lost_word_title)) },
            text = {
                Text(stringResource(R.string.game_lost_word_message, uiState.lostWord))
            },
            confirmButton = {
                TextButton(onClick = onContinueAfterLostWord) {
                    Text(stringResource(R.string.game_continue))
                }
            }
        )
    }
}

@Composable
private fun LetterGuessField(
    userLetter: String,
    isError: Boolean,
    onUserLetterChanged: (String) -> Unit,
    onTryLetter: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = userLetter,
        onValueChange = onUserLetterChanged,
        singleLine = true,
        enabled = enabled,
        isError = isError,
        supportingText = {
            AnimatedVisibility(
                visible = isError,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(stringResource(R.string.game_letter_already_used))
            }
        },
        label = { Text(stringResource(R.string.game_letter_label)) },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onTryLetter() }),
        modifier = modifier.fillMaxWidth()
    )
}
@Composable
private fun UsedLettersRow(
    usedLetters: List<Char>,
    modifier: Modifier = Modifier
) {
    val lettersText = if (usedLetters.isEmpty()) {
        stringResource(R.string.game_used_letters_empty)
    } else {
        usedLetters.joinToString(" ") { it.uppercaseChar().toString() }
    }
    Text(
        text = stringResource(R.string.game_used_letters, lettersText),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth()
    )
}
@Composable
private fun HangmanImage(
    wrongGuesses: Int,
    maxAttempts: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Crossfade(
            targetState = hangmanStage(wrongGuesses, maxAttempts),
            animationSpec = tween(durationMillis = 350),
            label = "hangmanImage"
        ) { stage ->
            Image(
                painter = painterResource(hangmanDrawable(stage)),
                contentDescription = stringResource(R.string.game_hangman_content_description),
                // onSurface se adapta al tema oscuro de Ajustes
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(dimensionResource(R.dimen.padding_small))
            )
        }
    }
}

private fun hangmanStage(wrongGuesses: Int, maxAttempts: Int): Int {
    if (maxAttempts <= 0) {
        return 0
    }
    return ((wrongGuesses * 8f) / maxAttempts).toInt().coerceIn(0, 8)
}

@DrawableRes
private fun hangmanDrawable(stage: Int): Int {
    return when (stage.coerceIn(0, 8)) {
        0 -> R.drawable.hangman_0
        1 -> R.drawable.hangman_1
        2 -> R.drawable.hangman_2
        3 -> R.drawable.hangman_3
        4 -> R.drawable.hangman_4
        5 -> R.drawable.hangman_5
        6 -> R.drawable.hangman_6
        7 -> R.drawable.hangman_7
        else -> R.drawable.hangman_8
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    AhorcadoTheme {
        GameScreenContent(
            uiState = GameUiState(
                playerName = "Iván",
                category = Category.ANIMALES,
                difficulty = Difficulty.NORMAL,
                currentMaskedWord = "_ E _ _ O",
                usedLetters = listOf('e', 'a'),
                wrongGuesses = 2,
                maxAttempts = 6,
                remainingAttempts = 4,
                score = 20,
                currentWordCount = 1,
                wordsPerGame = 5,
                showCategory = true,
                hintsEnabled = true
            ),
            playerName = "Iván",
            category = Category.ANIMALES,
            difficulty = Difficulty.NORMAL,
            userLetter = "",
            onUserLetterChanged = {},
            onTryLetter = {},
            onHint = {},
            onContinueAfterLostWord = {},
            onAbandonConfirmed = {}
        )
    }
}
@Preview(showBackground = true, locale = "en")
@Composable
private fun GameScreenEnglishPreview() {
    AhorcadoTheme {
        GameScreenContent(
            uiState = GameUiState(
                currentMaskedWord = "_ A _",
                usedLetters = listOf('a'),
                wrongGuesses = 1,
                maxAttempts = 8,
                remainingAttempts = 7,
                score = 0,
                currentWordCount = 1,
                wordsPerGame = 5,
                hintsEnabled = true
            ),
            playerName = "Ivan",
            category = Category.ANIMALES,
            difficulty = Difficulty.FACIL,
            userLetter = "",
            onUserLetterChanged = {},
            onTryLetter = {},
            onHint = {},
            onContinueAfterLostWord = {},
            onAbandonConfirmed = {}
        )
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GameScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        GameScreenContent(
            uiState = GameUiState(
                currentMaskedWord = "G A T O",
                wrongGuesses = 1,
                maxAttempts = 4,
                remainingAttempts = 3,
                score = 40,
                currentWordCount = 2,
                wordsPerGame = 5,
                hintsEnabled = false
            ),
            playerName = "Iván",
            category = Category.DEPORTES,
            difficulty = Difficulty.DIFICIL,
            userLetter = "x",
            onUserLetterChanged = {},
            onTryLetter = {},
            onHint = {},
            onContinueAfterLostWord = {},
            onAbandonConfirmed = {}
        )
    }
}
