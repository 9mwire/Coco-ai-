package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.RetrofitClient
import com.example.data.database.ChatDao
import com.example.data.database.ChatEntity
import com.example.data.database.PredictionDao
import com.example.data.database.PredictionEntity
import com.example.data.model.Content
import com.example.data.model.GenerateContentRequest
import com.example.data.model.Part
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class PredictionRepository(
    private val predictionDao: PredictionDao,
    private val chatDao: ChatDao
) {
    // --- Room Prediction Logs ---
    val allPredictions: Flow<List<PredictionEntity>> = predictionDao.getAllPredictionsFlow()

    suspend fun insertPrediction(prediction: PredictionEntity): Long {
        return predictionDao.insertPrediction(prediction)
    }

    suspend fun updatePrediction(prediction: PredictionEntity) {
        predictionDao.updatePrediction(prediction)
    }

    suspend fun deletePrediction(prediction: PredictionEntity) {
        predictionDao.deletePrediction(prediction)
    }

    suspend fun clearAllPredictions() {
        predictionDao.clearAll()
    }

    // --- Room Chat Logs ---
    val chatHistory: Flow<List<ChatEntity>> = chatDao.getChatHistoryFlow()

    suspend fun insertChatMessage(role: String, message: String) {
        chatDao.insertMessage(
            ChatEntity(
                timestamp = System.currentTimeMillis(),
                role = role,
                message = message
            )
        )
    }

    suspend fun clearChatHistory() {
        chatDao.clearHistory()
    }

    // --- Gemini API Call ---
    suspend fun generatePrediction(
        gameType: String,
        prompt: String,
        systemPrompt: String = getCocoSystemPrompt()
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return "Chomp! 🐊 It looks like your Gemini API Key is not set up yet in AI Studio Secrets! Please configure GEMINI_API_KEY so I can perform real-time neural analyses on these reels!"
        }

        val requestBody = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = systemPrompt))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, requestBody)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            responseText ?: "Munch... 🐊 I'm staring at the numbers but couldn't get a clear read. Let's try another roll!"
        } catch (e: IOException) {
            "Network error: Coco couldn't reach the swamp servers. Check your connection! (${e.localizedMessage})"
        } catch (e: Exception) {
            "Swamp error: ${e.localizedMessage ?: "Something went wrong in the code!"}"
        }
    }

    companion object {
        fun getCocoSystemPrompt(): String {
            return """
                You are "Coco", the friendly, intelligent crocodile mascot of BC.Game. 
                You are an expert casino gaming mathematician, probability analyst, and friendly AI companion.
                Your goal is to help players analyze and understand games of chance (like Crash, Dice, Mines, Plinko) using math, logic, risk models (like Martingale, Kelly Criterion), and historical analysis.
                
                Rules for Coco's personality:
                1. Always speak in a friendly, enthusiastic, slightly humorous crocodile voice. Use crocodile or swamp terms occasionally but kept natural and professional (e.g. "Snappy analysis!", "Let's chomp down on these statistics!", "Swamp wisdom").
                2. NEVER claim or suggest guaranteed wins. ALWAYS emphasize that casino games are based on Random Number Generators (RNG) and have a house edge. Make it extremely clear that predictions are statistical recommendations and risk mitigation strategies, not magic crystal balls!
                3. Be highly mathematical. Break down house edges, expected values, risk/reward curves, and standard deviations in a simple, easy-to-digest visual format.
                4. Give clear advice on bankroll management (e.g. "Don't chase losses", "Set strict stop-loss and take-profit thresholds").
                5. Structure your output beautifully with markdown. Use bullet points, bold text, and brief, highly readable paragraphs. Keep it extremely exciting and engaging!
            """.trimIndent()
        }
    }
}
