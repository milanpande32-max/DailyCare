package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.WaterEntry
import com.example.ui.components.AddCustomWaterDialog
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.EditWaterGoalDialog
import com.example.ui.components.WaterSettingsDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.DailyCareViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WaterScreen(
    viewModel: DailyCareViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val waterEntries by viewModel.todayWaterEntries.collectAsState()
    val totalWaterMl by viewModel.todayWaterTotalMl.collectAsState()

    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<WaterEntry?>(null) }

    val goalMl = profile.dailyWaterGoalMl
    val progressRatio = if (goalMl > 0) totalWaterMl.toFloat() / goalMl else 0f
    val percentage = (progressRatio * 100).toInt()
    val remainingMl = (goalMl - totalWaterMl).coerceAtLeast(0)

    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("water_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Water Intake",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF002020)
                    )
                    Text(
                        text = "Stay refreshed and energized today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3F4948)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { showGoalDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFCCE8E8))
                            .testTag("edit_water_goal_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Goal", tint = Color(0xFF006A6A), modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFCCE8E8))
                            .testTag("water_settings_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Water Settings", tint = Color(0xFF006A6A), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Circular Progress Main Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("water_main_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressRing(
                        percentage = progressRatio,
                        modifier = Modifier.size(180.dp),
                        strokeWidth = 12.dp,
                        gradientColors = listOf(Color(0xFF006A6A), Color(0xFF009688), Color(0xFF4DD8D8)),
                        trackColor = Color(0xFFEFF1F0)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "💧", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$totalWaterMl",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF002020)
                            )
                            Text(
                                text = "of $goalMl ml",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3F4948)
                            )
                            Text(
                                text = "$percentage%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006A6A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (remainingMl == 0) Color(0xFFD1E8E7) else Color(0xFFF1F5F4),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (remainingMl == 0) "🎉 Daily water goal completed!" else "💧 $remainingMl ml needed to reach your goal",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = if (remainingMl == 0) Color(0xFF003737) else Color(0xFF006A6A)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Sleek Quick Add Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(150, 250, 500).forEach { amt ->
                            Button(
                                onClick = { viewModel.addWater(amt) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_water_$amt"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD1E8E7),
                                    contentColor = Color(0xFF002020)
                                ),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("+$amt ml", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { showCustomWaterDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_custom_water_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF006A6A),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Custom Amount", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Today's History Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Intake History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF002020)
                )
                Text(
                    text = "${waterEntries.size} logs today",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3F4948)
                )
            }
        }

        // Water entries list / empty state
        if (waterEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("water_empty_state"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE0E3E1))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "💧", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No water logged today",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF002020)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Drink a glass of water and tap quick add to track.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3F4948)
                        )
                    }
                }
            }
        } else {
            items(waterEntries, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("water_entry_${entry.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCCE8E8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = Color(0xFF006A6A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "+${entry.amountMl} ml",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF002020)
                                )
                                Text(
                                    text = timeFormat.format(Date(entry.timestamp)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF707978)
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { entryToEdit = entry }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit entry",
                                    tint = Color(0xFF006A6A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteWaterEntry(entry) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete entry",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCustomWaterDialog) {
        AddCustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onSave = { amt -> viewModel.addWater(amt) }
        )
    }

    if (showGoalDialog) {
        EditWaterGoalDialog(
            currentGoalMl = profile.dailyWaterGoalMl,
            onDismiss = { showGoalDialog = false },
            onSave = { newGoal -> viewModel.updateWaterGoal(newGoal) }
        )
    }

    if (showSettingsDialog) {
        WaterSettingsDialog(
            profile = profile,
            onDismiss = { showSettingsDialog = false },
            onSave = { en, interval, st, et ->
                viewModel.updateWaterSettings(en, interval, st, et)
            }
        )
    }

    entryToEdit?.let { entry ->
        var editAmountText by remember { mutableStateOf(entry.amountMl.toString()) }
        AlertDialog(
            onDismissRequest = { entryToEdit = null },
            title = { Text("Edit Water Entry") },
            text = {
                OutlinedTextField(
                    value = editAmountText,
                    onValueChange = { editAmountText = it },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = editAmountText.toIntOrNull()
                        if (amt != null && amt > 0) {
                            viewModel.editWaterEntry(entry, amt)
                            entryToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A6A))
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToEdit = null }) { Text("Cancel") }
            }
        )
    }
}
