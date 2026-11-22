package com.example.ruka.feature.auth

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.ruka.core.di.appContainer
import com.example.ruka.feature.auth.data.repository.SupabaseAuthRepository
import com.example.ruka.feature.auth.ui.screen.LoginScreen
import com.example.ruka.feature.auth.ui.screen.RegisterScreen
import com.example.ruka.feature.auth.viewmodel.LoginViewModel
import com.example.ruka.feature.auth.viewmodel.RegisterViewModel
import kotlinx.serialization.Serializable

@Serializable data class LoginRoute(val notice: String? = null)
@Serializable data object RegisterRoute

fun NavGraphBuilder.authGraph(navController: NavController) {
    composable<LoginRoute> { entry ->
        LoginScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { LoginViewModel(SupabaseAuthRepository(appContainer().supabase)) }
            }),
            notice = entry.toRoute<LoginRoute>().notice,
            onRegisterClick = { navController.navigate(RegisterRoute) },
        )
    }
    composable<RegisterRoute> {
        RegisterScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { RegisterViewModel(SupabaseAuthRepository(appContainer().supabase)) }
            }),
            onNeedsLogin = {
                navController.navigate(LoginRoute("Pendaftaran berhasil, silakan masuk.")) {
                    popUpTo<LoginRoute> { inclusive = true }
                }
            },
            onLoginClick = { navController.popBackStack() },
        )
    }
}
