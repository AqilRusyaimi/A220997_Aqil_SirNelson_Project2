package com.example.a220997_aqil_sirnelson_project2.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SyncingUsersRepository(
    private val local: UsersRepository,
    private val remote: UsersRepository,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : UsersRepository {

    init {
        // Automatically sync remote users to local and remove local orphans
        remote.getAllUsersStream()
            .onEach { remoteUsers ->
                scope.launch {
                    val remoteIds = remoteUsers.map { it.id }.toSet()
                    val allLocal = local.getAllUsersStream().first()
                    
                    // 1. Delete local users that no longer exist in remote (removes orphans)
                    allLocal.forEach { localUser ->
                        if (localUser.id !in remoteIds) {
                            local.deleteUser(localUser)
                        }
                    }
                    
                    // 2. Sync remote users to local
                    remoteUsers.forEach { user ->
                        local.insertUser(user)
                    }
                }
            }
            .launchIn(scope)
    }

    override fun getAllUsersStream(): Flow<List<User>> = local.getAllUsersStream()
    override fun getUserStream(id: Int): Flow<User?> = local.getUserStream(id)
    override fun getUserByUsername(username: String): Flow<User?> = local.getUserByUsername(username)

    override suspend fun insertUser(user: User): Long {
        // 1. Save to remote first to get the official ID
        val newId = remote.insertUser(user)
        // 2. Save to local with the correct ID immediately
        local.insertUser(user.copy(id = newId.toInt()))
        return newId
    }

    override suspend fun deleteUser(user: User) {
        local.deleteUser(user)
        remote.deleteUser(user)
    }

    override suspend fun updateUser(user: User) {
        local.updateUser(user)
        remote.updateUser(user)
    }
}
