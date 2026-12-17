package com.example.data.repository

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.database.CrashRoundEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Exports only rounds already stored in Coco AI's local Room database. */
object CrashRoundsCsvExporter {
    fun exportAndShare(context: Context, rounds: List<CrashRoundEntity>) {
        if (rounds.isEmpty()) return
        val directory = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(directory, "coco_crash_rounds_$stamp.csv")
        val csv = buildString {
            appendLine("round_id,multiplier,timestamp_utc,source,verified")
            rounds.sortedBy { it.timestamp }.forEach { round ->
                appendLine(listOf(
                    round.roundId,
                    String.format(Locale.US, "%.2f", round.multiplier),
                    round.timestamp.toString(),
                    round.source,
                    round.verified.toString()
                ).joinToString(",") { escapeCsv(it) })
            }
        }
        file.writeText(csv, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Coco AI Crash history")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Crash history"))
    }

    private fun escapeCsv(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else value
}
