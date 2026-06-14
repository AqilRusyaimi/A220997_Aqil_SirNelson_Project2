package com.example.a220997_aqil_sirnelson_project2.data

import kotlinx.coroutines.flow.Flow

class OfflineReportsRepository(private val reportDao: ReportDao) : ReportsRepository {
    override fun getAllReportsStream(): Flow<List< Report>> = reportDao.getAllItems()

    override fun getReportsByUserIdStream(userId: Int): Flow<List<Report>> = reportDao.getItemsByUserId(userId)

    override fun getReportCountByUserIdStream(userId: Int): Flow<Int> = reportDao.getReportCountByUserId(userId)

    override fun getReportStream(id: Int): Flow< Report?> = reportDao.getItem(id)

    override suspend fun insertReport(report: Report): Int = reportDao.insert(report).toInt()

    override suspend fun deleteReport(report:  Report) = reportDao.delete(report)

    override suspend fun updateReport(report:  Report) = reportDao.update(report)
}