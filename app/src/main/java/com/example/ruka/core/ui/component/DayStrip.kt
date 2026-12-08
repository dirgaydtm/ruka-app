package com.example.ruka.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.util.toIndonesian
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private val SHORT_DAYS = mapOf(
    DayOfWeek.MONDAY to "Sen", DayOfWeek.TUESDAY to "Sel", DayOfWeek.WEDNESDAY to "Rab", DayOfWeek.THURSDAY to "Kam",
    DayOfWeek.FRIDAY to "Jum", DayOfWeek.SATURDAY to "Sab", DayOfWeek.SUNDAY to "Min",
)

/** Next [days] days as tall date chips, like a cinema showtime picker. */
@Composable
fun DayStrip(
    today: LocalDate,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    days: Int = 14,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    val shape = MaterialTheme.shapes.small
    LazyRow(modifier, contentPadding = contentPadding, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items((0 until days).map { today.plus(DatePeriod(days = it)) }) { day ->
            val isSelected = day == selected
            val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .clip(shape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else GrayBorder, shape)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(day) })
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(if (day == today) "Hari ini" else SHORT_DAYS.getValue(day.dayOfWeek), style = MaterialTheme.typography.labelSmall, color = fg)
                Text("${day.day}", style = MaterialTheme.typography.headlineMedium, color = fg)
                Text(day.toIndonesian().split(' ')[2], style = MaterialTheme.typography.labelSmall, color = fg)
            }
        }
    }
}
