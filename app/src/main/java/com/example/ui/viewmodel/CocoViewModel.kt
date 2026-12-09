package com.example.ui.viewmodel

import android.app.Application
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
import com.example.data.repository.PredictionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CocoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CocoDatabase.getDatabase(application)
    private val repository = PredictionRepository(db.predictionDao(), db.chatDao())

    val savedPredictions: StateFlow<List<PredictionEntity>> = repository.allPredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val chatHistory: StateFlow<List<ChatEntity>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var crashInputText by mutableStateOf("1.25, 4.80, 1.05, 12.30, 2.10, 1.85, 3.20")
    var crashAiPrediction by mutableStateOf("")
    var isCrashLoading by mutableStateOf(false)
    var crashStats by mutableStateOf<CrashStats?>(null)

    // Retained for source compatibility with existing data and screens.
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

    fun calculateCrashStats() {
        val parsed = parseCrashInput()
        if (parsed.isEmpty()) {
            crashStats = null
            return
        }
        val count = parsed.size
        val avg = parsed.average()
        val min = parsed.minOrNull() ?: 1.0
        val max = parsed.maxOrNull() ?: 1.0
        val instantCrashCount = parsed.count { it < 1.2 }
        val lowCrashCount = parsed.count { it >= 1.2 && it < 2.0 }
        val midCrashCount = parsed.count { it >= 2.0 && it <= 10.0 }
        val highCrashCount = parsed.count { it > 10.0 }
        var streak = 0
        for (multiplier in parsed.asReversed()) {
            if (multiplier < 2.0) streak++ else break
        }
        crashStats = CrashStats(
            count = count,
            average = avg,
            min = min,
            max = max,
            instantCrashPercent = instantCrashCount * 100.0 / count,
            lowCrashPercent = lowCrashCount * 100.0 / count,
            mediumCrashPercent = midCrashCount * 100.0 / count,
            highCrashPercent = highCrashCount * 100.0 / count,
            coldStreak = streak
        )
    }

    private fun parseCrashInput(): List<Double> =
        crashInputText.split(",")
            .mapNotNull { it.trim().toDoubleOrNull() }
            .filter { it.isFinite() && it >= 1.0 }

    fun getCrashPrediction() {
        val multipliers = parseCrashInput()
        if (multipliers.size < 3) {
            crashAiPrediction = "Please enter at least 3 valid multipliers for a historical summary."
            return
        }
        isCrashLoading = true
        crashAiPrediction = "Coco is summarizing the historical data..."
        viewModelScope.launch {
            try {
                val stats = crashStats
                val prompt = """
                    Provide a descriptive historical analysis of this Crash multiplier sequence,
                    entered oldest to newest: ${multipliers.joinToString(", ")}x.

                    Sample size: ${stats?.count ?: multipliers.size}
                    Historical arithmetic mean: ${String.format("%.3f", stats?.average ?: multipliers.average())}x
                    Historical minimum: ${stats?.min}x
                    Historical maximum: ${stats?.max}x
                    Historical below-1.2x rate: ${String.format("%.2f", stats?.instantCrashPercent ?: 0.0)}%
                    Historical 1.2x to below-2x rate: ${String.format("%.2f", stats?.lowCrashPercent ?: 0.0)}%
                    Historical 2x to 10x rate: ${String.format("%.2f", stats?.mediumCrashPercent ?: 0.0)}%
                    Historical above-10x rate: ${String.format("%.2f", stats?.highCrashPercent ?: 0.0)}%
                    Current trailing below-2x streak: ${stats?.coldStreak ?: 0}

                    Explain what these observations say about this sample and its limitations.
                    Do not forecast the next round, claim that a multiplier is due, invent confidence
                    levels, or recommend a bet. Clearly state that independent rounds may not be
                    predictable from prior outcomes and a small sample is especially uncertain.
                """.trimIndent()

                val prediction = repository.generatePrediction("Crash", prompt)
                crashAiPrediction = prediction
                repository.insertPrediction(
                    PredictionEntity(
                        gameType = "Crash",
                        timestamp = System.currentTimeMillis(),
                        inputs = multipliers.joinToString(", ") + "x",
                        predictionResult = prediction
                    )
                )
            } finally {
                isCrashLoading = false
            }
        }
    }

    fun calculateDiceStats() {
        diceStats = null
    }

    fun getDicePrediction() {
        diceAiPrediction = "Coco AI is now focused on Crash analytics."
    }

    fun toggleMinesCell(index: Int) {
        minesClearedCells = if (minesClearedCells.contains(index)) {
            minesClearedCells - index
        } else if (minesClearedCells.size < 25 - minesCount) {
            minesClearedCells + index
        } else minesClearedCells
    }

    fun clearMinesGrid() { minesClearedCells = emptySet() }

    fun sendChatMessage() {
        val message = chatMessageInput.trim()
        if (message.isEmpty() || isChatLoading) return
        chatMessageInput = ""
        isChatLoading = true
        viewModelScope.launch {
            try {
                repository.insertChatMessage("user", message)
                val answer = repository.generatePrediction(
                    "Crash",
                    message,
                    PredictionRepository.getCocoSystemPrompt()
                )
                repository.insertChatMessage("model", answer)
            } finally {
                isChatLoading = false
            }
        }
    }
}

data class CrashStats(
    val count: Int,
    val average: Double,
    val min: Double,
    val max: Double,
    val instantCrashPercent: Double,
    val lowCrashPercent: Double,
    val mediumCrashPercent: Double,
    val highCrashPercent: Double,
    val coldStreak: Int
)

data class DiceStats(
    val count: Int,
    val average: Float,
    val min: Int,
    val max: Int,
    val over50Percent: Float,
    val under50Percent: Float
)

class CocoViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CocoViewModel::class.java)) {
            return CocoViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
