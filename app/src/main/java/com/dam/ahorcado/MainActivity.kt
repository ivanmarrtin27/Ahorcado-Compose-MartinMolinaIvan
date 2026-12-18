package com.dam.ahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.ui.navigation.AhorcadoApp
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            // El tema se aplica en vivo al cambiar el Switch de Ajustes
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            AhorcadoTheme(darkTheme = settingsUiState.darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AhorcadoApp(settingsViewModel = settingsViewModel)
                }
            }
        }
    }
}
