package com.example.ruka.feature.report

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.ruka.core.di.appContainer
import com.example.ruka.core.navigation.popBackWithRefresh
import com.example.ruka.feature.report.data.repository.SupabaseReportRepository
import com.example.ruka.feature.report.ui.screen.ReportFormScreen
import com.example.ruka.feature.report.viewmodel.ReportFormViewModel
import kotlinx.serialization.Serializable

@Serializable data object ReportFormRoute

fun NavGraphBuilder.reportGraph(navController: NavController) {
    composable<ReportFormRoute> {
        ReportFormScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { ReportFormViewModel(SupabaseReportRepository(appContainer().supabase)) }
            }),
            onBack = { navController.popBackStack() },
            onSubmitted = { navController.popBackWithRefresh() },
        )
    }
}
