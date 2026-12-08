package com.example.ruka.feature.report

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.viewmodel.ReportListViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

val acReport = Report(
    id = "p1", roomId = "r1", userId = "u1", title = "AC mati", description = "AC tidak dingin sejak pagi",
    status = ReportStatus.OPEN, createdAt = "2026-11-28T03:00:00+00:00",
)

class ReportListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeReportRepository()

    @Test
    fun `mahasiswa sees only own reports`() {
        repo.myReports = Result.success(listOf(acReport))
        repo.allReports = Result.success(listOf(acReport, acReport.copy(id = "p2")))

        assertEquals(listOf(acReport), ReportListViewModel(repo, incoming = false).uiState.value.reports)
    }

    @Test
    fun `pengelola sees every incoming report`() {
        val other = acReport.copy(id = "p2", userId = "u2")
        repo.myReports = Result.success(listOf(acReport))
        repo.allReports = Result.success(listOf(acReport, other))

        assertEquals(listOf(acReport, other), ReportListViewModel(repo, incoming = true).uiState.value.reports)
    }

    @Test
    fun `failure is shown and can be retried`() {
        repo.myReports = Result.failure(RuntimeException("offline"))
        val vm = ReportListViewModel(repo, incoming = false)
        assertEquals("Gagal memuat laporan: offline", vm.uiState.value.error)

        repo.myReports = Result.success(listOf(acReport))
        vm.load()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `pengelola moves a report to in progress`() {
        repo.allReports = Result.success(listOf(acReport))
        val vm = ReportListViewModel(repo, incoming = true)

        vm.updateStatus("p1", ReportStatus.IN_PROGRESS)

        assertEquals(listOf("p1" to ReportStatus.IN_PROGRESS), repo.statusUpdates)
        assertEquals(ReportStatus.IN_PROGRESS, vm.uiState.value.reports.single().status)
        assertEquals("Status laporan: Diproses", vm.uiState.value.message)
    }

    @Test
    fun `incoming reports open on the ones still waiting, filter can switch`() {
        val doing = acReport.copy(id = "p2", status = ReportStatus.IN_PROGRESS)
        val done = acReport.copy(id = "p3", status = ReportStatus.RESOLVED)
        repo.allReports = Result.success(listOf(acReport, doing, done))
        val vm = ReportListViewModel(repo, incoming = true)

        assertEquals(ReportStatus.OPEN, vm.uiState.value.filter)
        assertEquals(listOf(acReport), vm.uiState.value.visible)

        vm.onFilterChange(ReportStatus.RESOLVED)
        assertEquals(listOf(done), vm.uiState.value.visible)

        vm.onFilterChange(null)
        assertEquals(listOf(acReport, doing, done), vm.uiState.value.visible)
    }

    @Test
    fun `my reports show everything and count each status`() {
        val done = acReport.copy(id = "p3", status = ReportStatus.RESOLVED)
        repo.myReports = Result.success(listOf(acReport, done))
        val vm = ReportListViewModel(repo, incoming = false)

        assertEquals(null, vm.uiState.value.filter)
        assertEquals(listOf(acReport, done), vm.uiState.value.visible)
        assertEquals(mapOf(ReportStatus.OPEN to 1, ReportStatus.RESOLVED to 1), vm.uiState.value.counts)
    }
}
