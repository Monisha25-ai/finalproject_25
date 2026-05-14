package com.example.finalproject.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.api.GeminiService
import com.example.finalproject.data.Poem
import com.example.finalproject.data.PoemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PoemViewModel(private val repository: PoemRepository) : ViewModel() {
    private val geminiService = GeminiService()

    private val _poemOfTheDay = MutableStateFlow<Poem?>(null)
    val poemOfTheDay: StateFlow<Poem?> = _poemOfTheDay.asStateFlow()

    private val _aiExplanation = MutableStateFlow<String?>(null)
    val aiExplanation: StateFlow<String?> = _aiExplanation.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    init {
        // We call this immediately, but we ensure it doesn't block the UI
        loadPoemOfTheDay()
    }

    private fun loadPoemOfTheDay() {
        // FORCE the initial launch to a background thread to prevent "System UI" hang
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Perform the heavy JSON/Database work here
                val poem = repository.getPoemOfTheDay()

                // Only return to the Main thread to update the UI State
                withContext(Dispatchers.Main) {
                    _poemOfTheDay.value = poem
                }
            } catch (e: Exception) {
                Log.e("PoemViewModel", "Failed to load poem", e)
            }
        }
    }

    fun explainWord(word: String, poem: Poem) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                // Ensure Gemini API call happens on IO thread
                val explanation = withContext(Dispatchers.IO) {
                    geminiService.explainWord(word, poem.title, poem.poet)
                }
                _aiExplanation.value = explanation
            } catch (e: Exception) {
                Log.e("PoemViewModel", "AI Explanation failed for $word", e)
                _aiExplanation.value = "Unable to fetch explanation. Please check your internet."
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun clearExplanation() {
        _aiExplanation.value = null
    }
}