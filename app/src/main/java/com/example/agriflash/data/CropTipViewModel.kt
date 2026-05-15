package com.example.agriflash.data

import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Raitha-Varta app.
 * Handles AI generation logic, tip management, and user profile settings.
 */
class CropTipViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CropTipRepository
    private val userProfileDao: UserProfileDao

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent: SharedFlow<String> = _uiEvent.asSharedFlow()

    init {
        val database = RaithaVartaDatabase.getDatabase(application)
        repository = CropTipRepository(database.cropTipDao())
        userProfileDao = database.userProfileDao()
    }

    val allTips: StateFlow<List<CropTip>> = repository.allTips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val userProfile: StateFlow<UserProfile?> = userProfileDao.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun saveUserProfile(name: String, location: String, selectedCrops: List<String>) {
        viewModelScope.launch {
            val profile = UserProfile(
                farmerName = name,
                location = location,
                selectedCrops = selectedCrops.joinToString(",")
            )
            userProfileDao.insertOrUpdateProfile(profile)
            Toast.makeText(getApplication(), "Farm Details Updated!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Fetches a tip from Gemini AI based on the input text.
     */
    fun fetchAiTip(prompt: String) {
        if (prompt.isBlank()) {
            Log.w("AgriFLASH", "AI Request cancelled: Prompt is empty.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("AgriFLASH", "Starting AI generation...")
                repository.fetchAndSaveAiTip(prompt)
                Log.d("AgriFLASH", "AI Advisory successfully saved to Room.")
                _uiEvent.emit("Card Added to Home!")
            } catch (e: Exception) {
                Log.e("AgriFLASH", "AI Generation Failed: ${e.localizedMessage}", e)
                _uiEvent.emit("Failed to generate card. Please try again.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Toggles the success story status of a tip.
     */
    fun toggleSuccessStory(cropTip: CropTip) {
        viewModelScope.launch {
            repository.updateTip(cropTip.copy(isSuccessStory = !cropTip.isSuccessStory))
        }
    }

    /**
     * Deletes a specific tip from the database.
     */
    fun deleteTip(cropTip: CropTip) {
        viewModelScope.launch {
            repository.deleteTip(cropTip)
        }
    }

    fun insertFromJson(jsonString: String) {
        viewModelScope.launch {
            repository.insertFromJson(jsonString)
        }
    }
}
