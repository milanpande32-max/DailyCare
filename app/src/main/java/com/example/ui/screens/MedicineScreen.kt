package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.Medicine
import com.example.data.model.MedicineLog
import com.example.ui.components.AddEditMedicineDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.DailyCareViewModel
import com.example.ui.viewmodel.MedicineWithStatus

@Composable
fun MedicineScreen(
    viewModel: DailyCareViewModel,
    modifier: Modifier = Modifier
) {
    val medicinesWithStatus by viewModel.todayMedicinesWithStatus.collectAsState()
    val allMedicines by viewModel.allMedicines.collectAsState()
    val allMedicineLogs by viewModel.allMedicineLogs.collectAsState()

    var showAddMedicineDialog by remember { mutableStateOf(false) }
    var medicineToEdit by remember { mutableStateOf<Medicine?>(null) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Today's Schedule, 1: All Medicines, 2: History Logs

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF9))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header & Add Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("medicine_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Medicine",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF002020)
                    )
                    Text(
                        text = "Track your prescribed medicines & doses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3F4948)
                    )
                }

                Button(
                    onClick = { showAddMedicineDialog = true },
                    modifier = Modifier.testTag("add_medicine_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF006A6A),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        // Safety Disclaimer Banner (MANDATORY REQUIREMENT)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFEFF1F0),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                modifier = Modifier.fillMaxWidth().testTag("health_disclaimer_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "🛡️", fontSize = 18.sp)
                    Column {
                        Text(
                            text = "Medical Disclaimer",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF002020)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "DailyCare is a tracking and reminder tool, not medical advice. Always follow instructions from your healthcare professional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3F4948),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Tab Selector (Sleek pill style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEFF1F0))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    0 to "Today (${medicinesWithStatus.size})",
                    1 to "All Meds (${allMedicines.size})",
                    2 to "History"
                ).forEach { (index, title) ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color.White else Color.Transparent)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF006A6A) else Color(0xFF3F4948)
                        )
                    }
                }
            }
        }

        // Content by Tab
        when (selectedTab) {
            0 -> {
                if (medicinesWithStatus.isEmpty()) {
                    item {
                        EmptyMedicineCard(onAddClick = { showAddMedicineDialog = true })
                    }
                } else {
                    items(medicinesWithStatus, key = { it.medicine.id }) { item ->
                        TodayMedicineItemCard(
                            item = item,
                            onToggleTaken = { viewModel.toggleMedicineTaken(item.medicine, item.isTaken) },
                            onMarkMissed = { viewModel.setMedicineStatus(item.medicine, "MISSED") },
                            onEdit = { medicineToEdit = item.medicine }
                        )
                    }
                }
            }
            1 -> {
                if (allMedicines.isEmpty()) {
                    item {
                        EmptyMedicineCard(onAddClick = { showAddMedicineDialog = true })
                    }
                } else {
                    items(allMedicines, key = { it.id }) { med ->
                        AllMedicineItemCard(
                            medicine = med,
                            onEdit = { medicineToEdit = med },
                            onDelete = { viewModel.deleteMedicine(med) }
                        )
                    }
                }
            }
            2 -> {
                if (allMedicineLogs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE0E3E1))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "📋", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No medicine history logs yet", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF3F4948))
                            }
                        }
                    }
                } else {
                    items(allMedicineLogs, key = { it.id }) { log ->
                        MedicineHistoryLogCard(log = log, onDelete = { viewModel.deleteMedicineLog(log) })
                    }
                }
            }
        }
    }

    // Add / Edit Medicine Dialog
    if (showAddMedicineDialog || medicineToEdit != null) {
        AddEditMedicineDialog(
            medicineToEdit = medicineToEdit,
            onDismiss = {
                showAddMedicineDialog = false
                medicineToEdit = null
            },
            onSave = { med ->
                viewModel.saveMedicine(med)
                showAddMedicineDialog = false
                medicineToEdit = null
            },
            onDelete = { med ->
                viewModel.deleteMedicine(med)
                medicineToEdit = null
            }
        )
    }
}

@Composable
fun EmptyMedicineCard(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("medicine_empty_state"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFCCE8E8)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💊", fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "No medicines yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF002020)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Add your prescribed medicines to track daily doses.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF3F4948),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A6A)),
                modifier = Modifier.testTag("empty_add_medicine_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Medicine")
            }
        }
    }
}

@Composable
fun TodayMedicineItemCard(
    item: MedicineWithStatus,
    onToggleTaken: () -> Unit,
    onMarkMissed: () -> Unit,
    onEdit: () -> Unit
) {
    val med = item.medicine
    val isTaken = item.isTaken
    val isMissed = item.isMissed

    Card(
        modifier = Modifier.fillMaxWidth().testTag("today_med_${med.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTaken) Color(0xFFD1E8E7) else Color.White
        ),
        border = BorderStroke(1.dp, if (isTaken) Color(0xFFB2DFDB) else Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isTaken) Color(0xFF006A6A) else Color(0xFFCCE8E8)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isTaken) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text(text = "💊", fontSize = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = med.name,
                            style = MaterialTheme.typography.titleMedium,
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
                        if (!med.instructions.isNullOrBlank()) {
                            Text(
                                text = "Note: ${med.instructions}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF006A6A),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = Color(0xFF707978)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onToggleTaken,
                    modifier = Modifier.weight(1f).testTag("taken_btn_${med.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTaken) Color(0xFF003737) else Color(0xFF006A6A),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (isTaken) Icons.Default.Check else Icons.Default.Done,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isTaken) "Taken ✓" else "Take Now", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                if (!isTaken) {
                    OutlinedButton(
                        onClick = onMarkMissed,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("missed_btn_${med.id}")
                    ) {
                        Text(if (isMissed) "Missed" else "Mark Missed", fontSize = 12.sp, color = if (isMissed) MedicineMissedAmber else Color(0xFF3F4948))
                    }
                }
            }
        }
    }
}

@Composable
fun AllMedicineItemCard(
    medicine: Medicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("all_med_${medicine.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF002020)
                )
                Text(
                    text = "Dose: ${medicine.dose} ${medicine.unit} • Time: ${medicine.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3F4948)
                )
                Text(
                    text = "Frequency: ${medicine.frequency}${if (medicine.reminderEnabled) " • 🔔 Reminders on" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF006A6A),
                    fontSize = 11.sp
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF006A6A))
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun MedicineHistoryLogCard(
    log: MedicineLog,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val isTaken = log.status == "TAKEN"
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isTaken) Color(0xFFD1E8E7) else Color(0xFFFFDAD6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTaken) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (isTaken) Color(0xFF006A6A) else Color(0xFFBA1A1A),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = log.medicineName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF002020)
                    )
                    Text(
                        text = "${log.dose} • Date: ${log.dateString} • ${log.status}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3F4948)
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete log", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
    }
}
