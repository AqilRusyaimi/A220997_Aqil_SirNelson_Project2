package com.example.a220997_aqil_sirnelson_project2.data

import kotlinx.coroutines.flow.Flow

interface ReportsRepository {
    /**
     * Retrieve all the items from the given data source.
     */
    fun getAllReportsStream(): Flow<List<Report>>

    fun getReportsByUserIdStream(userId: Int): Flow<List<Report>>

    fun getReportCountByUserIdStream(userId: Int): Flow<Int>

    /**
     * Retrieve an item from the given data source that matches with the [id].
     */
    fun getReportStream(id: Int): Flow<Report?>

    /**
     * Insert item in the data source
     */
    suspend fun insertReport(report: Report): Int

    /**
     * Delete item from the data source
     */
    suspend fun deleteReport(report: Report)

    /**
     * Update item in the data source
     */
    suspend fun updateReport(report: Report)
}