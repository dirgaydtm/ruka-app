package com.example.ruka.feature.booking.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.ui.component.BookingCard
import com.example.ruka.feature.booking.viewmodel.BookingReviewViewModel

private val FILTERS = listOf(BookingStatus.PENDING to "Menunggu", BookingStatus.APPROVED to "Disetujui", BookingStatus.REJECTED to "Ditolak", null to "Semua")

@Composable
fun BookingReviewScreen(viewModel: BookingReviewViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column {
        Text("Pengajuan", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FILTERS) { (status, label) ->
                FilterChip(selected = state.filter == status, onClick = { viewModel.onFilterChange(status) }, label = { Text(label) })
            }
        }
        when {
            state.isLoading && state.bookings.isEmpty() -> LoadingBox()
            state.error != null -> ErrorBox(state.error!!, viewModel::load)
            state.visible.isEmpty() -> EmptyState("Tidak ada pengajuan di sini.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.visible, key = { it.id }) { BookingCard(it, showRequester = true) }
            }
        }
    }
}
