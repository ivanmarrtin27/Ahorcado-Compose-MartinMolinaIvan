package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.dam.ahorcado.R
import com.dam.ahorcado.data.WORDS_PER_GAME_FIVE
import com.dam.ahorcado.data.WORDS_PER_GAME_TEN
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onDarkThemeChanged: (Boolean) -> Unit,
    onWordsPerGameChanged: (Int) -> Unit,
    onHintsEnabledChanged: (Boolean) -> Unit,
    onShowCategoryChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Text(
                    text = stringResource(R.string.settings_appearance),
                    style = MaterialTheme.typography.titleMedium
                )
                SettingsSwitchRow(
                    label = stringResource(R.string.settings_dark_theme),
                    checked = uiState.darkTheme,
                    onCheckedChange = onDarkThemeChanged
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Text(
                    text = stringResource(R.string.settings_gameplay),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.settings_words_per_game),
                    style = MaterialTheme.typography.bodyLarge
                )
                WordsPerGameOption(
                    label = stringResource(R.string.settings_words_five),
                    selected = uiState.wordsPerGame == WORDS_PER_GAME_FIVE,
                    onClick = { onWordsPerGameChanged(WORDS_PER_GAME_FIVE) }
                )
                WordsPerGameOption(
                    label = stringResource(R.string.settings_words_ten),
                    selected = uiState.wordsPerGame == WORDS_PER_GAME_TEN,
                    onClick = { onWordsPerGameChanged(WORDS_PER_GAME_TEN) }
                )
                SettingsSwitchRow(
                    label = stringResource(R.string.settings_hints),
                    checked = uiState.hintsEnabled,
                    onCheckedChange = onHintsEnabledChanged
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = uiState.showCategory,
                            onClick = { onShowCategoryChanged(!uiState.showCategory) }
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_show_category),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Checkbox(
                        checked = uiState.showCategory,
                        onCheckedChange = onShowCategoryChanged
                    )
                }
            }
        }
    }
}
@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
@Composable
private fun WordsPerGameOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AhorcadoTheme {
        SettingsScreen(
            uiState = SettingsUiState(),
            onDarkThemeChanged = {},
            onWordsPerGameChanged = {},
            onHintsEnabledChanged = {},
            onShowCategoryChanged = {}
        )
    }
}
@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        SettingsScreen(
            uiState = SettingsUiState(darkTheme = true, wordsPerGame = WORDS_PER_GAME_TEN),
            onDarkThemeChanged = {},
            onWordsPerGameChanged = {},
            onHintsEnabledChanged = {},
            onShowCategoryChanged = {}
        )
    }
}
