package com.example.ruka.feature.auth.ui.screen

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruka.R
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.feature.auth.viewmodel.LoginUiState
import com.example.ruka.feature.auth.viewmodel.LoginViewModel

@Composable
fun LoginScreen(viewModel: LoginViewModel, notice: String?, onRegisterClick: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(state, notice, viewModel::onEmailChange, viewModel::onPasswordChange, viewModel::submit, onRegisterClick)
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    notice: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    AuthForm(
        title = "Masuk",
        subtitle = "Pinjam ruang GKM langsung dari HP.",
        error = state.error,
        linkText = "Belum punya akun? Daftar",
        onLinkClick = onRegisterClick,
    ) {
        notice?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary) }
        RukaTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "nama@kampus.ac.id",
            leadingIcon = painterResource(R.drawable.ic_email),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        RukaTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = "Password",
            leadingIcon = painterResource(R.drawable.ic_lock),
            isPassword = true,
        )
        RukaButton(
            text = if (state.isLoading || state.isSuccess) "Memproses..." else "Masuk",
            onClick = onSubmit,
            enabled = !state.isLoading && !state.isSuccess,
        )
    }
}
