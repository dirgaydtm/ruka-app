package com.example.ruka.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.ui.theme.Orange
import com.example.ruka.core.ui.theme.OrangeDark
import com.example.ruka.core.ui.theme.Peach
import com.example.ruka.core.ui.theme.BrownLight
import com.example.ruka.core.ui.theme.White

enum class SlotState { Free, Selected, Taken, Past }

// Rows read like a cinema hall: one row per part of the day.
private val ROWS = listOf("Pagi" to 7..10, "Siang" to 11..14, "Sore" to 15..17, "Malam" to 18..20)
private val Bevel = 4.dp

private fun hourLabel(h: Int) = "%02d.00".format(h)

/** Hour slots 07.00–21.00. [onTap] null = read-only (room detail). */
@Composable
fun SlotGrid(stateOf: (Int) -> SlotState, onTap: ((Int) -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ROWS.forEach { (label, hours) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = GrayText, modifier = Modifier.width(48.dp))
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hours.forEach { h -> SlotTile(h, stateOf(h), onTap, Modifier.weight(1f)) }
                    repeat(4 - hours.count()) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        SlotLegend(showSelected = onTap != null, Modifier.padding(start = 48.dp, top = 6.dp))
    }
}

@Composable
private fun SlotTile(hour: Int, state: SlotState, onTap: ((Int) -> Unit)?, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Only tappable slots look like buttons; a read-only grid stays flat.
    val raised = onTap != null && (state == SlotState.Free || state == SlotState.Selected)
    val sink by animateDpAsState(if (pressed && raised) Bevel else 0.dp, label = "SlotPress")
    val face by animateColorAsState(
        when (state) {
            SlotState.Free -> White
            SlotState.Selected -> Orange
            SlotState.Taken -> Peach
            SlotState.Past -> Color.Transparent
        },
        label = "SlotFace",
    )
    val shape = MaterialTheme.shapes.extraSmall
    val text = when (state) {
        SlotState.Selected -> White
        SlotState.Free -> Brown
        SlotState.Taken -> BrownLight
        SlotState.Past -> GrayText
    }
    val stateName = when (state) {
        SlotState.Free -> "tersedia"
        SlotState.Selected -> "dipilih"
        SlotState.Taken -> "terisi"
        SlotState.Past -> "sudah lewat"
    }
    val tappable = raised

    Box(
        modifier
            .height(48.dp)
            .semantics { contentDescription = "${hourLabel(hour)} sampai ${hourLabel(hour + 1)}, $stateName" }
            .then(
                if (tappable) Modifier.toggleable(
                    value = state == SlotState.Selected,
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = { onTap?.invoke(hour) },
                ) else Modifier,
            ),
    ) {
        if (raised) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(top = Bevel)
                    .background(if (state == SlotState.Selected) OrangeDark else GrayBorder, shape),
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(48.dp - Bevel)
                .offset { IntOffset(0, (if (raised) sink else Bevel).roundToPx()) }
                .background(face, shape)
                .then(if (state == SlotState.Free || state == SlotState.Past) Modifier.border(1.5.dp, GrayBorder, shape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                hourLabel(hour),
                style = MaterialTheme.typography.titleSmall,
                color = text,
                textDecoration = if (state == SlotState.Taken) TextDecoration.LineThrough else null,
            )
        }
    }
}

@Composable
private fun SlotLegend(showSelected: Boolean, modifier: Modifier) {
    val entries = listOfNotNull(
        Triple(White, GrayBorder, "Tersedia"),
        Triple(Orange, OrangeDark, "Dipilih").takeIf { showSelected },
        Triple(Peach, Peach, "Terisi"),
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        entries.forEach { (fill, edge, label) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(14.dp).background(fill, MaterialTheme.shapes.extraSmall).border(1.5.dp, edge, MaterialTheme.shapes.extraSmall))
                Text(label, style = MaterialTheme.typography.bodySmall, color = GrayText)
            }
        }
    }
}
