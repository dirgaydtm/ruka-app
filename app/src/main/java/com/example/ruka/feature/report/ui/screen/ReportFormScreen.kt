package com.example.ruka.feature.report.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.core.ui.component.ImagePickerField
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.component.RukaTopBar
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.feature.report.ui.component.RoomPicker
import com.example.ruka.feature.report.viewmodel.ReportFormViewModel

@Composable
fun ReportFormScreen(viewModel: ReportFormViewModel, onBack: () -> Unit, onSubmitted: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitted() }

    Column(Modifier.fillMaxSize().imePadding()) {
        RukaTopBar("Lapor kendala", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "Laporan langsung masuk ke pengelola GKM. Kamu bisa pantau statusnya di Laporan Saya.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            RoomPicker(state.rooms, state.roomId, viewModel::onRoomSelect)
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                RukaTextField(state.title, viewModel::onTitleChange, label = "Apa yang bermasalah?", placeholder = "AC tidak dingin")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Ceritakan detailnya", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 4.dp))
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = viewModel::onDescriptionChange,
                        placeholder = { Text("Sejak kapan, di bagian mana ruangnya, seberapa parah", color = GrayText) },
                        shape = MaterialTheme.shapes.medium,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            cursorColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp),
                    )
                }
                ImagePickerField("Foto kendala (opsional)", state.photo, viewModel::onPhotoPicked, viewModel::onError)
            }
        }
        Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
                RukaButton(if (state.isLoading) "Mengirim..." else "Kirim laporan", onClick = viewModel::submit, enabled = !state.isLoading)
            }
        }
    }
}
