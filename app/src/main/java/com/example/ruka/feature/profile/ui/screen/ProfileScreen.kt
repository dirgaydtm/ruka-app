package com.example.ruka.feature.profile.ui.screen

import com.example.ruka.core.util.userMessage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.example.ruka.core.util.readCompressedJpeg
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.ruka.R
import com.example.ruka.core.ui.component.ErrorBox
import com.example.ruka.core.ui.component.LoadingBox
import com.example.ruka.core.ui.component.RukaBadge
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaButtonVariant
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.feature.profile.viewmodel.ProfileUiState
import com.example.ruka.feature.profile.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onSignOut: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        when {
            state.profile != null -> ProfileContent(state, viewModel, onSignOut)
            state.error != null -> ErrorBox(state.error!!, viewModel::load)
            else -> LoadingBox()
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ProfileContent(state: ProfileUiState, actions: ProfileViewModel, onSignOut: () -> Unit) {
    val profile = state.profile ?: return
    Column(
        modifier = Modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(profile.avatarUrl, profile.fullName, state.isUploading, actions::onAvatarPicked, actions::onError)
        Text("Ketuk foto untuk mengganti", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(profile.fullName, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        state.email?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        RukaBadge(
            if (profile.role == "pengelola") "Pengelola" else "Mahasiswa",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        RukaTextField(state.fullName, actions::onFullNameChange, label = "Nama lengkap")
        RukaTextField(
            value = state.nim,
            onValueChange = actions::onNimChange,
            label = "NIM",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        RukaButton(if (state.isSaving) "Menyimpan..." else "Simpan Profil", onClick = actions::save, enabled = !state.isSaving)
        RukaButton("Keluar", onClick = onSignOut, variant = RukaButtonVariant.Neutral, icon = painterResource(R.drawable.ic_logout))
    }
}

@Composable
private fun Avatar(url: String?, name: String, isUploading: Boolean, onPicked: (ByteArray) -> Unit, onError: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            runCatching { context.readCompressedJpeg(uri, maxSide = 512) }
                .onSuccess(onPicked)
                .onFailure { onError("Gagal membaca gambar: ${it.userMessage()}") }
        }
    }
    Box(
        Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(enabled = !isUploading) { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        contentAlignment = Alignment.Center,
    ) {
        if (url != null) {
            AsyncImage(url, contentDescription = "Foto profil", contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        } else {
            Text(name.take(1).uppercase(), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        if (isUploading) CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
