package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LimboResultDao {
    @Query("SELECT * FROM limbo_results ORDER BY COALESCE(sourceTimestamp, collectedAt) DESC")
    fun observeAll(): Flow<List<LimboResultEntity>>

    @Query("SELECT * FROM limbo_results ORDER BY COALESCE(sourceTimestamp, collectedAt) DESC LIMIT :limit")
    suspend fun latest(limit: Int = 100): List<LimboResultEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(result: LimboResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(results: List<LimboResultEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM limbo_results")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM limbo_results WHERE sourceId = :sourceId AND sourceResultId = :sourceResultId LIMIT 1")
    suspend fun findBySourceId(sourceId: String, sourceResultId: String): LimboResultEntity?
}