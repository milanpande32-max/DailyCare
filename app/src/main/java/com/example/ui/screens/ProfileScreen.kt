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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DailyCareViewModel

@Composable
fun ProfileScreen(
    viewModel: DailyCareViewModel,
    onNavigateToStatistics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showWaterSettingsDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAboutPrivacyDialog by remember { mutableStateOf(false) }

    val initials = profile.name.trim().split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()
        .ifEmpty { "ME" }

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
            Column(modifier = Modifier.fillMaxWidth().testTag("profile_header")) {
                Text(
                    text = "Profile & Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = Color(0xFF002020)
                )
                Text(
                    text = "Personalize your goals and preferences",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF3F4948)
                )
            }
        }

        // Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("user_profile_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCCE8E8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    fontSize = 18.sp,
                                    color = Color(0xFF002020),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF002020)
                                )
                                Text(
                                    text = "DailyCare Member",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF006A6A),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color(0xFF006A6A))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0xFFEFF1F0))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bio details row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileStatItem(label = "Age", value = if (profile.age != null) "${profile.age} yrs" else "--")
                        ProfileStatItem(label = "Height", value = if (profile.heightCm != null) "${profile.heightCm?.toInt()} cm" else "--")
                        ProfileStatItem(label = "Weight", value = if (profile.weightKg != null) "${profile.weightKg} kg" else "--")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Goals summary
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF1F5F4),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            GoalItemSmall(label = "💧 Water", value = "${profile.dailyWaterGoalMl} ml")
                            GoalItemSmall(label = "👟 Steps", value = "${profile.dailyStepsGoal}")
                            GoalItemSmall(label = "😴 Sleep", value = "${profile.dailySleepGoalHours} hrs")
                        }
                    }
                }
            }
        }

        // Section: Health Insights & Reminders
        item {
            Text(
                text = "Preferences & Insights",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF002020)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    SettingNavRow(
                        icon = Icons.Default.Insights,
                        title = "Health Statistics & Trends",
                        subtitle = "7-day comprehensive health charts",
                        onClick = onNavigateToStatistics,
                        tag = "nav_stats_setting"
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFEFF1F0))

                    SettingNavRow(
                        icon = Icons.Default.WaterDrop,
                        title = "Water Reminders",
                        subtitle = if (profile.waterRemindersEnabled) "Active every ${profile.waterReminderIntervalHours}h (${profile.waterReminderStartTime} - ${profile.waterReminderEndTime})" else "Turned off",
                        onClick = { showWaterSettingsDialog = true },
                        tag = "nav_water_settings"
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFEFF1F0))

                    SettingToggleRow(
                        icon = Icons.Default.NotificationsActive,
                        title = "Medicine Reminders",
                        subtitle = "Get alerted when medicines are due",
                        checked = profile.medicineRemindersEnabled,
                        onCheckedChange = { viewModel.updateMedicineReminderSetting(it) }
                    )
                }
            }
        }

        // Section: Appearance & Data Management
        item {
            Text(
                text = "App & Data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF002020)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    val isDark = profile.isDarkMode ?: false
                    SettingToggleRow(
                        icon = Icons.Default.DarkMode,
                        title = "Dark Theme",
                        subtitle = if (profile.isDarkMode == null) "System default" else if (profile.isDarkMode == true) "Always Dark" else "Always Light",
                        checked = isDark,
                        onCheckedChange = { isChecked ->
                            viewModel.toggleDarkMode(isChecked)
                        }
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFEFF1F0))

                    SettingNavRow(
                        icon = Icons.Default.Download,
                        title = "Export Health Data",
                        subtitle = "Export your data in JSON or CSV format",
                        onClick = { showExportDialog = true },
                        tag = "export_data_setting"
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFEFF1F0))

                    SettingNavRow(
                        icon = Icons.Default.HealthAndSafety,
                        title = "About & Privacy",
                        subtitle = "Medical disclaimer, offline privacy",
                        onClick = { showAboutPrivacyDialog = true },
                        tag = "about_privacy_setting"
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFEFF1F0))

                    SettingNavRow(
                        icon = Icons.Default.DeleteForever,
                        title = "Reset All Data",
                        subtitle = "Clear all logged history and start fresh",
                        onClick = { showResetDialog = true },
                        iconTint = MaterialTheme.colorScheme.error,
                        tag = "reset_data_setting"
                    )
                }
            }
        }

        // Footer Tagline
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DailyCare",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF006A6A)
                )
                Text(
                    text = "“Small habits. Better days.”",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3F4948)
                )
            }
        }
    }

    // Dialogs
    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated -> viewModel.updateUserProfile(updated) }
        )
    }

    if (showWaterSettingsDialog) {
        WaterSettingsDialog(
            profile = profile,
            onDismiss = { showWaterSettingsDialog = false },
            onSave = { en, interval, st, et ->
                viewModel.updateWaterSettings(en, interval, st, et)
            }
        )
    }

    if (showExportDialog) {
        ExportDataDialog(
            jsonContent = viewModel.generateJsonExport(),
            csvContent = viewModel.generateCsvExport(),
            onDismiss = { showExportDialog = false }
        )
    }

    if (showResetDialog) {
        ResetDataDialog(
            onDismiss = { showResetDialog = false },
            onConfirmReset = { viewModel.resetAllUserData() }
        )
    }

    if (showAboutPrivacyDialog) {
        AboutPrivacyDialog(
            onDismiss = { showAboutPrivacyDialog = false }
        )
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF707978))
    }
}

@Composable
fun GoalItemSmall(label: String, value: String) {
    Text(text = "$label: $value", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Color(0xFF002020))
}

@Composable
fun SettingNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = Color(0xFF006A6A),
    tag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFCCE8E8)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFF002020))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF3F4948))
            }
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF707978))
    }
}

@Composable
fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFCCE8E8)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF006A6A), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFF002020))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF3F4948))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF006A6A)
            )
        )
    }
}
