package com.example.agriflash.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CropTipDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(cropTip: CropTip)

    @Update
    suspend fun updateTip(cropTip: CropTip)

    @Delete
    suspend fun deleteTip(cropTip: CropTip)

    @Query("DELETE FROM crop_tips")
    suspend fun deleteAllTips()

    @Query("SELECT * FROM crop_tips ORDER BY id DESC")
    fun getAllCards(): Flow<List<CropTip>>
}
