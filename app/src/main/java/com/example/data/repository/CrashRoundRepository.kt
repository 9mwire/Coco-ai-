package com.example.data.repository

import com.example.data.database.CrashRoundDao
import com.example.data.database.CrashRoundEntity
import kotlinx.coroutines.flow.Flow

/**
 * Storage boundary only. An authorised source adapter must supply real provider data.
 */
class CrashRoundRepository(private val dao: CrashRoundDao) {
    val roundCount: Flow<Int> = dao.observeCount()

    fun latestRounds(limit: Int = 1000): Flow<List<CrashRoundEntity>> =
        dao.observeLatest(limit.coerceIn(1, 10_000))

    suspend fun saveVerifiedRound(round: CrashRoundEntity): SaveRoundResult {
        val invalid = validate(round)
        if (invalid != null) return SaveRoundResult.Rejected(invalid)
        val id = dao.insertRound(round)
        if (id == -1L) return SaveRoundResult.Duplicate(round.roundId)
        dao.pruneToLatest(10_000)
        return SaveRoundResult.Saved(round.roundId)
    }

    suspend fun saveVerifiedBatch(rounds: List<CrashRoundEntity>): BatchSaveResult {
        val valid = rounds.filter { validate(it) == null }
        val rejected = rounds.size - valid.size
        if (valid.isEmpty()) return BatchSaveResult(0, 0, rejected)
        val ids = dao.insertRounds(valid)
        val saved = ids.count { it != -1L }
        if (saved > 0) dao.pruneToLatest(10_000)
        return BatchSaveResult(saved, ids.size - saved, rejected)
    }

    private fun validate(round: CrashRoundEntity): String? {
        if (round.roundId.isBlank()) return "Missing provider round ID."
        if (!round.multiplier.isFinite() || round.multiplier < 1.0) return "Multiplier must be finite and at least 1.00x."
        if (round.timestamp <= 0L) return "Missing or invalid round timestamp."
        if (round.source.isBlank()) return "Missing source identifier."
        if (!round.verified) return "Only verified source results can be stored."
        return null
    }
}

sealed interface SaveRoundResult {
    data class Saved(val roundId: String) : SaveRoundResult
    data class Duplicate(val roundId: String) : SaveRoundResult
    data class Rejected(val reason: String) : SaveRoundResult
}

data class BatchSaveResult(val saved: Int, val duplicates: Int, val rejected: Int)
