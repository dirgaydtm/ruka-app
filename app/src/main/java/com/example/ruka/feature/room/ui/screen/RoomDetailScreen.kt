package com.example.ruka.feature.room.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import com.example.ruka.core.util.gkmFloor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.R
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.ui.component.RoomPhoto
import com.example.ruka.feature.room.ui.component.scheduleSection
import com.example.ruka.feature.room.viewmodel.RoomDetailViewModel

/** [onBook] is null for pengelola (they don't book) and until booking is wired in. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailScreen(
    viewModel: RoomDetailViewModel,
    onBack: () -> Unit,
    onBook: ((String) -> Unit)?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        RukaTopBar(state.room?.name ?: "Detail Ruang", onBack)
        val room = state.room
        when {
            room != null -> {
                PullToRefreshBox(
                    isRefreshing = state.isLoading || state.isScheduleLoading,
                    onRefresh = viewModel::load,
                    modifier = Modifier.weight(1f),
                ) {
                    RoomDetailContent(room, Modifier.fillMaxSize()) { scheduleSection(state, viewModel::onDateChange) }
                }
                onBook?.let { book ->
                    Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                        RukaButton(
                            "Pilih jam di ${room.name}",
                            onClick = { book(room.id) },
                            icon = painterResource(R.drawable.ic_calendar_month),
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            state.error != null -> ErrorBox(state.error!!, viewModel::load)
            else -> LoadingBox()
        }
    }
}

@Composable
private fun RoomDetailContent(room: Room, modifier: Modifier, schedule: LazyListScope.() -> Unit) {
    val floor = gkmFloor(room.name)
    LazyColumn(modifier, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (room.photoUrl != null) {
            item { RoomPhoto(room.photoUrl, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.large)) }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    listOfNotNull(floor?.let { "Lantai $it" }, room.building).joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("Muat ${room.capacity} orang", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                room.facilities?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        schedule()
    }
}
