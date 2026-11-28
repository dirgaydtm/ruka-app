package com.example.ruka.feature.room.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.component.RukaCard
import com.example.ruka.core.util.timeRange
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.room.viewmodel.RoomDetailUiState
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val DAYS_AHEAD = 14

/** Schedule rows appended to the room detail list: day picker, then approved slots of that day. */
fun LazyListScope.scheduleSection(state: RoomDetailUiState, onDateChange: (LocalDate) -> Unit) {
    val today = state.today ?: return
    item {
        Text("Jadwal terpakai", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items((0 until DAYS_AHEAD).map { today.plus(DatePeriod(days = it)) }) { day ->
                FilterChip(
                    selected = day == state.date,
                    onClick = { onDateChange(day) },
                    label = { Text(day.toIndonesian().substringBeforeLast(' ')) },
                )
            }
        }
    }
    when {
        state.isScheduleLoading -> item { Text("Memuat jadwal...", style = MaterialTheme.typography.bodyMedium) }
        state.scheduleError != null -> item { Text(state.scheduleError, color = MaterialTheme.colorScheme.error) }
        state.schedule.isEmpty() -> item {
            Text("Belum ada peminjaman disetujui di tanggal ini. Ruang kosong seharian.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> items(state.schedule) { slot ->
            RukaCard(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(timeRange(slot.startTime, slot.endTime), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(slot.purpose, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
