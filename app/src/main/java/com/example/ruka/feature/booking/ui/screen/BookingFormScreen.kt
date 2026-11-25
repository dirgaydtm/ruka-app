package com.example.ruka.feature.booking.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaCard
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.feature.booking.ui.component.DateField
import com.example.ruka.feature.booking.ui.component.TimeRangeFields
import com.example.ruka.feature.booking.viewmodel.BookingFormViewModel

@Composable
fun BookingFormScreen(viewModel: BookingFormViewModel, onBack: () -> Unit, onSubmitted: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitted() }

    Column(Modifier.fillMaxSize().imePadding()) {
        RukaTopBar("Ajukan Peminjaman", onBack)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            state.room?.let { room ->
                RukaCard {
                    Text(room.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(room.building, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            DateField("Tanggal", state.date, viewModel::onDateChange)
            TimeRangeFields(state.startTime, state.endTime, viewModel::onStartTimeChange, viewModel::onEndTimeChange)
            RukaTextField(state.purpose, viewModel::onPurposeChange, label = "Keperluan", placeholder = "Rapat himpunan")
            Text(
                "Pengajuan akan dicek pengelola. Status bisa dilihat di Peminjaman Saya.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
            RukaButton(if (state.isLoading) "Mengirim..." else "Ajukan", onClick = viewModel::submit, enabled = !state.isLoading)
        }
    }
}
