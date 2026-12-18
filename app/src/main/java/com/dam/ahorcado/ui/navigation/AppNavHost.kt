package com.dam.ahorcado.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun AhorcadoApp(
    settingsViewModel: SettingsViewModel = viewModel(),
    // Un solo GameViewModel para Juego y Resultado: así Resultado lee el resumen sin pasarlo por la ruta
    gameViewModel: GameViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute == AhorcadoDestinations.HOME ||
        currentRoute == AhorcadoDestinations.SETTINGS
    val isGameScreen = currentRoute == AhorcadoDestinations.GAME
    val canNavigateBack = navController.previousBackStackEntry != null &&
        currentRoute != AhorcadoDestinations.HOME &&
        currentRoute != AhorcadoDestinations.SETTINGS

    Scaffold(
        topBar = {
            if (!isGameScreen) {
                AhorcadoTopAppBar(
                    currentRoute = currentRoute,
                    canNavigateBack = canNavigateBack,
                    navigateUp = { navController.navigateUp() }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                AhorcadoBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            settingsUiState = settingsUiState,
            settingsViewModel = settingsViewModel,
            gameViewModel = gameViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsUiState: SettingsUiState,
    settingsViewModel: SettingsViewModel,
    gameViewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AhorcadoDestinations.HOME,
        modifier = modifier
    ) {
        composable(AhorcadoDestinations.HOME) {
            HomeScreen(
                onStartGame = { player, category, difficulty ->
                    gameViewModel.startGame(
                        playerName = player,
                        category = category,
                        difficulty = difficulty,
                        wordsPerGame = settingsUiState.wordsPerGame,
                        hintsEnabled = settingsUiState.hintsEnabled,
                        showCategory = settingsUiState.showCategory
                    )
                    navController.navigate(
                        AhorcadoDestinations.gameRoute(
                            player = Uri.encode(player),
                            category = category.name,
                            difficulty = difficulty.name
                        )
                    )
                }
            )
        }
        composable(AhorcadoDestinations.SETTINGS) {
            SettingsScreen(
                uiState = settingsUiState,
                onDarkThemeChanged = settingsViewModel::setDarkTheme,
                onWordsPerGameChanged = settingsViewModel::setWordsPerGame,
                onHintsEnabledChanged = settingsViewModel::setHintsEnabled,
                onShowCategoryChanged = settingsViewModel::setShowCategory
            )
        }
        composable(
            route = AhorcadoDestinations.GAME,
            arguments = listOf(
                navArgument(AhorcadoDestinations.ARG_PLAYER) { type = NavType.StringType },
                navArgument(AhorcadoDestinations.ARG_CATEGORY) { type = NavType.StringType },
                navArgument(AhorcadoDestinations.ARG_DIFFICULTY) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            // Argumentos de la ruta juego/{jugador}/{categoria}/{dificultad}
            val player = Uri.decode(
                backStackEntry.arguments?.getString(AhorcadoDestinations.ARG_PLAYER).orEmpty()
            )
            val category = Category.entries.find {
                it.name == backStackEntry.arguments?.getString(AhorcadoDestinations.ARG_CATEGORY)
            } ?: Category.ANIMALES
            val difficulty = Difficulty.entries.find {
                it.name == backStackEntry.arguments?.getString(AhorcadoDestinations.ARG_DIFFICULTY)
            } ?: Difficulty.NORMAL
            LaunchedEffect(player, category, difficulty) {
                gameViewModel.ensureGameStarted(
                    playerName = player,
                    category = category,
                    difficulty = difficulty,
                    wordsPerGame = settingsUiState.wordsPerGame,
                    hintsEnabled = settingsUiState.hintsEnabled,
                    showCategory = settingsUiState.showCategory
                )
            }
            GameScreen(
                gameViewModel = gameViewModel,
                playerName = player,
                category = category,
                difficulty = difficulty,
                onGameFinished = { finishedPlayer, score ->
                    // A Resultado van el jugador y la puntuación; el resumen sigue en el ViewModel
                    navController.navigate(
                        AhorcadoDestinations.resultRoute(
                            player = Uri.encode(finishedPlayer),
                            score = score
                        )
                    ) {
                        popUpTo(AhorcadoDestinations.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onAbandonConfirmed = {
                    gameViewModel.resetGame()
                    navController.popBackStack(AhorcadoDestinations.HOME, inclusive = false)
                }
            )
        }
        composable(
            route = AhorcadoDestinations.RESULT,
            arguments = listOf(
                navArgument(AhorcadoDestinations.ARG_PLAYER) { type = NavType.StringType },
                navArgument(AhorcadoDestinations.ARG_SCORE) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            // Argumentos de la ruta resultado/{jugador}/{puntuacion}
            val player = Uri.decode(
                backStackEntry.arguments?.getString(AhorcadoDestinations.ARG_PLAYER).orEmpty()
            )
            val score = backStackEntry.arguments?.getInt(AhorcadoDestinations.ARG_SCORE) ?: 0
            ResultScreen(
                playerName = player,
                score = score,
                gameViewModel = gameViewModel,
                onPlayAgain = {
                    gameViewModel.resetGame()
                    navController.popBackStack(AhorcadoDestinations.HOME, inclusive = false)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AhorcadoTopAppBar(
    currentRoute: String?,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (currentRoute) {
        AhorcadoDestinations.SETTINGS -> stringResource(R.string.settings_title)
        AhorcadoDestinations.RESULT -> stringResource(R.string.result_title)
        else -> stringResource(R.string.home_title)
    }
    TopAppBar(
        title = { Text(title) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        }
    )
}

@Composable
private fun AhorcadoBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == AhorcadoDestinations.HOME,
            onClick = { onNavigate(AhorcadoDestinations.HOME) },
            icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_play)) }
        )
        NavigationBarItem(
            selected = currentRoute == AhorcadoDestinations.SETTINGS,
            onClick = { onNavigate(AhorcadoDestinations.SETTINGS) },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) }
        )
    }
}
