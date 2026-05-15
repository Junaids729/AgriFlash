package com.example.agriflash.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [CropTip::class, UserProfile::class], version = 4, exportSchema = false)
abstract class RaithaVartaDatabase : RoomDatabase() {

    abstract fun cropTipDao(): CropTipDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: RaithaVartaDatabase? = null

        fun getDatabase(context: Context): RaithaVartaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RaithaVartaDatabase::class.java,
                    "raitha_varta_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate only on database creation
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = getDatabase(context.applicationContext).cropTipDao()
                            dao.insertTip(CropTip(
                                cropName = "Paddy",
                                instructionKn = "ಭತ್ತದ ಬೆಳೆಗೆ ಸಕಾಲದಲ್ಲಿ ನೀರುಣಿಸಿ ಮತ್ತು ಕಳೆ ನಿಯಂತ್ರಣ ಮಾಡಿ.",
                                instructionEn = "Water the paddy crop on time and ensure proper weed control.",
                                imageUrl = "paddy"
                            ))
                            dao.insertTip(CropTip(
                                cropName = "Tomato",
                                instructionKn = "ಟೊಮೆಟೊ ಗಿಡಗಳಿಗೆ ಸಮತೋಲಿತ ಗೊಬ್ಬರ ನೀಡಿ ಮತ್ತು ರೋಗಗಳ ಮೇಲೆ ನಿಗಾ ಇಡಿ.",
                                instructionEn = "Provide balanced fertilizer to tomato plants and monitor for diseases.",
                                imageUrl = "tomato"
                            ))
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
