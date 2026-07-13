package com.example.data.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_logs")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val role: String, // "user" or "model"
    val message: String
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_logs ORDER BY timestamp ASC")
    fun getChatHistoryFlow(): Flow<List<ChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatEntity): Long

    @Query("DELETE FROM chat_logs")
    suspend fun clearHistory()
}
