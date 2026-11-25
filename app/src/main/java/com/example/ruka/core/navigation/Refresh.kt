package com.example.ruka.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

private const val REFRESH_KEY = "refresh"

/** Call from a form after saving: tells the previous screen to reload, then goes back. */
fun NavController.popBackWithRefresh() {
    previousBackStackEntry?.savedStateHandle?.set(REFRESH_KEY, true)
    popBackStack()
}

/** Runs [onRefresh] when a screen pushed on top of [entry] called [popBackWithRefresh]. */
@Composable
fun RefreshOnReturn(entry: NavBackStackEntry, onRefresh: () -> Unit) {
    val refresh by entry.savedStateHandle.getStateFlow(REFRESH_KEY, false).collectAsStateWithLifecycle()
    LaunchedEffect(refresh) {
        if (refresh) {
            entry.savedStateHandle[REFRESH_KEY] = false
            onRefresh()
        }
    }
}
