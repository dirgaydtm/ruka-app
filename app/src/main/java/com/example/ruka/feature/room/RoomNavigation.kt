package com.example.ruka.feature.room

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.ruka.core.di.appContainer
import com.example.ruka.feature.room.data.repository.SupabaseRoomRepository
import com.example.ruka.feature.room.ui.screen.RoomCatalogScreen
import com.example.ruka.feature.room.viewmodel.RoomListViewModel
import kotlinx.serialization.Serializable

/** [canManage] = pengelola's "Kelola Ruang" tab. */
@Serializable data class RoomCatalogRoute(val canManage: Boolean = false)

fun NavGraphBuilder.roomGraph(navController: NavController) {
    composable<RoomCatalogRoute> { entry ->
        val route = entry.toRoute<RoomCatalogRoute>()
        RoomCatalogScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { RoomListViewModel(SupabaseRoomRepository(appContainer().supabase)) }
            }),
            title = if (route.canManage) "Kelola Ruang" else "Katalog Ruang",
            onRoomClick = {},
        )
    }
}
