package com.example.agriflash.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "crop_tips")
data class CropTip(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cropName: String,
    val instructionKn: String,
    val instructionEn: String,
    val imageUrl: String = "default_crop",
    val isSuccessStory: Boolean = false
)
