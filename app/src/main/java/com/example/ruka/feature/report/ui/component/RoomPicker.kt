package com.example.ruka.feature.report.ui.component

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
import com.example.ruka.core.util.gkmCode
import com.example.ruka.core.util.gkmFloor
import com.example.ruka.feature.report.data.model.RoomSummary

/** GKM rooms as big code tiles ("3.1"), one tap to pick where the problem is. */
@Composable
fun RoomPicker(rooms: List<RoomSummary>, selectedId: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ruang mana?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 20.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rooms, key = { it.id }) { room ->
                val selected = room.id == selectedId
                val shape = MaterialTheme.shapes.small
                val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Column(
                    Modifier
                        .width(76.dp)
                        .clip(shape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else GrayBorder, shape)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(room.id) })
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(gkmFloor(room.name)?.let { "Lantai $it" } ?: "GKM", style = MaterialTheme.typography.labelSmall, color = fg)
                    Text(gkmCode(room.name), style = MaterialTheme.typography.headlineMedium, color = fg)
                }
            }
        }
    }
}
