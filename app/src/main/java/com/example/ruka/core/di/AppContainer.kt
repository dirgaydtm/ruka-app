package com.example.ruka.core.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.ruka.RukaApplication
import com.example.ruka.core.data.createSupabase
import io.github.jan.supabase.SupabaseClient

/** App-wide singletons. Feature repositories are cheap wrappers, built per ViewModel from [supabase]. */
class AppContainer {
    // Lazy so the app can still start (and fail with a clear message) when keys are missing.
    val supabase: SupabaseClient by lazy { createSupabase() }
}

/** Use inside `viewModelFactory { initializer { ... } }`. */
fun CreationExtras.appContainer(): AppContainer = (this[APPLICATION_KEY] as RukaApplication).container
