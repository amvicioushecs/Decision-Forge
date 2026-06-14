package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DecisionDao {
    @Query("SELECT * FROM decisions ORDER BY timestamp DESC")
    fun getAllDecisionsFlow(): Flow<List<Decision>>

    @Query("SELECT * FROM decisions WHERE id = :id LIMIT 1")
    suspend fun getDecisionById(id: Long): Decision?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecision(decision: Decision): Long

    @Update
    suspend fun updateDecision(decision: Decision)

    @Delete
    suspend fun deleteDecision(decision: Decision)
}
