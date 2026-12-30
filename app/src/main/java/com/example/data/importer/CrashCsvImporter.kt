package com.example.data.importer

import android.content.ContentResolver
import android.net.Uri
import com.example.data.database.VerifiedCrashRoundEntity
import java.io.BufferedReader
import java.io.InputStreamReader

object CrashCsvImporter {
    fun read(resolver: ContentResolver, uri: Uri): Sequence<VerifiedCrashRoundEntity> = sequence {
        val stream = resolver.openInputStream(uri) ?: error("Cannot open selected CSV")
        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            val header = reader.readLine()?.trim()?.removePrefix("\uFEFF") ?: error("CSV is empty")
            val columns = header.split(',').map { it.trim().lowercase() }
            val roundCol = columns.indexOf("round_index")
            val hashCol = columns.indexOf("game_hash")
            val bustCol = columns.indexOf("calculated_bust_x")
            val statusCol = columns.indexOf("verification_status")
            require(roundCol >= 0 && hashCol >= 0 && bustCol >= 0) { "Select the Coco 100,000-round CSV export" }
            var lineNo = 1
            while (true) {
                val line = reader.readLine() ?: break
                lineNo++
                if (line.isBlank()) continue
                val cells = line.split(',')
                try {
                    val round = cells[roundCol].trim().toInt()
                    val hash = cells[hashCol].trim().lowercase()
                    val bust = cells[bustCol].trim().toDouble()
                    val status = if (statusCol >= 0 && statusCol < cells.size) cells[statusCol].trim() else "calculated_from_csv"
                    require(round > 0 && hash.matches(Regex("[0-9a-f]{64}")) && bust.isFinite() && bust >= 1.0)
                    yield(VerifiedCrashRoundEntity(hash, round, bust, status))
                } catch (e: Exception) {
                    throw IllegalArgumentException("Invalid CSV line " + lineNo + ": " + (e.message ?: "bad value"))
                }
            }
        }
    }
}
