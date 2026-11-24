package com.example.ruka.feature.report

import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.RoomSummary
import com.example.ruka.feature.report.data.repository.ReportRepository

val labKomputer = RoomSummary("r1", "Lab Komputer 2", "Gedung C")
val ruangRapat = RoomSummary("r2", "Ruang Rapat A", "Rektorat")

class FakeReportRepository : ReportRepository {
    var rooms: Result<List<RoomSummary>> = Result.success(listOf(labKomputer, ruangRapat))
    val created = mutableListOf<NewReport>()
    var reports: Result<List<Report>> = Result.success(emptyList())
    val statusUpdates = mutableListOf<Pair<String, ReportStatus>>()

    override suspend fun getRooms() = rooms
    override suspend fun createReport(report: NewReport): Result<Unit> {
        created += report
        return Result.success(Unit)
    }
    override suspend fun getMyReports() = reports
    override suspend fun getAllReports() = reports
    override suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit> {
        statusUpdates += reportId to status
        return Result.success(Unit)
    }
}
