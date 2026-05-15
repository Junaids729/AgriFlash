package com.example.agriflash.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val farmerName: String = "",
    val location: String = "",
    val selectedCrops: String = "", // Stored as comma-separated values
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true
)
