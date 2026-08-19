package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.DailyCareDatabase
import com.example.data.model.*
import com.example.data.repository.DailyCareRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class MedicineWithStatus(
    val medicine: Medicine,
    val log: MedicineLog?
) {
    val isTaken: Boolean get() = log?.status == "TAKEN"
    val isMissed: Boolean get() = log?.status == "MISSED"
}

data class DailyStat(
    val dateString: String,
    val dayLabel: String,
    val waterMl: Int,
    val sleepHours: Float,
    val weightKg: Float?,
    val steps: Int,
    val medicineTaken: Int,
    val medicineTotal: Int
)

data class WeeklyStats(
    val dailyStats: List<DailyStat> = emptyList(),
    val averageWaterMl: Int = 0,
    val averageSleepHours: Float = 0f,
    val latestWeightKg: Float? = null,
    val totalSteps: Int = 0,
    val averageSteps: Int = 0,
    val medicineCompletionRate: Int = 0
)

data class StreakInfo(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

class DailyCareViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DailyCareRepository

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

    private val _selectedDateString = MutableStateFlow(getTodayDateString())
    val selectedDateString: StateFlow<String> = _selectedDateString.asStateFlow()

    init {
        val db = DailyCareDatabase.getDatabase(application)
        repository = DailyCareRepository(db.dailyCareDao())
        initProfileIfNeeded()
    }

    private fun getTodayDateString(): String {
        return dateFormat.format(Date())
    }

    private fun initProfileIfNeeded() {
        viewModelScope.launch {
            val existing = repository.getProfileDirect()
            if (existing == null) {
                repository.saveProfile(UserProfile())
            }
        }
    }

    // User Profile
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    // Water
    val todayWaterEntries: StateFlow<List<WaterEntry>> = _selectedDateString
        .flatMapLatest { date -> repository.getWaterEntriesForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayWaterTotalMl: StateFlow<Int> = todayWaterEntries
        .map { entries -> entries.sumOf { it.amountMl } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allWaterEntries: StateFlow<List<WaterEntry>> = repository.getAllWaterEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Medicines
    val allMedicines: StateFlow<List<Medicine>> = repository.allMedicines
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayMedicineLogs: StateFlow<List<MedicineLog>> = _selectedDateString
        .flatMapLatest { date -> repository.getMedicineLogsForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allMedicineLogs: StateFlow<List<MedicineLog>> = repository.getAllMedicineLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayMedicinesWithStatus: StateFlow<List<MedicineWithStatus>> = combine(
        allMedicines,
        todayMedicineLogs
    ) { meds, logs ->
        meds.filter { it.isActive }.map { med ->
            val log = logs.find { it.medicineId == med.id }
            MedicineWithStatus(medicine = med, log = log)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Sleep
    val todaySleep: StateFlow<SleepEntry?> = _selectedDateString
        .flatMapLatest { date -> repository.getSleepForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allSleep: StateFlow<List<SleepEntry>> = repository.getAllSleep()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Weight
    val todayWeight: StateFlow<WeightEntry?> = _selectedDateString
        .flatMapLatest { date -> repository.getWeightForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allWeight: StateFlow<List<WeightEntry>> = repository.getAllWeight()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Steps
    val todaySteps: StateFlow<StepEntry?> = _selectedDateString
        .flatMapLatest { date -> repository.getStepsForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allSteps: StateFlow<List<StepEntry>> = repository.getAllSteps()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Mood
    val todayMood: StateFlow<MoodEntry?> = _selectedDateString
        .flatMapLatest { date -> repository.getMoodForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allMood: StateFlow<List<MoodEntry>> = repository.getAllMood()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Daily Note
    val todayDailyNote: StateFlow<DailyNote?> = _selectedDateString
        .flatMapLatest { date -> repository.getDailyNoteForDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Weekly Stats (past 7 days)
    val weeklyStats: StateFlow<WeeklyStats> = combine(
        combine(allWaterEntries, allSleep, allWeight) { water, sleep, weight -> Triple(water, sleep, weight) },
        combine(allSteps, allMedicines, allMedicineLogs) { steps, meds, logs -> Triple(steps, meds, logs) }
    ) { (waterList, sleepList, weightList), (stepsList, meds, logs) ->
        calculateWeeklyStats(waterList, sleepList, weightList, stepsList, meds, logs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeeklyStats()
    )

    // Overall daily progress percentage
    val dailyProgressPercentage: StateFlow<Int> = combine(
        combine(todayWaterTotalMl, userProfile, todayMedicinesWithStatus) { water, prof, meds -> Triple(water, prof, meds) },
        combine(todaySleep, todaySteps, todayMood) { sleep, steps, mood -> Triple(sleep, steps, mood) }
    ) { (waterTotal, profile, medsStatus), (sleep, steps, mood) ->
        var completedPoints = 0f
        var totalPoints = 0f

        // Water score (up to 30%)
        totalPoints += 30f
        val waterRatio = if (profile.dailyWaterGoalMl > 0) {
            (waterTotal.toFloat() / profile.dailyWaterGoalMl).coerceIn(0f, 1f)
        } else 0f
        completedPoints += waterRatio * 30f

        // Medicine score (up to 25% if medicines exist)
        if (medsStatus.isNotEmpty()) {
            totalPoints += 25f
            val takenCount = medsStatus.count { it.isTaken }
            val medRatio = (takenCount.toFloat() / medsStatus.size).coerceIn(0f, 1f)
            completedPoints += medRatio * 25f
        }

        // Sleep score (up to 15%)
        totalPoints += 15f
        if (sleep != null && sleep.durationHours > 0f) {
            val sleepRatio = (sleep.durationHours / profile.dailySleepGoalHours).coerceIn(0f, 1f)
            completedPoints += sleepRatio * 15f
        }

        // Steps score (up to 20%)
        totalPoints += 20f
        if (steps != null && steps.steps > 0) {
            val stepRatio = (steps.steps.toFloat() / profile.dailyStepsGoal).coerceIn(0f, 1f)
            completedPoints += stepRatio * 20f
        }

        // Mood score (up to 10%)
        totalPoints += 10f
        if (mood != null) {
            completedPoints += 10f
        }

        if (totalPoints > 0) {
            ((completedPoints / totalPoints) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Streak System
    val streakInfo: StateFlow<StreakInfo> = combine(
        allWaterEntries,
        allMedicineLogs,
        allSleep,
        allSteps,
        allMood
    ) { water, logs, sleep, steps, mood ->
        calculateStreaks(water, logs, sleep, steps, mood)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StreakInfo()
    )

    private fun calculateWeeklyStats(
        waterList: List<WaterEntry>,
        sleepList: List<SleepEntry>,
        weightList: List<WeightEntry>,
        stepsList: List<StepEntry>,
        meds: List<Medicine>,
        logs: List<MedicineLog>
    ): WeeklyStats {
        val calendar = Calendar.getInstance()
        val stats = mutableListOf<DailyStat>()

        val waterMap = waterList.groupBy { it.dateString }
        val sleepMap = sleepList.associateBy { it.dateString }
        val weightMap = weightList.associateBy { it.dateString }
        val stepsMap = stepsList.associateBy { it.dateString }
        val logsMap = logs.groupBy { it.dateString }
        val activeMedsCount = meds.count { it.isActive }

        // Generate past 7 days (oldest to newest)
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
            val dateStr = dateFormat.format(cal.time)
            val dayLbl = dayLabelFormat.format(cal.time)

            val waterTotal = waterMap[dateStr]?.sumOf { it.amountMl } ?: 0
            val sleepHours = sleepMap[dateStr]?.durationHours ?: 0f
            val weightKg = weightMap[dateStr]?.weightKg
            val stepCount = stepsMap[dateStr]?.steps ?: 0
            val takenMeds = logsMap[dateStr]?.count { it.status == "TAKEN" } ?: 0

            stats.add(
                DailyStat(
                    dateString = dateStr,
                    dayLabel = dayLbl,
                    waterMl = waterTotal,
                    sleepHours = sleepHours,
                    weightKg = weightKg,
                    steps = stepCount,
                    medicineTaken = takenMeds,
                    medicineTotal = activeMedsCount
                )
            )
        }

        val avgWater = if (stats.isNotEmpty()) stats.map { it.waterMl }.average().toInt() else 0
        val avgSleep = if (stats.isNotEmpty()) stats.map { it.sleepHours.toDouble() }.average().toFloat() else 0f
        val totalSteps = stats.sumOf { it.steps }
        val avgSteps = if (stats.isNotEmpty()) (totalSteps / stats.size) else 0
        val latestWeight = weightList.maxByOrNull { it.timestamp }?.weightKg

        val totalScheduled = stats.sumOf { it.medicineTotal }
        val totalTaken = stats.sumOf { it.medicineTaken }
        val medRate = if (totalScheduled > 0) ((totalTaken.toFloat() / totalScheduled) * 100).toInt() else 0

        return WeeklyStats(
            dailyStats = stats,
            averageWaterMl = avgWater,
            averageSleepHours = avgSleep,
            latestWeightKg = latestWeight,
            totalSteps = totalSteps,
            averageSteps = avgSteps,
            medicineCompletionRate = medRate
        )
    }

    private fun calculateStreaks(
        water: List<WaterEntry>,
        logs: List<MedicineLog>,
        sleep: List<SleepEntry>,
        steps: List<StepEntry>,
        mood: List<MoodEntry>
    ): StreakInfo {
        // Collect all dates that had any positive tracking activity
        val activeDates = mutableSetOf<String>()
        water.forEach { if (it.amountMl > 0) activeDates.add(it.dateString) }
        logs.forEach { if (it.status == "TAKEN") activeDates.add(it.dateString) }
        sleep.forEach { if (it.durationHours > 0) activeDates.add(it.dateString) }
        steps.forEach { if (it.steps > 0) activeDates.add(it.dateString) }
        mood.forEach { activeDates.add(it.dateString) }

        if (activeDates.isEmpty()) return StreakInfo(0, 0)

        // Check consecutive days backwards from today
        val cal = Calendar.getInstance()
        var currentStreak = 0
        var checkDate = dateFormat.format(cal.time)

        // If today has activity, count it; otherwise if yesterday has activity, count starting yesterday
        if (activeDates.contains(checkDate)) {
            while (activeDates.contains(checkDate)) {
                currentStreak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
                checkDate = dateFormat.format(cal.time)
            }
        } else {
            // Check yesterday
            cal.add(Calendar.DAY_OF_YEAR, -1)
            checkDate = dateFormat.format(cal.time)
            while (activeDates.contains(checkDate)) {
                currentStreak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
                checkDate = dateFormat.format(cal.time)
            }
        }

        // Calculate best historic streak
        val sortedDates = activeDates.toList().sorted()
        var bestStreak = 0
        var tempStreak = 0
        var prevCal: Calendar? = null

        for (dateStr in sortedDates) {
            try {
                val parsed = dateFormat.parse(dateStr)
                val c = Calendar.getInstance().apply { time = parsed ?: Date() }
                if (prevCal == null) {
                    tempStreak = 1
                } else {
                    val diff = (c.timeInMillis - prevCal.timeInMillis) / (1000 * 60 * 60 * 24)
                    if (diff == 1L) {
                        tempStreak++
                    } else if (diff > 1L) {
                        tempStreak = 1
                    }
                }
                prevCal = c
                if (tempStreak > bestStreak) bestStreak = tempStreak
            } catch (e: Exception) {
                // Ignore parse exceptions
            }
        }

        if (currentStreak > bestStreak) bestStreak = currentStreak

        return StreakInfo(currentStreak = currentStreak, bestStreak = bestStreak)
    }

    // ACTIONS:

    fun selectDate(dateString: String) {
        _selectedDateString.value = dateString
    }

    fun resetToToday() {
        _selectedDateString.value = getTodayDateString()
    }

    // Water Actions
    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(amountMl, _selectedDateString.value)
        }
    }

    fun editWaterEntry(entry: WaterEntry, newAmountMl: Int) {
        viewModelScope.launch {
            repository.updateWaterEntry(entry.copy(amountMl = newAmountMl))
        }
    }

    fun deleteWaterEntry(entry: WaterEntry) {
        viewModelScope.launch {
            repository.deleteWaterEntry(entry)
        }
    }

    fun updateWaterGoal(newGoalMl: Int) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveProfile(current.copy(dailyWaterGoalMl = newGoalMl))
        }
    }

    // Medicine Actions
    fun saveMedicine(medicine: Medicine) {
        viewModelScope.launch {
            if (medicine.id == 0L) {
                repository.saveMedicine(medicine)
            } else {
                repository.updateMedicine(medicine)
            }
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
        }
    }

    fun setMedicineStatus(medicine: Medicine, status: String) {
        viewModelScope.launch {
            repository.logMedicineStatus(
                medicineId = medicine.id,
                medicineName = medicine.name,
                dose = "${medicine.dose} ${medicine.unit}",
                dateString = _selectedDateString.value,
                scheduledTime = medicine.time,
                status = status
            )
        }
    }

    fun toggleMedicineTaken(medicine: Medicine, isCurrentlyTaken: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyTaken) {
                // Remove log or set to skipped/missed
                val logs = todayMedicineLogs.value
                val existing = logs.find { it.medicineId == medicine.id }
                if (existing != null) {
                    repository.deleteMedicineLog(existing)
                }
            } else {
                setMedicineStatus(medicine, "TAKEN")
            }
        }
    }

    fun deleteMedicineLog(log: MedicineLog) {
        viewModelScope.launch {
            repository.deleteMedicineLog(log)
        }
    }

    // Sleep Actions
    fun saveSleep(durationHours: Float, quality: String, bedTime: String?, wakeTime: String?, note: String?) {
        viewModelScope.launch {
            val existing = todaySleep.value
            val entry = (existing ?: SleepEntry(dateString = _selectedDateString.value, durationHours = durationHours)).copy(
                durationHours = durationHours,
                quality = quality,
                bedTime = bedTime,
                wakeTime = wakeTime,
                note = note,
                timestamp = System.currentTimeMillis()
            )
            repository.saveSleep(entry)
        }
    }

    fun deleteSleep(entry: SleepEntry) {
        viewModelScope.launch {
            repository.deleteSleep(entry)
        }
    }

    // Weight Actions
    fun saveWeight(weightKg: Float, note: String?) {
        viewModelScope.launch {
            val existing = todayWeight.value
            val entry = (existing ?: WeightEntry(dateString = _selectedDateString.value, weightKg = weightKg)).copy(
                weightKg = weightKg,
                note = note,
                timestamp = System.currentTimeMillis()
            )
            repository.saveWeight(entry)
            // Also update current profile weight
            val profile = userProfile.value
            repository.saveProfile(profile.copy(weightKg = weightKg))
        }
    }

    fun deleteWeight(entry: WeightEntry) {
        viewModelScope.launch {
            repository.deleteWeight(entry)
        }
    }

    // Step Actions
    fun saveSteps(steps: Int, distanceKm: Float = 0f) {
        viewModelScope.launch {
            val calculatedDistance = if (distanceKm > 0f) distanceKm else (steps * 0.00075f)
            val existing = todaySteps.value
            val entry = (existing ?: StepEntry(dateString = _selectedDateString.value, steps = steps)).copy(
                steps = steps,
                distanceKm = calculatedDistance,
                timestamp = System.currentTimeMillis()
            )
            repository.saveSteps(entry)
        }
    }

    fun deleteSteps(entry: StepEntry) {
        viewModelScope.launch {
            repository.deleteSteps(entry)
        }
    }

    // Mood Actions
    fun saveMood(score: Int, label: String, note: String?) {
        viewModelScope.launch {
            val existing = todayMood.value
            val entry = (existing ?: MoodEntry(dateString = _selectedDateString.value, moodScore = score, moodLabel = label)).copy(
                moodScore = score,
                moodLabel = label,
                note = note,
                timestamp = System.currentTimeMillis()
            )
            repository.saveMood(entry)
        }
    }

    fun deleteMood(entry: MoodEntry) {
        viewModelScope.launch {
            repository.deleteMood(entry)
        }
    }

    // Daily Note Actions
    fun saveDailyNote(content: String) {
        viewModelScope.launch {
            val existing = todayDailyNote.value
            val note = (existing ?: DailyNote(dateString = _selectedDateString.value, content = content)).copy(
                content = content,
                timestamp = System.currentTimeMillis()
            )
            repository.saveDailyNote(note)
        }
    }

    fun deleteDailyNote(note: DailyNote) {
        viewModelScope.launch {
            repository.deleteDailyNote(note)
        }
    }

    // Profile & Settings Actions
    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun toggleDarkMode(override: Boolean?) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveProfile(current.copy(isDarkMode = override))
        }
    }

    fun updateWaterSettings(enabled: Boolean, intervalHours: Int, startTime: String, endTime: String) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveProfile(
                current.copy(
                    waterRemindersEnabled = enabled,
                    waterReminderIntervalHours = intervalHours,
                    waterReminderStartTime = startTime,
                    waterReminderEndTime = endTime
                )
            )
        }
    }

    fun updateMedicineReminderSetting(enabled: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveProfile(current.copy(medicineRemindersEnabled = enabled))
        }
    }

    fun resetAllUserData() {
        viewModelScope.launch {
            repository.resetAllData()
            repository.saveProfile(UserProfile())
        }
    }

    // Data Export generators
    fun generateJsonExport(): String {
        val profile = userProfile.value
        val water = allWaterEntries.value
        val medicines = allMedicines.value
        val logs = allMedicineLogs.value
        val sleep = allSleep.value
        val weight = allWeight.value
        val steps = allSteps.value
        val mood = allMood.value
        val notes = allDailyNotesState()

        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"appName\": \"DailyCare\",\n")
        sb.append("  \"exportedAt\": \"${Date()}\",\n")
        sb.append("  \"userProfile\": {\n")
        sb.append("    \"name\": \"${profile.name}\",\n")
        sb.append("    \"age\": ${profile.age},\n")
        sb.append("    \"heightCm\": ${profile.heightCm},\n")
        sb.append("    \"weightKg\": ${profile.weightKg},\n")
        sb.append("    \"waterGoalMl\": ${profile.dailyWaterGoalMl}\n")
        sb.append("  },\n")
        sb.append("  \"waterEntries\": [")
        sb.append(water.joinToString(",") { "\n    {\"date\":\"${it.dateString}\", \"amountMl\":${it.amountMl}, \"time\":${it.timestamp}}" })
        sb.append("\n  ],\n")
        sb.append("  \"medicines\": [")
        sb.append(medicines.joinToString(",") { "\n    {\"name\":\"${it.name}\", \"dose\":\"${it.dose}\", \"unit\":\"${it.unit}\", \"time\":\"${it.time}\", \"frequency\":\"${it.frequency}\"}" })
        sb.append("\n  ],\n")
        sb.append("  \"medicineLogs\": [")
        sb.append(logs.joinToString(",") { "\n    {\"medicine\":\"${it.medicineName}\", \"date\":\"${it.dateString}\", \"status\":\"${it.status}\"}" })
        sb.append("\n  ],\n")
        sb.append("  \"sleepEntries\": [")
        sb.append(sleep.joinToString(",") { "\n    {\"date\":\"${it.dateString}\", \"hours\":${it.durationHours}, \"quality\":\"${it.quality}\"}" })
        sb.append("\n  ],\n")
        sb.append("  \"weightEntries\": [")
        sb.append(weight.joinToString(",") { "\n    {\"date\":\"${it.dateString}\", \"weightKg\":${it.weightKg}}" })
        sb.append("\n  ],\n")
        sb.append("  \"stepEntries\": [")
        sb.append(steps.joinToString(",") { "\n    {\"date\":\"${it.dateString}\", \"steps\":${it.steps}}" })
        sb.append("\n  ],\n")
        sb.append("  \"moodEntries\": [")
        sb.append(mood.joinToString(",") { "\n    {\"date\":\"${it.dateString}\", \"score\":${it.moodScore}, \"label\":\"${it.moodLabel}\"}" })
        sb.append("\n  ]\n")
        sb.append("}")
        return sb.toString()
    }

    fun generateCsvExport(): String {
        val sb = StringBuilder()
        sb.append("Date,Water (ml),Sleep (hours),Weight (kg),Steps,Mood,Daily Note\n")
        val weekly = weeklyStats.value.dailyStats
        for (stat in weekly) {
            val date = stat.dateString
            val water = stat.waterMl
            val sleep = stat.sleepHours
            val weight = stat.weightKg ?: ""
            val steps = stat.steps
            sb.append("$date,$water,$sleep,$weight,$steps,,\n")
        }
        return sb.toString()
    }

    private fun allDailyNotesState(): List<DailyNote> {
        return emptyList()
    }
}
