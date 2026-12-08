package com.example.ruka.feature.room

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.ruka.core.di.appContainer
import com.example.ruka.core.navigation.RefreshOnReturn
import com.example.ruka.core.navigation.popBackWithRefresh
import com.example.ruka.feature.room.data.repository.SupabaseRoomRepository
import com.example.ruka.feature.room.ui.screen.AddRoomScreen
import com.example.ruka.feature.room.ui.screen.RoomCatalogScreen
import com.example.ruka.feature.room.ui.screen.RoomDetailScreen
import com.example.ruka.feature.room.viewmodel.AddRoomViewModel
import com.example.ruka.feature.room.viewmodel.RoomDetailViewModel
import com.example.ruka.feature.room.viewmodel.RoomListViewModel
import kotlinx.serialization.Serializable

/** [canManage] = pengelola's "Kelola Ruang" tab. */
@Serializable data class RoomCatalogRoute(val canManage: Boolean = false)
@Serializable data object AddRoomRoute
@Serializable data class RoomDetailRoute(val roomId: String, val canBook: Boolean)

/** [onBookRoom] opens the booking form; provided by the app shell so room doesn't depend on booking. */
fun NavGraphBuilder.roomGraph(navController: NavController, onBookRoom: ((String) -> Unit)? = null) {
    composable<RoomCatalogRoute> { entry ->
        val route = entry.toRoute<RoomCatalogRoute>()
        val viewModel: RoomListViewModel = viewModel(factory = viewModelFactory {
            initializer { RoomListViewModel(SupabaseRoomRepository(appContainer().supabase)) }
        })
        RefreshOnReturn(entry, viewModel::loadRooms)
        RoomCatalogScreen(
            viewModel = viewModel,
            title = if (route.canManage) "Kelola ruang" else "Pinjam ruang GKM",
            subtitle = if (route.canManage) "Ruang di Gedung Karya Mahasiswa yang bisa dipinjam." else "Pilih ruang, lalu pilih jam yang masih kosong.",
            onRoomClick = { navController.navigate(RoomDetailRoute(it.id, canBook = !route.canManage)) },
            onAddClick = if (route.canManage) ({ navController.navigate(AddRoomRoute) }) else null,
        )
    }
    composable<AddRoomRoute> {
        AddRoomScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { AddRoomViewModel(SupabaseRoomRepository(appContainer().supabase)) }
            }),
            onBack = { navController.popBackStack() },
            onSaved = { navController.popBackWithRefresh() },
        )
    }
    composable<RoomDetailRoute> { entry ->
        val route = entry.toRoute<RoomDetailRoute>()
        RoomDetailScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { RoomDetailViewModel(route.roomId, SupabaseRoomRepository(appContainer().supabase)) }
            }),
            onBack = { navController.popBackStack() },
            onBook = onBookRoom?.takeIf { route.canBook },
        )
    }
}
