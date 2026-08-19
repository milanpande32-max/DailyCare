package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Friend",
    val age: Int? = 28,
    val heightCm: Float? = 175f,
    val weightKg: Float? = 70f,
    val dailyWaterGoalMl: Int = 2000,
    val dailyStepsGoal: Int = 8000,
    val dailySleepGoalHours: Float = 8.0f,
    val isDarkMode: Boolean? = null, // null = follow system, true/false = manual override
    val waterRemindersEnabled: Boolean = true,
    val waterReminderIntervalHours: Int = 2,
    val waterReminderStartTime: String = "08:00",
    val waterReminderEndTime: String = "22:00",
    val medicineRemindersEnabled: Boolean = true
)

@Entity(tableName = "water_entries")
data class WaterEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String // Format: yyyy-MM-dd
)

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dose: String,
    val unit: String = "mg", // mg, ml, pills, drops, puffs, etc.
    val time: String, // HH:mm
    val frequency: String = "Once daily", // Once daily, Twice daily, Three times daily, As needed, Custom
    val startDate: String, // yyyy-MM-dd
    val endDate: String? = null,
    val reminderEnabled: Boolean = true,
    val instructions: String? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "medicine_logs")
data class MedicineLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dose: String,
    val dateString: String, // yyyy-MM-dd
    val scheduledTime: String,
    val status: String, // TAKEN, MISSED, SKIPPED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_entries")
data class SleepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // yyyy-MM-dd
    val durationHours: Float,
    val quality: String = "Good", // Good, Deep, Restful, Fair, Restless
    val bedTime: String? = null,
    val wakeTime: String? = null,
    val note: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_entries")
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // yyyy-MM-dd
    val weightKg: Float,
    val note: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "step_entries")
data class StepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // yyyy-MM-dd
    val steps: Int,
    val distanceKm: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // yyyy-MM-dd
    val moodScore: Int, // 1: Very Bad, 2: Bad, 3: Okay, 4: Good, 5: Great
    val moodLabel: String,
    val note: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_notes")
data class DailyNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // yyyy-MM-dd
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
