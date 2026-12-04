package com.example.ruka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ruka.core.di.appContainer
import com.example.ruka.core.navigation.AppNavHost
import com.example.ruka.core.session.SessionViewModel
import com.example.ruka.core.session.SupabaseSessionRepository
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.theme.RukaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RukaTheme {
                if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_ANON_KEY.isBlank()) {
                    // Without keys the client can't be built; say why instead of crashing on launch.
                    EmptyState("SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di local.properties. Isi dulu, lalu build ulang.")
                } else {
                    AppNavHost(
                        sessionViewModel = viewModel(factory = viewModelFactory {
                            initializer { SessionViewModel(SupabaseSessionRepository(appContainer().supabase)) }
                        }),
                    )
                }
            }
        }
    }
}
