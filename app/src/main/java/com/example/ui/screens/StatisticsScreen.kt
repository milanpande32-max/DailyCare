package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SimpleBarChart
import com.example.ui.components.SimpleLineChart
import com.example.ui.components.StreakBanner
import com.example.ui.theme.*
import com.example.ui.viewmodel.DailyCareViewModel

@Composable
fun StatisticsScreen(
    viewModel: DailyCareViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val weeklyStats by viewModel.weeklyStats.collectAsState()
    val streakInfo by viewModel.streakInfo.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF9))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with Back Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("stats_header"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("stats_back_button")) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF002020))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "Weekly Analytics",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF002020)
                    )
                    Text(
                        text = "7-Day health performance summary",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3F4948)
                    )
                }
            }
        }

        // Streak Card
        item {
            StreakBanner(streakInfo = streakInfo)
        }

        // Medicine Adherence Stat Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Medicine Adherence", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF002020))
                        Text("Past 7 days completion rate", style = MaterialTheme.typography.bodySmall, color = Color(0xFF3F4948))
                    }
                    Text(
                        text = "${weeklyStats.medicineCompletionRate}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF006A6A)
                    )
                }
            }
        }

        // 1. Water Intake Chart
        item {
            SimpleBarChart(
                title = "Water Intake (ml)",
                subtitle = "7-Day Average: ${weeklyStats.averageWaterMl} ml / day",
                data = weeklyStats.dailyStats,
                valueExtractor = { it.waterMl.toFloat() },
                unit = "ml",
                barColor = Color(0xFF006A6A),
                targetValue = profile.dailyWaterGoalMl.toFloat()
            )
        }

        // 2. Sleep Chart
        item {
            SimpleBarChart(
                title = "Sleep Duration (Hours)",
                subtitle = "7-Day Average: %.1f hrs / night".format(weeklyStats.averageSleepHours),
                data = weeklyStats.dailyStats,
                valueExtractor = { it.sleepHours },
                unit = "hrs",
                barColor = Color(0xFF65558F),
                targetValue = profile.dailySleepGoalHours
            )
        }

        // 3. Steps Chart
        item {
            SimpleBarChart(
                title = "Daily Steps Count",
                subtitle = "7-Day Average: ${weeklyStats.averageSteps} steps",
                data = weeklyStats.dailyStats,
                valueExtractor = { it.steps.toFloat() },
                unit = "steps",
                barColor = Color(0xFF8C1D18),
                targetValue = profile.dailyStepsGoal.toFloat()
            )
        }

        // 4. Weight Chart
        item {
            SimpleLineChart(
                title = "Weight Trend (kg)",
                subtitle = "Latest: ${weeklyStats.latestWeightKg ?: "--"} kg",
                data = weeklyStats.dailyStats,
                valueExtractor = { it.weightKg },
                unit = "kg",
                lineColor = Color(0xFF006A6A)
            )
        }
    }
}
