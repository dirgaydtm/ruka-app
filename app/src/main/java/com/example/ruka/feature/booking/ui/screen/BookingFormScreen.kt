package com.example.ruka.feature.booking.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.DayStrip
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.core.ui.component.SlotGrid
import com.example.ruka.core.ui.component.SlotState
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.util.gkmFloor
import com.example.ruka.core.util.timeRange
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.booking.viewmodel.BookingFormUiState
import com.example.ruka.feature.booking.viewmodel.BookingFormViewModel
import kotlinx.datetime.LocalTime

@Composable
fun BookingFormScreen(viewModel: BookingFormViewModel, onBack: () -> Unit, onSubmitted: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitted() }

    Column(Modifier.fillMaxSize().imePadding()) {
        RukaTopBar(state.room?.name ?: "Pinjam ruang", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            state.room?.let { room ->
                val floor = gkmFloor(room.name)
                Text(
                    if (floor != null) "Lantai $floor, ${room.building}" else room.building,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            state.today?.let { today -> DayStrip(today, state.date, viewModel::onDateChange) }
            SlotGrid(
                stateOf = { h ->
                    when (h) {
                        in state.selectedHours -> SlotState.Selected
                        in state.takenHours -> SlotState.Taken
                        in state.pastHours -> SlotState.Past
                        else -> SlotState.Free
                    }
                },
                onTap = viewModel::onSlotTap,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            RukaTextField(
                value = state.purpose,
                onValueChange = viewModel::onPurposeChange,
                label = "Keperluan",
                placeholder = "Rapat himpunan",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        BookingSummaryBar(state, onSubmit = viewModel::submit)
    }
}

/** Sticky checkout bar: what you're about to request, and the button to send it. */
@Composable
private fun BookingSummaryBar(state: BookingFormUiState, onSubmit: () -> Unit) {
    Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    val hours = state.selectedHours
                    if (hours.isEmpty()) {
                        Text("Belum ada jam dipilih", style = MaterialTheme.typography.titleMedium, color = GrayText)
                        Text("Ketuk jam yang masih kosong", style = MaterialTheme.typography.bodySmall, color = GrayText)
                    } else {
                        Text(
                            timeRange(LocalTime(hours.first(), 0), LocalTime(hours.last() + 1, 0)),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${state.date?.toIndonesian().orEmpty()}, ${hours.size} jam",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                RukaButton(
                    text = if (state.isLoading) "Mengirim..." else "Ajukan",
                    onClick = onSubmit,
                    enabled = !state.isLoading && state.selectedHours.isNotEmpty(),
                    modifier = Modifier.width(140.dp),
                )
            }
        }
    }
}
