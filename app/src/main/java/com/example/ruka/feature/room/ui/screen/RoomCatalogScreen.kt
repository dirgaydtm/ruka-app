package com.example.ruka.feature.room.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.ruka.feature.room.ui.component.FloorGroup
import com.example.ruka.feature.room.viewmodel.RoomListUiState
import com.example.ruka.feature.room.viewmodel.RoomListViewModel

@Composable
fun RoomCatalogScreen(
    viewModel: RoomListViewModel,
    title: String,
    subtitle: String,
    onRoomClick: (Room) -> Unit,
    onAddClick: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        RoomCatalogContent(state, title, subtitle, onRoomClick, viewModel::loadRooms)
        onAddClick?.let {
            ExtendedFloatingActionButton(
                onClick = it,
                icon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null, modifier = Modifier.size(20.dp)) },
                text = { Text("Tambah ruang") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomCatalogContent(state: RoomListUiState, title: String, subtitle: String, onRoomClick: (Room) -> Unit, onRetry: () -> Unit) {
    Column {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = onRetry) {
            when {
                state.isLoading && state.rooms.isEmpty() && state.error == null -> LoadingBox()
                state.error != null -> ErrorBox(state.error, onRetry)
                state.rooms.isEmpty() -> EmptyState("Belum ada ruang terdaftar")
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(state.floors, key = { it.first ?: -1 }) { (floor, rooms) ->
                        FloorGroup(floor, rooms, state.occupiedHours, state.pastHours, onRoomClick)
                    }
                }
            }
        }
    }
}
