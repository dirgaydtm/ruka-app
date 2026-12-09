package com.example.ruka.feature.booking.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaButtonVariant
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.ui.component.BookingCard
import com.example.ruka.feature.booking.ui.component.ReviewDialog
import com.example.ruka.feature.booking.viewmodel.BookingReviewViewModel

private val FILTERS = listOf(BookingStatus.PENDING to "Menunggu", BookingStatus.APPROVED to "Disetujui", BookingStatus.REJECTED to "Ditolak", null to "Semua")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingReviewScreen(viewModel: BookingReviewViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    // (bookingId, isApprove) of the dialog currently open
    var pendingDecision by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }
    pendingDecision?.let { (id, approve) ->
        ReviewDialog(
            approve = approve,
            onConfirm = { note ->
                if (approve) viewModel.approve(id, note) else viewModel.reject(id, note)
                pendingDecision = null
            },
            onDismiss = { pendingDecision = null },
        )
    }

    Box {
        Column {
            Text("Pengajuan", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FILTERS) { (status, label) ->
                    FilterChip(
                        selected = state.filter == status,
                        onClick = { viewModel.onFilterChange(status) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
            PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = viewModel::load) {
                when {
                    state.isLoading && state.bookings.isEmpty() && state.error == null -> LoadingBox()
                    state.error != null -> ErrorBox(state.error!!, viewModel::load)
                    state.visible.isEmpty() -> EmptyState("Tidak ada pengajuan di sini.")
                    else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.visible, key = { it.id }) { booking ->
                            BookingCard(booking, showRequester = true) {
                                if (booking.status == BookingStatus.PENDING) {
                                    val busy = state.processingId == booking.id
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        RukaButton("Tolak", onClick = { pendingDecision = booking.id to false }, variant = RukaButtonVariant.Danger, enabled = !busy, modifier = Modifier.weight(1f))
                                        RukaButton("Setujui", onClick = { pendingDecision = booking.id to true }, variant = RukaButtonVariant.Success, enabled = !busy, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}
