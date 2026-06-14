package com.example.a220997_aqil_sirnelson_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Reports")
data class Report (
    @PrimaryKey
    val id: Int = 0,
    val userId: Int = 0,
    val subject: String = "",
    val category: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",
    val evidenceImage: String? = null
)