package com.example.data.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "verified_crash_rounds")
data class VerifiedCrashRoundEntity(
    @PrimaryKey val gameHash: String,
    val roundIndex: Int,
    val calculatedBust: Double,
    val verificationStatus: String
)

@Dao
interface VerifiedCrashRoundDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBatch(rows: List<VerifiedCrashRoundEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM verified_crash_rounds")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM verified_crash_rounds")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM verified_crash_rounds WHERE calculatedBust < 2.0")
    suspend fun countBelow2x(): Int

    @Query("SELECT COUNT(*) FROM verified_crash_rounds WHERE calculatedBust >= 10.0")
    suspend fun countAtLeast10x(): Int

    @Query("SELECT AVG(calculatedBust) FROM verified_crash_rounds")
    suspend fun averageMultiplier(): Double?
}
