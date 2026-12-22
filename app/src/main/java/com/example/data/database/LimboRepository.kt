package com.example.data.database

import kotlinx.coroutines.flow.Flow

class LimboRepository(private val database: CocoDatabase) {
    private val results = database.limboResultDao()

    fun observeResults(): Flow<List<LimboResultEntity>> = results.observeAll()
    fun observeCount(): Flow<Int> = results.observeCount()

    suspend fun importMultipliers(values: List<Double>, importedAt: Long = System.currentTimeMillis()): Int {
        val rows = values.mapIndexed { index, value ->
            LimboResultEntity(
                sourceId = "manual-import",
                sourceResultId = "import-$importedAt-$index",
                multiplier = value.toString(),
                sourceTimestamp = null,
                collectedAt = importedAt
            )
        }
        return results.insertAll(rows).count { it != -1L }
    }
}