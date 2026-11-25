package com.example.ruka.feature.room.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.ImagePickerField
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.feature.room.viewmodel.AddRoomViewModel

@Composable
fun AddRoomScreen(viewModel: AddRoomViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) { if (state.isSaved) onSaved() }

    Column(Modifier.fillMaxSize().imePadding()) {
        RukaTopBar("Tambah Ruang", onBack)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ImagePickerField("Foto ruang", state.photo, viewModel::onPhotoPicked, viewModel::onError)
            RukaTextField(state.name, viewModel::onNameChange, label = "Nama ruang", placeholder = "Lab Komputer 2")
            RukaTextField(state.building, viewModel::onBuildingChange, label = "Gedung", placeholder = "Gedung C")
            RukaTextField(
                value = state.capacity,
                onValueChange = viewModel::onCapacityChange,
                label = "Kapasitas (orang)",
                placeholder = "40",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            RukaTextField(state.facilities, viewModel::onFacilitiesChange, label = "Fasilitas (opsional)", placeholder = "Proyektor, AC, papan tulis")
            state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
            RukaButton(if (state.isLoading) "Menyimpan..." else "Simpan Ruang", onClick = viewModel::submit, enabled = !state.isLoading)
        }
    }
}
