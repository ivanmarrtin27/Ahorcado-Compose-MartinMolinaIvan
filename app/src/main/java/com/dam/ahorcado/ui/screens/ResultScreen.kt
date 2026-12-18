package com.dam.ahorcado.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.PlayedWord

@Composable
fun ResultScreen(
    playerName: String,
    score: Int,
    gameViewModel: GameViewModel,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Mismo GameViewModel que Juego: de aquí sale el resumen de palabras
    val uiState by gameViewModel.uiState.collectAsState()
    ResultScreenContent(
        playerName = playerName,
        score = score,
        playedWords = uiState.playedWords,
        onPlayAgain = onPlayAgain,
        modifier = modifier
    )
}
@Composable
fun ResultScreenContent(
    playerName: String,
    score: Int,
    playedWords: List<PlayedWord>,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shareText = stringResource(R.string.result_share_text, playerName, score)
    val shareChooser = stringResource(R.string.result_share_chooser)
    var showHeader by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        showHeader = true
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        AnimatedVisibility(
            visible = showHeader,
            enter = fadeIn() + slideInVertically { -it / 4 }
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
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(R.string.result_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.result_player, playerName),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.result_score, score),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.result_summary),
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.padding_small)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            itemsIndexed(playedWords) { index, playedWord ->
                PlayedWordItem(playedWord = playedWord, index = index)
            }
        }
        Button(
            onClick = {
                // Intent implícito para compartir la puntuación, como en Cupcake
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, shareChooser))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(stringResource(R.string.result_share))
        }

        OutlinedButton(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.result_play_again))
        }
    }
}

@Composable
private fun PlayedWordItem(
    playedWord: PlayedWord,
    index: Int,
    modifier: Modifier = Modifier
) {
    val statusColor = if (playedWord.guessed) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    R.string.result_word_item,
                    index + 1,
                    playedWord.word.uppercase()
                ),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (playedWord.guessed) {
                    stringResource(R.string.result_word_guessed)
                } else {
                    stringResource(R.string.result_word_missed)
                },
                style = MaterialTheme.typography.labelLarge,
                color = statusColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    AhorcadoTheme {
        ResultScreenContent(
            playerName = "Iván",
            score = 85,
            playedWords = listOf(
                PlayedWord(word = "perro", guessed = true),
                PlayedWord(word = "tigre", guessed = false),
                PlayedWord(word = "gato", guessed = true)
            ),
            onPlayAgain = {}
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun ResultScreenSecondaryPreview() {
    AhorcadoTheme {
        ResultScreenContent(
            playerName = "Iván",
            score = 40,
            playedWords = listOf(
                PlayedWord(word = "disco", guessed = true)
            ),
            onPlayAgain = {}
        )
    }
}
