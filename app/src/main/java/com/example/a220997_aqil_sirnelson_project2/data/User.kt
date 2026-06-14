package com.example.a220997_aqil_sirnelson_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: Int = 0,
    val username: String = "",
    val password: String = ""
)