package com.example.finalproject.api

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.example.finalproject.BuildConfig

class GeminiService {
    // Note: The API key should be provided via BuildConfig or a similar secure mechanism.
    // For the purpose of this implementation, we assume it's available in BuildConfig.
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun explainWord(word: String, poemTitle: String, poetName: String): String {
        val prompt = "Act as an expert in Kannada literature. Explain the meaning of the word '$word' as used in the context of the poem '$poemTitle' by $poetName. Provide the answer in simple modern Kannada and English within 50 words."
        
        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Could not generate an explanation."
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
