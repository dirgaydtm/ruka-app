package com.example.ruka.feature.report.data.repository

import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.RoomSummary

interface ReportRepository {
    suspend fun getRooms(): Result<List<RoomSummary>>
    /** Uploads [photo] (if any) to report-photos first, then inserts the report with its URL. */
    suspend fun createReport(report: NewReport, photo: ByteArray?): Result<Unit>
    suspend fun getMyReports(): Result<List<Report>>
    suspend fun getAllReports(): Result<List<Report>>
    suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit>
}
