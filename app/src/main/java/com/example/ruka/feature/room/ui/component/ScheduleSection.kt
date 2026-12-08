package com.example.ruka.feature.room.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.component.DayStrip
import com.example.ruka.core.ui.component.SlotGrid
import com.example.ruka.core.ui.component.SlotState
import com.example.ruka.core.util.Slots
import com.example.ruka.core.util.timeRange
import com.example.ruka.feature.room.viewmodel.RoomDetailUiState
import kotlinx.datetime.LocalDate

/** Read-only seat map of a day, followed by who is using the room and when. */
fun LazyListScope.scheduleSection(state: RoomDetailUiState, onDateChange: (LocalDate) -> Unit) {
    val today = state.today ?: return
    item { DayStrip(today, state.date, onDateChange, contentPadding = PaddingValues(0.dp)) }
    item {
        val taken = Slots.occupied(state.schedule.map { it.startTime to it.endTime })
        val nowHour = if (state.date == today) state.currentHour else -1
        SlotGrid(
            stateOf = { h ->
                when {
                    h in taken -> SlotState.Taken
                    h <= nowHour -> SlotState.Past
                    else -> SlotState.Free
                }
            },
            onTap = null,
        )
    }
    when {
        state.isScheduleLoading -> item { Text("Memuat jadwal...", style = MaterialTheme.typography.bodyMedium) }
        state.scheduleError != null -> item { Text(state.scheduleError, color = MaterialTheme.colorScheme.error) }
        state.schedule.isEmpty() -> item {
            Text("Belum ada yang pakai ruang ini di tanggal tersebut.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> items(state.schedule) { slot ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(timeRange(slot.startTime, slot.endTime), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(110.dp))
                Text(slot.purpose, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
