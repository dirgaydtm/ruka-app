package com.example.ruka.feature.report.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.label
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.R
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.ui.component.ReportCard
import com.example.ruka.feature.report.viewmodel.ReportListUiState
import com.example.ruka.feature.report.viewmodel.ReportListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListScreen(
    viewModel: ReportListViewModel,
    title: String,
    subtitle: String,
    emptyMessage: String,
    onCreateClick: (() -> Unit)? = null,
    item: @Composable (Report, ReportListUiState) -> Unit = { report, _ -> ReportCard(report) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)) {
                Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (state.reports.isNotEmpty()) StatusFilter(state, viewModel::onFilterChange)
            PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = viewModel::load) {
                when {
                    state.isLoading && state.reports.isEmpty() && state.error == null -> LoadingBox()
                    state.error != null -> ErrorBox(state.error!!, viewModel::load)
                    state.reports.isEmpty() -> EmptyState(emptyMessage)
                    state.visible.isEmpty() -> EmptyState("Tidak ada laporan dengan status ini.")
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(state.visible, key = { it.id }) { item(it, state) }
                    }
                }
            }
        }
        onCreateClick?.let {
            ExtendedFloatingActionButton(
                onClick = it,
                icon = { Icon(painterResource(R.drawable.ic_warning), contentDescription = null) },
                text = { Text("Lapor kendala") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** Status chips with a count each, so the pengelola sees at a glance how many are still waiting. */
@Composable
private fun StatusFilter(state: ReportListUiState, onChange: (ReportStatus?) -> Unit) {
    val options = ReportStatus.entries.map { it to "${it.label} ${state.counts[it] ?: 0}" } + (null to "Semua ${state.reports.size}")
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { (status, label) ->
            FilterChip(
                selected = state.filter == status,
                onClick = { onChange(status) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}
