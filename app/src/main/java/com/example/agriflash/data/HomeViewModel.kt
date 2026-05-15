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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the AgriFLASH app.
 * Handles AI generation logic, card management, user profile, and settings persistence.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {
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

    // Real-time observation of all cards from Room
    val allCards: StateFlow<List<CropTip>> = repository.allTips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observation of User Profile and Settings
    val userProfile: StateFlow<UserProfile?> = userProfileDao.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val isDarkTheme: StateFlow<Boolean> = userProfile.map { it?.isDarkMode ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationsEnabled: StateFlow<Boolean> = userProfile.map { it?.notificationsEnabled ?: true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun toggleTheme() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            userProfileDao.insertOrUpdateProfile(current.copy(isDarkMode = !current.isDarkMode))
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            userProfileDao.insertOrUpdateProfile(current.copy(notificationsEnabled = !current.notificationsEnabled))
        }
    }

    fun saveUserProfile(name: String, location: String, selectedCrops: List<String>) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val profile = current.copy(
                farmerName = name,
                location = location,
                selectedCrops = selectedCrops.joinToString(",")
            )
            userProfileDao.insertOrUpdateProfile(profile)
            Toast.makeText(getApplication(), "Farm Details Updated!", Toast.LENGTH_SHORT).show()
        }
    }

    fun fetchAiTip(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.fetchAndSaveAiTip(prompt)
                _uiEvent.emit("Card Added to Home!")
            } catch (e: Exception) {
                _uiEvent.emit("Failed to generate card. Please try again.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleSuccessStory(cropTip: CropTip) {
        viewModelScope.launch { repository.updateTip(cropTip.copy(isSuccessStory = !cropTip.isSuccessStory)) }
    }

    fun deleteTip(cropTip: CropTip) {
        viewModelScope.launch { repository.deleteTip(cropTip) }
    }

    fun deleteAllCards() {
        viewModelScope.launch {
            repository.deleteAllTips()
            _uiEvent.emit("All cards cleared!")
        }
    }
}
