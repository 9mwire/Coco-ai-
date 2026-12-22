package com.example.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "limbo_results",
    indices = [
        Index(value = ["sourceId", "sourceResultId"], unique = true),
        Index(value = ["sourceTimestamp"]),
        Index(value = ["collectedAt"])
    ]
)
data class LimboResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: String,
    val sourceResultId: String?,
    val multiplier: String,
    val sourceTimestamp: Long?,
    val collectedAt: Long,
    val verificationStatus: String = "UNVERIFIED",
    val clientSeed: String? = null,
    val revealedServerSeed: String? = null,
    val serverSeedHash: String? = null,
    val nonce: Long? = null
)