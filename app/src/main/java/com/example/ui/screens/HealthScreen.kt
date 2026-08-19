package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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

@Composable
fun HealthScreen(
    viewModel: DailyCareViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val sleep by viewModel.todaySleep.collectAsState()
    val weight by viewModel.todayWeight.collectAsState()
    val steps by viewModel.todaySteps.collectAsState()
    val mood by viewModel.todayMood.collectAsState()
    val dailyNote by viewModel.todayDailyNote.collectAsState()
    val weeklyStats by viewModel.weeklyStats.collectAsState()

    var showSleepDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    var showDailyNoteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF9))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column(modifier = Modifier.fillMaxWidth().testTag("health_header")) {
                Text(
                    text = "Health & Vitals",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = Color(0xFF002020)
                )
                Text(
                    text = "Log and review your sleep, weight, activity & mood",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF3F4948)
                )
            }
        }

        // MOOD CHECK-IN SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("mood_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "😊", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Daily Mood Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                        }

                        if (mood != null) {
                            TextButton(onClick = { showMoodDialog = true }) {
                                Text("Edit", color = Color(0xFF006A6A), fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val moods = listOf(
                        Triple(1, "😢", "Very bad"),
                        Triple(2, "😕", "Bad"),
                        Triple(3, "😐", "Okay"),
                        Triple(4, "🙂", "Good"),
                        Triple(5, "😄", "Great")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        moods.forEach { (score, emoji, label) ->
                            val isSelected = mood?.moodScore == score
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) Color(0xFFCCE8E8) else Color(0xFFF1F5F4))
                                    .clickable { viewModel.saveMood(score, label, mood?.note) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("quick_mood_$score")
                            ) {
                                Text(text = emoji, fontSize = 24.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF002020) else Color(0xFF3F4948)
                                )
                            }
                        }
                    }

                    if (mood != null && !mood?.note.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF1F5F4),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Note: \"${mood?.note}\"",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3F4948)
                            )
                        }
                    }
                }
            }
        }

        // SLEEP SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("sleep_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "😴", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Sleep Tracking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                                Text("Goal: ${profile.dailySleepGoalHours} hrs", style = MaterialTheme.typography.bodySmall, color = Color(0xFF3F4948))
                            }
                        }

                        Button(
                            onClick = { showSleepDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF65558F)),
                            modifier = Modifier.testTag("log_sleep_btn"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(if (sleep != null) "Edit Sleep" else "+ Log Sleep", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (sleep != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${sleep?.durationHours} hrs",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D192B)
                                )
                                Text(
                                    text = "Quality: ${sleep?.quality}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF65558F),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (sleep?.bedTime != null || sleep?.wakeTime != null) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${sleep?.bedTime ?: "--:--"} - ${sleep?.wakeTime ?: "--:--"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF002020)
                                    )
                                    Text("Schedule", style = MaterialTheme.typography.bodySmall, color = Color(0xFF707978))
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No sleep logged for today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF707978)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SimpleBarChart(
                        title = "7-Day Sleep Trend",
                        subtitle = "Average: %.1f hrs / night".format(weeklyStats.averageSleepHours),
                        data = weeklyStats.dailyStats,
                        valueExtractor = { it.sleepHours },
                        unit = "hrs",
                        barColor = Color(0xFF65558F),
                        targetValue = profile.dailySleepGoalHours
                    )
                }
            }
        }

        // WEIGHT SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("weight_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚖️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Weight Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                        }

                        Button(
                            onClick = { showWeightDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A6A)),
                            modifier = Modifier.testTag("log_weight_btn"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(if (weight != null) "Edit Weight" else "+ Log Weight", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val currentWeight = weight?.weightKg ?: profile.weightKg
                    Text(
                        text = if (currentWeight != null) "$currentWeight kg" else "-- kg",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF002020)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SimpleLineChart(
                        title = "Weight Trend (kg)",
                        subtitle = "7-day weight history",
                        data = weeklyStats.dailyStats,
                        valueExtractor = { it.weightKg },
                        unit = "kg",
                        lineColor = Color(0xFF006A6A)
                    )
                }
            }
        }

        // STEPS SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("steps_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "👟", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Daily Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                                Text("Goal: ${profile.dailyStepsGoal} steps", style = MaterialTheme.typography.bodySmall, color = Color(0xFF3F4948))
                            }
                        }

                        Button(
                            onClick = { showStepsDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C1D18)),
                            modifier = Modifier.testTag("log_steps_btn"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(if (steps != null) "Edit Steps" else "+ Log Steps", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val stepCount = steps?.steps ?: 0
                    val dist = steps?.distanceKm ?: 0f
                    val stepRatio = (stepCount.toFloat() / profile.dailyStepsGoal).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "%,d".format(stepCount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF410002)
                            )
                            Text(
                                text = "%.2f km walked".format(dist),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF707978)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${(stepRatio * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8C1D18)
                            )
                            Text("of goal", style = MaterialTheme.typography.bodySmall, color = Color(0xFF707978))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SimpleBarChart(
                        title = "7-Day Steps",
                        subtitle = "Total: ${weeklyStats.totalSteps} steps",
                        data = weeklyStats.dailyStats,
                        valueExtractor = { it.steps.toFloat() },
                        unit = "steps",
                        barColor = Color(0xFF8C1D18),
                        targetValue = profile.dailyStepsGoal.toFloat()
                    )
                }
            }
        }

        // DAILY NOTE SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("daily_note_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📝", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Daily Journal & Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                        }

                        IconButton(onClick = { showDailyNoteDialog = true }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Note", tint = Color(0xFF006A6A), modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (dailyNote != null && dailyNote?.content?.isNotBlank() == true) dailyNote!!.content else "No daily note entered. Write about your symptoms, exercise, energy, or wellness thoughts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dailyNote != null && dailyNote?.content?.isNotBlank() == true) Color(0xFF191C1C) else Color(0xFF707978)
                    )
                }
            }
        }
    }

    // Dialogs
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
