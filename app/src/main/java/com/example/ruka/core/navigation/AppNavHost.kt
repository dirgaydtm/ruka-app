package com.example.ruka.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.ruka.core.session.SessionUiState
import com.example.ruka.core.session.SessionViewModel
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.feature.auth.LoginRoute
import com.example.ruka.feature.auth.authGraph

/** Top-level switch driven by the session: Splash → Login/Register or Home. */
@Composable
fun AppNavHost(sessionViewModel: SessionViewModel) {
    val state by sessionViewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        SessionUiState.Loading -> SplashScreen()
        is SessionUiState.Error -> ErrorBox(s.message, onRetry = sessionViewModel::retry)
        SessionUiState.SignedOut -> {
            val navController = rememberNavController()
            NavHost(navController, startDestination = LoginRoute()) { authGraph(navController) }
        }
        is SessionUiState.SignedIn -> HomeScreen(role = s.role, onSignOut = sessionViewModel::signOut)
    }
}

@Composable
private fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Ruka", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onPrimary)
        Text("Pinjam ruang di Gedung Karya Mahasiswa", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
        LoadingBox(Modifier.padding(top = 24.dp), color = MaterialTheme.colorScheme.onPrimary)
    }
}
