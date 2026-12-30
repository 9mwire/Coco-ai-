package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.RetrofitClient
import com.example.data.database.ChatDao
import com.example.data.database.ChatEntity
import com.example.data.database.PredictionDao
import com.example.data.database.PredictionEntity
import com.example.data.database.VerifiedCrashRoundDao
import com.example.data.database.VerifiedCrashRoundEntity
import com.example.data.model.Content
import com.example.data.model.GenerateContentRequest
import com.example.data.model.Part
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class PredictionRepository(
    private val predictionDao: PredictionDao,
    private val chatDao: ChatDao,
    private val verifiedCrashRoundDao: VerifiedCrashRoundDao
) {
    val allPredictions: Flow<List<PredictionEntity>> = predictionDao.getAllPredictionsFlow()
    suspend fun insertPrediction(prediction: PredictionEntity): Long = predictionDao.insertPrediction(prediction)
    suspend fun updatePrediction(prediction: PredictionEntity) = predictionDao.updatePrediction(prediction)
    suspend fun deletePrediction(prediction: PredictionEntity) = predictionDao.deletePrediction(prediction)
    suspend fun clearAllPredictions() = predictionDao.clearAll()

    val chatHistory: Flow<List<ChatEntity>> = chatDao.getChatHistoryFlow()
    suspend fun insertChatMessage(role: String, message: String) {
        chatDao.insertMessage(ChatEntity(timestamp = System.currentTimeMillis(), role = role, message = message))
    }
    suspend fun clearChatHistory() = chatDao.clearHistory()

    val verifiedRoundCount: Flow<Int> = verifiedCrashRoundDao.observeCount()
    suspend fun insertVerifiedRounds(rows: List<VerifiedCrashRoundEntity>) = verifiedCrashRoundDao.insertBatch(rows)
    suspend fun verifiedRoundCountNow() = verifiedCrashRoundDao.count()
    suspend fun verifiedBelow2x() = verifiedCrashRoundDao.countBelow2x()
    suspend fun verifiedAtLeast10x() = verifiedCrashRoundDao.countAtLeast10x()
    suspend fun verifiedAverage() = verifiedCrashRoundDao.averageMultiplier()

    suspend fun generatePrediction(
        gameType: String,
        prompt: String,
        systemPrompt: String = getCocoSystemPrompt()
    ): String {
        if (!BuildConfig.COCO_API_BASE_URL.startsWith("https://") ||
            BuildConfig.COCO_API_BASE_URL.contains("YOUR-WORKER", ignoreCase = true)
        ) {
            return "Coco's AI service is not connected yet. Configure the HTTPS COCO_API_BASE_URL backend. Local statistics and history remain available."
        }

        val body = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )
        return try {
            val response = RetrofitClient.service.generateContent(body)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Coco received an empty analysis response. Please try again."
        } catch (e: IOException) {
            "Network error: Coco could not reach the analysis service. Check your internet connection and backend URL."
        } catch (e: Exception) {
            "Coco service error: ${e.localizedMessage ?: "Please check the backend configuration."}"
        }
    }

    companion object {
        fun getCocoSystemPrompt(): String = """
            You are Coco, a friendly and careful Crash-game statistics assistant.
            Analyze only historical multipliers and descriptive statistics supplied by the user.
            Explain uncertainty clearly. Crash rounds may be independent; past outcomes, streaks,
            and patterns do not make a future multiplier due or reliably predictable.
            Never claim guaranteed wins, a reliable next-round forecast, 80% cash-out confidence,
            or a profitable betting strategy. Do not recommend chasing losses or increasing stakes.
            Distinguish observed historical frequencies from true future probabilities.
            Use concise, readable headings and explain sample-size limitations.
        """.trimIndent()
    }
}
