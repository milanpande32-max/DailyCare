package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        UserProfile::class,
        WaterEntry::class,
        Medicine::class,
        MedicineLog::class,
        SleepEntry::class,
        WeightEntry::class,
        StepEntry::class,
        MoodEntry::class,
        DailyNote::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DailyCareDatabase : RoomDatabase() {

    abstract fun dailyCareDao(): DailyCareDao

    companion object {
        @Volatile
        private var INSTANCE: DailyCareDatabase? = null

        fun getDatabase(context: Context): DailyCareDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DailyCareDatabase::class.java,
                    "dailycare_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
