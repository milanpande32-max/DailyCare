package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyCareDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    // Water Entries
    @Query("SELECT * FROM water_entries WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getWaterEntriesForDate(dateString: String): Flow<List<WaterEntry>>

    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun getAllWaterEntries(): Flow<List<WaterEntry>>

    @Query("SELECT * FROM water_entries WHERE dateString >= :startDateString ORDER BY timestamp ASC")
    fun getWaterEntriesSince(startDateString: String): Flow<List<WaterEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterEntry(entry: WaterEntry): Long

    @Update
    suspend fun updateWaterEntry(entry: WaterEntry)

    @Delete
    suspend fun deleteWaterEntry(entry: WaterEntry)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteWaterEntryById(id: Long)

    // Medicines
    @Query("SELECT * FROM medicines ORDER BY time ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE isActive = 1 ORDER BY time ASC")
    fun getActiveMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Long): Medicine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Long)

    // Medicine Logs
    @Query("SELECT * FROM medicine_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getMedicineLogsForDate(dateString: String): Flow<List<MedicineLog>>

    @Query("SELECT * FROM medicine_logs ORDER BY timestamp DESC")
    fun getAllMedicineLogs(): Flow<List<MedicineLog>>

    @Query("SELECT * FROM medicine_logs WHERE dateString >= :startDateString ORDER BY timestamp ASC")
    fun getMedicineLogsSince(startDateString: String): Flow<List<MedicineLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineLog(log: MedicineLog): Long

    @Update
    suspend fun updateMedicineLog(log: MedicineLog)

    @Delete
    suspend fun deleteMedicineLog(log: MedicineLog)

    @Query("DELETE FROM medicine_logs WHERE medicineId = :medicineId AND dateString = :dateString")
    suspend fun deleteMedicineLogForMedicineAndDate(medicineId: Long, dateString: String)

    // Sleep Entries
    @Query("SELECT * FROM sleep_entries WHERE dateString = :dateString LIMIT 1")
    fun getSleepEntryForDate(dateString: String): Flow<SleepEntry?>

    @Query("SELECT * FROM sleep_entries ORDER BY dateString DESC")
    fun getAllSleepEntries(): Flow<List<SleepEntry>>

    @Query("SELECT * FROM sleep_entries WHERE dateString >= :startDateString ORDER BY dateString ASC")
    fun getSleepEntriesSince(startDateString: String): Flow<List<SleepEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepEntry(entry: SleepEntry): Long

    @Update
    suspend fun updateSleepEntry(entry: SleepEntry)

    @Delete
    suspend fun deleteSleepEntry(entry: SleepEntry)

    // Weight Entries
    @Query("SELECT * FROM weight_entries WHERE dateString = :dateString LIMIT 1")
    fun getWeightEntryForDate(dateString: String): Flow<WeightEntry?>

    @Query("SELECT * FROM weight_entries ORDER BY dateString DESC")
    fun getAllWeightEntries(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_entries WHERE dateString >= :startDateString ORDER BY dateString ASC")
    fun getWeightEntriesSince(startDateString: String): Flow<List<WeightEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightEntry(entry: WeightEntry): Long

    @Update
    suspend fun updateWeightEntry(entry: WeightEntry)

    @Delete
    suspend fun deleteWeightEntry(entry: WeightEntry)

    // Step Entries
    @Query("SELECT * FROM step_entries WHERE dateString = :dateString LIMIT 1")
    fun getStepEntryForDate(dateString: String): Flow<StepEntry?>

    @Query("SELECT * FROM step_entries ORDER BY dateString DESC")
    fun getAllStepEntries(): Flow<List<StepEntry>>

    @Query("SELECT * FROM step_entries WHERE dateString >= :startDateString ORDER BY dateString ASC")
    fun getStepEntriesSince(startDateString: String): Flow<List<StepEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStepEntry(entry: StepEntry): Long

    @Update
    suspend fun updateStepEntry(entry: StepEntry)

    @Delete
    suspend fun deleteStepEntry(entry: StepEntry)

    // Mood Entries
    @Query("SELECT * FROM mood_entries WHERE dateString = :dateString LIMIT 1")
    fun getMoodEntryForDate(dateString: String): Flow<MoodEntry?>

    @Query("SELECT * FROM mood_entries ORDER BY dateString DESC")
    fun getAllMoodEntries(): Flow<List<MoodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodEntry(entry: MoodEntry): Long

    @Update
    suspend fun updateMoodEntry(entry: MoodEntry)

    @Delete
    suspend fun deleteMoodEntry(entry: MoodEntry)

    // Daily Notes
    @Query("SELECT * FROM daily_notes WHERE dateString = :dateString LIMIT 1")
    fun getDailyNoteForDate(dateString: String): Flow<DailyNote?>

    @Query("SELECT * FROM daily_notes ORDER BY dateString DESC")
    fun getAllDailyNotes(): Flow<List<DailyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyNote(note: DailyNote): Long

    @Update
    suspend fun updateDailyNote(note: DailyNote)

    @Delete
    suspend fun deleteDailyNote(note: DailyNote)

    // Reset All Data
    @Query("DELETE FROM water_entries")
    suspend fun clearWaterEntries()

    @Query("DELETE FROM medicines")
    suspend fun clearMedicines()

    @Query("DELETE FROM medicine_logs")
    suspend fun clearMedicineLogs()

    @Query("DELETE FROM sleep_entries")
    suspend fun clearSleepEntries()

    @Query("DELETE FROM weight_entries")
    suspend fun clearWeightEntries()

    @Query("DELETE FROM step_entries")
    suspend fun clearStepEntries()

    @Query("DELETE FROM mood_entries")
    suspend fun clearMoodEntries()

    @Query("DELETE FROM daily_notes")
    suspend fun clearDailyNotes()
}
