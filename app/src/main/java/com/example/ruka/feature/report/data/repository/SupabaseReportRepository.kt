package com.example.ruka.feature.report.data.repository

import com.example.ruka.core.data.StorageRepository
import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.data.model.Report
import com.example.ruka.feature.report.data.model.ReportStatus
import com.example.ruka.feature.report.data.model.RoomSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private val REPORT_COLUMNS = Columns.raw("*, rooms(id, name, building), profiles(full_name, nim)")

class SupabaseReportRepository(
    private val client: SupabaseClient,
    private val storage: StorageRepository = StorageRepository(client),
) : ReportRepository {
    override suspend fun getRooms(): Result<List<RoomSummary>> = runCatching {
        client.from("rooms").select(Columns.list("id", "name", "building")) {
            order("name", Order.ASCENDING)
        }.decodeList<RoomSummary>()
    }

    override suspend fun createReport(report: NewReport, photo: ByteArray?): Result<Unit> = runCatching {
        val photoUrl = photo?.let {
            val userId = client.auth.currentUserOrNull()?.id ?: error("Belum login")
            // Storage policy only allows uploads under the reporter's own folder.
            storage.uploadJpeg("report-photos", "$userId/${System.currentTimeMillis()}.jpg", it)
        }
        client.from("reports").insert(report.copy(photoUrl = photoUrl))
    }

    override suspend fun getMyReports(): Result<List<Report>> = runCatching {
        val userId = client.auth.currentUserOrNull()?.id ?: error("Belum login")
        client.from("reports").select(REPORT_COLUMNS) {
            filter { eq("user_id", userId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Report>()
    }

    // RLS already limits non-pengelola to their own rows.
    override suspend fun getAllReports(): Result<List<Report>> = runCatching {
        client.from("reports").select(REPORT_COLUMNS) {
            order("created_at", Order.DESCENDING)
        }.decodeList<Report>()
    }

    override suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit> = runCatching {
        client.from("reports").update(buildJsonObject {
            put("status", if (status == ReportStatus.IN_PROGRESS) "in_progress" else status.name.lowercase())
        }) {
            filter { eq("id", reportId) }
        }
    }
}
