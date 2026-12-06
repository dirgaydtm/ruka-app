package com.example.ruka.feature.room.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.R
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.ui.component.RoomCard
import com.example.ruka.feature.room.viewmodel.RoomListUiState
import com.example.ruka.feature.room.viewmodel.RoomListViewModel

@Composable
fun RoomCatalogScreen(
    viewModel: RoomListViewModel,
    title: String,
    onRoomClick: (Room) -> Unit,
    onAddClick: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        RoomCatalogContent(state, title, onRoomClick, viewModel::loadRooms)
        onAddClick?.let {
            ExtendedFloatingActionButton(
                onClick = it,
                icon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null, modifier = Modifier.size(20.dp)) },
                text = { Text("Tambah Ruang") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomCatalogContent(state: RoomListUiState, title: String, onRoomClick: (Room) -> Unit, onRetry: () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
        when {
            state.isLoading && state.rooms.isEmpty() -> LoadingBox()
            state.error != null -> ErrorBox(state.error, onRetry)
            state.rooms.isEmpty() -> EmptyState("Belum ada ruang terdaftar")
            else -> PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = onRetry) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(160.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 88.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.rooms, key = { it.id }) { room -> RoomCard(room, onClick = { onRoomClick(room) }) }
                }
            }
        }
    }
}
