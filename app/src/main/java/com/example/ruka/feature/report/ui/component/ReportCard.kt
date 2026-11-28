package com.example.ruka.feature.report.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ruka.core.ui.component.RukaBadge
import com.example.ruka.core.ui.component.RukaCard
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.RedLight
import com.example.ruka.core.ui.theme.RedText
import com.example.ruka.core.ui.theme.YellowLight
import com.example.ruka.core.util.toIndonesian
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import kotlinx.datetime.LocalDate

val ReportStatus.label: String
    get() = when (this) {
        ReportStatus.OPEN -> "Terbuka"
        ReportStatus.IN_PROGRESS -> "Diproses"
        ReportStatus.RESOLVED -> "Selesai"
    }

@Composable
fun ReportStatusBadge(status: ReportStatus) = when (status) {
    ReportStatus.OPEN -> RukaBadge(status.label, RedLight, RedText)
    ReportStatus.IN_PROGRESS -> RukaBadge(status.label, YellowLight, Brown)
    ReportStatus.RESOLVED -> RukaBadge(status.label, LimeLight, Brown)
}

@Composable
fun ReportCard(report: Report, modifier: Modifier = Modifier, showReporter: Boolean = false, actions: @Composable ColumnScope.() -> Unit = {}) {
    RukaCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(report.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                report.room?.let {
                    Text("${it.name} · ${it.building}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            ReportStatusBadge(report.status)
        }
        Text(report.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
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
            append(LocalDate.parse(report.createdAt.take(10)).toIndonesian())
            if (showReporter) report.reporter?.let { append(" · ${it.fullName}") }
        }
        Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        actions()
    }
}
