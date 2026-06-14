package com.example.a220997_aqil_sirnelson_project2.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseReportsRepository : ReportsRepository {
    // Corrected URL for your region
    private val database = FirebaseDatabase.getInstance("https://a220997-aqil-nelson-project2-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("reports")

    override fun getAllReportsStream(): Flow<List<Report>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(Report::class.java) }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        database.addValueEventListener(listener)
        awaitClose { database.removeEventListener(listener) }
    }

    override fun getReportsByUserIdStream(userId: Int): Flow<List<Report>> = callbackFlow {
        val query = database.orderByChild("userId").equalTo(userId.toDouble())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(Report::class.java) }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override suspend fun insertReport(report: Report): Int {
        val key = database.push().key ?: return 0
        val newId = key.hashCode()
        val newReport = report.copy(id = newId)
        database.child(key).setValue(newReport).await()
        return newId
    }

    override suspend fun deleteReport(report: Report) {
        val snapshot = database.get().await()
        snapshot.children.forEach { child ->
            val r = child.getValue(Report::class.java)
            if (r?.id == report.id) {
                child.ref.removeValue().await()
            }
        }
    }

    override suspend fun updateReport(report: Report) {
        val snapshot = database.get().await()
        snapshot.children.forEach { child ->
            val r = child.getValue(Report::class.java)
            if (r?.id == report.id) {
                child.ref.setValue(report).await()
            }
        }
    }

    override fun getReportCountByUserIdStream(userId: Int): Flow<Int> = callbackFlow {
        val query = database.orderByChild("userId").equalTo(userId.toDouble())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.childrenCount.toInt())
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override fun getReportStream(id: Int): Flow<Report?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val report = snapshot.children
                    .mapNotNull { it.getValue(Report::class.java) }
                    .firstOrNull { it.id == id }
                trySend(report)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        database.addValueEventListener(listener)
        awaitClose { database.removeEventListener(listener) }
    }
}
