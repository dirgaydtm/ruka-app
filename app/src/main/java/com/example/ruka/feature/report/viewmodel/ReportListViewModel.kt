package com.example.ruka.feature.report.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.label
import com.example.ruka.feature.report.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportListUiState(
    val isLoading: Boolean = false,
    val reports: List<Report> = emptyList(),
    val error: String? = null,
    val message: String? = null,
    val updatingId: String? = null,
    /** null = semua status */
    val filter: ReportStatus? = null,
) {
    val visible: List<Report> get() = if (filter == null) reports else reports.filter { it.status == filter }
    val counts: Map<ReportStatus, Int> get() = reports.groupingBy { it.status }.eachCount()
}

/** [incoming] = pengelola's "Laporan Masuk" (all reports); otherwise the mahasiswa's own. */
class ReportListViewModel(private val repo: ReportRepository, private val incoming: Boolean) : ViewModel() {
    // Pengelola start on reports nobody has picked up yet.
    private val _uiState = MutableStateFlow(ReportListUiState(filter = if (incoming) ReportStatus.OPEN else null))
    val uiState: StateFlow<ReportListUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            (if (incoming) repo.getAllReports() else repo.getMyReports())
                .onSuccess { list -> _uiState.update { it.copy(isLoading = false, reports = list) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat laporan: ${e.userMessage()}") } }
        }
    }

    fun onFilterChange(filter: ReportStatus?) = _uiState.update { it.copy(filter = filter) }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    fun updateStatus(reportId: String, status: ReportStatus) {
        viewModelScope.launch {
            _uiState.update { it.copy(updatingId = reportId) }
            repo.updateStatus(reportId, status)
                .onSuccess {
                    _uiState.update { s ->
                        s.copy(
                            updatingId = null,
                            reports = s.reports.map { if (it.id == reportId) it.copy(status = status) else it },
                            message = "Status laporan: ${status.label}",
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(updatingId = null, message = "Gagal ubah status: ${e.userMessage()}") } }
        }
    }
}
