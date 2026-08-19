package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.DailyCareBottomNav
import com.example.ui.components.Screen
import com.example.ui.screens.*
import com.example.ui.theme.DailyCareTheme
import com.example.ui.viewmodel.DailyCareViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DailyCareViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userProfile by viewModel.userProfile.collectAsState()

            DailyCareTheme(darkThemeOverride = userProfile.isDarkMode) {
                var currentScreen by remember { mutableStateOf(Screen.HOME) }
                var showingStatistics by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (!showingStatistics) {
                            DailyCareBottomNav(
                                currentScreen = currentScreen,
                                onScreenSelected = { screen ->
                                    showingStatistics = false
                                    currentScreen = screen
                                },
                                modifier = Modifier.testTag("dailycare_bottom_navigation")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showingStatistics) {
                            StatisticsScreen(
                                viewModel = viewModel,
                                onBack = { showingStatistics = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            when (currentScreen) {
                                Screen.HOME -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToScreen = { screen -> currentScreen = screen },
                                    onNavigateToStatistics = { showingStatistics = true },
                                    modifier = Modifier.fillMaxSize()
                                )
                                Screen.WATER -> WaterScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Screen.MEDICINE -> MedicineScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Screen.HEALTH -> HealthScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Screen.PROFILE -> ProfileScreen(
                                    viewModel = viewModel,
                                    onNavigateToStatistics = { showingStatistics = true },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
