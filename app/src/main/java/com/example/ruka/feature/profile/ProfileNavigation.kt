package com.example.ruka.feature.profile

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.ruka.core.di.appContainer
import com.example.ruka.feature.profile.data.repository.SupabaseProfileRepository
import com.example.ruka.feature.profile.ui.screen.ProfileScreen
import com.example.ruka.feature.profile.viewmodel.ProfileViewModel
import kotlinx.serialization.Serializable

@Serializable data object ProfileRoute

fun NavGraphBuilder.profileGraph(onSignOut: () -> Unit) {
    composable<ProfileRoute> {
        ProfileScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { ProfileViewModel(SupabaseProfileRepository(appContainer().supabase)) }
            }),
            onSignOut = onSignOut,
        )
    }
}
