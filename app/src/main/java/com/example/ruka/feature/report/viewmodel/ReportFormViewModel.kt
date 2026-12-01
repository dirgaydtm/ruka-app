package com.example.ruka.feature.report.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.data.model.RoomSummary
import com.example.ruka.feature.report.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportFormUiState(
    val rooms: List<RoomSummary> = emptyList(),
    val roomId: String? = null,
    val title: String = "",
    val description: String = "",
    val photo: ByteArray? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false,
)

class ReportFormViewModel(private val repo: ReportRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportFormUiState())
    val uiState: StateFlow<ReportFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getRooms()
                .onSuccess { rooms -> _uiState.update { it.copy(rooms = rooms) } }
                .onFailure { e -> _uiState.update { it.copy(error = "Gagal memuat daftar ruang: ${e.userMessage()}") } }
        }
    }

    fun onRoomSelect(roomId: String) = _uiState.update { it.copy(roomId = roomId, error = null) }
    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, error = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, error = null) }
    fun onPhotoPicked(bytes: ByteArray) = _uiState.update { it.copy(photo = bytes, error = null) }
    fun onError(message: String) = _uiState.update { it.copy(error = message) }

    fun submit() {
        val s = _uiState.value
        val title = s.title.trim()
        val description = s.description.trim()
        val error = when {
            s.roomId == null -> "Pilih ruang dulu"
            title.isEmpty() -> "Judul wajib diisi"
            description.length < 10 -> "Deskripsi minimal 10 karakter"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.createReport(NewReport(s.roomId!!, title, description), s.photo)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSubmitted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal mengirim laporan: ${e.userMessage()}") } }
        }
    }
}
