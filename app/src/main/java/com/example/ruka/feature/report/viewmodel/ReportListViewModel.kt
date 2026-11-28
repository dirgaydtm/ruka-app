package com.example.ruka.feature.report.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.report.data.model.Report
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
)

/** [incoming] = pengelola's "Laporan Masuk" (all reports); otherwise the mahasiswa's own. */
class ReportListViewModel(private val repo: ReportRepository, private val incoming: Boolean) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportListUiState())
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
}
