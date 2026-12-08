package com.example.ruka.feature.report

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.ruka.core.di.appContainer
import com.example.ruka.core.navigation.RefreshOnReturn
import com.example.ruka.core.navigation.popBackWithRefresh
import com.example.ruka.feature.report.data.repository.SupabaseReportRepository
import com.example.ruka.feature.report.ui.component.ReportCard
import com.example.ruka.feature.report.ui.screen.ReportFormScreen
import com.example.ruka.feature.report.ui.screen.ReportListScreen
import com.example.ruka.feature.report.viewmodel.ReportFormViewModel
import com.example.ruka.feature.report.viewmodel.ReportListViewModel
import kotlinx.serialization.Serializable

@Serializable data object ReportFormRoute
@Serializable data object MyReportsRoute
@Serializable data object IncomingReportsRoute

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
    composable<MyReportsRoute> { entry ->
        val viewModel: ReportListViewModel = viewModel(factory = viewModelFactory {
            initializer { ReportListViewModel(SupabaseReportRepository(appContainer().supabase), incoming = false) }
        })
        RefreshOnReturn(entry, viewModel::load)
        ReportListScreen(
            viewModel = viewModel,
            title = "Laporan saya",
            subtitle = "Kendala di GKM yang pernah kamu laporkan.",
            emptyMessage = "Belum ada laporan.\nAda fasilitas rusak? Laporkan di sini.",
            onCreateClick = { navController.navigate(ReportFormRoute) },
        )
    }
    composable<IncomingReportsRoute> {
        val viewModel: ReportListViewModel = viewModel(factory = viewModelFactory {
            initializer { ReportListViewModel(SupabaseReportRepository(appContainer().supabase), incoming = true) }
        })
        ReportListScreen(
            viewModel = viewModel,
            title = "Laporan masuk",
            subtitle = "Kendala ruang GKM dari mahasiswa.",
            emptyMessage = "Belum ada laporan kendala masuk.",
            item = { report, state ->
                ReportCard(report, showReporter = true, updating = state.updatingId == report.id) { viewModel.updateStatus(report.id, it) }
            },
        )
    }
}
