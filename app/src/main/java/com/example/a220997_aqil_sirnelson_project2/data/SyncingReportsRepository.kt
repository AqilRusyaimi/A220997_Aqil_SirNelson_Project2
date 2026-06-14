package com.example.a220997_aqil_sirnelson_project2.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SyncingReportsRepository(
    private val local: ReportsRepository,
    private val remote: ReportsRepository,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : ReportsRepository {

    init {
        // Automatically sync remote data to local database and remove local orphans
        remote.getAllReportsStream()
            .onEach { remoteReports ->
                scope.launch {
                    val remoteIds = remoteReports.map { it.id }.toSet()
                    val allLocal = local.getAllReportsStream().first()
                    
                    // 1. Delete local items that are no longer in remote (removes duplicates/orphans)
                    allLocal.forEach { localReport ->
                        if (localReport.id !in remoteIds) {
                            local.deleteReport(localReport)
                        }
                    }
                    
                    // 2. Insert/Update remote items to local
                    remoteReports.forEach { remoteReport ->
                        local.insertReport(remoteReport)
                    }
                }
            }
            .launchIn(scope)
    }

    override fun getAllReportsStream(): Flow<List<Report>> = local.getAllReportsStream()
    override fun getReportsByUserIdStream(userId: Int): Flow<List<Report>> = local.getReportsByUserIdStream(userId)
    override fun getReportCountByUserIdStream(userId: Int): Flow<Int> = local.getReportCountByUserIdStream(userId)
    override fun getReportStream(id: Int): Flow<Report?> = local.getReportStream(id)

    override suspend fun insertReport(report: Report): Int {
        // 1. Save to remote first to get the official ID
        val newId = remote.insertReport(report)
        // 2. Save to local with the correct ID immediately for responsiveness
        local.insertReport(report.copy(id = newId))
        return newId
    }

    override suspend fun deleteReport(report: Report) {
        local.deleteReport(report)
        remote.deleteReport(report)
    }

    override suspend fun updateReport(report: Report) {
        local.updateReport(report)
        remote.updateReport(report)
    }
}
