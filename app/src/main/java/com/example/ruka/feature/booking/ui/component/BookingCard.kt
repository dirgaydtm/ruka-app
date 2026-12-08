package com.example.ruka.feature.booking.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.component.RukaBadge
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.CardShadow
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.RedLight
import com.example.ruka.core.ui.theme.RedText
import com.example.ruka.core.ui.theme.YellowLight
import com.example.ruka.core.util.timeRange
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus

private val StubWidth = 84.dp
private val NotchRadius = 10.dp

private fun BookingStatus.tint(): Color = when (this) {
    BookingStatus.PENDING -> YellowLight
    BookingStatus.APPROVED -> LimeLight
    BookingStatus.REJECTED -> RedLight
}

@Composable
fun BookingStatusBadge(status: BookingStatus) = when (status) {
    BookingStatus.PENDING -> RukaBadge("Menunggu", YellowLight, Brown)
    BookingStatus.APPROVED -> RukaBadge("Disetujui", LimeLight, Brown)
    BookingStatus.REJECTED -> RukaBadge("Ditolak", RedLight, RedText)
}

/** Rounded ticket with two half-circle bites where the stub tears off. */
private class TicketShape(private val notchX: Dp, private val radius: Dp, private val corner: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val x = with(density) { notchX.toPx() }
        val r = with(density) { radius.toPx() }
        val c = with(density) { corner.toPx() }
        val body = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(c))) }
        val bites = Path().apply {
            addOval(Rect(Offset(x, 0f), r))
            addOval(Rect(Offset(x, size.height), r))
        }
        return Outline.Generic(Path().apply { op(body, bites, PathOperation.Difference) })
    }
}

/** A booking as a ticket: date stub tinted by status, details on the right. [actions] adds review buttons. */
@Composable
fun BookingCard(booking: Booking, modifier: Modifier = Modifier, showRequester: Boolean = false, actions: @Composable ColumnScope.() -> Unit = {}) {
    val shape = TicketShape(StubWidth, NotchRadius, 20.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .shadow(6.dp, shape, spotColor = CardShadow)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, GrayBorder, shape),
    ) {
        Column(
            Modifier
                .width(StubWidth)
                .fillMaxHeight()
                .background(booking.status.tint())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val parts = booking.date.toIndonesian().split(' ') // "Selasa,", "8", "Des", "2026"
            Text(parts[0].trimEnd(','), style = MaterialTheme.typography.labelMedium, color = Brown)
            Text(parts[1], style = MaterialTheme.typography.displaySmall, color = Brown)
            Text(parts[2], style = MaterialTheme.typography.labelMedium, color = Brown)
        }
        Perforation()
        Column(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(booking.room?.name ?: "Ruang", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                BookingStatusBadge(booking.status)
            }
            Text(timeRange(booking.startTime, booking.endTime), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(booking.purpose, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (showRequester) {
                booking.requester?.let { r ->
                    Text("Diajukan ${r.fullName}${r.nim?.let { " ($it)" } ?: ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            booking.reviewNote?.takeIf { it.isNotBlank() }?.let {
                Text("Catatan pengelola: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(Modifier.padding(top = 4.dp)) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { actions() } }
        }
    }
}

@Composable
private fun Perforation() {
    Canvas(Modifier.width(1.dp).fillMaxHeight().padding(vertical = NotchRadius + 4.dp)) {
        drawLine(
            color = GrayBorder,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        )
    }
}
