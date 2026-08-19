package com.example.data.repository

import com.example.data.db.DailyCareDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class DailyCareRepository(private val dao: DailyCareDao) {

    // User Profile
    val userProfile: Flow<UserProfile?> = dao.getUserProfileFlow()

    suspend fun getProfileDirect(): UserProfile? = dao.getUserProfile()

    suspend fun saveProfile(profile: UserProfile) {
        dao.saveUserProfile(profile)
    }

    // Water
    fun getWaterEntriesForDate(dateString: String): Flow<List<WaterEntry>> =
        dao.getWaterEntriesForDate(dateString)

    fun getAllWaterEntries(): Flow<List<WaterEntry>> = dao.getAllWaterEntries()

    fun getWaterEntriesSince(startDateString: String): Flow<List<WaterEntry>> =
        dao.getWaterEntriesSince(startDateString)

    suspend fun addWater(amountMl: Int, dateString: String): Long {
        return dao.insertWaterEntry(WaterEntry(amountMl = amountMl, dateString = dateString))
    }

    suspend fun updateWaterEntry(entry: WaterEntry) = dao.updateWaterEntry(entry)

    suspend fun deleteWaterEntry(entry: WaterEntry) = dao.deleteWaterEntry(entry)

    suspend fun deleteWaterEntryById(id: Long) = dao.deleteWaterEntryById(id)

    // Medicines
    val allMedicines: Flow<List<Medicine>> = dao.getAllMedicines()
    val activeMedicines: Flow<List<Medicine>> = dao.getActiveMedicines()

    suspend fun getMedicineById(id: Long): Medicine? = dao.getMedicineById(id)

    suspend fun saveMedicine(medicine: Medicine): Long = dao.insertMedicine(medicine)

    suspend fun updateMedicine(medicine: Medicine) = dao.updateMedicine(medicine)

    suspend fun deleteMedicine(medicine: Medicine) = dao.deleteMedicine(medicine)

    suspend fun deleteMedicineById(id: Long) = dao.deleteMedicineById(id)

    // Medicine Logs
    fun getMedicineLogsForDate(dateString: String): Flow<List<MedicineLog>> =
        dao.getMedicineLogsForDate(dateString)

    fun getAllMedicineLogs(): Flow<List<MedicineLog>> = dao.getAllMedicineLogs()

    fun getMedicineLogsSince(startDateString: String): Flow<List<MedicineLog>> =
        dao.getMedicineLogsSince(startDateString)

    suspend fun logMedicineStatus(
        medicineId: Long,
        medicineName: String,
        dose: String,
        dateString: String,
        scheduledTime: String,
        status: String
    ): Long {
        // Remove existing log for this medicine on this date first to avoid duplicates
        dao.deleteMedicineLogForMedicineAndDate(medicineId, dateString)
        return dao.insertMedicineLog(
            MedicineLog(
                medicineId = medicineId,
                medicineName = medicineName,
                dose = dose,
                dateString = dateString,
                scheduledTime = scheduledTime,
                status = status
            )
        )
    }

    suspend fun deleteMedicineLog(log: MedicineLog) = dao.deleteMedicineLog(log)

    // Sleep
    fun getSleepForDate(dateString: String): Flow<SleepEntry?> = dao.getSleepEntryForDate(dateString)

    fun getAllSleep(): Flow<List<SleepEntry>> = dao.getAllSleepEntries()

    fun getSleepSince(startDateString: String): Flow<List<SleepEntry>> =
        dao.getSleepEntriesSince(startDateString)

    suspend fun saveSleep(entry: SleepEntry): Long = dao.insertSleepEntry(entry)

    suspend fun deleteSleep(entry: SleepEntry) = dao.deleteSleepEntry(entry)

    // Weight
    fun getWeightForDate(dateString: String): Flow<WeightEntry?> = dao.getWeightEntryForDate(dateString)

    fun getAllWeight(): Flow<List<WeightEntry>> = dao.getAllWeightEntries()

    fun getWeightSince(startDateString: String): Flow<List<WeightEntry>> =
        dao.getWeightEntriesSince(startDateString)

    suspend fun saveWeight(entry: WeightEntry): Long = dao.insertWeightEntry(entry)

    suspend fun deleteWeight(entry: WeightEntry) = dao.deleteWeightEntry(entry)

    // Steps
    fun getStepsForDate(dateString: String): Flow<StepEntry?> = dao.getStepEntryForDate(dateString)

    fun getAllSteps(): Flow<List<StepEntry>> = dao.getAllStepEntries()

    fun getStepsSince(startDateString: String): Flow<List<StepEntry>> =
        dao.getStepEntriesSince(startDateString)

    suspend fun saveSteps(entry: StepEntry): Long = dao.insertStepEntry(entry)

    suspend fun deleteSteps(entry: StepEntry) = dao.deleteStepEntry(entry)

    // Mood
    fun getMoodForDate(dateString: String): Flow<MoodEntry?> = dao.getMoodEntryForDate(dateString)

    fun getAllMood(): Flow<List<MoodEntry>> = dao.getAllMoodEntries()

    suspend fun saveMood(entry: MoodEntry): Long = dao.insertMoodEntry(entry)

    suspend fun deleteMood(entry: MoodEntry) = dao.deleteMoodEntry(entry)

    // Daily Note
    fun getDailyNoteForDate(dateString: String): Flow<DailyNote?> = dao.getDailyNoteForDate(dateString)

    fun getAllDailyNotes(): Flow<List<DailyNote>> = dao.getAllDailyNotes()

    suspend fun saveDailyNote(note: DailyNote): Long = dao.insertDailyNote(note)

    suspend fun deleteDailyNote(note: DailyNote) = dao.deleteDailyNote(note)

    // Reset All Data
    suspend fun resetAllData() {
        dao.clearWaterEntries()
        dao.clearMedicines()
        dao.clearMedicineLogs()
        dao.clearSleepEntries()
        dao.clearWeightEntries()
        dao.clearStepEntries()
        dao.clearMoodEntries()
        dao.clearDailyNotes()
    }
}
