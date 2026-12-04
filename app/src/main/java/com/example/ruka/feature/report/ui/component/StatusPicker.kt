package com.example.ruka.feature.report.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.label

@Composable
fun StatusPicker(current: ReportStatus, enabled: Boolean, onChange: (ReportStatus) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ReportStatus.entries.forEach { status ->
            FilterChip(
                selected = status == current,
                onClick = { if (status != current) onChange(status) },
                enabled = enabled,
                label = { Text(status.label) },
            )
        }
    }
}
