package com.example.agriflash.data

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Repository handling all [CropTip] data operations.
 * Uses Google Gemini AI with a strict system instruction for JSON output.
 */
class CropTipRepository(
    private val cropTipDao: CropTipDao
) {

    // 1. Initialize Gemini with a strict system instruction as requested
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = "AIzaSyDNzCSjdxRRDg7kSGBle_g3gRgPyl47Uzg",
        systemInstruction = content {
            text("You are a JSON generator. Summarize the following agricultural text into a single JSON object. Keys: \"instructionKn\", \"instructionEn\", \"cropName\". CRITICAL: Do not include any conversational text, markdown backticks, or explanations. Only return the raw JSON string.")
        }
    )

    val allTips: Flow<List<CropTip>> = cropTipDao.getAllCards()

    private val json = Json { 
        ignoreUnknownKeys = true 
        coerceInputValues = true
    }

    /**
     * Sends the 'Expert Advisory' text to the model and saves the summarized result to Room.
     */
    suspend fun fetchAndSaveAiTip(prompt: String) = withContext(Dispatchers.IO) {
        if (prompt.isBlank()) return@withContext
        
        try {
            val response = generativeModel.generateContent("Advisory text: $prompt")
            val rawResponse = response.text?.trim() ?: throw Exception("Empty response from AI")
            
            // Log raw response for Logcat inspection as requested
            println("AI Response: $rawResponse")
            
            // Robustly extract JSON from the response text
            val cleanJson = extractJsonContent(rawResponse)
            
            insertFromJson(cleanJson)
        } catch (e: Exception) {
            Log.e("AgriFLASH", "Gemini AI Error: ${e.message}")
            throw e
        }
    }

    /**
     * Helper function to extract the first JSON object found in the string.
     */
    private fun extractJsonContent(text: String): String {
        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        return if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            text.substring(firstBrace, lastBrace + 1)
        } else {
            text
        }
    }

    /**
     * Parses a GenAI JSON response string and inserts it into the database.
     */
    suspend fun insertFromJson(jsonString: String) = withContext(Dispatchers.IO) {
        try {
            val tip = json.decodeFromString<CropTip>(jsonString)
            cropTipDao.insertTip(tip)
            Log.d("AgriFLASH", "Successfully saved AI tip: ${tip.cropName}")
        } catch (e: Exception) {
            Log.e("AgriFLASH", "JSON Parsing Error: ${e.message}\nRaw text: $jsonString")
            throw e
        }
    }

    suspend fun updateTip(cropTip: CropTip) = withContext(Dispatchers.IO) { cropTipDao.updateTip(cropTip) }
    suspend fun deleteTip(cropTip: CropTip) = withContext(Dispatchers.IO) { cropTipDao.deleteTip(cropTip) }
    suspend fun deleteAllTips() = withContext(Dispatchers.IO) { cropTipDao.deleteAllTips() }
}
