package com.example.a220997_aqil_sirnelson_project2.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirebaseUsersRepository : UsersRepository {
    private val database = FirebaseDatabase.getInstance("https://a220997-aqil-nelson-project2-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("users")

    override fun getAllUsersStream(): Flow<List<User>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        database.addValueEventListener(listener)
        awaitClose { database.removeEventListener(listener) }
    }

    override fun getUserStream(id: Int): Flow<User?> = callbackFlow {
        val query = database.orderByChild("id").equalTo(id.toDouble())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.children.firstOrNull()?.getValue(User::class.java)
                trySend(user)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override fun getUserByUsername(username: String): Flow<User?> = callbackFlow {
        val query = database.orderByChild("username").equalTo(username)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.children.firstOrNull()?.getValue(User::class.java)
                trySend(user)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override suspend fun insertUser(user: User): Long {
        val key = database.push().key ?: return -1
        val newId = key.hashCode()
        val userWithId = user.copy(id = newId)
        database.child(key).setValue(userWithId).await()
        return newId.toLong()
    }

    override suspend fun deleteUser(user: User) {
        val snapshot = database.orderByChild("id").equalTo(user.id.toDouble()).get().await()
        snapshot.children.forEach { it.ref.removeValue().await() }
    }

    override suspend fun updateUser(user: User) {
        val snapshot = database.orderByChild("id").equalTo(user.id.toDouble()).get().await()
        snapshot.children.forEach { it.ref.setValue(user).await() }
    }
}
