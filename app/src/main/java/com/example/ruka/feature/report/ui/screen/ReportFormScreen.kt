package com.example.ruka.feature.report.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.ImagePickerField
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.feature.report.ui.component.RoomDropdown
import com.example.ruka.feature.report.viewmodel.ReportFormViewModel

@Composable
fun ReportFormScreen(viewModel: ReportFormViewModel, onBack: () -> Unit, onSubmitted: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitted() }

    Column(Modifier.fillMaxSize().imePadding()) {
        RukaTopBar("Lapor Kendala", onBack)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RoomDropdown(state.rooms, state.roomId, viewModel::onRoomSelect)
            RukaTextField(state.title, viewModel::onTitleChange, label = "Judul", placeholder = "AC tidak dingin")
            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Deskripsi") },
                placeholder = { Text("Ceritakan kendalanya, sejak kapan, dan di bagian mana") },
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            )
            ImagePickerField("Foto kendala (opsional)", state.photo, viewModel::onPhotoPicked, viewModel::onError)
            state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
            RukaButton(if (state.isLoading) "Mengirim..." else "Kirim Laporan", onClick = viewModel::submit, enabled = !state.isLoading)
        }
    }
}
