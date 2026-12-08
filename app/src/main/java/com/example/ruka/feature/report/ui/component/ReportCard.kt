package com.example.ruka.feature.report.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.CardShadow
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.ui.theme.Lime
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.Red
import com.example.ruka.core.ui.theme.RedLight
import com.example.ruka.core.ui.theme.White
import com.example.ruka.core.ui.theme.Yellow
import com.example.ruka.core.ui.theme.YellowLight
import com.example.ruka.core.util.gkmFloor
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.label
import kotlinx.datetime.LocalDate

/** Strong colour (dot, edge) and soft colour (header band) for each status. */
private fun ReportStatus.colors(): Pair<Color, Color> = when (this) {
    ReportStatus.OPEN -> Red to RedLight
    ReportStatus.IN_PROGRESS -> Yellow to YellowLight
    ReportStatus.RESOLVED -> Lime to LimeLight
}

/**
 * A report as a repair ticket: room band on top, a three-step track showing how far it got.
 * [onStatusChange] non-null turns the track into the pengelola's status control.
 */
@Composable
fun ReportCard(
    report: Report,
    modifier: Modifier = Modifier,
    showReporter: Boolean = false,
    updating: Boolean = false,
    onStatusChange: ((ReportStatus) -> Unit)? = null,
) {
    val shape = MaterialTheme.shapes.large
    val (strong, soft) = report.status.colors()
    Column(
        modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, spotColor = CardShadow)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, GrayBorder, shape),
    ) {
        Row(
            Modifier.fillMaxWidth().background(soft).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(10.dp).background(strong, CircleShape))
            Text(
                report.room?.name ?: "Ruang",
                style = MaterialTheme.typography.titleMedium,
                color = Brown,
                modifier = Modifier.padding(start = 8.dp).weight(1f),
            )
            report.room?.name?.let(::gkmFloor)?.let {
                Text("Lantai $it", style = MaterialTheme.typography.bodySmall, color = Brown)
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(report.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(report.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            report.photoUrl?.let {
                AsyncImage(
                    model = it,
                    contentDescription = "Foto kendala",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium),
                )
            }
            val meta = buildString {
                // created_at is an ISO timestamp; the date part is enough here.
                append("Dilaporkan ")
                append(LocalDate.parse(report.createdAt.take(10)).toIndonesian())
                if (showReporter) report.reporter?.let { append(" oleh ${it.fullName}") }
            }
            Text(meta, style = MaterialTheme.typography.bodySmall, color = GrayText)
            StatusTrack(report.status, enabled = !updating, onStatusChange)
        }
    }
}

/** Terbuka → Diproses → Selesai as dots on a line; steps up to the current one are filled. */
@Composable
private fun StatusTrack(current: ReportStatus, enabled: Boolean, onChange: ((ReportStatus) -> Unit)?) {
    val steps = ReportStatus.entries
    val reached = steps.indexOf(current)
    val accent = current.colors().first
    Column(Modifier.padding(top = 6.dp)) {
        Box {
            // Line runs between the centres of the first and last step (each step is 1/3 wide).
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Box(Modifier.weight(1f))
                repeat(steps.size - 1) { i ->
                    Box(Modifier.weight(2f).height(3.dp).background(if (i < reached) accent else GrayBorder))
                }
                Box(Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                steps.forEachIndexed { i, step ->
                    val isCurrent = i == reached
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .then(
                                if (onChange != null) Modifier.selectable(
                                    selected = isCurrent,
                                    enabled = enabled && !isCurrent,
                                    role = Role.RadioButton,
                                    onClick = { onChange(step) },
                                ) else Modifier,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(Modifier.size(19.dp), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier
                                    .size(if (isCurrent) 19.dp else 13.dp)
                                    .background(if (i <= reached) accent else White, CircleShape)
                                    .border(2.dp, if (i <= reached) accent else GrayBorder, CircleShape),
                            )
                        }
                        Text(
                            step.label,
                            style = if (isCurrent) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
                            color = if (isCurrent) Brown else GrayText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
            }
        }
        if (onChange != null) {
            Text("Ketuk tahap untuk mengubah status", style = MaterialTheme.typography.labelSmall, color = GrayText, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
