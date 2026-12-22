package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LimboCollectionStateDao {
    @Query("SELECT * FROM limbo_collection_state WHERE sourceId = :sourceId LIMIT 1")
    fun observe(sourceId: String): Flow<LimboCollectionStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: LimboCollectionStateEntity)

    @Update
    suspend fun update(state: LimboCollectionStateEntity)
}