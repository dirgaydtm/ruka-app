package com.example.ruka.feature.booking.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.feature.booking.ui.component.BookingCard
import com.example.ruka.feature.booking.viewmodel.MyBookingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(viewModel: MyBookingsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column {
        Text("Peminjaman Saya", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
        PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = viewModel::load) {
            when {
                state.isLoading && state.bookings.isEmpty() && state.error == null -> LoadingBox()
                state.error != null -> ErrorBox(state.error!!, viewModel::load)
                state.bookings.isEmpty() -> EmptyState("Belum ada peminjaman.\nPilih ruang di tab Ruang untuk mengajukan.")
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.bookings, key = { it.id }) { BookingCard(it) }
                }
            }
        }
    }
}
