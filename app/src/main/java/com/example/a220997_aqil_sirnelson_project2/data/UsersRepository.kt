package com.example.a220997_aqil_sirnelson_project2.data

import kotlinx.coroutines.flow.Flow

interface UsersRepository {
    fun getAllUsersStream(): Flow<List<User>>
    fun getUserStream(id: Int): Flow<User?>
    fun getUserByUsername(username: String): Flow<User?>
    suspend fun insertUser(user: User): Long
    suspend fun deleteUser(user: User)
    suspend fun updateUser(user: User)
}