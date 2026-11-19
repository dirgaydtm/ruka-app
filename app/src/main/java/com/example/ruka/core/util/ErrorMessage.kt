package com.example.ruka.core.util

import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException

/** Short text for the UI. Supabase exception messages embed the URL and request headers. */
fun Throwable.userMessage(): String = when (this) {
    is HttpRequestException, is HttpRequestTimeoutException -> "Tidak bisa terhubung ke server, cek koneksi internet"
    is AuthRestException -> when (errorCode) {
        AuthErrorCode.EmailNotConfirmed -> "Email belum dikonfirmasi"
        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> "Email sudah terdaftar"
        AuthErrorCode.WeakPassword -> "Password terlalu lemah"
        else -> errorDescription
    }
    is RestException -> error
    else -> message ?: "Terjadi kesalahan"
}
