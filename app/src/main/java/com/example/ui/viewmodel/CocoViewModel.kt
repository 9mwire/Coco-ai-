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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CocoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CocoDatabase.getDatabase(application)
    private val repository = PredictionRepository(db.predictionDao(), db.chatDao())

    // --- Saved Data Flow ---
    val savedPredictions: StateFlow<List<PredictionEntity>> = repository.allPredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatHistory: StateFlow<List<ChatEntity>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: Crash Game ---
    var crashInputText by mutableStateOf("1.25, 4.80, 1.05, 12.30, 2.10, 1.85, 3.20")
    var crashAiPrediction by mutableStateOf("")
    var isCrashLoading by mutableStateOf(false)
    var crashStats by mutableStateOf<CrashStats?>(null)

    // --- State: Dice Game ---
    var diceInputText by mutableStateOf("45, 89, 12, 67, 3, 50, 92, 18, 71")
    var diceTargetValue by mutableStateOf(50.0f)
    var diceIsOver by mutableStateOf(true) // true for rolling over, false for rolling under
    var diceAiPrediction by mutableStateOf("")
    var isDiceLoading by mutableStateOf(false)
    var diceStats by mutableStateOf<DiceStats?>(null)

    // --- State: Mines Game ---
    var minesCount by mutableStateOf(3)
    var minesClearedCells by mutableStateOf<Set<Int>>(emptySet()) // 0 to 24 indices clicked
    var minesAiPrediction by mutableStateOf("")
    var isMinesLoading by mutableStateOf(false)

    // --- State: Plinko Game ---
    var plinkoRows by mutableStateOf(10) // 8 to 16
    var plinkoRisk by mutableStateOf("Medium") // "Low", "Medium", "High"

    // --- State: Mascot Chat ---
    var chatMessageInput by mutableStateOf("")
    var isChatLoading by mutableStateOf(false)

    init {
        // Calculate initial stats
        calculateCrashStats()
        calculateDiceStats()
    }

    // --- Operations: Crash ---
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
        val lowCrashCount = parsed.count { it in 1.2..2.0 }
        val midCrashCount = parsed.count { it in 2.0..10.0 }
        val highCrashCount = parsed.count { it > 10.0 }

        // calculate consecutive games under 2x (cold streak)
        var streak = 0
        for (m in parsed.reversed()) {
            if (m < 2.0) streak++ else break
        }

        crashStats = CrashStats(
            count = count,
            average = avg,
            min = min,
            max = max,
            instantCrashPercent = (instantCrashCount.toDouble() / count) * 100,
            lowCrashPercent = (lowCrashCount.toDouble() / count) * 100,
            mediumCrashPercent = (midCrashCount.toDouble() / count) * 100,
            highCrashPercent = (highCrashCount.toDouble() / count) * 100,
            coldStreak = streak
        )
    }

    private fun parseCrashInput(): List<Double> {
        return crashInputText.split(",")
            .mapNotNull { it.trim().toDoubleOrNull() }
            .filter { it >= 1.0 }
    }

    fun getCrashPrediction() {
        val multipliers = parseCrashInput()
        if (multipliers.size < 3) {
            crashAiPrediction = "Please enter at least 3 multipliers so Coco can sink his teeth into the pattern!"
            return
        }

        isCrashLoading = true
        crashAiPrediction = "Coco is crunching the numbers in the neural swamp..."

        viewModelScope.launch {
            val stats = crashStats
            val prompt = """
                Perform a deep neural and statistical analysis on this Crash game sequence: ${multipliers.joinToString(", ")}x.
                
                Calculate / predict:
                1. Expected crash zone for the NEXT round (e.g. Low risk: 1.1x-1.5x, Mid risk: 1.5x-3.0x, High risk: 3.0x+).
                2. Trend analysis (Are we on a cold or hot run? Is a high multiplier overdue?).
                3. Bankroll multiplier target (What target multiplier should I set to cash out with 80% confidence?).
                4. Smart bet recommendation (Low risk, medium risk, high risk strategy recommendation based on Kelly Criterion).
                
                Here are some pre-calculated stats:
                - Input Count: ${stats?.count ?: multipliers.size}
                - Average Multiplier: ${String.format("%.2f", stats?.average ?: 1.0)}x
                - Instant Crash (<1.2x) Rate: ${String.format("%.1f", stats?.instantCrashPercent ?: 0.0)}%
                - Max Multiplier: ${stats?.max}x
                - Current Consecutive Low (<2x) Runs: ${stats?.coldStreak}
                
                Give an exciting, smart, mathematically-sound prediction. Remind me that outcomes are ultimately random.
            """.trimIndent()

            val prediction = repository.generatePrediction("Crash", prompt)
            crashAiPrediction = prediction
            isCrashLoading = false

            // Automatically save to local Room logs
            repository.insertPrediction(
                PredictionEntity(
                    gameType = "Crash",
                    timestamp = System.currentTimeMillis(),
                    inputs = multipliers.joinToString(", ") + "x",
                    predictionResult = prediction
                )
            )
        }
    }

    // --- Operations: Dice ---
    fun calculateDiceStats() {
        val parsed = parseDiceInput()
        if (parsed.isEmpty()) {
            diceStats = null
            return
        }
        val count = parsed.size
        val avg = parsed.average()
        val min = parsed.minOrNull() ?: 0
        val max = parsed.maxOrNull() ?: 100
        val over50 = parsed.count { it > 50 }
        val under50 = parsed.count { it < 50 }

        diceStats = DiceStats(
            count = count,
            average = avg.toFloat(),
            min = min,
            max = max,
            over50Percent = (over50.toFloat() / count) * 100,
            under50Percent = (under50.toFloat() / count) * 100
        )
    }

    private fun parseDiceInput(): List<Int> {
        return diceInputText.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..100 }
    }

    fun getDicePrediction() {
        val rolls = parseDiceInput()
        if (rolls.size < 3) {
            diceAiPrediction = "Please enter at least 3 dice rolls so I can spot the cycle!"
            return
        }

        isDiceLoading = true
        diceAiPrediction = "Coco is rolling the statistical models..."

        viewModelScope.launch {
            val stats = diceStats
            val prompt = """
                Analyze this Dice roll history (0-100 values): ${rolls.joinToString(", ")}.
                The user's current targeted win condition is to roll: ${if (diceIsOver) "OVER" else "UNDER"} ${diceTargetValue}.
                
                Perform analysis and prediction on:
                1. The NEXT predicted roll interval (e.g., 0-25, 26-50, 51-75, 76-100) and probability of hitting the current target.
                2. Sequence cycle analysis (Are the rolls oscillating? Any standard deviation cluster anomalies?).
                3. Expected return / risk analysis of target: ${diceTargetValue} with current setting.
                4. Suggested Dice target and win chance setting to maximize expected value using Kelly Criterion bankroll management.
                
                Precalculated stats:
                - Input Count: ${stats?.count ?: rolls.size}
                - Historical Average: ${String.format("%.1f", stats?.average ?: 50.0f)}
                - High rolls (>50) rate: ${String.format("%.1f", stats?.over50Percent ?: 50f)}%
                - Low rolls (<50) rate: ${String.format("%.1f", stats?.under50Percent ?: 50f)}%
                
                Give an exciting, smart, and math-driven response. Keep it friendly and snappy!
            """.trimIndent()

            val prediction = repository.generatePrediction("Dice", prompt)
            diceAiPrediction = prediction
            isDiceLoading = false

            // Save to logs
            repository.insertPrediction(
                PredictionEntity(
                    gameType = "Dice",
                    timestamp = System.currentTimeMillis(),
                    inputs = rolls.joinToString(", ") + " (Target: ${if (diceIsOver) ">" else "<"}${diceTargetValue.toInt()})",
                    predictionResult = prediction
                )
            )
        }
    }

    // --- Operations: Mines ---
    fun toggleMinesCell(index: Int) {
        if (minesClearedCells.contains(index)) {
            minesClearedCells = minesClearedCells - index
        } else {
            if (minesClearedCells.size < 25 - minesCount) {
                minesClearedCells = minesClearedCells + index
            }
        }
    }

    fun clearMinesGrid() {
        minesClearedCells = emptySet()
        minesAiPrediction = ""
    }

    fun getMinesStrategy() {
        isMinesLoading = true
        minesAiPrediction = "Coco is mapping out safe steps in the minefield..."

        viewModelScope.launch {
            val totalCells = 25
            val remainingCells = totalCells - minesClearedCells.size
            val remainingMines = minesCount // Simplification assuming no mines have been hit
            val riskPercentage = (remainingMines.toFloat() / remainingCells.toFloat()) * 100

            val prompt = """
                Analyze the current state of a 5x5 Mines grid (total 25 squares).
                - Total Mines configured: $minesCount
                - Safe squares already cleared by player: ${minesClearedCells.size} (indices: ${minesClearedCells.joinToString(", ")})
                - Remaining uncleared squares: $remainingCells
                - Mathematical probability of hitting a mine on the next tap: ${String.format("%.2f", riskPercentage)}%
                
                Provide:
                1. Immediate Tactical Action: Should the player TAP another square or CASH OUT right now?
                2. Risk/Reward analysis: What is the current payout multiplier vs risk factor?
                3. Tap sequence strategy: How many taps are mathematically optimal for a $minesCount-mine configuration before risk exceeds healthy thresholds?
                4. Coco's Crocodile gut feeling: Playful and statistics-based advice!
                
                Make it incredibly clear, friendly, and analytical.
            """.trimIndent()

            val prediction = repository.generatePrediction("Mines", prompt)
            minesAiPrediction = prediction
            isMinesLoading = false

            repository.insertPrediction(
                PredictionEntity(
                    gameType = "Mines",
                    timestamp = System.currentTimeMillis(),
                    inputs = "$minesCount Mines, Cleared: ${minesClearedCells.size}/25",
                    predictionResult = prediction
                )
            )
        }
    }

    // --- Operations: Plinko ---
    fun getPlinkoBinProbabilities(): List<Float> {
        val n = plinkoRows
        val probs = mutableListOf<Float>()
        // Binomial formula calculation: P(k) = C(n, k) * (0.5)^n
        var comb = 1.0
        val divisor = Math.pow(2.0, n.toDouble())
        for (k in 0..n) {
            if (k > 0) {
                comb = comb * (n - k + 1) / k
            }
            probs.add((comb / divisor).toFloat())
        }
        return probs
    }

    fun getPlinkoMultipliers(): List<Double> {
        // Multipliers based on rows and risk level (approximate to standard Plinko designs)
        return when (plinkoRisk) {
            "Low" -> {
                when (plinkoRows) {
                    8 -> listOf(5.6, 1.6, 1.1, 1.0, 0.5, 1.0, 1.1, 1.6, 5.6)
                    10 -> listOf(8.9, 3.0, 1.4, 1.1, 1.0, 0.5, 1.0, 1.1, 1.4, 3.0, 8.9)
                    12 -> listOf(11.0, 4.0, 1.6, 1.2, 1.1, 1.0, 0.5, 1.0, 1.1, 1.2, 1.6, 4.0, 11.0)
                    14 -> listOf(13.0, 5.5, 1.9, 1.3, 1.2, 1.1, 1.0, 0.5, 1.0, 1.1, 1.2, 1.3, 1.9, 5.5, 13.0)
                    else -> listOf(16.0, 7.0, 2.0, 1.4, 1.3, 1.1, 1.1, 1.0, 0.5, 1.0, 1.1, 1.1, 1.4, 2.0, 7.0, 16.0, 16.0)
                }
            }
            "High" -> {
                when (plinkoRows) {
                    8 -> listOf(29.0, 4.0, 1.5, 0.3, 0.2, 0.3, 1.5, 4.0, 29.0)
                    10 -> listOf(76.0, 10.0, 3.0, 0.9, 0.3, 0.2, 0.3, 0.9, 3.0, 10.0, 76.0)
                    12 -> listOf(170.0, 24.0, 8.1, 2.0, 0.7, 0.2, 0.2, 0.2, 0.7, 2.0, 8.1, 24.0, 170.0)
                    14 -> listOf(420.0, 56.0, 18.0, 5.0, 1.9, 0.3, 0.2, 0.2, 0.2, 0.3, 1.9, 5.0, 18.0, 56.0, 420.0)
                    else -> listOf(1000.0, 130.0, 26.0, 9.0, 4.0, 2.0, 0.2, 0.2, 0.2, 0.2, 0.2, 2.0, 4.0, 9.0, 26.0, 130.0, 1000.0)
                }
            }
            else -> { // Medium
                when (plinkoRows) {
                    8 -> listOf(13.0, 3.0, 1.3, 0.7, 0.4, 0.7, 1.3, 3.0, 13.0)
                    10 -> listOf(22.0, 5.0, 2.0, 1.4, 0.6, 0.4, 0.6, 1.4, 2.0, 5.0, 22.0)
                    12 -> listOf(33.0, 11.0, 4.0, 2.0, 1.1, 0.6, 0.3, 0.6, 1.1, 2.0, 4.0, 11.0, 33.0)
                    14 -> listOf(58.0, 15.0, 7.0, 4.0, 1.9, 1.0, 0.5, 0.2, 0.5, 1.0, 1.9, 4.0, 7.0, 15.0, 58.0)
                    else -> listOf(110.0, 41.0, 15.0, 7.0, 4.0, 1.9, 1.0, 0.5, 0.2, 0.5, 1.0, 1.9, 4.0, 7.0, 15.0, 41.0, 110.0)
                }
            }
        }
    }

    fun getPlinkoExpectedValue(): Double {
        val probs = getPlinkoBinProbabilities()
        val mults = getPlinkoMultipliers()
        var ev = 0.0
        val size = minOf(probs.size, mults.size)
        for (i in 0 until size) {
            ev += probs[i] * mults[i]
        }
        return ev
    }

    // --- Operations: Chat ---
    fun sendChatMessage() {
        val userMsg = chatMessageInput.trim()
        if (userMsg.isEmpty()) return

        chatMessageInput = ""
        isChatLoading = true

        viewModelScope.launch {
            // Save user message to DB
            repository.insertChatMessage("user", userMsg)

            // Gather context from existing chat history to support conversation flow
            val fullHistory = chatHistory.value
            val historyPrompt = StringBuilder()
            historyPrompt.append("This is an ongoing conversation with user godwin9louis@gmail.com.\n")
            
            // Limit to last 8 messages to stay safe on token limits
            val recentHistory = fullHistory.takeLast(8)
            for (msg in recentHistory) {
                historyPrompt.append("${if (msg.role == "user") "User" else "Coco"}: ${msg.message}\n")
            }
            historyPrompt.append("User: $userMsg\n")
            historyPrompt.append("Coco: ")

            val response = repository.generatePrediction(
                gameType = "Mascot Chat",
                prompt = historyPrompt.toString()
            )

            // Save model response to DB
            repository.insertChatMessage("model", response)
            isChatLoading = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
            // Add initial welcome from Coco
            repository.insertChatMessage(
                role = "model",
                message = "Chomp! Welcome to my statistical lair! 🐊 I am Coco, your mathematical gaming companion. Toss me a question about Crash multipliers, Dice seeds, Mines probabilities, or Plinko risk curves, and let's dissect the numbers together! Remember, have fun and stay snappy!"
            )
        }
    }

    // --- Operations: History Logs ---
    fun updatePredictionFeedback(prediction: PredictionEntity, feedback: Int) {
        viewModelScope.launch {
            repository.updatePrediction(prediction.copy(feedback = feedback))
        }
    }

    fun deletePredictionLog(prediction: PredictionEntity) {
        viewModelScope.launch {
            repository.deletePrediction(prediction)
        }
    }

    fun clearAllPredictionLogs() {
        viewModelScope.launch {
            repository.clearAllPredictions()
        }
    }
}

// --- Helper Data Classes ---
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

// --- Factory ---
class CocoViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CocoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CocoViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
