package com.example.ruka.feature.auth.ui.screen

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.R
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.feature.auth.viewmodel.RegisterResult
import com.example.ruka.feature.auth.viewmodel.RegisterUiState
import com.example.ruka.feature.auth.viewmodel.RegisterViewModel

/** SignedIn needs no navigation here: the session observer switches to Home on its own. */
@Composable
fun RegisterScreen(viewModel: RegisterViewModel, onNeedsLogin: () -> Unit, onLoginClick: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.result) {
        if (state.result == RegisterResult.NeedsLogin) onNeedsLogin()
    }
    RegisterContent(state, viewModel, onLoginClick)
}

@Composable
private fun RegisterContent(state: RegisterUiState, actions: RegisterViewModel, onLoginClick: () -> Unit) {
    AuthForm(
        title = "Daftar",
        subtitle = "Buat akun mahasiswa untuk mulai pinjam ruang.",
        error = state.error,
        linkText = "Sudah punya akun? Masuk",
        onLinkClick = onLoginClick,
    ) {
        RukaTextField(state.fullName, actions::onFullNameChange, label = "Nama lengkap", placeholder = "Budi Santoso")
        RukaTextField(
            value = state.nim,
            onValueChange = actions::onNimChange,
            label = "NIM",
            placeholder = "2210511001",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        RukaTextField(
            value = state.email,
            onValueChange = actions::onEmailChange,
            label = "Email",
            placeholder = "nama@kampus.ac.id",
            leadingIcon = painterResource(R.drawable.ic_email),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        RukaTextField(state.password, actions::onPasswordChange, label = "Password", leadingIcon = painterResource(R.drawable.ic_lock), isPassword = true)
        RukaTextField(state.confirmPassword, actions::onConfirmPasswordChange, label = "Konfirmasi password", leadingIcon = painterResource(R.drawable.ic_lock), isPassword = true)
        RukaButton(
            text = if (state.isLoading) "Memproses..." else "Daftar",
            onClick = actions::submit,
            enabled = !state.isLoading && state.result == null,
        )
    }
}
