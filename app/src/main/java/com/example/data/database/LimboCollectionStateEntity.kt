package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "limbo_collection_state")
data class LimboCollectionStateEntity(
    @PrimaryKey val sourceId: String,
    val enabled: Boolean = false,
    val lastSuccessfulPoll: Long? = null,
    val lastResultCursor: String? = null,
    val lastError: String? = null,
    val healthStatus: String = "NOT_CONFIGURED"
)