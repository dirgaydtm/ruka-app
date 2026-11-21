package com.example.ruka.feature.report.data.repository

import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.RoomSummary

interface ReportRepository {
    suspend fun getRooms(): Result<List<RoomSummary>>
    suspend fun createReport(report: NewReport): Result<Unit>
    suspend fun getMyReports(): Result<List<Report>>
    suspend fun getAllReports(): Result<List<Report>>
    suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit>
}
