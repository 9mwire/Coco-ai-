package com.example.data.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.PrimaryKey
import kotlinx.coroutines.flow.Flow

/**
 * One completed Crash round received from an identified source.
 * roundId must come from the source; the app must never invent a provider ID.
 */
@Entity(tableName = "crash_rounds", indices = [Index(value = ["timestamp"])])
data class CrashRoundEntity(
    @PrimaryKey val roundId: String,
    val multiplier: Double,
    val timestamp: Long,
    val source: String,
    val verified: Boolean
)

@Dao
interface CrashRoundDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRound(round: CrashRoundEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRounds(rounds: List<CrashRoundEntity>): List<Long>

    @Query("SELECT * FROM crash_rounds ORDER BY timestamp DESC LIMIT :limit")
    fun observeLatest(limit: Int = 1000): Flow<List<CrashRoundEntity>>

    @Query("SELECT COUNT(*) FROM crash_rounds")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM crash_rounds")
    suspend fun count(): Int

    /** Keep only the newest rounds so local storage stays bounded. */
    @Query("DELETE FROM crash_rounds WHERE roundId NOT IN (SELECT roundId FROM crash_rounds ORDER BY timestamp DESC, roundId DESC LIMIT :keep)")
    suspend fun pruneToLatest(keep: Int = 10_000): Int
}
