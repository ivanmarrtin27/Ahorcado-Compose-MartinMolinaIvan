package com.dam.ahorcado.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartGame: (player: String, category: Category, difficulty: Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf(Category.ANIMALES.name) }
    var selectedDifficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL.name) }
    var difficultyExpanded by remember { mutableStateOf(false) }
    val categoryEnum = Category.valueOf(selectedCategory)
    val difficultyEnum = Difficulty.valueOf(selectedDifficulty)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.home_subtitle),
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
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Text(
                    text = stringResource(R.string.home_player_section),
                    style = MaterialTheme.typography.titleMedium
                )
                PlayerNameField(
                    playerName = playerName,
                    nameError = nameError,
                    onPlayerNameChanged = {
                        playerName = it
                        if (nameError && it.isNotBlank()) {
                            nameError = false
                        }
                    }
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
                    text = stringResource(R.string.home_category_section),
                    style = MaterialTheme.typography.titleMedium
                )
                CategorySelector(
                    selectedCategory = categoryEnum,
                    onCategorySelected = { selectedCategory = it.name }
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
                    text = stringResource(R.string.home_difficulty_section),
                    style = MaterialTheme.typography.titleMedium
                )
                DifficultyDropdown(
                    selectedDifficulty = difficultyEnum,
                    expanded = difficultyExpanded,
                    onExpandedChange = { difficultyExpanded = it },
                    onDifficultySelected = {
                        selectedDifficulty = it.name
                        difficultyExpanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

        Button(
            onClick = {
                if (playerName.isBlank()) {
                    nameError = true
                } else {
                    onStartGame(playerName.trim(), categoryEnum, difficultyEnum)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = stringResource(R.string.start_game),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun PlayerNameField(
    playerName: String,
    nameError: Boolean,
    onPlayerNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = playerName,
        onValueChange = onPlayerNameChanged,
        label = { Text(stringResource(R.string.player_name_label)) },
        isError = nameError,
        supportingText = {
            AnimatedVisibility(
                visible = nameError,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(stringResource(R.string.player_name_error))
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun CategorySelector(
    selectedCategory: Category,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Category.entries.forEach { category ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelected(category) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) }
                )
                Text(
                    text = categoryLabel(category),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DifficultyDropdown(
    selectedDifficulty: Difficulty,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier
    ) {
        OutlinedTextField(
            value = difficultyLabel(selectedDifficulty),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.difficulty_label)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            Difficulty.entries.forEach { difficulty ->
                DropdownMenuItem(
                    text = { Text(difficultyLabel(difficulty)) },
                    onClick = { onDifficultySelected(difficulty) }
                )
            }
        }
    }
}

@Composable
fun categoryLabel(category: Category): String {
    return when (category) {
        Category.ANIMALES -> stringResource(R.string.category_animals)
        Category.INFORMATICA -> stringResource(R.string.category_computers)
        Category.DEPORTES -> stringResource(R.string.category_sports)
    }
}

@Composable
fun difficultyLabel(difficulty: Difficulty): String {
    return when (difficulty) {
        Difficulty.FACIL -> stringResource(R.string.difficulty_easy)
        Difficulty.NORMAL -> stringResource(R.string.difficulty_normal)
        Difficulty.DIFICIL -> stringResource(R.string.difficulty_hard)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    AhorcadoTheme {
        HomeScreen(onStartGame = { _, _, _ -> })
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        HomeScreen(onStartGame = { _, _, _ -> })
    }
}
