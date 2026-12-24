package app.rork.s243685zipvgq3o24cize.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.screens.LoginScreen
import app.rork.s243685zipvgq3o24cize.ui.screens.MainScreen

@Composable
fun FactoryPulseApp(viewModel: AppViewModel, onLanguageChanged: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        !state.ready -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }

        state.session == null -> LoginScreen(viewModel)

        else -> MainScreen(state = state, viewModel = viewModel, onLanguageChanged = onLanguageChanged)
    }
}
