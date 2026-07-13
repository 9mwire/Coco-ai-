package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "prediction_logs")
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameType: String,
    val timestamp: Long,
    val inputs: String,
    val predictionResult: String,
    val note: String = "",
    val feedback: Int = 0 // 0 = none, 1 = correct, -1 = incorrect
)

@Dao
interface PredictionDao {
    @Query("SELECT * FROM prediction_logs ORDER BY timestamp DESC")
    fun getAllPredictionsFlow(): Flow<List<PredictionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: PredictionEntity): Long

    @Update
    suspend fun updatePrediction(prediction: PredictionEntity)

    @Delete
    suspend fun deletePrediction(prediction: PredictionEntity)

    @Query("DELETE FROM prediction_logs")
    suspend fun clearAll()
}
