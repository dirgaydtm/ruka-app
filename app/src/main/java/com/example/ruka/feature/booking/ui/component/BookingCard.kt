package com.example.ruka.feature.booking.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.component.RukaBadge
import com.example.ruka.core.ui.component.RukaCard
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.RedLight
import com.example.ruka.core.ui.theme.RedText
import com.example.ruka.core.ui.theme.YellowLight
import com.example.ruka.core.util.timeRange
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus

@Composable
fun BookingStatusBadge(status: BookingStatus) = when (status) {
    BookingStatus.PENDING -> RukaBadge("Menunggu", YellowLight, Brown)
    BookingStatus.APPROVED -> RukaBadge("Disetujui", LimeLight, Brown)
    BookingStatus.REJECTED -> RukaBadge("Ditolak", RedLight, RedText)
}

/** [actions] lets the pengelola screen add approve/reject buttons under the same card. */
@Composable
fun BookingCard(booking: Booking, modifier: Modifier = Modifier, showRequester: Boolean = false, actions: @Composable ColumnScope.() -> Unit = {}) {
    RukaCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(booking.room?.name ?: "Ruang", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                booking.room?.let { Text(it.building, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            BookingStatusBadge(booking.status)
        }
        Text(
            "${booking.date.toIndonesian()} · ${timeRange(booking.startTime, booking.endTime)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(booking.purpose, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (showRequester) {
            booking.requester?.let { r ->
                Text("Diajukan oleh ${r.fullName}${r.nim?.let { " ($it)" } ?: ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        booking.reviewNote?.takeIf { it.isNotBlank() }?.let {
            Text("Catatan pengelola: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
        actions()
    }
}
