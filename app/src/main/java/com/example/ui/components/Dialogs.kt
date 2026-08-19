package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AddCustomWaterDialog(
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = WaterBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Log Water Intake")
            }
        },
        text = {
            Column {
                Text(
                    text = "Quick Presets:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(150, 250, 350, 500).forEach { preset ->
                        FilledTonalButton(
                            onClick = { amountText = preset.toString() },
                            modifier = Modifier.weight(1f).testTag("water_preset_$preset"),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(text = "$preset ml", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    label = { Text("Amount (ml)") },
                    placeholder = { Text("e.g. 300") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMessage != null,
                    supportingText = {
                        errorMessage?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("water_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull()
                    if (amount == null || amount <= 0) {
                        errorMessage = "Please enter a valid amount (e.g. 250)"
                    } else if (amount > 5000) {
                        errorMessage = "Please enter an amount under 5,000 ml"
                    } else {
                        onSave(amount)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_water_button")
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditWaterGoalDialog(
    currentGoalMl: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var goalText by remember { mutableStateOf(currentGoalMl.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Water Goal") },
        text = {
            Column {
                Text(
                    text = "Recommended daily water intake is usually between 2,000 - 3,000 ml depending on your activity level.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = goalText,
                    onValueChange = {
                        goalText = it
                        errorMessage = null
                    },
                    label = { Text("Goal in ml") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMessage != null,
                    supportingText = {
                        errorMessage?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("water_goal_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val goal = goalText.toIntOrNull()
                    if (goal == null || goal < 500) {
                        errorMessage = "Please enter a goal of at least 500 ml"
                    } else if (goal > 10000) {
                        errorMessage = "Please enter a realistic goal under 10,000 ml"
                    } else {
                        onSave(goal)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddEditMedicineDialog(
    medicineToEdit: Medicine? = null,
    onDismiss: () -> Unit,
    onSave: (Medicine) -> Unit,
    onDelete: ((Medicine) -> Unit)? = null
) {
    var name by remember { mutableStateOf(medicineToEdit?.name ?: "") }
    var dose by remember { mutableStateOf(medicineToEdit?.dose ?: "") }
    var unit by remember { mutableStateOf(medicineToEdit?.unit ?: "mg") }
    var time by remember { mutableStateOf(medicineToEdit?.time ?: "08:00") }
    var frequency by remember { mutableStateOf(medicineToEdit?.frequency ?: "Once daily") }
    var instructions by remember { mutableStateOf(medicineToEdit?.instructions ?: "") }
    var reminderEnabled by remember { mutableStateOf(medicineToEdit?.reminderEnabled ?: true) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val units = listOf("mg", "ml", "pills", "capsule", "drops", "puffs", "tablets")
    val frequencies = listOf("Once daily", "Twice daily", "Three times daily", "As needed", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (medicineToEdit == null) "Add Medicine" else "Edit Medicine",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Safety Disclaimer banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "DailyCare is a tracking and reminder tool, not medical advice. Always follow instructions from your healthcare professional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 11.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Medicine Name *") },
                    placeholder = { Text("e.g. Vitamin D, Amoxicillin") },
                    isError = errorMessage != null && name.isBlank(),
                    modifier = Modifier.fillMaxWidth().testTag("med_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dose,
                        onValueChange = {
                            dose = it
                            errorMessage = null
                        },
                        label = { Text("Dose *") },
                        placeholder = { Text("e.g. 500") },
                        modifier = Modifier.weight(1f).testTag("med_dose_input")
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f).testTag("med_unit_input")
                    )
                }

                // Quick unit chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    units.take(4).forEach { u ->
                        FilterChip(
                            selected = unit.equals(u, ignoreCase = true),
                            onClick = { unit = u },
                            label = { Text(u, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Scheduled Time (HH:mm) *") },
                    placeholder = { Text("08:00") },
                    modifier = Modifier.fillMaxWidth().testTag("med_time_input")
                )

                // Frequency options
                Text(
                    text = "Frequency:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    frequencies.take(3).forEach { freq ->
                        FilterChip(
                            selected = frequency == freq,
                            onClick = { frequency = freq },
                            label = { Text(freq, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions (Optional)") },
                    placeholder = { Text("e.g. Take with meals") },
                    modifier = Modifier.fillMaxWidth().testTag("med_instructions_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Enable Reminder Notification",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it }
                    )
                }

                errorMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Please enter a medicine name"
                    } else if (dose.isBlank()) {
                        errorMessage = "Please enter a dosage (e.g. 100)"
                    } else if (time.isBlank()) {
                        errorMessage = "Please specify a time"
                    } else {
                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        val medicine = (medicineToEdit ?: Medicine(
                            name = name.trim(),
                            dose = dose.trim(),
                            unit = unit.trim(),
                            time = time.trim(),
                            frequency = frequency,
                            startDate = today,
                            reminderEnabled = reminderEnabled,
                            instructions = instructions.trim().ifEmpty { null }
                        )).copy(
                            name = name.trim(),
                            dose = dose.trim(),
                            unit = unit.trim(),
                            time = time.trim(),
                            frequency = frequency,
                            reminderEnabled = reminderEnabled,
                            instructions = instructions.trim().ifEmpty { null }
                        )
                        onSave(medicine)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_medicine_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (medicineToEdit != null && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete(medicineToEdit)
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun AddEditSleepDialog(
    currentEntry: SleepEntry? = null,
    onDismiss: () -> Unit,
    onSave: (durationHours: Float, quality: String, bedTime: String?, wakeTime: String?, note: String?) -> Unit
) {
    var durationText by remember { mutableStateOf(currentEntry?.durationHours?.toString() ?: "7.5") }
    var selectedQuality by remember { mutableStateOf(currentEntry?.quality ?: "Good") }
    var bedTime by remember { mutableStateOf(currentEntry?.bedTime ?: "23:00") }
    var wakeTime by remember { mutableStateOf(currentEntry?.wakeTime ?: "06:30") }
    var note by remember { mutableStateOf(currentEntry?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val qualities = listOf("Deep", "Good", "Fair", "Restless")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Sleep") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = {
                        durationText = it
                        errorMessage = null
                    },
                    label = { Text("Sleep Duration (Hours) *") },
                    placeholder = { Text("e.g. 8.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth().testTag("sleep_duration_input")
                )

                Text(
                    text = "Sleep Quality:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    qualities.forEach { q ->
                        FilterChip(
                            selected = selectedQuality == q,
                            onClick = { selectedQuality = q },
                            label = { Text(q, fontSize = 12.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = bedTime,
                        onValueChange = { bedTime = it },
                        label = { Text("Bedtime") },
                        placeholder = { Text("23:00") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it },
                        label = { Text("Wake time") },
                        placeholder = { Text("07:00") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("e.g. Slept uninterrupted") },
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val duration = durationText.toFloatOrNull()
                    if (duration == null || duration <= 0f || duration > 24f) {
                        errorMessage = "Please enter a valid sleep duration between 0.5 and 24 hours"
                    } else {
                        onSave(duration, selectedQuality, bedTime.ifBlank { null }, wakeTime.ifBlank { null }, note.ifBlank { null })
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_sleep_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddEditWeightDialog(
    currentWeightKg: Float? = null,
    onDismiss: () -> Unit,
    onSave: (weightKg: Float, note: String?) -> Unit
) {
    var weightText by remember { mutableStateOf(currentWeightKg?.toString() ?: "70.0") }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it
                        errorMessage = null
                    },
                    label = { Text("Weight in kg *") },
                    placeholder = { Text("e.g. 68.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errorMessage != null,
                    supportingText = {
                        errorMessage?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("weight_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Morning weigh-in") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toFloatOrNull()
                    if (w == null || w < 20f || w > 350f) {
                        errorMessage = "Please enter a valid weight (20 - 350 kg)"
                    } else {
                        onSave(w, note.ifBlank { null })
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_weight_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddEditStepsDialog(
    currentSteps: Int? = null,
    onDismiss: () -> Unit,
    onSave: (steps: Int, distanceKm: Float) -> Unit
) {
    var stepsText by remember { mutableStateOf(currentSteps?.toString() ?: "6000") }
    var distanceText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Daily Steps") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = {
                        stepsText = it
                        errorMessage = null
                    },
                    label = { Text("Steps Count *") },
                    placeholder = { Text("e.g. 8500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth().testTag("steps_input")
                )

                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("Distance in km (Optional)") },
                    placeholder = { Text("e.g. 4.2 (auto-calculated if blank)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val steps = stepsText.toIntOrNull()
                    if (steps == null || steps < 0) {
                        errorMessage = "Please enter a valid step count"
                    } else if (steps > 150000) {
                        errorMessage = "Please enter a realistic step count"
                    } else {
                        val dist = distanceText.toFloatOrNull() ?: (steps * 0.00075f)
                        onSave(steps, dist)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_steps_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MoodPickerDialog(
    currentMood: MoodEntry? = null,
    onDismiss: () -> Unit,
    onSave: (score: Int, label: String, note: String?) -> Unit
) {
    val moods = listOf(
        Triple(1, "😢", "Very bad"),
        Triple(2, "😕", "Bad"),
        Triple(3, "😐", "Okay"),
        Triple(4, "🙂", "Good"),
        Triple(5, "😄", "Great")
    )

    var selectedScore by remember { mutableStateOf(currentMood?.moodScore ?: 4) }
    var selectedLabel by remember { mutableStateOf(currentMood?.moodLabel ?: "Good") }
    var note by remember { mutableStateOf(currentMood?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How are you feeling today?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    moods.forEach { (score, emoji, label) ->
                        val isSelected = selectedScore == score
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                                .clickable {
                                    selectedScore = score
                                    selectedLabel = label
                                }
                                .padding(8.dp)
                                .testTag("mood_option_$score")
                        ) {
                            Text(text = emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Thoughts or triggers (Optional)") },
                    placeholder = { Text("e.g. Relaxing day, felt energized") },
                    modifier = Modifier.fillMaxWidth().testTag("mood_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedScore, selectedLabel, note.ifBlank { null })
                    onDismiss()
                },
                modifier = Modifier.testTag("save_mood_button")
            ) {
                Text("Save Mood")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun DailyNoteDialog(
    currentNote: DailyNote? = null,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var content by remember { mutableStateOf(currentNote?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Note") },
        text = {
            Column {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write about your day") },
                    placeholder = { Text("Reflect on your habits, how your body feels, or goals for tomorrow...") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("daily_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(content.trim())
                    onDismiss()
                },
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var ageText by remember { mutableStateOf(profile.age?.toString() ?: "") }
    var heightText by remember { mutableStateOf(profile.heightCm?.toString() ?: "") }
    var weightText by remember { mutableStateOf(profile.weightKg?.toString() ?: "") }
    var waterGoalText by remember { mutableStateOf(profile.dailyWaterGoalMl.toString()) }
    var stepsGoalText by remember { mutableStateOf(profile.dailyStepsGoal.toString()) }
    var sleepGoalText by remember { mutableStateOf(profile.dailySleepGoalHours.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile & Goals") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(text = "Daily Health Goals:", style = MaterialTheme.typography.titleSmall)

                OutlinedTextField(
                    value = waterGoalText,
                    onValueChange = { waterGoalText = it },
                    label = { Text("Water Goal (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepsGoalText,
                    onValueChange = { stepsGoalText = it },
                    label = { Text("Daily Steps Goal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sleepGoalText,
                    onValueChange = { sleepGoalText = it },
                    label = { Text("Sleep Goal (Hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = profile.copy(
                        name = name.trim().ifBlank { "Friend" },
                        age = ageText.toIntOrNull(),
                        heightCm = heightText.toFloatOrNull(),
                        weightKg = weightText.toFloatOrNull(),
                        dailyWaterGoalMl = waterGoalText.toIntOrNull() ?: 2000,
                        dailyStepsGoal = stepsGoalText.toIntOrNull() ?: 8000,
                        dailySleepGoalHours = sleepGoalText.toFloatOrNull() ?: 8.0f
                    )
                    onSave(updated)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WaterSettingsDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (enabled: Boolean, interval: Int, startTime: String, endTime: String) -> Unit
) {
    var enabled by remember { mutableStateOf(profile.waterRemindersEnabled) }
    var interval by remember { mutableStateOf(profile.waterReminderIntervalHours) }
    var startTime by remember { mutableStateOf(profile.waterReminderStartTime) }
    var endTime by remember { mutableStateOf(profile.waterReminderEndTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Water Reminder Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Water Reminders", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                if (enabled) {
                    Text(
                        text = "Reminder Interval: Every $interval hour${if (interval > 1) "s" else ""}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = interval.toFloat(),
                        onValueChange = { interval = it.toInt() },
                        valueRange = 1f..6f,
                        steps = 4
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Start Time") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("End Time") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(enabled, interval, startTime, endTime)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ExportDataDialog(
    jsonContent: String,
    csvContent: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: JSON, 1: CSV

    val contentToShow = if (selectedTab == 0) jsonContent else csvContent

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Health Data") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("JSON") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("CSV") }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = contentToShow,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("DailyCare Export", contentToShow)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, contentToShow)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share DailyCare Data"))
                    }
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun ResetDataDialog(
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Reset All Data?") },
        text = {
            Text("This action will permanently delete all your tracked water, medicine records, sleep, weight, step logs, mood entries, and daily notes. This cannot be undone.")
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmReset()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Yes, Reset All Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AboutPrivacyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.HealthAndSafety,
                    contentDescription = null,
                    tint = PrimaryMint
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("About & Privacy")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DailyCare",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tagline: \"Small habits. Better days.\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryMint,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Version 1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Divider()

                Text(
                    text = "Health Safety Disclaimer",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "DailyCare is a personal tracking and reminder tool, not medical advice. Never diagnose medical conditions or alter medication dosages based on this app. Always consult your certified healthcare professional.",
                    style = MaterialTheme.typography.bodySmall
                )

                Divider()

                Text(
                    text = "Privacy Commitment",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your health data is 100% private and stored locally on your device. We never sell, upload, or collect your personal tracking entries without your explicit permission.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Got it") }
        }
    )
}
