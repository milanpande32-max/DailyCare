package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DailyCareViewModel
import java.util.*

@Composable
fun HomeScreen(
    viewModel: DailyCareViewModel,
    onNavigateToScreen: (Screen) -> Unit,
    onNavigateToStatistics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val waterTotal by viewModel.todayWaterTotalMl.collectAsState()
    val medicinesWithStatus by viewModel.todayMedicinesWithStatus.collectAsState()
    val sleep by viewModel.todaySleep.collectAsState()
    val weight by viewModel.todayWeight.collectAsState()
    val steps by viewModel.todaySteps.collectAsState()
    val mood by viewModel.todayMood.collectAsState()
    val dailyNote by viewModel.todayDailyNote.collectAsState()
    val dailyProgress by viewModel.dailyProgressPercentage.collectAsState()
    val streakInfo by viewModel.streakInfo.collectAsState()

    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var showAddMedicineDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    var showDailyNoteDialog by remember { mutableStateOf(false) }

    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (currentHour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    val initials = profile.name.trim().split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()
        .ifEmpty { "ME" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("home_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greeting, ${profile.name} 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF002020)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Let's take care of yourself today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3F4948)
                    )
                }

                // Avatar Pill
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCCE8E8))
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { onNavigateToScreen(Screen.PROFILE) }
                        .testTag("user_avatar_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF002020)
                    )
                }
            }
        }

        // Daily Progress Card with Integrated Streak Pill
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_progress_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Circular Progress
                    CircularProgressRing(
                        percentage = dailyProgress / 100f,
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 6.dp,
                        gradientColors = listOf(Color(0xFF006A6A), Color(0xFF008383)),
                        trackColor = Color(0xFFEFF1F0)
                    ) {
                        Text(
                            text = "$dailyProgress%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF006A6A)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Progress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF002020)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val progressMsg = when {
                            dailyProgress >= 100 -> "All daily goals completed! 🎉"
                            dailyProgress >= 70 -> "You're doing great! Almost reached your goals."
                            dailyProgress >= 30 -> "Great start! Keep tracking your habits today."
                            else -> "Start your day with a glass of water."
                        }
                        Text(
                            text = progressMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3F4948),
                            lineHeight = 16.sp
                        )
                    }

                    // Streak Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF1F5F4),
                        modifier = Modifier
                            .clickable { onNavigateToStatistics() }
                            .testTag("streak_pill")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = "🔥", fontSize = 16.sp)
                            Text(
                                text = "${streakInfo.currentStreak} Day",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF002020)
                            )
                        }
                    }
                }
            }
        }

        // Water Card (Sleek Aqua Container: #D1E8E7)
        item {
            val waterGoal = profile.dailyWaterGoalMl
            val waterPercent = if (waterGoal > 0) ((waterTotal.toFloat() / waterGoal) * 100).toInt() else 0
            val progressRatio = if (waterGoal > 0) (waterTotal.toFloat() / waterGoal).coerceIn(0f, 1f) else 0f

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_water_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1E8E7)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "💧", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Water Intake",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF002020)
                            )
                        }

                        Text(
                            text = "$waterTotal / $waterGoal ml",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003737)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Translucent Progress Track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.55f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressRatio)
                                .clip(CircleShape)
                                .background(Color(0xFF006A6A))
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sleek White Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(250, 500).forEach { amount ->
                            Button(
                                onClick = { viewModel.addWater(amount) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_water_$amount"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF002020)
                                ),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "+$amount ml",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = { showCustomWaterDialog = true },
                            modifier = Modifier
                                .width(48.dp)
                                .testTag("custom_water_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.5f),
                                contentColor = Color(0xFF006A6A)
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "+",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006A6A)
                            )
                        }
                    }
                }
            }
        }

        // Medicine Card
        item {
            val totalMeds = medicinesWithStatus.size
            val takenMeds = medicinesWithStatus.count { it.isTaken }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_medicine_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "💊", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Medicine",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF002020)
                            )
                        }

                        Text(
                            text = if (totalMeds > 0) "$takenMeds / $totalMeds Taken" else "No active meds",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF3F4948)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (medicinesWithStatus.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAF9),
                            border = BorderStroke(1.dp, Color(0xFFEFF1F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No medicines scheduled for today",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF3F4948)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                TextButton(onClick = { showAddMedicineDialog = true }) {
                                    Text("+ Add Medicine", color = Color(0xFF006A6A), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            medicinesWithStatus.take(2).forEach { item ->
                                val med = item.medicine
                                val isTaken = item.isTaken

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isTaken) Color(0xFFD1E8E7) else Color(0xFFF8FAF9),
                                    border = BorderStroke(1.dp, Color(0xFFEFF1F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = med.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF002020)
                                            )
                                            Text(
                                                text = "${med.dose} ${med.unit} • ${med.time}".uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp,
                                                color = Color(0xFF3F4948)
                                            )
                                        }

                                        Button(
                                            onClick = { viewModel.toggleMedicineTaken(med, isTaken) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isTaken) Color(0xFF003737) else Color(0xFF006A6A),
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("toggle_med_${med.id}")
                                        ) {
                                            Text(
                                                text = if (isTaken) "Taken ✓" else "Take",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Disclaimer text
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "DailyCare is a tracking tool, not medical advice. Always follow instructions from your healthcare professional.",
                        fontSize = 10.sp,
                        color = Color(0xFF707978),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // 2-Column Sleek Grid Cards (Sleep & Steps)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sleep Card (#E8DEF8)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                        .clickable { showSleepDialog = true }
                        .testTag("home_sleep_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "😴", fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Sleep",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1D192B).copy(alpha = 0.75f)
                            )
                            Text(
                                text = if (sleep != null) "${sleep?.durationHours} hrs" else "-- hrs",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D192B)
                            )
                        }
                    }
                }

                // Steps Card (#FCE0DA)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                        .clickable { showStepsDialog = true }
                        .testTag("home_steps_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE0DA)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "👟", fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Steps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF410002).copy(alpha = 0.75f)
                            )
                            Text(
                                text = if (steps != null) "%,d".format(steps?.steps) else "0",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF410002)
                            )
                        }
                    }
                }
            }
        }

        // 2-Column Sleek Grid Cards (Weight & Mood)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Weight Card (#CCE8E8)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                        .clickable { showWeightDialog = true }
                        .testTag("home_weight_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFCCE8E8)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "⚖️", fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Weight",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF003737).copy(alpha = 0.75f)
                            )
                            val w = weight?.weightKg ?: profile.weightKg
                            Text(
                                text = if (w != null) "$w kg" else "-- kg",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF002020)
                            )
                        }
                    }
                }

                // Mood Card (#FFF3E0)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                        .clickable { showMoodDialog = true }
                        .testTag("home_mood_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        val moodEmoji = when (mood?.moodScore) {
                            1 -> "😢"
                            2 -> "😕"
                            3 -> "😐"
                            4 -> "🙂"
                            5 -> "😄"
                            else -> "😊"
                        }
                        Text(text = moodEmoji, fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Mood",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF5D4037).copy(alpha = 0.75f)
                            )
                            Text(
                                text = mood?.moodLabel ?: "Check in",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                        }
                    }
                }
            }
        }

        // Daily Journal Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDailyNoteDialog = true }
                    .testTag("home_daily_note_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📝", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Daily Journal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                        }
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Note", modifier = Modifier.size(16.dp), tint = Color(0xFF006A6A))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (dailyNote != null && dailyNote?.content?.isNotBlank() == true) dailyNote!!.content else "Tap to reflect or write a note about today's health.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dailyNote != null && dailyNote?.content?.isNotBlank() == true) Color(0xFF191C1C) else Color(0xFF707978)
                    )
                }
            }
        }
    }

    // Dialogs
    if (showCustomWaterDialog) {
        AddCustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onSave = { amount -> viewModel.addWater(amount) }
        )
    }

    if (showAddMedicineDialog) {
        AddEditMedicineDialog(
            onDismiss = { showAddMedicineDialog = false },
            onSave = { med -> viewModel.saveMedicine(med) }
        )
    }

    if (showSleepDialog) {
        AddEditSleepDialog(
            currentEntry = sleep,
            onDismiss = { showSleepDialog = false },
            onSave = { dur, qual, bed, wake, note -> viewModel.saveSleep(dur, qual, bed, wake, note) }
        )
    }

    if (showWeightDialog) {
        AddEditWeightDialog(
            currentWeightKg = weight?.weightKg ?: profile.weightKg,
            onDismiss = { showWeightDialog = false },
            onSave = { w, n -> viewModel.saveWeight(w, n) }
        )
    }

    if (showStepsDialog) {
        AddEditStepsDialog(
            currentSteps = steps?.steps,
            onDismiss = { showStepsDialog = false },
            onSave = { stp, dst -> viewModel.saveSteps(stp, dst) }
        )
    }

    if (showMoodDialog) {
        MoodPickerDialog(
            currentMood = mood,
            onDismiss = { showMoodDialog = false },
            onSave = { scr, lbl, n -> viewModel.saveMood(scr, lbl, n) }
        )
    }

    if (showDailyNoteDialog) {
        DailyNoteDialog(
            currentNote = dailyNote,
            onDismiss = { showDailyNoteDialog = false },
            onSave = { content -> viewModel.saveDailyNote(content) }
        )
    }
}
