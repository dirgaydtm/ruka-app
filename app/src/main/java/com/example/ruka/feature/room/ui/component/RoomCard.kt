package com.example.ruka.feature.room.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ruka.R
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.Orange
import com.example.ruka.core.ui.theme.PeachDark
import com.example.ruka.core.util.Slots
import com.example.ruka.feature.room.data.model.Room

@Composable
fun RoomPhoto(url: String?, modifier: Modifier = Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        if (url == null) {
            Icon(painterResource(R.drawable.ic_map), contentDescription = null, tint = PeachDark, modifier = Modifier.size(32.dp))
        } else {
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        }
    }
}

/** One floor of the building directory: big floor number on the left, its rooms stacked on the right. */
@Composable
fun FloorGroup(floor: Int?, rooms: List<Room>, occupied: Map<String, Set<Int>>, past: Set<Int>, onRoomClick: (Room) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(Modifier.width(56.dp).padding(top = 14.dp)) {
            Text("Lantai", style = MaterialTheme.typography.labelSmall, color = GrayText)
            Text(floor?.toString() ?: "–", style = MaterialTheme.typography.displayMedium, color = PeachDark)
        }
        Column(Modifier.weight(1f)) {
            rooms.forEachIndexed { i, room ->
                if (i > 0) HorizontalDivider(color = GrayBorder)
                RoomRow(room, occupied[room.id].orEmpty(), past, onClick = { onRoomClick(room) })
            }
        }
    }
}

@Composable
private fun RoomRow(room: Room, occupied: Set<Int>, past: Set<Int>, onClick: () -> Unit) {
    val free = Slots.hours.count { it !in occupied && it !in past }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RoomPhoto(room.photoUrl, Modifier.size(76.dp).clip(MaterialTheme.shapes.small))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(room.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Text("${room.capacity} orang", style = MaterialTheme.typography.bodySmall, color = GrayText)
                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = GrayText)
            }
            AvailabilityStrip(occupied, past)
            val closed = Slots.hours.all { it in past }
            Text(
                when {
                    closed -> "Sudah tutup, buka besok 07.00"
                    free == 0 -> "Hari ini sudah tidak ada jam kosong"
                    free == Slots.hours.count() -> "Kosong seharian"
                    else -> "$free jam masih kosong hari ini"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (free == 0 && !closed) Orange else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 14 ticks for 07.00–21.00: green free, orange booked, grey already over. */
@Composable
private fun AvailabilityStrip(occupied: Set<Int>, past: Set<Int>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Slots.hours.forEach { h ->
            val color = when (h) {
                in occupied -> Orange
                in past -> GrayBorder
                else -> LimeLight
            }
            Box(Modifier.weight(1f).height(8.dp).background(color, MaterialTheme.shapes.extraSmall))
        }
    }
}
