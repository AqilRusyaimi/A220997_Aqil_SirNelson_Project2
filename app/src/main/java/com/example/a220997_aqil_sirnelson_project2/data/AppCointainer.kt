package com.example.a220997_aqil_sirnelson_project2.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

/**
 * App container for Dependency injection.
 */
interface AppContainer {
    val reportsRepository: ReportsRepository
    val usersRepository: UsersRepository
}

/**
 * [AppContainer] implementation that provides instance of [SyncingReportsRepository]
 */
class AppDataContainer(private val context: Context) : AppContainer {
    
    private val database by lazy { ReportDatabase.getDatabase(context) }

    /**
     * Implementation for [ReportsRepository] with Syncing capability
     */
    override val reportsRepository: ReportsRepository by lazy {
        SyncingReportsRepository(
            local = OfflineReportsRepository(database.reportDao()),
            remote = FirebaseReportsRepository()
        )
    }

    /**
     * Implementation for [UsersRepository] with Syncing capability
     */
    override val usersRepository: UsersRepository by lazy {
        SyncingUsersRepository(
            local = OfflineUsersRepository(database.userDao()),
            remote = FirebaseUsersRepository()
        )
    }
}

class OfflineUsersRepository(private val userDao: UserDao) : UsersRepository {
    override fun getAllUsersStream(): Flow<List<User>> = userDao.getAllUsers()

    override fun getUserStream(id: Int): Flow<User?> = userDao.getUserStream(id)

    override fun getUserByUsername(username: String): Flow<User?> = userDao.getUserByUsername(username)

    override suspend fun insertUser(user: User): Long = userDao.insert(user)

    override suspend fun deleteUser(user: User) = userDao.delete(user)

    override suspend fun updateUser(user: User) = userDao.update(user)
}
