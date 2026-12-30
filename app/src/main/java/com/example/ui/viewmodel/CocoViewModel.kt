package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.CocoDatabase
import com.example.data.database.ChatEntity
import com.example.data.database.PredictionEntity
import com.example.data.database.VerifiedCrashRoundEntity
import com.example.data.importer.CrashCsvImporter
import com.example.data.repository.PredictionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.pow

class CocoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CocoDatabase.getDatabase(application)
    private val repository = PredictionRepository(db.predictionDao(), db.chatDao(), db.verifiedCrashRoundDao())

    val savedPredictions: StateFlow<List<PredictionEntity>> = repository.allPredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val chatHistory: StateFlow<List<ChatEntity>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val verifiedRoundCount: StateFlow<Int> = repository.verifiedRoundCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    var importStatus by mutableStateOf("")
    var isImporting by mutableStateOf(false)

    var crashInputText by mutableStateOf("1.25, 4.80, 1.05, 12.30, 2.10, 1.85, 3.20")
    var crashAiPrediction by mutableStateOf("")
    var isCrashLoading by mutableStateOf(false)
    var crashStats by mutableStateOf<CrashStats?>(null)

    // Legacy state is retained so older screens/tests remain source-compatible.
    var diceInputText by mutableStateOf("45, 89, 12, 67, 3, 50, 92, 18, 71")
    var diceTargetValue by mutableStateOf(50.0f)
    var diceIsOver by mutableStateOf(true)
    var diceAiPrediction by mutableStateOf("")
    var isDiceLoading by mutableStateOf(false)
    var diceStats by mutableStateOf<DiceStats?>(null)
    var minesCount by mutableStateOf(3)
    var minesClearedCells by mutableStateOf<Set<Int>>(emptySet())
    var minesAiPrediction by mutableStateOf("")
    var isMinesLoading by mutableStateOf(false)
    var plinkoRows by mutableStateOf(10)
    var plinkoRisk by mutableStateOf("Medium")
    var chatMessageInput by mutableStateOf("")
    var isChatLoading by mutableStateOf(false)

    init { calculateCrashStats() }

    fun importVerifiedCrashCsv(uri: Uri) {
        if (isImporting) return
        isImporting = true
        importStatus = "Reading CSV file..."
        viewModelScope.launch {
            try {
                val resolver = getApplication<Application>().contentResolver
                val rows = CrashCsvImporter.read(resolver, uri)
                var read = 0
                var inserted = 0
                val batch = ArrayList<VerifiedCrashRoundEntity>(500)
                for (row in rows) {
                    batch.add(row)
                    read++
                    if (batch.size == 500) {
                        inserted += repository.insertVerifiedRounds(batch).count { it != -1L }
                        batch.clear()
                    }
                }
                if (batch.isNotEmpty()) inserted += repository.insertVerifiedRounds(batch).count { it != -1L }
                importStatus = "CSV processed: " + read + " rows. Added " + inserted +
                    " new records. Database total: " + repository.verifiedRoundCountNow() + "."
            } catch (error: Exception) {
                importStatus = "Import failed: " + (error.localizedMessage ?: "Check the CSV file and try again.")
            } finally {
                isImporting = false
            }
        }
    }


    fun calculateCrashStats() {
        val parsed = parseCrashInput()
        if (parsed.isEmpty()) { crashStats = null; return }
        val count = parsed.size
        val avg = parsed.average()
        val instant = parsed.count { it < 1.2 }
        val low = parsed.count { it >= 1.2 && it < 2.0 }
        val medium = parsed.count { it >= 2.0 && it <= 10.0 }
        val high = parsed.count { it > 10.0 }
        var streak = 0
        for (value in parsed.asReversed()) { if (value < 2.0) streak++ else break }
        crashStats = CrashStats(
            count, avg, parsed.minOrNull() ?: 1.0, parsed.maxOrNull() ?: 1.0,
            instant * 100.0 / count, low * 100.0 / count,
            medium * 100.0 / count, high * 100.0 / count, streak
        )
    }

    private fun parseCrashInput(): List<Double> = crashInputText.split(",")
        .mapNotNull { it.trim().toDoubleOrNull() }
        .filter { it.isFinite() && it >= 1.0 }

    fun getCrashPrediction() {
        val values = parseCrashInput()
        if (values.size < 3) {
            crashAiPrediction = "Please enter at least 3 valid multipliers for a historical summary."
            return
        }
        isCrashLoading = true
        crashAiPrediction = "Coco is summarizing the historical data..."
        viewModelScope.launch {
            try {
                val stats = crashStats
                val prompt = """
                    Describe this Crash history, oldest to newest: ${values.joinToString(", ")}x.
                    Sample size: ${stats?.count ?: values.size}
                    Mean: ${String.format("%.3f", stats?.average ?: values.average())}x
                    Minimum: ${stats?.min}x; maximum: ${stats?.max}x
                    Below 1.2x: ${String.format("%.2f", stats?.instantCrashPercent ?: 0.0)}%
                    1.2x to below 2x: ${String.format("%.2f", stats?.lowCrashPercent ?: 0.0)}%
                    2x to 10x: ${String.format("%.2f", stats?.mediumCrashPercent ?: 0.0)}%
                    Above 10x: ${String.format("%.2f", stats?.highCrashPercent ?: 0.0)}%
                    Current trailing below-2x streak: ${stats?.coldStreak ?: 0}
                    Explain the sample size and descriptive statistics only. Do not forecast the next
                    round, say any multiplier is due, invent confidence, or recommend a bet.
                    Independent rounds may not be predictable from previous outcomes.
                """.trimIndent()
                val report = repository.generatePrediction("Crash", prompt)
                crashAiPrediction = report
                repository.insertPrediction(PredictionEntity(
                    gameType = "Crash", timestamp = System.currentTimeMillis(),
                    inputs = values.joinToString(", ") + "x", predictionResult = report
                ))
            } finally { isCrashLoading = false }
        }
    }

    fun calculateDiceStats() { diceStats = null }
    fun getDicePrediction() { diceAiPrediction = "Coco AI is focused on Crash analytics." }
    fun toggleMinesCell(index: Int) {
        minesClearedCells = if (index in minesClearedCells) minesClearedCells - index
        else if (minesClearedCells.size < 25 - minesCount) minesClearedCells + index
        else minesClearedCells
    }
    fun clearMinesGrid() { minesClearedCells = emptySet() }
    fun getMinesStrategy() { minesAiPrediction = "Coco AI is focused on Crash analytics." }

    fun getPlinkoBinProbabilities(): List<Float> {
        val rows = plinkoRows.coerceIn(8, 16)
        val denominator = 2.0.pow(rows.toDouble())
        return (0..rows).map { index ->
            val n = rows
            var combination = 1.0
            for (k in 1..minOf(index, n - index)) {
                combination = combination * (n - k + 1) / k
            }
            (combination / denominator).toFloat()
        }
    }
    fun getPlinkoMultipliers(): List<Double> =
        List(plinkoRows.coerceIn(8, 16) + 1) { index ->
            val edgeDistance = minOf(index, plinkoRows - index).toDouble()
            when (plinkoRisk) {
                "Low" -> 0.5 + edgeDistance * 0.12
                "High" -> 0.2 + (plinkoRows - edgeDistance) * 0.5
                else -> 0.3 + (plinkoRows - edgeDistance) * 0.25
            }
        }
    fun getPlinkoExpectedValue(): Double {
        val probabilities = getPlinkoBinProbabilities()
        val multipliers = getPlinkoMultipliers()
        return probabilities.indices.sumOf { probabilities[it].toDouble() * multipliers[it] }
    }

    fun sendChatMessage() {
        val message = chatMessageInput.trim()
        if (message.isEmpty() || isChatLoading) return
        chatMessageInput = ""
        isChatLoading = true
        viewModelScope.launch {
            try {
                repository.insertChatMessage("user", message)
                val answer = repository.generatePrediction("Crash", message)
                repository.insertChatMessage("model", answer)
            } finally { isChatLoading = false }
        }
    }
    fun clearChat() { viewModelScope.launch { repository.clearChatHistory() } }
    fun clearAllPredictionLogs() { viewModelScope.launch { repository.clearAllPredictions() } }
    fun deletePredictionLog(prediction: PredictionEntity) {
        viewModelScope.launch { repository.deletePrediction(prediction) }
    }
    fun updatePredictionFeedback(prediction: PredictionEntity, feedback: Int) {
        viewModelScope.launch { repository.updatePrediction(prediction.copy(feedback = feedback)) }
    }

}

data class CrashStats(
    val count: Int, val average: Double, val min: Double, val max: Double,
    val instantCrashPercent: Double, val lowCrashPercent: Double,
    val mediumCrashPercent: Double, val highCrashPercent: Double, val coldStreak: Int
)
data class DiceStats(
    val count: Int, val average: Float, val min: Int, val max: Int,
    val over50Percent: Float, val under50Percent: Float
)

class CocoViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CocoViewModel::class.java)) return CocoViewModel(application) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
