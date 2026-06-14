package com.example.a220997_aqil_sirnelson_project2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: Report): Long

    @Update
    suspend fun update(report: Report)

    @Delete
    suspend fun delete(report: Report)

    @Query("SELECT * from Reports WHERE id = :id")
    fun getItem(id: Int): Flow<Report?>

    @Query("SELECT * from Reports ORDER BY id ASC")
    fun getAllItems(): Flow<List<Report>>

    @Query("SELECT * from Reports WHERE userId = :userId ORDER BY id ASC")
    fun getItemsByUserId(userId: Int): Flow<List<Report>>

    @Query("SELECT COUNT(*) FROM Reports WHERE userId = :userId")
    fun getReportCountByUserId(userId: Int): Flow<Int>
}
